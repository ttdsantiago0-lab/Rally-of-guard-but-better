package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * What the doctrine tournament PROVED (docs/MANUAL_DE_CAMPO.md), applied to a player's guards in play.
 * Decided by David 2026-11-04; every rule has its switch in {@code [fieldManual]} (off = old behaviour) and a
 * simulation override ({@code off:clearance}, {@code off:creepers}, {@code off:shieldUp}, {@code off:leftHand}) so the
 * tournament can keep measuring each one against the old behaviour.
 * <ul>
 *   <li><b>Point-blank fire</b> - {@link #friendClearance()}.</li>
 *   <li><b>Creepers</b> - shooters and shield-bearers may target them ({@link #mayTargetCreeper}; read by
 *   {@code mixin.compat.GuardFactionMixin}) and acquire one nearby when they have no target.</li>
 *   <li><b>Shield up against shooters</b> - {@link #wantsShieldUp}, decided once a second here, read every tick by the
 *   mixin on Guard Villagers' {@code RaiseShieldGoal}.</li>
 *   <li><b>Left hand</b> - shield stays; else a pack totem goes there; else food (Guard Villagers' own
 *   "step away and eat" goal only uses the left hand).</li>
 *   <li><b>Get away from a swelling creeper</b> - {@link #dodge}, every 5 ticks (sim override {@code off:dodge}).</li>
 *   <li><b>Shoot from where they stand against shooters</b> - {@link #fireMode}: an archer facing a shooter fires
 *   STILL instead of walking in to its optimal range (sim override {@code off:hold}).</li>
 * </ul>
 * Only owned guards; every guard is looked at once a second in its slice (cheap: one small entity query).
 */
public final class FieldManual {
    private FieldManual() {
    }

    /** Simulation switches (set per run by SimExtras; false = the field manual rule is on). */
    public static boolean simNoClearance, simNoCreepers, simNoShieldUp, simNoLeftHand, simNoHold, simNoDodge;
    /** F677 (sim only, tag retreat:noShield): no doctrine shield while an ordered retreat is under way (as the key
     *  shieldDuringRetreat = false). False outside the simulation. */
    public static boolean simRetreatNoShield;
    /** F689 (sim only, tag retreat:noFollow): an owned guard with an ordered retreat under way does not start Guard
     *  Villagers' FollowShieldGuards (as the key followShieldDuringRetreat = false). False outside the simulation. */
    public static boolean simRetreatNoFollow;
    /** F691 (sim only, tag retreat:gate): an owned guard with an ordered retreat under way takes no target farther than
     *  3 blocks (as the key retreatTargetGate = true). False outside the simulation. */
    public static boolean simRetreatGate;
    /** F94 (sim only): off:rankBand drops the rank distance band (want * 1.6 / 1.4; maxRange stays), off:outnumbered
     *  drops AdvancedCore step 4 (threatsNear >= 3 * alliesNear -> RETREAT). False outside the simulation. */
    public static boolean simNoRankBand, simNoOutnumbered;
    /** F525 (sim only): outnum:hurt makes AdvancedCore step 4 also require health < 0.5; outnum:alone makes it also
     *  require alliesNear == 0. False outside the simulation (step 4 unchanged). */
    public static boolean simOutnumHurt, simOutnumAlone;
    /** F106 (sim only): off:rankFocus drops the FOCUS_FIRE rung (DecisionLadder rank >= 3, AdvancedCore step 5);
     *  off:scoot drops SCOOT (DecisionLadder rank >= 4) and PAIR_BOUND / SCOOT (AdvancedCore step 9). */
    public static boolean simNoRankFocus, simNoScoot;
    /** F511 (sim only, tag off:rankPriority): no SWITCH_PRIORITY from DecisionLadder rung 6 nor AdvancedCore step 5. */
    public static boolean simNoRankPriority;
    /** F159 (sim only): off:lowRetreat drops every LOW_HEALTH_RETREAT (DecisionLadder rung 7 and rung-1 danger,
     *  AdvancedCore survival step). OUTNUMBERED, morale and ordered retreats stay. False outside the simulation. */
    public static boolean simNoLowRetreat;

    private static final Set<UUID> SHIELD_UP = new HashSet<>();
    private static final int CREEPER_RANGE_SHOOTER = 16, CREEPER_RANGE_SHIELD = 8;

    // ==== Shoot from where they stand against shooters ====
    /**
     * Ronda 3: against skeletons, archers and lines that fired from where they stood (STILL or the fixed VOLLEY) won
     * 97-100 % where the base won ~52 % - the base walks in to its optimal range (15 blocks), inside the skeletons'.
     * Only replaces NORMAL (no explicit order, no veteran's own choice), only for a player's shooters whose target shoots.
     */
    public static net.hfstack.rallyguard.combat.FireMode fireMode(Guard g, net.hfstack.rallyguard.combat.FireMode mode) {
        if (mode == net.hfstack.rallyguard.combat.FireMode.NORMAL && g.isPassenger() && !net.hfstack.rallyguard.order.MountDriver.riderMode().isEmpty()
                && g.getTarget() != null && g.distanceTo(g.getTarget()) > 36.0D) return net.hfstack.rallyguard.combat.FireMode.VOLLEY; // F2
        if (mode == net.hfstack.rallyguard.combat.FireMode.NORMAL && standOffActive(g)) {
            if (!adaptive()) return net.hfstack.rallyguard.combat.FireMode.VOLLEY;
            // adaptive: direct fire while the gunner is inside the bow's own reach, long shots only beyond it
            WeaponProfile w = WeaponProfile.forGuard(g);
            double reach = w == null ? 24.0D : w.maxRange() - 2.0D;
            return g.distanceToSqr(g.getTarget()) <= reach * reach && g.hasLineOfSight(g.getTarget())
                    ? net.hfstack.rallyguard.combat.FireMode.STILL : net.hfstack.rallyguard.combat.FireMode.VOLLEY;
        }
        if (mode != net.hfstack.rallyguard.combat.FireMode.NORMAL || !holdsAgainst(g)) return mode;
        return net.hfstack.rallyguard.combat.FireMode.STILL;
    }

    /**
     * Only while the shooter is within the archer's own reach (its weapon's max range, 40 for a bow) and in sight.
     * Ronda 6 (waves): holding against ANY shooter left archers standing still in front of the last 1-4 skeletons of a
     * wave that stayed out of reach or out of sight - nobody hurt anybody for 45 s (13 of 28 mixed-wave archer runs
     * stuck). A 24-block limit fixed that but cost a lot against skeletons (archers 100 % -> 80-87 %, line 100 % ->
     * 67-80 %): between 24 and 40 the archer already hits them. Out of reach or hidden, it closes in as before.
     */
    private static boolean holdsAgainst(Guard g) {
        if (simNoHold || !RallyConfig.on(RallyConfig.HOLD_AGAINST_SHOOTERS)) return false;
        LivingEntity t = g.getTarget();
        if (t == null || !t.isAlive() || !(t instanceof RangedAttackMob) || GuardOwnership.getOwner(g) == null || !shooter(g)) return false;
        WeaponProfile w = WeaponProfile.forGuard(g);
        double reach = w == null ? 24.0D : w.maxRange();
        return g.distanceToSqr(t) <= reach * reach && g.hasLineOfSight(t);
    }

    // ==== Point-blank fire ====
    public static double friendClearance() {
        return simNoClearance ? 5.0D : RallyConfig.d(RallyConfig.FRIEND_CLEARANCE, 1.0D);
    }

    // ==== Creepers ====
    private static boolean shooter(Guard g) {
        return net.hfstack.rallyguard.order.Engagement.isRanged(g);
    }

    /** Any shield in the left hand - vanilla, another mod's, or our scutum: whatever Guard Villagers raises. */
    public static boolean shieldBearer(Guard g) {
        return g.getOffhandItem().canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SHIELD_BLOCK);
    }

    /** Guard Villagers' blacklist keeps creepers away from guards; ours may attack them if they shoot or carry a shield. */
    public static boolean mayTargetCreeper(Guard g) {
        if (simNoCreepers || !RallyConfig.on(RallyConfig.CREEPER_TARGETING) || dodging(g)) return false;
        return GuardOwnership.getOwner(g) != null && (shooter(g) || shieldBearer(g));
    }

    /** Simulation only: guards never fight back against endermen (tag {@code off:enderman}). */
    public static boolean simNoEnderman;

    /**
     * Guard Villagers' blacklist keeps every guard off endermen (read in its config: the default list has
     * {@code minecraft:enderman}). An angry enderman then kills guards that never strike back (round 25: 3 endermen
     * against a line of 8, 0 % wins, 0 endermen killed). Ours fight back once it is angry ({@code isCreepy}: it has a
     * target), with a melee weapon; a shooter doesn't (an arrow only makes it teleport) and steps back instead.
     */
    public static boolean mayTargetEnderman(Guard g, LivingEntity target) {
        if (simNoEnderman || !RallyConfig.on(RallyConfig.ENDERMAN_FIGHT_BACK)) return false;
        return GuardOwnership.getOwner(g) != null && !shooter(g)
                && target instanceof net.minecraft.world.entity.monster.EnderMan em && em.isCreepy();
    }

    // ==== Shield up ====
    /** How long a shooter's hit keeps the shield up after the guard has lost (or never had) that shooter as target. */
    private static final int SHOT_MEMORY_TICKS = 100;
    /** An enemy shooter this close that can see the guard keeps its shield up (a skeleton shoots from ~15 blocks). */
    private static final double SHOOTER_NEAR = 24.0D;

    /** The nearest living enemy shooter within {@link #SHOOTER_NEAR} blocks that has line of sight to the guard. */
    private static LivingEntity nearestShooter(ServerLevel level, Guard g) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        double scan = Math.max(SHOOTER_NEAR, THREAT_FAR);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(scan),
                e -> e.isAlive() && e != g)) {
            double d = e.distanceToSqr(g);
            if (d < bestD && fires(g, e, d) && e.hasLineOfSight(g)) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    // ==== Shield threats (2026-11-06, docs/ESCOLTA_Y_TESTUDO.md §6) ====
    /** Mobs that breathe or throw at a guard without being a {@code RangedAttackMob}: blazes, ghasts, Ice and Fire's
     *  dragons (verified: none of them is one, so neither Guard Villagers nor this manual raised a shield at them). */
    public static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> SHIELD_THREATS =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rallyguard", "shield_threats"));
    private static final double THREAT_NEAR = 16.0D, THREAT_FAR = 32.0D;
    /** Simulation only: the shield-threat rule off (tag {@code off:threats}). */
    public static boolean simNoThreats;

    /**
     * Does {@code e}, {@code d2} blocks squared away, fire at this guard's side? Any enemy {@code RangedAttackMob} within
     * 24 blocks (all ranks, as before). A shield threat only for a guard of rank {@code fieldManual.shieldThreatMinRank}
     * (1) or more - veterancy decides what a guard knows to fear, never how much a shield stops: within 16 blocks, and
     * within 32 two ranks above that - and only while it hunts this guard, a guard of the same commander or the
     * commander (a tamed dragon is not a threat).
     */
    private static boolean fires(Guard g, LivingEntity e, double d2) {
        if (e instanceof RangedAttackMob) return e instanceof Enemy && d2 <= SHOOTER_NEAR * SHOOTER_NEAR;
        if (simNoThreats || !e.getType().is(SHIELD_THREATS) || !(e instanceof net.minecraft.world.entity.Mob m)) return false;
        int min = RallyConfig.i(RallyConfig.SHIELD_THREAT_MIN_RANK, 1);
        int rank = net.hfstack.rallyguard.veterancy.Veterancy.rank(g);
        if (rank < min) return false;
        double reach = rank >= min + 2 ? THREAT_FAR : THREAT_NEAR;
        if (d2 > reach * reach) return false;
        LivingEntity t = m.getTarget();
        if (t == null) return false;
        UUID owner = GuardOwnership.getOwner(g);
        return t == g || (owner != null && (owner.equals(t.getUUID())
                || (t instanceof Guard tg && owner.equals(GuardOwnership.getOwner(tg)))));
    }

    public static boolean wantsShieldUp(Guard g) {
        return SHIELD_UP.contains(g.getUUID());
    }

    // ==== Once a second ====
    public static void second(ServerLevel level, Guard g) {
        if (GuardOwnership.getOwner(g) == null) return;
        LivingEntity target = g.getTarget();
        // creepers: acquire one if idle
        if ((target == null || !target.isAlive()) && mayTargetCreeper(g)) {
            int r = shooter(g) ? CREEPER_RANGE_SHOOTER : CREEPER_RANGE_SHIELD;
            Creeper best = null;
            double bestD = Double.MAX_VALUE;
            for (Creeper c : level.getEntitiesOfClass(Creeper.class, g.getBoundingBox().inflate(r), c -> c.isAlive() && g.hasLineOfSight(c))) {
                double d = c.distanceToSqr(g);
                if (d < bestD) {
                    bestD = d;
                    best = c;
                }
            }
            if (best != null) {
                net.hfstack.rallyguard.order.CommandTargeting.issue(g, best);
                net.hfstack.rallyguard.debug.SimProbe.count(g, "act:creeperTargeted");
            }
        }
        // shield up: UNDER FIRE from a shooter, and not surrounded (<2 melee enemies within 3 blocks).
        // Under fire = its target shoots, OR a shooter hit it in the last 5 s. Round-5 probe (t5-shield-probe):
        // against 28 skeletons a shield-bearer spends about HALF its time with no target while still being shot, and
        // "target shoots" alone is what Guard Villagers already does (raiseShield: shooter >= 5 blocks away), so the
        // first version changed nothing (blocking 43 % of the time, same as before). GV's global "always up" switch
        // that won the tournament kept it up then too (blocking 89 %).
        boolean up = false;
        final LivingEntity aim = g.getTarget();
        LivingEntity shooter = null;
        String why = "act:secWantsUp";
        if (aim != null && aim.isAlive() && (aim instanceof RangedAttackMob || fires(g, aim, aim.distanceToSqr(g)))) {
            shooter = aim;
        } else {
            LivingEntity by = g.getLastHurtByMob();
            if (by != null && by.isAlive() && by instanceof RangedAttackMob
                    && g.tickCount - g.getLastHurtByMobTimestamp() < SHOT_MEMORY_TICKS) {
                shooter = by;
                why = "act:secWantsUpUnderFire";
            } else if (!simNoShieldUp && RallyConfig.on(RallyConfig.SHIELD_DOCTRINE) && shieldBearer(g)) {
                // 2026-11-05 (David: against shooters, surviving comes first): also while an enemy shooter that can
                // see the guard is near. "5 s after a hit" raised blocking from 41 % to 60 % of the time but the
                // survivors didn't follow in the repeat; GV's always-up switch (89 %) did.
                shooter = nearestShooter(level, g);
                why = "act:secWantsUpShooterNear";
            }
        }
        final LivingEntity firing = shooter;
        if (!simNoShieldUp && RallyConfig.on(RallyConfig.SHIELD_DOCTRINE) && shieldBearer(g) && firing != null) {
            List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(3),
                    e -> e != firing && e.isAlive() && e instanceof Enemy && !(e instanceof RangedAttackMob));
            up = near.size() < 2;
        }
        if (!up && Testudo.wantsUp(level, g)) { // 2026-11-06: in a testudo the shields stay up while an enemy is near
            up = true;
            why = "act:secWantsUpTestudo";
        }
        if (shieldBearer(g)) { // telemetry, once a second per shield-bearer: why the shield is (not) up
            net.hfstack.rallyguard.debug.SimProbe.count(g, aim == null ? "act:secTargetNone"
                    : aim instanceof RangedAttackMob ? "act:secTargetRanged" : "act:secTargetMelee");
            if (up) net.hfstack.rallyguard.debug.SimProbe.count(g, why);
            if (g.isBlocking()) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:secBlocking");
            if (g.isUsingItem()) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:secUsingItem");
        }
        if (up && firing != null && firing != g.getTarget()) { // face what fires at it (a shield guards its front only)
            net.hfstack.rallyguard.order.Escort.face(g, firing.getId(), level.getGameTime() + 30L);
        }
        if (up && retreatHoldsShield(g)) { // F677: an ordered retreat walks to its post first (GV's own raiseShield untouched)
            up = false;
            net.hfstack.rallyguard.debug.SimProbe.count(g, "act:shieldRetreatHeld");
        }
        if (up) {
            if (SHIELD_UP.add(g.getUUID())) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:shieldUpDoctrine");
        } else {
            SHIELD_UP.remove(g.getUUID());
        }
        if (holdsAgainst(g)) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:secHoldVsShooter");
        leftHand(level, g);
    }

    /** David: shield stays; else a totem in the left hand; else food there (Guard Villagers eats from the left hand). */
    private static void leftHand(ServerLevel level, Guard g) {
        if (simNoLeftHand || !RallyConfig.on(RallyConfig.LEFT_HAND_POLICY)) return;
        if (g.isUsingItem()) return; // eating or blocking right now
        ItemStack off = g.getOffhandItem();
        if (shieldBearer(g) || off.is(Items.TOTEM_OF_UNDYING)) return;
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        int totem = find(pack, s -> s.is(Items.TOTEM_OF_UNDYING));
        if (totem >= 0) {
            swapIntoLeftHand(g, pack, totem);
            net.hfstack.rallyguard.debug.SimProbe.count(g, "act:totemToHand");
            return;
        }
        if (!off.isEmpty()) return; // something else there (food already, a torch, an arrow stack...): leave it
        int food = find(pack, s -> s.get(DataComponents.FOOD) != null && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE));
        if (food >= 0) {
            swapIntoLeftHand(g, pack, food);
            net.hfstack.rallyguard.debug.SimProbe.count(g, "act:foodToHand");
        }
    }

    private static int find(SimpleContainer pack, java.util.function.Predicate<ItemStack> what) {
        for (int i = 0; i < pack.getContainerSize(); i++) {
            ItemStack s = pack.getItem(i);
            if (!s.isEmpty() && what.test(s)) return i;
        }
        return -1;
    }

    /** The pack stack goes to the left hand; whatever was there goes into that pack slot (nothing is lost). */
    private static void swapIntoLeftHand(Guard g, SimpleContainer pack, int slot) {
        ItemStack fromPack = pack.getItem(slot);
        pack.setItem(slot, g.getOffhandItem().copy());
        g.setItemSlot(EquipmentSlot.OFFHAND, fromPack);
    }

    /**
     * F677: a guard with an ordered retreat under way ({@link net.hfstack.rallyguard.order.RetreatPlanner#retreating})
     * gets no doctrine "shield up" until it reaches its post or the retreat times out - under crossbow fire the raised
     * shield plus Guard Villagers' FollowShieldGuards took the lancers off the retreat path (F675: 6/12 vs 11/12 inside
     * with the doctrine off). Only with tag retreat:noShield or the key shieldDuringRetreat = false.
     */
    private static boolean retreatHoldsShield(Guard g) {
        if (!simRetreatNoShield && RallyConfig.on(RallyConfig.SHIELD_DURING_RETREAT)) return false;
        return net.hfstack.rallyguard.order.RetreatPlanner.retreating(g);
    }

    /**
     * F689: true = {@code mixin/GuardFollowShieldMixin} answers "no" to Guard Villagers' FollowShieldGuards#canUse for
     * this guard: owned, with an ordered retreat under way ({@link net.hfstack.rallyguard.order.RetreatPlanner#retreating}).
     * Only with tag retreat:noFollow or the key followShieldDuringRetreat = false. Counts {@code act:followShieldBlocked}.
     */
    public static boolean blocksFollowShield(Guard g) {
        if (g == null || g.getOwnerId() == null) return false;
        if (!simRetreatNoFollow && RallyConfig.on(RallyConfig.FOLLOW_SHIELD_DURING_RETREAT)) return false;
        if (!net.hfstack.rallyguard.order.RetreatPlanner.retreating(g)) return false;
        net.hfstack.rallyguard.debug.SimProbe.count(g, "act:followShieldBlocked");
        return true;
    }

    /**
     * F691: true = the combat gate refuses {@code newTarget} for this guard: owned, an ordered retreat under way
     * ({@link net.hfstack.rallyguard.order.RetreatPlanner#retreating}) and the target farther than 3 blocks (melee
     * self-defence still passes). Null targets never reach here. Only with tag retreat:gate or the key
     * retreatTargetGate = true. Counts {@code act:retreatGateRefused}.
     */
    public static boolean refusesRetreatTarget(Guard g, net.minecraft.world.entity.LivingEntity newTarget) {
        if (g == null || newTarget == null || g.getOwnerId() == null) return false;
        if (!simRetreatGate && !RallyConfig.get(RallyConfig.RETREAT_TARGET_GATE::get, Boolean.FALSE)) return false;
        if (!net.hfstack.rallyguard.order.RetreatPlanner.retreating(g)) return false;
        if (g.distanceToSqr(newTarget) <= 3.0D * 3.0D) return false;
        net.hfstack.rallyguard.debug.SimProbe.count(g, "act:retreatGateRefused");
        return true;
    }

    public static void forget(UUID id) {
        net.hfstack.rallyguard.order.RetreatPlanner.forget(id);
        SHIELD_UP.remove(id);
        DODGE_UNTIL.remove(id);
        DODGE_FROM.remove(id);
    }

    // ==== Get away from a swelling creeper ====
    // Ronda 6 (waves): explosions were THE killer of the new manual's groups in mixed waves (shields with food: 58 of
    // 58 deaths in 10 runs; archers and line 23-34). A creeper lights its 1.5 s fuse with its target within 3 blocks and
    // calls it off once that target is more than 7 away (vanilla SwellGoal) - the classic answer is to step back.
    private static final java.util.Map<UUID, Long> DODGE_UNTIL = new java.util.HashMap<>();
    private static final double DODGE_SEE = 7.0D, DODGE_RUN = 9.0D;
    private static final int DODGE_TICKS = 30;

    /**
     * F293, simulation only (telemetry, no behaviour): where and when a sim guard started a creeper dodge. 20 ticks later
     * {@link #dodgeMovedProbe} adds the horizontal blocks walked since (tenths, {@code act:dodgeMoved10}) and counts the
     * dodge measured ({@code act:dodgeMovedN}). Off the sim nothing is stored.
     */
    private static final java.util.Map<UUID, Object[]> DODGE_FROM = new java.util.HashMap<>();

    private static void dodgeMovedProbe(ServerLevel level, Guard g) {
        if (DODGE_FROM.isEmpty()) return;
        Object[] from = DODGE_FROM.get(g.getUUID());
        if (from == null || level.getGameTime() - (Long) from[1] < 20L) return;
        DODGE_FROM.remove(g.getUUID());
        net.minecraft.world.phys.Vec3 p0 = (net.minecraft.world.phys.Vec3) from[0];
        double dx = g.getX() - p0.x, dz = g.getZ() - p0.z;
        net.hfstack.rallyguard.debug.SimProbe.count(g, "act:dodgeMovedN");
        net.hfstack.rallyguard.debug.SimProbe.add(g, "act:dodgeMoved10", Math.round(10.0D * Math.sqrt(dx * dx + dz * dz)));
    }

    /**
     * F293, telemetry only: right after a moveTo, Guard Villagers' GuardGroundPathNavigation.isDone() is true for a
     * guard that patrols, has no target and stands on its patrol pos (GV Guard.java l. 1789, state-based, so the same
     * tick shows it; a failed path also reads done) - the fresh path is never walked. Counts act:moveLocked:<what>.
     */
    private static void moveLockProbe(Guard g, String what) {
        if (g.getNavigation().isDone()) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:moveLocked:" + what);
    }

    /** True while this guard is getting away from a creeper (its movement and creeper targeting are paused). */
    public static boolean dodging(Guard g) {
        Long until = DODGE_UNTIL.get(g.getUUID());
        if (until == null) return false;
        if (g.level().getGameTime() >= until) {
            DODGE_UNTIL.remove(g.getUUID());
            return false;
        }
        return true;
    }

    /** Every 5 ticks per guard: a creeper swelling within 7 blocks -> run 9 blocks straight away from it. */
    public static void dodge(ServerLevel level, Guard g) {
        dodgeMovedProbe(level, g); // F293: telemetry only, before any early return
        // Riders don't: galloping away (ronda 11) left cavalry's survivors vs creepers unchanged and its wins lower
        // (36-45 % instead of 54-71 %, n = 30, two seed sets) - reverted.
        if (simNoDodge || !RallyConfig.on(RallyConfig.CREEPER_DODGE) || g.isPassenger()) return;
        if (GuardOwnership.getOwner(g) == null) return;
        Creeper near = null;
        double best = DODGE_SEE * DODGE_SEE;
        for (Creeper c : level.getEntitiesOfClass(Creeper.class, g.getBoundingBox().inflate(DODGE_SEE),
                c -> c.isAlive() && c.getSwellDir() > 0)) { // lit by a player too: its tick then sets swellDir 1
            double d = c.distanceToSqr(g);
            if (d < best) {
                best = d;
                near = c;
            }
        }
        if (near == null) return;
        net.minecraft.world.phys.Vec3 away = g.position().subtract(near.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1.0E-4 ? new net.minecraft.world.phys.Vec3(1, 0, 0) : away.normalize();
        net.minecraft.world.phys.Vec3 dest = g.position().add(away.scale(DODGE_RUN));
        if (g.getTarget() == near) g.setTarget(null);
        g.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.4D);
        if (!dodging(g)) {
            net.hfstack.rallyguard.debug.SimProbe.count(g, "act:creeperDodge");
            moveLockProbe(g, "dodge"); // F293
            if (g.isPatrolling()) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:dodgePosted");
            if (net.hfstack.rallyguard.debug.SimProbe.isSimEntity(g)) {
                if (DODGE_FROM.size() > 256) DODGE_FROM.clear(); // earlier runs' guards
                DODGE_FROM.put(g.getUUID(), new Object[]{g.position(), level.getGameTime()});
            }
        }
        long now = level.getGameTime();
        if (DODGE_UNTIL.size() > 256) DODGE_UNTIL.values().removeIf(t -> t <= now); // guards that died mid-dodge
        DODGE_UNTIL.put(g.getUUID(), now + DODGE_TICKS);
    }

    // ==== Step back from melee (2026-11-08; sonda de techo, rondas 23-24) ====
    // The oracle's "kite" was the biggest gain against hordes: 8 archers vs 60 zombies 30 % -> 100 % wins, a line of 4+4 vs
    // 55 zombies 5 % -> 100 %. It cheats in nothing (it only looks at enemies within 6 blocks), so it becomes a rule: a
    // shooter on foot with a ground melee enemy within KITE_NEAR steps straight back to KITE_FAR from it, then shoots
    // again. Not from flyers (against phantoms the oracle's kite turned fights into stand-offs: 81 % -> 54 % wins).
    private static final double KITE_NEAR = 6.0D, KITE_FAR = 11.0D;
    private static final long KITE_TICKS = 40L;
    private static final java.util.Map<java.util.UUID, Long> KITE_UNTIL = new java.util.HashMap<>();
    /** Simulation only: no stepping back (tag {@code off:kite}). */
    public static boolean simNoKite;
    /** F433 (2026-12-06), simulation only, tag {@code kite:los}: step back only from a melee enemy the archer can see
     *  (indoors the old rule stepped back from vindicators behind a wall, forever). Off everywhere else. */
    public static boolean simKiteLos;
    /** F34 (2026-11-18), simulation tag {@code kite:big=<near>-<far>}: against an enemy with max health >= 200 the
     *  step back starts at {@code near} and goes to {@code far} (centre to centre). Null = the game's rule (F48: config
     *  {@code kiteBig}, 14-22 by default since 2026-11-19). */
    public static double[] simKiteBig;
    /** F48, simulation only, tag {@code kite:big=off}: the old 6-11 rule against every enemy. */
    public static boolean simKiteBigOff;
    /** F117, simulation only, tag {@code kite:hostileBig}: the step back also counts a big (max health >=
     *  {@link #KITE_BIG_HEALTH}) mob that is NOT {@link Enemy} (Tremorzilla is a TamableAnimal) while its target is an
     *  owned guard or this guard's owner; never pets or calm animals. */
    public static boolean simHostileBig;
    private static final double[] KITE_BIG_DEFAULT = {14.0D, 22.0D};

    /** The big-enemy step back in force ({near, far}), or null for the 6-11 rule against everyone. */
    @javax.annotation.Nullable
    private static double[] kiteBigRule() {
        if (simKiteBig != null) return simKiteBig;
        if (simKiteBigOff || !RallyConfig.on(RallyConfig.KITE_BIG)) return null;
        return KITE_BIG_DEFAULT;
    }
    private static final float KITE_BIG_HEALTH = 200.0F;

    /** While true, the archery movement leaves this guard's navigation alone. */
    public static boolean kiting(Guard g) {
        Long until = KITE_UNTIL.get(g.getUUID());
        if (until == null) return false;
        if (g.level().getGameTime() >= until) {
            KITE_UNTIL.remove(g.getUUID());
            return false;
        }
        return true;
    }

    // ==== Stand off from gunners (2026-11-11; rounds 36-37) ====
    // A pillager with a Pax kills archers that walk in to 40 blocks (0 % wins) and loses to the same archers firing volleys
    // from 50-80 (100 %, 67-91 % alive); "fuego normal desde 60" was 0 %: the range is what wins, the volley is what keeps
    // it. So a shooter whose target holds a firearm fires in volleys and, if it is closer than STANDOFF_MIN, walks back to
    // STANDOFF_FAR. Only firearms (Scorched Guns items): against bows and crossbows "fire from where they stand" already won.
    private static final double STANDOFF_MIN = 48.0D, STANDOFF_FAR = 56.0D;
    /** Simulation only: no stand-off (tag {@code off:standoff}). */
    public static boolean simNoStandOff;

    public static boolean gunner(LivingEntity e) {
        if (e == null) return false;
        net.minecraft.world.item.ItemStack h = e.getMainHandItem();
        return !h.isEmpty() && "scguns".equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(h.getItem()).getNamespace());
    }

    /** Simulation only: null = config {@code standOffAdaptive}; tags {@code standoff:adaptive} / {@code standoff:fixed}. */
    public static Boolean simAdaptive;
    private static final double ADAPT_START = 36.0D, ADAPT_MIN = 24.0D, ADAPT_MAX = 60.0D;
    private static final java.util.Map<java.util.UUID, double[]> ADAPT = new java.util.HashMap<>(); // {distance, last hit tick}

    private static boolean adaptive() {
        return simAdaptive != null ? simAdaptive : RallyConfig.on(RallyConfig.STAND_OFF_ADAPTIVE);
    }

    /** 2026-11-11 (David: "la distancia correcta"): each bullet that reaches the guard pushes its stand-off 4 blocks out. */
    public static void bulletHit(Guard g) {
        if (!adaptive()) return;
        double[] a = ADAPT.computeIfAbsent(g.getUUID(), k -> new double[]{ADAPT_START, 0});
        a[0] = Math.min(ADAPT_MAX, a[0] + 4.0D);
        a[1] = g.level().getGameTime();
        net.hfstack.rallyguard.debug.SimProbe.count(g, "act:standOffWiden");
    }

    /** The distance this guard keeps from a gunner now (adaptive: -1 every 2 s without a bullet hit). */
    private static double standOffDistance(Guard g) {
        if (!adaptive()) return STANDOFF_MIN;
        if (ADAPT.size() > 512) ADAPT.clear();
        double[] a = ADAPT.computeIfAbsent(g.getUUID(), k -> new double[]{ADAPT_START, g.level().getGameTime()});
        long now = g.level().getGameTime();
        if (now - a[1] >= 40) {
            a[0] = Math.max(ADAPT_MIN, a[0] - 1.0D);
            a[1] = now;
        }
        return a[0];
    }

    public static void resetStandOff() {
        ADAPT.clear();
        LAST_SIGHT.clear();
    }

    /** F9 (2026-11-12), simulation tag {@code standoff:losRelease}: with no line of sight to the gunner the stand-off lets go,
     *  so the guard closes in to find one (in a village the rule kept everyone alive but nobody finished the gunners). */
    public static boolean simLosRelease;

    /** F404 (2026-12-05), simulation tag {@code standoff:stale}: the stand-off lets go only when the siege has stalled -
     *  200 ticks without line of sight to the gunner AND 200 ticks without being hurt by a mob. Sight or a hit brings it back.
     *  Forces the rule on for a run; in the game it is config {@code [combat] standoffStale} (F503; on by default since F564). */
    public static boolean simStaleRelease;
    /** F408 (2026-12-06): wait in ticks, set per run by SimExtras from {@code standoff:stale:N} (200 with the bare tag). */
    public static long STALE_TICKS = 200L;
    /** F503: sim tag {@code off:standoffStale} turns the config key off for a run (the tag standoff:stale still forces it on). */
    public static boolean simStaleOff;
    private static final java.util.Map<java.util.UUID, Long> LAST_SIGHT = new java.util.HashMap<>(); // last tick with sight

    /** F503: the rule is on with the sim tag, or with config {@code [combat] standoffStale} unless {@code off:standoffStale}. */
    private static boolean staleOn() {
        return simStaleRelease || (!simStaleOff && RallyConfig.get(RallyConfig.STANDOFF_STALE::get, Boolean.TRUE));
    }

    /** F503: the wait - the sim tag's {@code STALE_TICKS}, else config {@code standoffStaleTicks}. */
    private static long staleTicks() {
        return simStaleRelease ? STALE_TICKS : RallyConfig.i(RallyConfig.STANDOFF_STALE_TICKS, 200);
    }

    private static boolean staleSiege(Guard g, LivingEntity t) {
        long now = g.level().getGameTime();
        long wait = staleTicks();
        if (LAST_SIGHT.size() > 512) {
            // F503: drop only stale entries (guards dead, unloaded or long out of a siege) instead of wiping the map, so
            // hundreds of guards don't restart each other's wait. Below 512 entries nothing changes.
            long cutoff = now - 2L * wait;
            LAST_SIGHT.values().removeIf(v -> v < cutoff);
            if (LAST_SIGHT.size() > 4096) LAST_SIGHT.clear(); // hard cap against unbounded growth
        }
        Long last = LAST_SIGHT.putIfAbsent(g.getUUID(), now);
        if (last == null) return false;
        if (g.getSensing().hasLineOfSight(t)) {
            LAST_SIGHT.put(g.getUUID(), now);
            return false;
        }
        return now - last >= wait && g.tickCount - g.getLastHurtByMobTimestamp() >= wait;
    }

    private static boolean standOffActive(Guard g) {
        return standOffActive(g, false);
    }

    /** @param step true only from the 5-tick stand-off step, so {@code act:staleRelease} counts once per step. */
    private static boolean standOffActive(Guard g, boolean step) {
        if (simNoStandOff || !RallyConfig.on(RallyConfig.STAND_OFF_VS_GUNS) || g.isPassenger()) return false;
        if (GuardOwnership.getOwner(g) == null || !shooter(g) || net.hfstack.rallyguard.combat.Testudo.member(g)) return false;
        LivingEntity t = g.getTarget();
        if (t == null || !t.isAlive() || !gunner(t)) return false;
        if (staleOn() && staleSiege(g, t)) {
            if (step) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:staleRelease");
            return false;
        }
        return !simLosRelease || g.hasLineOfSight(t);
    }

    private static void standOff(ServerLevel level, Guard g) {
        if (!standOffActive(g, true)) return;
        LivingEntity t = g.getTarget();
        double d = g.distanceTo(t), keep = standOffDistance(g);
        if (d >= keep) return;
        if (coverOn()) {
            int c = coverStep(level, g, t, d);
            if (c != 0) return; // 1 = stepped behind a shield, -1 = already there (hold)
        }
        net.minecraft.world.phys.Vec3 away = g.position().subtract(t.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1.0E-4 ? new net.minecraft.world.phys.Vec3(1, 0, 0) : away.normalize();
        net.minecraft.world.phys.Vec3 dest = g.position().add(away.scale(keep + (STANDOFF_FAR - STANDOFF_MIN) - d));
        if (!g.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.1D)) return; // cornered: stand and fight
        if (!kiting(g)) {
            net.hfstack.rallyguard.debug.SimProbe.count(g, "act:standOff");
            moveLockProbe(g, "standOff"); // F293
        }
        long now = level.getGameTime();
        if (KITE_UNTIL.size() > 256) KITE_UNTIL.values().removeIf(x -> x <= now);
        KITE_UNTIL.put(g.getUUID(), now + 20L);
    }

    /** F68 (2026-11-20), simulation tag {@code standoff:cover}: the stand-off step ends 3 blocks behind the nearest own
     *  shield bearer (on the gunner -> shield line) instead of in a straight line, never more than 4 blocks closer to the
     *  gunner. F73 (2026-11-20): config {@code standOffCover}, default true; F82 (2026-11-22): default false again; {@link #coverOn()}. */
    public static boolean simCover;

    /** F73: sim tag {@code off:cover} turns the config default off for one run. */
    public static boolean simCoverOff;

    /** F73: is the cover rule on - the sim tag {@code standoff:cover}, or config {@code standOffCover} unless {@code off:cover}. */
    public static boolean coverOn() {
        return simCover || (!simCoverOff && RallyConfig.on(RallyConfig.STAND_OFF_COVER));
    }

    /** @return 1 = cover step given, -1 = already behind cover (hold, no move), 0 = no usable cover (straight line). */
    private static int coverStep(ServerLevel level, Guard g, LivingEntity t, double d) {
        java.util.UUID owner = GuardOwnership.getOwner(g);
        if (owner == null) return 0;
        Guard shield = null;
        double best = Double.MAX_VALUE;
        for (Guard x : level.getEntitiesOfClass(Guard.class, g.getBoundingBox().inflate(24.0D),
                o -> o != g && o.isAlive() && !o.isPassenger() && owner.equals(GuardOwnership.getOwner(o))
                        && shieldBearer(o) && !shooter(o))) {
            double dd = x.distanceToSqr(g);
            if (dd <= 24.0D * 24.0D && dd < best) {
                best = dd;
                shield = x;
            }
        }
        if (shield == null) return 0;
        net.minecraft.world.phys.Vec3 back = shield.position().subtract(t.position()).multiply(1, 0, 1);
        if (back.lengthSqr() < 1.0E-4) return 0;
        net.minecraft.world.phys.Vec3 dest = shield.position().add(back.normalize().scale(3.0D));
        if (dest.distanceTo(t.position()) < d - 4.0D) return 0; // would walk more than 4 blocks into the bullets
        if (dest.distanceToSqr(g.position()) <= 1.5D * 1.5D) {
            net.hfstack.rallyguard.debug.SimProbe.count(g, "act:coverHold");
            return -1;
        }
        if (!g.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.1D)) return 0; // no path: today's straight line
        net.hfstack.rallyguard.debug.SimProbe.count(g, "act:coverStep");
        moveLockProbe(g, "cover"); // F293
        long now = level.getGameTime();
        if (KITE_UNTIL.size() > 256) KITE_UNTIL.values().removeIf(x -> x <= now);
        KITE_UNTIL.put(g.getUUID(), now + 20L);
        return 1;
    }

    /** F117: a big non-{@link Enemy} mob currently after an owned guard (or g's owner); only under the sim tag. */
    private static boolean hostileBig(LivingEntity e, Guard g) {
        if (!simHostileBig || !(e instanceof net.minecraft.world.entity.Mob m) || e.getMaxHealth() < KITE_BIG_HEALTH) return false;
        LivingEntity t = m.getTarget();
        if (t == null) return false;
        UUID owner = GuardOwnership.getOwner(g);
        return (t instanceof Guard tg && GuardOwnership.getOwner(tg) != null) || (owner != null && owner.equals(t.getUUID()));
    }

    // ==== F134 (sim only, tag perf:kiteLazy): the short kite query unless a big enemy is near ====
    /** Set per run by SimExtras; false = today's query (radius max(6, kiteBig near)) for every archer. */
    public static boolean simKiteLazy;
    private static final double BIG_NEAR = 32.0D;
    private static final java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, long[]> BIG_CACHE = new java.util.HashMap<>(); // {tick, 0/1}

    /** True if some living mob with max health >= KITE_BIG_HEALTH that the kite filter could count (Enemy, or any Mob
     *  under kite:hostileBig - a superset of hostileBig, which also checks the target; not ranged, not a flyer, with
     *  gravity) is within BIG_NEAR of a loaded owned guard. Rebuilt at most once every 20 ticks per dimension. */
    private static boolean bigNear(ServerLevel level) {
        long now = level.getGameTime();
        long[] c = BIG_CACHE.get(level.dimension());
        if (c != null && now - c[0] < 20 && now >= c[0]) return c[1] != 0;
        long t0 = net.hfstack.rallyguard.debug.Perf.t0();
        boolean found = false;
        List<Guard> guards = net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension());
        // the bounds-free ServerLevel#getEntities(EntityTypeTest, Predicate) already used in GuardCommandNetworking
        List<? extends LivingEntity> bigs = level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LivingEntity.class),
                e -> e.isAlive() && e.getMaxHealth() >= KITE_BIG_HEALTH
                        && (e instanceof Enemy || (simHostileBig && e instanceof net.minecraft.world.entity.Mob))
                        && !(e instanceof RangedAttackMob) && !e.isNoGravity() && !(e instanceof net.minecraft.world.entity.FlyingMob));
        for (LivingEntity e : bigs) {
            for (Guard g : guards) {
                if (g.isAlive() && g.distanceToSqr(e) <= BIG_NEAR * BIG_NEAR) {
                    found = true;
                    break;
                }
            }
            if (found) break;
        }
        BIG_CACHE.put(level.dimension(), new long[]{now, found ? 1 : 0});
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.KITE_SCAN, t0);
        return found;
    }

    /** Every 5 ticks per guard (with the creeper dodge). */
    public static void kite(ServerLevel level, Guard g) {
        kiteFromMelee(level, g);
        if (!kiting(g) && !dodging(g)) standOff(level, g);
    }

    private static void kiteFromMelee(ServerLevel level, Guard g) {
        if (simNoKite || !RallyConfig.on(RallyConfig.KITE_FROM_MELEE) || g.isPassenger() || dodging(g)) return;
        if (GuardOwnership.getOwner(g) == null || net.hfstack.rallyguard.combat.Testudo.member(g)) return;
        WeaponProfile w = WeaponProfile.forGuard(g);
        if (w == null || !w.firesArrows()) return;
        double[] big = kiteBigRule(); // F34/F48: config kiteBig (14-22), sim tags kite:big=<near>-<far> / kite:big=off
        double radius = big == null || (simKiteLazy && !bigNear(level)) ? KITE_NEAR : Math.max(KITE_NEAR, big[0]); // F134
        LivingEntity near = null;
        double best = Double.MAX_VALUE;
        boolean skippedNoLos = false; // F433
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(radius),
                e -> e.isAlive() && (e instanceof Enemy || hostileBig(e, g)) && !(e instanceof RangedAttackMob)
                        && !e.isNoGravity() && !(e instanceof net.minecraft.world.entity.FlyingMob))) {
            double d = e.distanceToSqr(g);
            double reach = big != null && e.getMaxHealth() >= KITE_BIG_HEALTH ? big[0] : KITE_NEAR;
            if (d < reach * reach && d < best) {
                if (simKiteLos && !g.getSensing().hasLineOfSight(e)) { // F433: a wall in between, no step back
                    skippedNoLos = true;
                    continue;
                }
                best = d;
                near = e;
            }
        }
        if (near == null) {
            if (skippedNoLos) net.hfstack.rallyguard.debug.SimProbe.count(g, "act:kiteNoLos"); // F433
            return;
        }
        if (net.hfstack.rallyguard.command.InstructionRunner.simHoldNoKite // F310 (sim only): no step back under HOLD
                && net.hfstack.rallyguard.command.InstructionRunner.holdFirm(g.getUUID())) {
            net.hfstack.rallyguard.debug.SimProbe.count(g, "act:holdNoKite");
            return;
        }
        boolean bigRule = big != null && near.getMaxHealth() >= KITE_BIG_HEALTH;
        double far = bigRule ? big[1] : KITE_FAR;
        net.minecraft.world.phys.Vec3 away = g.position().subtract(near.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1.0E-4 ? new net.minecraft.world.phys.Vec3(1, 0, 0) : away.normalize();
        net.minecraft.world.phys.Vec3 dest = g.position().add(away.scale(far - Math.sqrt(best)));
        if (!g.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.2D)) return; // no way back there: stand and fight
        if (!kiting(g)) {
            net.hfstack.rallyguard.debug.SimProbe.count(g, bigRule ? "act:kiteBig" : "act:kite");
            moveLockProbe(g, "kite"); // F293
        }
        long now = level.getGameTime();
        if (KITE_UNTIL.size() > 256) KITE_UNTIL.values().removeIf(t -> t <= now); // guards that died mid-step
        // F34: the longer walk gets proportionally more time (40 ticks were sized for 6 -> 11), only under the tag
        long ticks = bigRule ? Math.max(KITE_TICKS, Math.round(KITE_TICKS * (far - big[0]) / (KITE_FAR - KITE_NEAR))) : KITE_TICKS;
        KITE_UNTIL.put(g.getUUID(), now + ticks);
    }
}

