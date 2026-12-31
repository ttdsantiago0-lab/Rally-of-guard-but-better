package net.hfstack.rallyguard.tactics;

import net.hfstack.rallyguard.combat.FireMode;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.combat.WeaponProfile;
import net.hfstack.rallyguard.command.SquadDirectives;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.DirectiveRegistry;
import net.hfstack.rallyguard.debug.SimProbe;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.Engagement;
import net.hfstack.rallyguard.order.GuardPosts;
import net.hfstack.rallyguard.order.KamikazeOrder;
import net.hfstack.rallyguard.order.MountDriver;
import net.hfstack.rallyguard.veterancy.Genetics;
import net.hfstack.rallyguard.veterancy.Trait;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.veterancy.VeterancyEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * E2A block 4 / E3A V - runs {@link DecisionLadder} for every owned guard in its
 * once-a-second turn of the stance loop (after the existing maintenance), and carries out
 * the decision with the systems that already exist: navigation through {@link MountDriver}
 * (horse or foot), targets through the combat gate (so hold fire and the {@link Engagement}
 * cap still apply), weapons through the pack - {@code GuardModes} untouched: the ladder moves
 * guards, it never changes their mode or post.
 * <p>
 * Squads share one {@link SquadPicture} (one entity query per squad per second) and one
 * {@link TerrainSense} reading (only when the squad's captain is rank ≥ 2, Experienced). A
 * squad is the guards sharing a pushed directive; a guard with none is its own squad.
 * Rank-5 guards use {@link AdvancedCore} while the per-tick Perf budget
 * ({@code veterancy.advancedBudgetMs}) allows and an enemy is known; past the budget they
 * fall back to the ladder (reason {@link DecisionReason#DEGRADED_BUDGET}).
 */
public final class Tactics {

    /** How long a guard that decided to fall back keeps refusing new targets (self-defence aside). */
    static final long RETREAT_TICKS = 100L;
    /** A new move is not re-issued for the same rung more often than this. */
    static final long MOVE_EVERY_TICKS = 40L;
    static final double PICTURE_RADIUS = 24.0D;
    static final double SCOUT_PICTURE_RADIUS = 32.0D;

    /** What a squad knows, refreshed at most once a second. */
    static final class SquadPicture {
        // E3B R1 (A1): was Long.MIN_VALUE - "now - tick" overflowed negative, so the picture was never
        // filled (no enemies, no terrain, no priority, no rank-5 core). Any value well in the past works.
        long tick = -1000L;
        int enemies, allies, threats;
        /** E3B P2: composition of the enemies seen - ranged, flyers, bosses (melee = the rest). */
        int ranged, flyers, bosses;
        @Nullable Vec3 enemyCentre;
        @Nullable UUID priority, focus;
        /** F126: shooters already on {@link #focus} (set at each refresh, raised by every focus join). */
        int focusCount;
        boolean priorityAir;
        double lastMeanDist = -1;
        int growing;
    }

    private static final Map<String, SquadPicture> PICTURES = new HashMap<>();
    /** F79 (sim only, tag off:group): every guard keeps its own picture and there is no focus fire. */
    public static boolean simNoGroup = false;
    /** F85 (sim only, tag off:group:red / off:group:red:target): the same, for the red side's guards only. */
    public static boolean simNoGroupRed = false;
    /** F103 (sim only, tag focus:open): blue ranged guards switch to the group's focus whenever it is available and the
     *  retarget cooldown allows it, bypassing the ladder's FOCUS_FIRE gate (rank >= 3, no priority threat). */
    public static boolean simFocusOpen = false;
    /** F266/F269 (O3): in an ordered retreat a guard with no target, more than 2 blocks from its post, is sent back to it
     *  (each {@code moveDue}). Game default since F269 (key {@code [command] retreatRepath}). In a sim: TRUE = tag
     *  {@code retreat:repath}, FALSE = tag {@code off:retreatRepath}, null = the key. Back to null at batch end. */
    public static Boolean simRetreatRepath = null;

    private static boolean retreatRepath(boolean sim) {
        Boolean forced = sim ? simRetreatRepath : null;
        if (forced != null) return forced;
        return net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.RETREAT_REPATH);
    }
    /** F266 (O3, sim only): tag {@code retreat:deaf} - in an ordered retreat the target is dropped on every pass (not only
     *  when the 5 s window opens) unless it is within 3 blocks. Off without the tag. */
    public static boolean simRetreatDeaf = false;
    /** F506 (sim only): tag {@code off:retreatDeaf} - the config key is ignored in this run. */
    public static boolean simRetreatDeafOff = false;

    /** F506: the tag forces retreat:deaf (any ordered retreat, as F266 measured); the key {@code [command] retreatDeaf}
     *  (on by default since F564) only in a retreat the player ordered, never in a morale rout. */
    private static boolean retreatDeaf(SquadDirectives.Kind kind) {
        if (simRetreatDeaf) return true;
        return !simRetreatDeafOff && kind == SquadDirectives.Kind.RETREAT
                && net.hfstack.rallyguard.config.RallyConfig.get(net.hfstack.rallyguard.config.RallyConfig.RETREAT_DEAF::get, Boolean.TRUE);
    }
    /** F126 (sim only, tag focus:quota:K): a blue guard may join the focus only while fewer than K are on it (0 = no cap). */
    public static int simFocusQuota = 0;
    /** F126 (sim only, tag focus:seed): the blue focus exists from 1 shooter on it and is the most-hurt targeted enemy. */
    public static boolean simFocusSeed = false;
    /** F144 (sim only, tag perf:closerReuse): REPOSITION_CLOSER skips the new path when the current one already ends
     *  within 3 blocks (horizontal) of the wanted spot. */
    public static boolean simCloserReuse = false;
    /** F158, F166, F176: REPOSITION_CLOSER leaves alone a running path that already ends within 3 blocks (horizontal,
     *  block centre) of the target. Default ON; the sim tag off:closerYield switches it off. */
    public static boolean simCloserYield = true; // F158, F166, F176: ON unless off:closerYield
    /** F149 (sim only, same tag): last REPOSITION_CLOSER spot and target per guard, to tell whose far path it is. */
    private static final Map<UUID, Vec3> CLOSER_LAST_SPOT = new HashMap<>();
    private static final Map<UUID, UUID> CLOSER_LAST_TARGET = new HashMap<>();

    /** F85: the group switch that applies to this guard - red-side sim guards read the red one, every other the blue one. */
    public static boolean noGroup(Entity guard) {
        if (!simNoGroup && !simNoGroupRed) return false;
        return SimProbe.sideOf(guard) == 1 ? simNoGroupRed : simNoGroup;
    }
    private static final Map<UUID, FireMode> AUTO_STYLE = new HashMap<>();
    private static final Map<UUID, Long> RETREATING_UNTIL = new HashMap<>();
    private static final Map<UUID, long[]> LAST_MOVE = new HashMap<>(); // {rung, tick}
    private static final Map<UUID, String> SQUAD_KEY = new HashMap<>();
    /** E3B R1 (A2): tick the ladder last changed a guard's target; (A6) last weapon swap; (A5) latched retreats. */
    private static final Map<UUID, Long> RETARGET_AT = new HashMap<>();
    private static final Map<UUID, Long> SWAP_AT = new HashMap<>();
    private static final java.util.Set<UUID> RETREAT_LATCH = new java.util.HashSet<>();
    /** E3B R1: last rung per guard (rung changes are counted in simulations: ping-pong alarm). */
    private static final Map<UUID, Integer> LAST_RUNG = new HashMap<>();

    /** F15 telemetry (read only): the name of the rung the ladder last chose for this guard, or "" if none yet. */
    public static String lastRungName(UUID guardId) {
        Integer r = LAST_RUNG.get(guardId);
        DecisionLadder.Rung[] all = DecisionLadder.Rung.values();
        return r == null || r < 0 || r >= all.length ? "" : all[r].name();
    }

    static final long RETARGET_COOLDOWN = 60L;
    static final long SWAP_COOLDOWN = 100L;
    /** V5 budget: {tick, nanos spent in the advanced core this tick}. */
    private static final long[] ADVANCED = new long[2];

    // ==== Public reads ====

    /** Where a broken guard with nowhere to go runs: its player when that isn't into the enemy, else away from them; null when nobody is near. */
    @Nullable
    private static Vec3 flight(ServerLevel level, Guard guard) {
        List<LivingEntity> near = net.hfstack.rallyguard.morale.Morale.enemiesNear(level, guard, 24.0D);
        if (near.isEmpty()) return null;
        Vec3 sum = Vec3.ZERO;
        for (LivingEntity e : near) {
            Vec3 d = guard.position().subtract(e.position()).multiply(1, 0, 1);
            double l = Math.max(1.0D, d.length());
            sum = sum.add(d.scale(1.0D / (l * l))); // the nearest ones push hardest
        }
        Vec3 away = sum.lengthSqr() < 1.0E-6D ? new Vec3(1, 0, 0) : sum.normalize();
        net.minecraft.world.entity.player.Player own = net.hfstack.rallyguard.morale.Morale.ownPlayer(level, guard);
        if (own != null && own.distanceToSqr(guard) < 64.0D * 64.0D) {
            Vec3 to = own.position().subtract(guard.position()).multiply(1, 0, 1);
            if (to.lengthSqr() < 36.0D) return null; // already with its player
            if (to.normalize().dot(away) > -0.3D) return guard.position().add(to.normalize().scale(Math.min(16.0D, to.length())));
        }
        return guard.position().add(away.scale(16.0D));
    }

    /** The fire style a guard uses: the player's order if any, else its own (alone, rank ≥ 2), else NORMAL. */
    public static FireMode effectiveFireMode(Guard guard, FireMode ordered) {
        if (ordered != FireMode.NORMAL) return ordered;
        // field manual (ronda 3, David 2026-11-05): against shooters, fire from where they stand
        return net.hfstack.rallyguard.combat.FieldManual.fireMode(guard, AUTO_STYLE.getOrDefault(guard.getUUID(), FireMode.NORMAL));
    }

    public static boolean isRetreating(Guard guard) {
        Long until = RETREATING_UNTIL.get(guard.getUUID());
        if (until == null) return false;
        if (guard.level().getGameTime() > until) {
            RETREATING_UNTIL.remove(guard.getUUID());
            return false;
        }
        return true;
    }

    /** The guard's doctrine: its force's when it belongs to one (A3: inside a group it follows
     *  the group's doctrine), else its own, saved in {@link DirectiveRegistry} (E3A F6). */
    public static Doctrine doctrineOf(Guard guard) {
        if (!(guard.level() instanceof ServerLevel level)) return Doctrine.STANDARD;
        // E3B G3: an instruction in force sets the doctrine its subgroup interpreted.
        Doctrine instructed = net.hfstack.rallyguard.command.InstructionRunner.doctrineOverride(guard.getUUID());
        if (instructed != null) return instructed;
        Doctrine force = net.hfstack.rallyguard.force.Forces.doctrineOf(level, guard);
        if (force != null) return force;
        return Doctrine.parse(DirectiveRegistry.get(level).doctrineOf(guard.getUUID()));
    }

    /** Block 5: the commander sets a doctrine (ladder weights) for the selected guards. */
    public static void setDoctrine(ServerLevel level, UUID guardId, Doctrine doctrine) {
        DirectiveRegistry.get(level).setDoctrine(guardId, doctrine.name());
    }

    /** V1/V2: {enemies, allies} the guard's squad saw in the last 2 s, or null. */
    @Nullable
    public static int[] odds(Guard guard) {
        String key = SQUAD_KEY.get(guard.getUUID());
        SquadPicture p = key == null ? null : PICTURES.get(key);
        if (p == null || guard.level().getGameTime() - p.tick > 40) return null;
        return new int[]{p.enemies, Math.max(1, p.allies)};
    }

    /** E3B P2: {enemies, ranged, flyers, bosses, fleeing (1/0)} the guard's squad saw in the last 2 s, or null. */
    @Nullable
    public static int[] composition(Guard guard) {
        String key = SQUAD_KEY.get(guard.getUUID());
        SquadPicture p = key == null ? null : PICTURES.get(key);
        if (p == null || guard.level().getGameTime() - p.tick > 40) return null;
        return new int[]{p.enemies, p.ranged, p.flyers, p.bosses, p.growing >= 3 ? 1 : 0};
    }

    /** A2: where the guard's squad last saw the enemy (null = none in the last 2 s). */
    @Nullable
    public static Vec3 enemyCentre(Guard guard) {
        String key = SQUAD_KEY.get(guard.getUUID());
        SquadPicture p = key == null ? null : PICTURES.get(key);
        if (p == null || guard.level().getGameTime() - p.tick > 40) return null;
        return p.enemyCentre;
    }

    // ==== The turn ====

    public static void step(ServerLevel level, Guard guard, DirectiveRegistry.Directive playerDirective) {
        if (KamikazeOrder.isRunning(guard)) return;
        if (net.hfstack.rallyguard.debug.sim.SimDowned.busy(guard)) return; // F234 (sim only): a carrier / screen at its task
        // F310 (tag hold:firm / F506 key holdFirm): before the idle shortcut - a guard idle off its post must still walk back.
        if (net.hfstack.rallyguard.command.InstructionRunner.holdFirmOn() && holdFirm(guard, level.getGameTime())) return;
        // Idle guards (no target, nowhere to go) cost nothing: no picture, no terrain, no ladder.
        if (guard.getTarget() == null && guard.getNavigation().isDone()
                && !net.hfstack.rallyguard.morale.Morale.state(guard).broken()) { // E3B M: a broken guard still runs home
            Unstuck.forget(guard.getUUID());
            return;
        }
        long now = level.getGameTime();
        int rankEarly = Veterancy.rank(guard);
        // E3B R8 (B12): a rank-5 guard's WHOLE step (picture + terrain + decision) is measured against the
        // budget; once this tick's budget is spent, rank-5 guards degrade to the normal ladder.
        long stepStart = rankEarly >= 5 ? System.nanoTime() : 0L;
        if (rankEarly >= 5 && ADVANCED[0] != now) {
            ADVANCED[0] = now;
            ADVANCED[1] = 0;
        }
        SquadDirectives.Directive squad = SquadDirectives.of(guard.getUUID());
        // E3B R8 (B11): guards in no squad share one picture per commander and 32×32 cell (was one 48³ query
        // per guard per second).
        java.util.UUID cellOwner = net.hfstack.rallyguard.contract.GuardOwnership.getOwner(guard);
        String key = noGroup(guard) ? "g" + guard.getUUID() : squad != null ? "d" + System.identityHashCode(squad)
                : "c" + cellOwner + "#" + (guard.getBlockX() >> 5) + "," + (guard.getBlockZ() >> 5);
        SQUAD_KEY.put(guard.getUUID(), key);
        int rank = Veterancy.rank(guard);
        long tPic = net.hfstack.rallyguard.debug.Perf.t0(); // F137
        SquadPicture picture = picture(level, guard, squad, key, now,
                Veterancy.has(guard, Trait.SCOUT) ? SCOUT_PICTURE_RADIUS : PICTURE_RADIUS);
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.LADDER_PICTURE, tPic);

        boolean ranged = Engagement.isRanged(guard);
        WeaponProfile weapon = WeaponProfile.forGuard(guard);
        Doctrine doctrine = doctrineOf(guard);
        LivingEntity target = guard.getTarget();
        boolean hasTarget = target != null && target.isAlive();
        BlockPos post = CommandTargeting.postOf(guard);
        double leash = CommandTargeting.leashFor(guard);

        long tTer = net.hfstack.rallyguard.debug.Perf.t0(); // F137
        TerrainSense.Reading terrain = null;
        if (picture.enemyCentre != null && captainRank(level, guard, squad) >= 2) {
            terrain = TerrainSense.read(level, key, guard.position(), picture.enemyCentre, ranged, doctrine, now);
            SimProbe.count(guard, "terrainReads");
        }
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.LADDER_TERRAIN, tTer);
        double coverDist = -1;
        boolean highGround = false;
        if (terrain != null && terrain.best() != null) {
            coverDist = Math.sqrt(guard.blockPosition().distSqr(terrain.best().pos()));
            highGround = terrain.best().tags().contains(TerrainSense.Tag.HEIGHT_GOOD);
        }
        LivingEntity hurtBy = guard.getLastHurtByMob();
        boolean attackerNotTarget = hurtBy != null && hurtBy.isAlive() && hurtBy != target
                && guard.tickCount - guard.getLastHurtByMobTimestamp() < 60 && hurtBy.distanceToSqr(guard) < 16.0D
                && VeterancyEvents.realEnemy(guard, hurtBy);
        boolean focusAvailable = hasTarget && picture.focus != null && !picture.focus.equals(target.getUUID());
        if (focusAvailable && simFocusQuota > 0 && SimProbe.sideOf(guard) == 0 && picture.focusCount >= simFocusQuota) {
            focusAvailable = false; // F126: the focus is full
            SimProbe.count(guard, "act:focusCapped");
        }

        // V5 budget: the advanced core only with a known enemy and while this tick's budget lasts.
        boolean advanced = rank >= 5 && picture.enemies > 0
                && ADVANCED[1] / 1.0e6 < RallyConfig.d(RallyConfig.ADVANCED_BUDGET_MS, 0.25D);

        // E3B R1 (A3): allies = own guards really near (not only those sharing the directive).
        java.util.UUID owner = net.hfstack.rallyguard.contract.GuardOwnership.getOwner(guard);
        int allies = owner == null ? picture.allies
                : Math.max(picture.allies, net.hfstack.rallyguard.combat.FriendIndex.countNear(level, owner, guard.position(), 16.0D));
        // E3B V6: a focused weapon (sword, gun) keeps its target longer before switching.
        double focus = net.hfstack.rallyguard.combat.MasteryEffects.held(guard, net.hfstack.rallyguard.combat.MasteryEffects.Effect.FOCUS);
        long retargetCooldown = (long) (RETARGET_COOLDOWN * (1.0D + 2.0D * focus));
        boolean retargetReady = now - RETARGET_AT.getOrDefault(guard.getUUID(), -1000L) >= retargetCooldown;
        // E3B V2/V6/V1: threat memory of the current target, composure of the weapon, bond with the mount.
        double dread = hasTarget ? net.hfstack.rallyguard.veterancy.ThreatMemory.of(guard, target) : 0.0D;
        double composure = net.hfstack.rallyguard.combat.MasteryEffects.held(guard, net.hfstack.rallyguard.combat.MasteryEffects.Effect.COMPOSURE);
        double mountBond = Veterancy.activeMountBond(guard);
        boolean swapReady = now - SWAP_AT.getOrDefault(guard.getUUID(), -1000L) >= SWAP_COOLDOWN;
        boolean retreating = isRetreating(guard) || RETREAT_LATCH.contains(guard.getUUID());
        // E3B M: morale state and what it needs (cohesion only computed for a wavering or broken guard).
        long tMor = net.hfstack.rallyguard.debug.Perf.t0(); // F137
        net.hfstack.rallyguard.morale.MoraleState mstate = net.hfstack.rallyguard.morale.Morale.state(guard);
        Guard captainNow = net.hfstack.rallyguard.morale.Morale.captainOf(level, guard);
        boolean leaderNear = captainNow != null && captainNow != guard && captainNow.distanceToSqr(guard) <= 256.0D;
        boolean cohesive = mstate.ordinal() >= net.hfstack.rallyguard.morale.MoraleState.VACILANTE.ordinal()
                && net.hfstack.rallyguard.morale.Cohesion.of(level, guard) >= 60.0D;
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.LADDER_MORALE, tMor);
        double roll = ((guard.getUUID().getLeastSignificantBits() ^ (now / 20L) * 0x9E3779B97F4A7C15L) >>> 11) / (double) (1L << 53);

        long tDec = net.hfstack.rallyguard.debug.Perf.t0(); // F137: Situation + decide (two adds, same section)
        Situation s = new Situation(rank, Veterancy.traitBits(guard), Genetics.timid(guard),
                Veterancy.isReckless(guard), guard.isPassenger(),
                guard.getHealth() / Math.max(1.0F, guard.getMaxHealth()),
                hasTarget, hasTarget ? guard.distanceTo(target) : -1,
                ranged, weapon == null ? 0 : weapon.minRange(), weapon == null ? 2 : weapon.optimalRange(),
                weapon == null ? 3 : weapon.maxRange(), GuardPack.isOutOfAmmo(guard), playerDirective.holdFire(),
                squad == null ? null : squad.kind(), squad != null && now - squad.issuedTick() < 600,
                squad != null && picture.allies > 1,
                post == null ? -1 : Math.sqrt(guard.blockPosition().distSqr(post)),
                hasTarget && post != null && target.distanceToSqr(Vec3.atCenterOf(post)) > leash * leash,
                coverDist, highGround, picture.priority != null, picture.priorityAir,
                hasTarget && picture.priority != null && picture.priority.equals(target.getUUID()), focusAvailable,
                attackerNotTarget, picture.enemies, allies, picture.growing >= 3,
                swapReady && rank >= 1 && GuardPack.hasMelee(guard), swapReady && rank >= 4 && GuardPack.hasRangedWithAmmo(guard),
                Unstuck.check(guard), guard.isInWater(), now / 20L,
                (guard.getUUID().getLeastSignificantBits() & 1L) == 0L, advanced,
                squad == null ? 1.0D : net.hfstack.rallyguard.force.Leadership.toleranceFactor(guard), doctrine,
                picture.threats, retargetReady, retreating,
                mstate.ordinal(), net.hfstack.rallyguard.morale.Morale.strength(), leaderNear, cohesive, roll,
                dread, composure, mountBond);
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.LADDER_DECIDE, tDec);
        if (RETREAT_LATCH.contains(guard.getUUID())
                && s.health() >= DecisionLadder.retreatHealth(s) + DecisionLadder.REENTRY_MARGIN) {
            RETREAT_LATCH.remove(guard.getUUID()); // E3B R1 (A5): healed enough to fight again
        }

        if (simFocusOpen && ranged && focusAvailable && retargetReady && !retreating && SimProbe.sideOf(guard) == 0) {
            if (retarget(level, guard, picture.focus)) focusJoin(guard, picture); // F103: open focus fire (sim only)
            SimProbe.count(guard, "act:focusRetarget");
        }
        tDec = net.hfstack.rallyguard.debug.Perf.t0();
        DecisionLadder.Decision d = DecisionLadder.decide(s, rank);
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.LADDER_DECIDE, tDec);
        if (rankEarly >= 5) ADVANCED[1] += System.nanoTime() - stepStart; // E3B R8: the whole step counts
        DecisionReason reason = rank >= 5 && picture.enemies > 0 && !advanced ? DecisionReason.DEGRADED_BUDGET : d.reason();
        DecisionTrace.record(guard, d.rung(), reason);
        SimProbe.ladder(guard, d.rung().ordinal());
        if (advanced) SimProbe.count(guard, "coreDecisions");
        if (d.reason() == DecisionReason.OUTNUMBERED && d.rung() == DecisionLadder.Rung.RETREAT) SimProbe.count(guard, "outnumberedRetreats");
        Integer lastRung = LAST_RUNG.put(guard.getUUID(), d.rung().ordinal());
        if (lastRung != null && lastRung != d.rung().ordinal()) SimProbe.count(guard, "rungChanges");
        if (rank >= 2 && d.style() != null) AUTO_STYLE.put(guard.getUUID(), d.style());
        else if (rank < 2 || s.inGroup()) AUTO_STYLE.remove(guard.getUUID()); // in a group the group's style rules
        long tApp = net.hfstack.rallyguard.debug.Perf.t0(); // F137
        apply(level, guard, d.rung(), d.reason(), s, target, post, terrain, picture, squad, hurtBy, now);
        long dApp = System.nanoTime() - tApp; // F141: one delta, to LADDER_APPLY and to the rung's own counter
        net.hfstack.rallyguard.debug.Perf.addNanos(net.hfstack.rallyguard.debug.Perf.Sys.LADDER_APPLY, dApp);
        net.hfstack.rallyguard.debug.Perf.addApply(d.rung(), dApp);
    }

    private static void apply(ServerLevel level, Guard guard, DecisionLadder.Rung rung, DecisionReason why, Situation s,
                              @Nullable LivingEntity target, @Nullable BlockPos post, @Nullable TerrainSense.Reading terrain,
                              SquadPicture picture, @Nullable SquadDirectives.Directive squad,
                              @Nullable LivingEntity hurtBy, long now) {
        switch (rung) {
            case UNSTUCK -> {
                Vec3 goal = target != null ? target.position() : post != null ? Vec3.atBottomCenterOf(post) : null;
                Unstuck.attempt(level, guard, goal);
            }
            case RETREAT -> {
                if (why == DecisionReason.ROUTED_FLEE) { // E3B M: a broken guard runs to its captain, else its HQ
                    if (!isRetreating(guard)) RETREATING_UNTIL.put(guard.getUUID(), now + RETREAT_TICKS);
                    if (target != null) CommandTargeting.disengage(guard);
                    if (!moveDue(guard, rung, now)) return;
                    Guard cap = net.hfstack.rallyguard.morale.Morale.captainOf(level, guard);
                    BlockPos hq = hqOf(level, guard);
                    if (cap != null && cap != guard && !net.hfstack.rallyguard.morale.Morale.state(cap).broken()
                            && cap.distanceToSqr(guard) > 36.0D) {
                        MountDriver.moveTo(guard, cap.blockPosition(), 1.25D);
                        return;
                    }
                    if (hq != null) {
                        MountDriver.moveTo(guard, hq, 1.25D);
                        return;
                    }
                    if (net.hfstack.rallyguard.morale.Morale.openFieldOn()) { // 2026-12-31: neither - to its player, or simply away
                        Vec3 flee = flight(level, guard);
                        if (flee != null) MountDriver.moveTo(guard, GuardPosts.standableNear(level, flee), 1.25D);
                        return;
                    }
                }
                boolean ordered = squad != null && (squad.kind() == SquadDirectives.Kind.RETREAT
                        || squad.kind() == SquadDirectives.Kind.ROUTED);
                if (why == DecisionReason.LOW_HEALTH_RETREAT) RETREAT_LATCH.add(guard.getUUID()); // E3B R1 (A5)
                if (!isRetreating(guard)) {
                    RETREATING_UNTIL.put(guard.getUUID(), now + RETREAT_TICKS);
                    if (target != null) CommandTargeting.disengage(guard);
                }
                if (ordered) { // an ordered retreat already has its path (F266 sim tags: unless it was knocked off it)
                    boolean free = target == null || !target.isAlive();
                    if (!free && retreatDeaf(squad.kind()) && guard.distanceToSqr(target) > 9.0D) {
                        CommandTargeting.disengage(guard);
                        free = true;
                        SimProbe.count(guard, "act:retreatDeaf");
                    }
                    boolean inSim = net.hfstack.rallyguard.debug.sim.SimExtras.running();
                    if (free && post != null && retreatRepath(inSim)
                            && guard.position().distanceToSqr(Vec3.atBottomCenterOf(post)) > 4.0D && moveDue(guard, rung, now)) {
                        MountDriver.moveTo(guard, post, 1.25D);
                        if (inSim) SimProbe.count(guard, "act:retreatRepath");
                    }
                    return;
                }
                if (!moveDue(guard, rung, now)) return;
                Vec3 from = target != null ? target.position() : picture.enemyCentre;
                BlockPos dest = post;
                if (from != null && (dest == null || Vec3.atCenterOf(dest).distanceToSqr(from) < guard.distanceToSqr(from))) {
                    Vec3 away = guard.position().subtract(from).multiply(1, 0, 1);
                    if (away.lengthSqr() < 1.0E-4) away = new Vec3(1, 0, 0);
                    dest = GuardPosts.standableNear(level, guard.position().add(away.normalize().scale(12.0D)));
                }
                if (dest != null) MountDriver.moveTo(guard, dest, 1.25D);
            }
            case RETURN_TO_SLOT -> {
                if (post == null || !moveDue(guard, rung, now)) return;
                if (target != null && s.targetBeyondLeash()) CommandTargeting.disengage(guard);
                MountDriver.moveTo(guard, post, 1.0D);
            }
            case TAKE_COVER, TAKE_POSITION -> {
                if (why == DecisionReason.LOW_HEALTH_RETREAT) {
                    // E3B R1 (A4): cover chosen as the retreat's destination - it IS a retreat.
                    if (!isRetreating(guard)) RETREATING_UNTIL.put(guard.getUUID(), now + RETREAT_TICKS);
                    RETREAT_LATCH.add(guard.getUUID());
                    if (target != null) CommandTargeting.disengage(guard);
                }
                if (terrain == null || terrain.best() == null || !moveDue(guard, rung, now)) return;
                MountDriver.moveTo(guard, terrain.best().pos(), 1.1D);
            }
            case REPOSITION_AWAY -> {
                if (target == null || !moveDue(guard, rung, now)) return;
                Vec3 away = guard.position().subtract(target.position()).multiply(1, 0, 1);
                if (away.lengthSqr() < 1.0E-4) return;
                Vec3 spot = target.position().add(away.normalize().scale(s.minRange() + 3.0D));
                MountDriver.moveTo(guard, GuardPosts.standableNear(level, spot), 1.2D);
            }
            case REPOSITION_CLOSER -> {
                if (target == null || !moveDue(guard, rung, now)) return;
                if (post != null && s.targetBeyondLeash()) return; // a posted guard doesn't leave its leash
                Vec3 toward = guard.position().subtract(target.position()).multiply(1, 0, 1);
                if (toward.lengthSqr() < 1.0E-4) return;
                Vec3 spot = target.position().add(toward.normalize().scale(Math.max(s.minRange() + 1.0D, s.optimalRange())));
                if (simCloserYield) { // F158: yield to a running path that already ends at the target
                    net.minecraft.world.entity.PathfinderMob yMount = MountDriver.mountOf(guard);
                    net.minecraft.world.entity.ai.navigation.PathNavigation yNav = (yMount != null ? yMount : guard).getNavigation();
                    BlockPos yEnd = yNav.isDone() ? null : yNav.getTargetPos();
                    if (yEnd != null) {
                        double yx = target.getX() - (yEnd.getX() + 0.5D), yz = target.getZ() - (yEnd.getZ() + 0.5D);
                        if (yx * yx + yz * yz <= 9.0D) {
                            SimProbe.count(guard, "act:closerYield");
                            return;
                        }
                    }
                    SimProbe.count(guard, "act:closerYieldMove");
                }
                if (simCloserReuse) { // F144: keep a path that already ends within 3 blocks of the spot
                    net.minecraft.world.entity.PathfinderMob mount = MountDriver.mountOf(guard);
                    net.minecraft.world.entity.ai.navigation.PathNavigation nav = (mount != null ? mount : guard).getNavigation();
                    // F148: every call lands in exactly one bin (done / no end / reuse / far6 / far12 / farMax)
                    BlockPos end = nav.isDone() ? null : nav.getTargetPos();
                    // F149: whose path is it? (counters only; does not change what is skipped)
                    UUID gid = guard.getUUID();
                    Vec3 lastSpot = CLOSER_LAST_SPOT.get(gid);
                    UUID lastTarget = CLOSER_LAST_TARGET.get(gid);
                    if (lastTarget != null && !lastTarget.equals(target.getUUID())) SimProbe.count(guard, "act:closerNewTarget");
                    if (lastSpot != null) {
                        double sx = spot.x - lastSpot.x, sz = spot.z - lastSpot.z;
                        SimProbe.count(guard, sx * sx + sz * sz <= 9.0D ? "act:closerSpot3" : "act:closerSpotFar");
                    }
                    if (CLOSER_LAST_SPOT.size() > 4096) { CLOSER_LAST_SPOT.clear(); CLOSER_LAST_TARGET.clear(); }
                    CLOSER_LAST_SPOT.put(gid, spot);
                    CLOSER_LAST_TARGET.put(gid, target.getUUID());
                    if (nav.isDone()) {
                        SimProbe.count(guard, "act:closerDone");
                    } else if (end == null) {
                        SimProbe.count(guard, "act:closerNoEnd");
                    } else {
                        double ex = end.getX() + 0.5D, ez = end.getZ() + 0.5D;
                        double tx = target.getX() - ex, tz = target.getZ() - ez;
                        if (tx * tx + tz * tz <= 9.0D) {
                            SimProbe.count(guard, "act:closerEndTarget");
                        } else if (lastSpot != null
                                && (lastSpot.x - ex) * (lastSpot.x - ex) + (lastSpot.z - ez) * (lastSpot.z - ez) <= 9.0D) {
                            SimProbe.count(guard, "act:closerEndOurs");
                        } else {
                            SimProbe.count(guard, "act:closerEndOther");
                        }
                        double dx = spot.x - ex, dz = spot.z - ez;
                        double d = Math.sqrt(dx * dx + dz * dz);
                        if (d <= 3.0D) {
                            SimProbe.count(guard, "act:closerReuse");
                            return;
                        }
                        SimProbe.count(guard, d <= 6.0D ? "act:closerFar6" : d <= 12.0D ? "act:closerFar12" : "act:closerFarMax");
                    }
                    SimProbe.count(guard, "act:closerMove");
                }
                MountDriver.moveTo(guard, GuardPosts.standableNear(level, spot), 1.0D);
            }
            case SCOOT, PAIR_BOUND -> {
                // Step sideways 3-4 blocks across the line to the target, keeping the target.
                if (target == null || !moveDue(guard, rung, now)) return;
                if (post != null && guard.distanceToSqr(Vec3.atCenterOf(post)) > 36.0D) return;
                Vec3 line = target.position().subtract(guard.position()).multiply(1, 0, 1);
                if (line.lengthSqr() < 1.0E-4) return;
                Vec3 side = new Vec3(-line.z, 0, line.x).normalize().scale(((now / 40L) % 2 == 0 ? 1 : -1) * 3.5D);
                MountDriver.moveTo(guard, GuardPosts.standableNear(level, guard.position().add(side)), 1.15D);
            }
            case SWITCH_PRIORITY -> retarget(level, guard, picture.priority);
            case FOCUS_FIRE -> {
                if (retarget(level, guard, picture.focus)) focusJoin(guard, picture);
            }
            case HOLD_FORMATION -> {
                // E3B M: a wavering cohesive unit refuses to attack - it drops a target that isn't hitting it.
                if (why == DecisionReason.REFUSE_ATTACK && target != null && target != hurtBy) CommandTargeting.disengage(guard);
            }
            case COUNTER -> {
                if (hurtBy != null && hurtBy.isAlive() && CommandTargeting.wouldAccept(guard, hurtBy)) guard.setTarget(hurtBy);
            }
            case SWAP_WEAPON -> {
                SWAP_AT.put(guard.getUUID(), now); // E3B R1 (A6): ≥ 5 s between swaps
                GuardPack.chooseWeapon(guard, s.ranged() || s.outOfAmmo()); // ranged in hand -> melee, and back
            }
            default -> {
                // OBEY_DIRECTIVE, SEEK_TARGET (the stance loop finds one), HOLD_FORMATION,
                // FIRE, ADVANCE, NONE: Guard Villagers' goals and Rally's fire already do it.
            }
        }
    }

    @Nullable
    private static BlockPos hqOf(ServerLevel level, Guard guard) {
        return net.hfstack.rallyguard.order.HqRelax.hqOf(level, guard);
    }

    /** Through the gate: hold fire, leash and the engagement cap apply. */
    private static boolean retarget(ServerLevel level, Guard guard, @Nullable UUID id) {
        if (id == null) return false;
        Entity e = level.getEntity(id);
        if (e instanceof LivingEntity p && p.isAlive() && CommandTargeting.wouldAccept(guard, p)) {
            guard.setTarget(p);
            RETARGET_AT.put(guard.getUUID(), level.getGameTime()); // E3B R1 (A2)
            return guard.getTarget() == p;
        }
        return false;
    }

    /** F126: one more shooter on the squad's focus (the quota reads this until the next refresh). */
    private static void focusJoin(Guard guard, SquadPicture picture) {
        picture.focusCount++;
        SimProbe.count(guard, "act:focusJoin");
    }

    /**
     * F310 (O7, simulation only, tag {@code hold:firm}; never runs in the game): a posted guard whose unit is under a
     * HOLD instruction and stands more than 2 blocks (horizontal) from its post walks back to it, with the moveDue
     * cadence. An archer keeps its target (it shoots on arrival); a melee guard keeps fighting only while its live
     * target is within 4 blocks of the post, else it disengages and walks back. True = this guard's step ends here
     * this turn, so the ladder's rung cannot overwrite the path to the post.
     */
    /** F664, simulation only (tag {@code hold:firmMelee:R}, R integer > 0): in {@link #holdFirm} a melee guard keeps a
     *  live target within R blocks of its post instead of 4. 0 = the game's 4 blocks (reset by SimRunner every run). */
    public static double simFirmMeleeR;

    private static boolean holdFirm(Guard guard, long now) {
        if (!net.hfstack.rallyguard.command.InstructionRunner.holdFirm(guard.getUUID())) return false;
        BlockPos post = CommandTargeting.postOf(guard);
        if (post == null) return false;
        double dx = guard.getX() - (post.getX() + 0.5D), dz = guard.getZ() - (post.getZ() + 0.5D);
        if (dx * dx + dz * dz <= 4.0D) return false;
        LivingEntity target = guard.getTarget();
        boolean live = target != null && target.isAlive();
        if (!Engagement.isRanged(guard) && live) {
            double tx = target.getX() - (post.getX() + 0.5D), tz = target.getZ() - (post.getZ() + 0.5D);
            double t2 = tx * tx + tz * tz;
            if (t2 <= 16.0D) return false; // fights at its post: the ladder runs as usual
            if (simFirmMeleeR > 0.0D && t2 <= simFirmMeleeR * simFirmMeleeR) { // F664 (sim tag hold:firmMelee:R)
                SimProbe.count(guard, "act:firmMeleeKeep");
                return false;
            }
            CommandTargeting.disengage(guard);
        }
        if (moveDue(guard, DecisionLadder.Rung.RETURN_TO_SLOT, now)) {
            MountDriver.moveTo(guard, post, 1.0D);
            SimProbe.count(guard, "act:holdRepath");
        }
        return true;
    }

    private static boolean moveDue(Guard guard, DecisionLadder.Rung rung, long now) {
        long[] last = LAST_MOVE.get(guard.getUUID());
        if (last != null && last[0] == rung.ordinal() && now - last[1] < MOVE_EVERY_TICKS) return false;
        LAST_MOVE.put(guard.getUUID(), new long[]{rung.ordinal(), now});
        return true;
    }

    private static int captainRank(ServerLevel level, Guard guard, @Nullable SquadDirectives.Directive squad) {
        if (squad == null || squad.captain() == null) return Veterancy.rank(guard);
        Entity captain = level.getEntity(squad.captain());
        return captain instanceof Guard c ? Veterancy.rank(c) : Veterancy.rank(guard);
    }

    /** The squad's picture: one entity query per squad per second, shared by its members. */
    private static SquadPicture picture(ServerLevel level, Guard guard, @Nullable SquadDirectives.Directive squad,
                                        String key, long now, double radius) {
        SquadPicture p = PICTURES.computeIfAbsent(key, k -> new SquadPicture());
        if (now - p.tick < 20) return p;
        p.tick = now;
        p.enemies = 0;
        p.allies = 0;
        p.threats = 0;
        p.ranged = 0;
        p.flyers = 0;
        p.bosses = 0;
        java.util.UUID owner = net.hfstack.rallyguard.contract.GuardOwnership.getOwner(guard);
        p.priority = null;
        p.focus = null;
        p.focusCount = 0;
        p.priorityAir = false;
        double cx = 0, cy = 0, cz = 0, distSum = 0, bestPriority = Double.MAX_VALUE;
        Map<UUID, Integer> targeted = new HashMap<>();
        Map<UUID, LivingEntity> targetedMob = new HashMap<>(); // F126: the entity behind each targeted UUID
        AABB box = guard.getBoundingBox().inflate(radius);
        List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
        for (LivingEntity e : near) {
            if (e instanceof Guard g && (g == guard || (squad != null && SquadDirectives.of(g.getUUID()) == squad))) {
                p.allies++;
                if (g.getTarget() != null && g.getTarget().isAlive()) {
                    targeted.merge(g.getTarget().getUUID(), 1, Integer::sum);
                    targetedMob.put(g.getTarget().getUUID(), g.getTarget());
                }
                continue;
            }
            if (!VeterancyEvents.realEnemy(guard, e)) continue;
            p.enemies++;
            // E3B R1 (A3): a threat = hunting our side, or close enough to matter (12 blocks).
            boolean hunting = e instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() != null && owner != null
                    && (mob.getTarget().getUUID().equals(owner) || net.hfstack.rallyguard.contract.GuardOwnership.isOwnedBy(mob.getTarget(), owner));
            if (hunting || e.distanceToSqr(guard) <= 144.0D) p.threats++;
            if (flies(e)) p.flyers++;
            else if (simPrioReal ? rangedNow(e) : e instanceof RangedAttackMob) p.ranged++;
            if (e.getMaxHealth() >= 60.0F || net.hfstack.rallyguard.veterancy.Threat.of(e) >= 5.0D) p.bosses++;
            cx += e.getX();
            cy += e.getY();
            cz += e.getZ();
            double d2 = e.distanceToSqr(guard);
            distSum += Math.sqrt(d2);
            if (isPriority(e) && d2 < bestPriority) {
                bestPriority = d2;
                p.priority = e.getUUID();
                p.priorityAir = flies(e);
            }
        }
        int best = 1;
        if (noGroup(guard)) targeted.clear(); // F79: no focus fire
        boolean blue = SimProbe.sideOf(guard) == 0;
        if (simFocusSeed && blue) {
            // F126: seeded focus - from 1 shooter on it, the most hurt (ties: most targeted, then lowest UUID).
            double bestFrac = Double.MAX_VALUE;
            int bestCount = 0;
            for (Map.Entry<UUID, Integer> t : targeted.entrySet()) {
                LivingEntity m = targetedMob.get(t.getKey());
                double frac = m.getHealth() / Math.max(1.0F, m.getMaxHealth());
                int c = t.getValue();
                if (p.focus == null || frac < bestFrac || (frac == bestFrac && (c > bestCount
                        || (c == bestCount && t.getKey().compareTo(p.focus) < 0)))) {
                    bestFrac = frac;
                    bestCount = c;
                    p.focus = t.getKey();
                }
            }
        } else {
            for (Map.Entry<UUID, Integer> t : targeted.entrySet()) {
                if (t.getValue() > best) {
                    best = t.getValue();
                    p.focus = t.getKey();
                }
            }
        }
        if (p.focus != null) {
            p.focusCount = targeted.getOrDefault(p.focus, 0);
            if (blue) SimProbe.count(guard, "act:focusFormed");
        }
        if (p.enemies == 0) {
            p.enemyCentre = null;
            p.lastMeanDist = -1;
            p.growing = 0;
            return p;
        }
        p.enemyCentre = new Vec3(cx / p.enemies, cy / p.enemies, cz / p.enemies);
        double mean = distSum / p.enemies;
        p.growing = p.lastMeanDist >= 0 && mean > p.lastMeanDist + 0.5D ? p.growing + 1 : 0;
        p.lastMeanDist = mean;
        return p;
    }

    static boolean flies(LivingEntity e) {
        return e instanceof FlyingMob || (e.isNoGravity() && !e.onGround());
    }

    /** Flyer, ranged, explosive or "boss" (≥ 60 max health) - playbook rung 6. */
    static boolean isPriority(LivingEntity e) {
        return flies(e) || (simPrioReal ? rangedNow(e) : e instanceof RangedAttackMob) || e instanceof Creeper
                || e.getMaxHealth() >= 60.0F
                || (simPrioShield && e.getType().is(net.hfstack.rallyguard.combat.FieldManual.SHIELD_THREATS));
    }

    /**
     * F554 (sim only, tag {@code prio:shield}, false = the game's behaviour): blazes and ghasts are not
     * {@link RangedAttackMob}s, so they never counted as a priority; with the flag every entity in
     * {@code #rallyguard:shield_threats} does.
     */
    public static boolean simPrioShield = false;

    /**
     * F511 (sim only, tag {@code prio:real}, false = the game's behaviour): Guard Villagers' {@code Guard} always
     * implements {@link RangedAttackMob}, sword or bow, so every enemy guard counted as a ranged priority. With the flag a
     * guard counts as ranged only while it holds a usable ranged weapon; anything that is not a Guard is unchanged.
     */
    public static boolean simPrioReal = false;

    static boolean rangedNow(LivingEntity e) {
        return e instanceof Guard g ? Engagement.isRanged(g) : e instanceof RangedAttackMob;
    }

    // ==== Lifecycle ====

    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide() || event.getAffectedBlocks().isEmpty()) return;
        TerrainSense.invalidateNear(Vec3.atCenterOf(event.getAffectedBlocks().get(0)));
    }

    /** Once a minute: drop squad pictures and readings nobody asked for in a while. */
    public static void purge(long now) {
        PICTURES.values().removeIf(p -> now - p.tick > 20L * 30L);
        LAST_MOVE.values().removeIf(m -> now - m[1] > 20L * 60L);
        RETARGET_AT.values().removeIf(t -> now - t > 20L * 60L);
        SWAP_AT.values().removeIf(t -> now - t > 20L * 60L);
        TerrainSense.purge(now);
        VeterancyEvents.purge(now);
    }

    public static void forget(UUID guardId) {
        RETARGET_AT.remove(guardId);
        SWAP_AT.remove(guardId);
        RETREAT_LATCH.remove(guardId);
        LAST_RUNG.remove(guardId);
        AUTO_STYLE.remove(guardId);
        RETREATING_UNTIL.remove(guardId);
        LAST_MOVE.remove(guardId);
        SQUAD_KEY.remove(guardId);
        Unstuck.forget(guardId);
        DecisionTrace.forget(guardId);
    }

    public static void clearAll() {
        RETARGET_AT.clear();
        SWAP_AT.clear();
        RETREAT_LATCH.clear();
        LAST_RUNG.clear();
        PICTURES.clear();
        AUTO_STYLE.clear();
        RETREATING_UNTIL.clear();
        LAST_MOVE.clear();
        SQUAD_KEY.clear();
        TerrainSense.clearAll();
        Unstuck.clearAll();
        DecisionTrace.clearAll();
    }
}
