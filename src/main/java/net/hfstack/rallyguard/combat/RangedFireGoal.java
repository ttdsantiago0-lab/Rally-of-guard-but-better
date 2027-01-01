package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.DirectiveRegistry;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.KamikazeOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.EnumSet;
import java.util.UUID;

/**
 * E1-G: Rally's own archery for owned guards with a bow or crossbow - the shots Guard
 * Villagers' goals can't make. GV's {@code GuardBowAttack} only shoots within 15 blocks
 * (its attack radius, read from its source) and its crossbow goal within its config
 * radius; this goal covers:
 * <ul>
 *     <li><b>long shots</b>: a target beyond that radius but within the weapon's
 *     {@code maxRange}, aimed on the flat arc, leading a moving target;</li>
 *     <li><b>volleys</b>: posted guards (Hold Ground / a formation) or guards in VOLLEY
 *     mode shoot as far as the weapon physically throws ({@link WeaponProfile#volleyReach}),
 *     on the low arc while they see the target (it climbs to the max-range angle by itself)
 *     and on the steep arc only over what hides it (a target the guard knows of: it's its
 *     target, which an order or a squadmate's sighting gave it);</li>
 *     <li><b>fire modes</b> ({@link FireMode}): how the guard moves while shooting.</li>
 * </ul>
 * Shots use the same vanilla calls Guard Villagers uses ({@code ProjectileUtil.getMobArrow},
 * {@code BowItem#customArrow}, {@code AbstractArrow#shoot}); the pitch comes from
 * {@link Ballistics}. Mandatory limits: at least 30 ticks between shots per archer,
 * a per-squad volley budget per second (config), never if a friend stands within 5 blocks
 * of the landing point ({@link FriendIndex}, no entity scans), every arrow paid from the
 * guard's ammo ({@link Ammo}), arrows can't be picked up. Firearms never volley.
 * <p>
 * The goal holds only the LOOK flag: while it runs, Guard Villagers' bow/melee goals
 * (MOVE + LOOK) wait, and the movement each fire mode wants is driven here.
 */
public final class RangedFireGoal extends Goal {

    private static final double FRIEND_CLEARANCE = 5.0D;
    /** F118: simulation tag {@code fire:noHighAbove}, set per run by SimExtras; false outside a simulation. */
    public static boolean simNoHighAbove = false;
    /** F189: simulation tag {@code perf:planMemo}, set per run by SimExtras; false outside a simulation (F190 NO
     *  CONFIRMA, reverted by F191). When on, the plan computed by canUse/canContinueToUse is reused by tick() in the
     *  same game tick (same guard, same target). */
    public static boolean simPlanMemo = false;
    /** F274/F275 (O7): who decides whether move() leaves the navigation alone while a player order's path is still
     *  pending (the shot itself is unchanged). Set per run by SimExtras, reset in SimRunner.finishBatch:
     *  0 = config key {@code [combat] bowWalk} (game reading, on by default since F277), 1 = sim tag {@code ord:bowWalk}
     *  (game reading forced on), 2 = sim tag {@code ord:bowWalkOracle} (F274's measure-only reading SimExtras.ordPending),
     *  -1 = sim tag {@code off:bowWalk} (F277: forced off, the old behaviour whatever the key says). */
    public static int simBowWalk = 0;
    /** F275: a post younger than this (ticks) still counts as a fresh order. */
    public static final long BOW_WALK_WINDOW = 200L;

    private final Guard guard;
    private int cooldown;
    /** F379: the last {@link #fire} call switched target on an i-frame conflict instead of shooting. */
    private boolean retargeted;
    private int repath;
    /** F189: game time of the last timedPlan() and its result (null too); only used while simPlanMemo is on. */
    private long memoTick = Long.MIN_VALUE;
    private Plan memoPlan;

    public RangedFireGoal(Guard guard) {
        this.guard = guard;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    private record Plan(LivingEntity target, WeaponProfile weapon, FireMode mode, double dist,
                        boolean los, boolean volleyAllowed, BlockPos post) {
    }

    private Plan plan() {
        if (!RallyConfig.on(RallyConfig.RANGED_FIRE)) return null;
        if (!(guard.level() instanceof ServerLevel level) || !GuardOwnership.hasOwner(guard)) return null;
        LivingEntity target = guard.getTarget();
        if (target == null || !target.isAlive() || KamikazeOrder.isRunning(guard)) return null;
        WeaponProfile weapon = WeaponProfile.forGuard(guard);
        if (weapon == null || !weapon.firesArrows()) return null;
        if (RallyConfig.on(RallyConfig.FINITE_ARROWS) && !Ammo.available(guard, Ammo.ARROWS)) return null;

        // E2A: the player's ordered style wins; otherwise a veteran's own choice (Tactics).
        FireMode mode = net.hfstack.rallyguard.tactics.Tactics.effectiveFireMode(guard,
                FireMode.parse(DirectiveRegistry.get(level).directiveOf(guard.getUUID()).fireMode()));
        BlockPos post = CommandTargeting.postOf(guard);
        boolean volleyAllowed = mode == FireMode.VOLLEY || (post != null && mode != FireMode.ADVANCING);
        double dist = guard.distanceTo(target);
        // E3A F3: a volley reaches as far as the weapon physically throws (Ballistics), 5 % short.
        double reach = volleyAllowed ? weapon.volleyReach() : weapon.maxRange();
        reach *= MasteryEffects.reachFactor(guard, guard.getMainHandItem()); // E3A A8
        if (dist > reach) return null;
        boolean los = guard.getSensing().hasLineOfSight(target);
        // E2A B3: Rally fires EVERY bow/crossbow shot of an owned guard (also inside Guard
        // Villagers' 15-block radius), so all shots use the real ammo, the weapon's
        // properties and the guard's rank; GV's own bow goal waits while this one runs.
        return new Plan(target, weapon, mode, dist, los, volleyAllowed, post);
    }

    @Override
    public boolean canUse() {
        return timedPlan();
    }

    @Override
    public boolean canContinueToUse() {
        return timedPlan();
    }

    /** F188: measure only - plan() as the goal selector calls it, in its own Perf system (F189: counted in Rally's total). */
    private boolean timedPlan() {
        long t0 = net.hfstack.rallyguard.debug.Perf.t0();
        try {
            Plan p = plan();
            if (simPlanMemo) { // F189
                memoTick = guard.level().getGameTime();
                memoPlan = p;
            }
            return p != null;
        } finally {
            net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.RANGED_PLAN, t0);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        // F199 (sim only, tag fire:stagger): the first cooldown spread over one second by entity id (default 10)
        cooldown = FireWindows.simStagger ? 10 + Math.floorMod(guard.getId(), 20) : 10;
        repath = 0;
    }

    @Override
    public void tick() {
        long t0 = net.hfstack.rallyguard.debug.Perf.t0();
        try {
            tickInner();
        } finally {
            net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.RANGED_GOAL, t0);
        }
    }

    private void tickInner() {
        Plan p;
        if (simPlanMemo && memoTick == guard.level().getGameTime()
                && (memoPlan == null || memoPlan.target() == guard.getTarget())) { // F189: same tick, same target
            p = memoPlan;
            net.hfstack.rallyguard.debug.sim.SimExtras.count("planMemoHit");
        } else {
            long tp = net.hfstack.rallyguard.debug.Perf.t0(); // F192: RG_* = parts of RANGED_GOAL (measure only)
            p = plan();
            net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.RG_PLAN, tp);
            if (simPlanMemo) net.hfstack.rallyguard.debug.sim.SimExtras.count("planMemoMiss");
        }
        if (p == null) return;
        long tl = net.hfstack.rallyguard.debug.Perf.t0();
        guard.getLookControl().setLookAt(p.target(), 30.0F, 30.0F);
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.RG_LOOK, tl);
        if (--repath <= 0) {
            repath = 10;
            long tm = net.hfstack.rallyguard.debug.Perf.t0();
            try {
                move(p);
            } finally {
                net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.RG_MOVE, tm);
            }
        }
        if (--cooldown > 0) return;
        long tf = net.hfstack.rallyguard.debug.Perf.t0();
        try {
            int ruleTicks = net.hfstack.rallyguard.debug.sim.SimOracle.cadence ? 20 : RallyConfig.i(RallyConfig.RANGED_COOLDOWN_TICKS, 30);
            retargeted = false;
            boolean fired = fire(p);
            if (fired) net.hfstack.rallyguard.debug.Perf.shot(); // F195: arrows per tick (measure only)
            cooldown = fired ? (int) Math.max(5, Math.round(ruleTicks
                    * MasteryEffects.cooldownFactor(guard, guard.getMainHandItem()))) : 10; // E3A A8: cadence/reload
            if (fired && Brace.crowded(guard)) cooldown *= 2;
            if (!fired && retargeted && FireWindows.quickRetarget()) { // F379/F382: default on (key quickRetarget; sim tags force it)
                cooldown = 2;
                net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:quickRetarget"); // no-op outside a sim (SimProbe.active)
            }
        } finally {
            net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.RG_FIRE, tf);
        }
    }

    private boolean bowWalkHold() {
        if (net.hfstack.rallyguard.command.InstructionRunner.holdFirmOn() // F310/F506: under HOLD, no 10 s window
                && net.hfstack.rallyguard.command.InstructionRunner.holdFirm(guard.getUUID())) {
            net.minecraft.core.BlockPos post = guard.isPatrolling() ? guard.getPatrolPos() : null;
            if (post != null) {
                double dx = guard.getX() - (post.getX() + 0.5D), dz = guard.getZ() - (post.getZ() + 0.5D);
                if (dx * dx + dz * dz > 4.0D) return true;
            }
        }
        if (simBowWalk == -1) return false; // F277: off:bowWalk
        if (simBowWalk == 2) return net.hfstack.rallyguard.debug.sim.SimExtras.ordPending(guard);
        if (simBowWalk == 1 || RallyConfig.on(RallyConfig.BOW_WALK)) return orderPathPending(guard);
        return false;
    }

    /** F275: a reading the game has - the guard is posted (GuardPosts), its post is more than 2 blocks away
     *  horizontally, and that post was set at most {@link #BOW_WALK_WINDOW} ticks ago (GuardPosts.postedAt). */
    public static boolean orderPathPending(Guard guard) {
        if (!guard.isPatrolling()) return false;
        net.minecraft.core.BlockPos post = guard.getPatrolPos();
        if (post == null) return false;
        long at = net.hfstack.rallyguard.order.GuardPosts.postedAt(guard);
        if (at == Long.MIN_VALUE || guard.level().getGameTime() - at > BOW_WALK_WINDOW) return false;
        double dx = guard.getX() - (post.getX() + 0.5D), dz = guard.getZ() - (post.getZ() + 0.5D);
        return dx * dx + dz * dz > 4.0D;
    }

    private void move(Plan p) {
        if (guard.isPassenger()) return; // the mount driver steers riders
        if (FieldManual.dodging(guard)) return; // running from a swelling creeper: don't stop or redirect it
        if (FieldManual.kiting(guard)) return; // stepping back from melee (field manual, 2026-11-08)
        if (net.hfstack.rallyguard.debug.sim.SimOracle.kiting(guard)) return; // sonda de techo (simulation only)
        if (bowWalkHold()) { // F274/F275: keep the order's path
            if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) net.hfstack.rallyguard.debug.sim.SimExtras.count("bowWalkSkips");
            return;
        }
        var nav = guard.getNavigation();
        Vec3 me = guard.position();
        Vec3 them = p.target().position();
        Vec3 away = me.subtract(them);
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
        switch (p.mode()) {
            case STILL, VOLLEY -> nav.stop();
            case ADVANCING -> {
                if (p.dist() > p.weapon().minRange() + 2.0D) go(clampToLeash(p, them), 0.7D);
                else nav.stop();
            }
            case RETREATING -> {
                if (p.dist() < p.weapon().minRange() + 3.0D) go(clampToLeash(p, me.add(away.scale(6.0D))), 1.0D);
                else nav.stop();
            }
            case NORMAL -> {
                if (p.dist() > p.weapon().optimalRange() && p.los()) {
                    go(clampToLeash(p, them.add(away.scale(p.weapon().optimalRange()))), 0.8D);
                } else if (!p.los() && !p.volleyAllowed()) {
                    go(clampToLeash(p, them), 0.8D); // find a line of sight
                } else {
                    nav.stop();
                }
            }
        }
    }

    private void go(Vec3 dest, double speed) {
        guard.getNavigation().moveTo(dest.x, dest.y, dest.z, speed);
    }

    /** A posted guard never walks further from its post than its (weapon) leash. */
    private Vec3 clampToLeash(Plan p, Vec3 dest) {
        if (p.post() == null) return dest;
        Vec3 post = Vec3.atBottomCenterOf(p.post());
        double leash = CommandTargeting.leashFor(guard);
        Vec3 off = dest.subtract(post);
        return off.length() <= leash ? dest : post.add(off.normalize().scale(leash));
    }

    /** Fires one arrow if every limit allows it; returns true if it did. */
    private boolean fire(Plan p) {
        // 2026-11-04 (torneo ronda 1): the steep arc is ONLY for targets the archer can't see (over a wall or a
        // hill). In the open the low solution reaches just as far - Ballistics' low arc climbs up to the
        // max-range angle (~42 deg) on its own - and it lands in a fraction of the time and much tighter. The
        // old rule (VOLLEY = steep arc beyond 15 blocks) lobbed near-vertical arrows that flew ~5 s while the
        // target walked away: 8-22 % hits against 85-99 % for every other fire mode (descarte, 6 runs per row).
        boolean high = !p.los();
        if (high && !p.volleyAllowed()) return noShot("noLos");
        // F118 (simulation only, tag fire:noHighAbove): from >= 2 blocks above the target with no line of sight,
        // wait for a line instead of lobbing a steep arc (the ledge of a hill hides targets at its foot).
        boolean highAbove = high && guard.getY() - p.target().getY() >= 2.0D;
        if (highAbove && simNoHighAbove) return noShot("highAbove");
        ServerLevel level = (ServerLevel) guard.level();
        UUID owner = GuardOwnership.getOwner(guard);
        ItemStack weapon = guard.getMainHandItem();
        // E2A B3: the arrow is made from the REAL ammo item, the way a player's shot is.
        AbstractArrow arrow = ArrowFactory.create(level, guard, weapon, Ammo.nextRound(guard, Ammo.ARROWS));

        // Lead the target by the flight time: estimate it, solve, then lead again with the solved flight time
        // (a long or steep shot flies many times longer than the straight-line estimate).
        LivingEntity target = p.target();
        double speed = p.weapon().arrowSpeed();
        Vec3 centre = new Vec3(target.getX(), target.getY(0.5D), target.getZ());
        Vec3 walk = target.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
        boolean oracleAim = net.hfstack.rallyguard.debug.sim.SimOracle.aim; // sonda de techo (simulation only)
        double flightTicks = Math.max(1.0D, p.dist() / (speed * 0.9D));
        Vec3 aim = centre;
        double hx = 0, hz = 0, hd = 0;
        Ballistics.Shot shot = null;
        for (int pass = 0; pass < 2; pass++) {
            aim = oracleAim ? net.hfstack.rallyguard.debug.sim.SimOracle.predict(target, flightTicks) : centre.add(walk.scale(flightTicks));
            hx = aim.x - arrow.getX();
            hz = aim.z - arrow.getZ();
            hd = Math.sqrt(hx * hx + hz * hz);
            shot = Ballistics.solve(hd, aim.y - arrow.getY(), speed, high);
            if (shot == null) break;
            flightTicks = shot.ticks();
        }
        if (shot == null) return noShot("noSolution");
        if (FireWindows.on(guard)) { // 2026-11-11: i-frame-aware fire (config syncFire; sim tags fire:off / fire:spread / fire:sync)
            long now = level.getGameTime(), arrive = now + Math.round(flightTicks);
            if (FireWindows.busy(target, now, arrive)) {
                LivingEntity alt = FireWindows.alternative(guard, target, p.dist() + 16.0D, now, speed);
                if (alt != null) {
                    guard.setTarget(alt);
                    retargeted = true; // F379: the caller may shorten the wait (fire:quickRetarget)
                    return noShot("iframeRetarget");
                }
                if (FireWindows.mode() == FireWindows.Mode.SYNC) return noShot("iframeHold");
            }
            FireWindows.book(target, now, arrive);
        }
        double clearance = net.hfstack.rallyguard.debug.sim.SimGvConfig.clearance(FieldManual.friendClearance()); // torneo: measured per run; field manual default 1
        if (owner != null && clearance > 0.0D && FriendIndex.friendNear(level, owner, aim, clearance)) return noShot("friendNearAim");
        if (high && !RangedFire.tryVolley(level, owner, squadKey(level))) return noShot("volleyBudget");
        if (RallyConfig.on(RallyConfig.FINITE_ARROWS) && Ammo.consume(guard, Ammo.ARROWS, 1) == 0) return noShot("noAmmo");
        net.hfstack.rallyguard.debug.SimProbe.count(guard, high ? "act:shotHigh" : p.dist() > p.weapon().directRange()
                ? "act:shotLong" : "act:shotNear");
        if (highAbove) net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:shotHighAbove"); // F118

        // E2A B5: spread grows with distance and shrinks with the archer's rank.
        int rank = net.hfstack.rallyguard.veterancy.Veterancy.rank(guard);
        // F665 (D-0037): the rare Elite Marksman aims one rank step tighter (same floor)
        if (net.hfstack.rallyguard.veterancy.Veterancy.hasRare(guard, net.hfstack.rallyguard.veterancy.RareTrait.ELITE_MARKSMAN)) rank++;
        double tighter = Math.max(RallyConfig.d(RallyConfig.SPREAD_RANK_FLOOR, 0.3D), // E3B R7 (C1): floor configurable
                1.0D - rank * RallyConfig.d(RallyConfig.VOLLEY_SPREAD_PER_RANK, 0.12D));
        if (oracleAim) tighter = RallyConfig.d(RallyConfig.SPREAD_RANK_FLOOR, 0.3D);
        float spread = (float) ((high ? 1.5D + p.dist() * 0.05D : 0.5D + p.dist() * 0.02D) * tighter
                * MasteryEffects.spreadFactor(guard, guard.getMainHandItem())); // E3A A8
        arrow.shoot(hx, hd * Math.tan(shot.pitch()), hz, (float) speed, spread);
        if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) { // F2: accuracy moving vs still (simulation only)
            net.minecraft.world.entity.Entity body = guard.getVehicle() != null ? guard.getVehicle() : guard;
            boolean moving = body.getDeltaMovement().horizontalDistanceSqr() > 0.0025D;
            arrow.getPersistentData().putBoolean("rg:mv", moving);
            net.hfstack.rallyguard.debug.sim.SimCombatStats.shot(moving);
        }
        RangedFire.spawnRallyArrow(level, arrow);
        net.hfstack.rallyguard.debug.SimProbe.shot(guard);
        guard.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (guard.getRandom().nextFloat() * 0.4F + 0.8F));
        return true;
    }

    /** A shot the archer wanted but didn't take, counted by reason in the simulation (nothing outside one). */
    private boolean noShot(String reason) {
        net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:noShot:" + reason);
        return false;
    }

    private String squadKey(ServerLevel level) {
        return SquadRegistry.get(level).squadOf(guard.getUUID()).map(s -> s.id.toString())
                .orElse(guard.getUUID().toString());
    }
}
