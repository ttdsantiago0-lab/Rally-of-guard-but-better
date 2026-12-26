package net.hfstack.rallyguard.morale;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.Factions;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * F663 (O3, David's D-0008: "30 guards surrounded by hundreds should be able to surrender") - an owned guard that is
 * SURROUNDED and BROKEN ({@link MoraleState#broken()}) for 3 s in a row surrenders: target cleared, posted where it
 * stands ({@link GuardModes#postHere}), persistent tag {@value #KEY}. A surrendered guard accepts no target (the stance
 * gate; null is always allowed) and owned guards never pick it ({@code CommandTargeting.wouldAccept}); mobs without an
 * owner still attack it. If a guard of the side that surrounded it hurts it, the surrender ends ({@code surrenderBroken}).
 * Health, damage, items and speed are never touched.
 * <p>
 * Surrounded (checked once a second, from {@link Morale#second}, inside the stance loop's {@code SafeTick}): living
 * enemies within {@value #R} blocks in at least 3 of the 4 quadrants around the guard, and fewer than a third as many
 * allies (same owner, not surrendered) within {@value #R}.
 * <p>
 * Behind {@code [morale] surrender} (false by default: morale is David's decision); sim tag {@code surrender:on} forces it.
 */
public final class Surrender {
    private Surrender() {
    }

    public static final String KEY = "rallyguard:surrendered";
    private static final double R = 12.0D;
    private static final long HOLD_TICKS = 60L;

    /** Simulation override (tag {@code surrender:on}); reset by the sim runner every run. */
    public static boolean simOn;
    /** F684 (sim only): allies * simRatio < enemies (tag {@code surrender:ratio:<k>}, 3 = the rule as written). */
    public static int simRatio = 3;
    /** F684 (sim only): broken-and-surrounded streak needed, in ticks (tag {@code surrender:hold:<ticks>}, 60 = 3 s). */
    public static long simHold = HOLD_TICKS;
    /** guard -> game tick it was first seen surrounded and broken (this streak). */
    private static final Map<UUID, Long> SINCE = new HashMap<>();

    public static boolean enabled() {
        return simOn || RallyConfig.get(RallyConfig.MORALE_SURRENDER::get, Boolean.FALSE); // unloaded config = off
    }

    /** True if this entity is a surrendered guard (cheap: one persistent-data read). */
    public static boolean is(@Nullable Entity e) {
        return e instanceof Guard g && g.getPersistentData().getBoolean(KEY) && enabled(); // key off = nobody stays surrendered
    }

    /** Once a second per owned guard (Morale.second, morale on). */
    public static void second(ServerLevel level, Guard g) {
        if (!enabled()) {
            SINCE.remove(g.getUUID());
            return;
        }
        LivingEntity t = g.getTarget();
        if (t != null && is(t)) g.setTarget(null); // owned guards drop a target that surrendered
        if (is(g)) {
            if (g.getTarget() != null) g.setTarget(null);
            return;
        }
        if (Morale.fearless(g) || !Morale.state(g).broken()) {
            SINCE.remove(g.getUUID());
            return;
        }
        int why = surroundedWhy(level, g); // F684: which condition fails, once per broken guard-second
        if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) net.hfstack.rallyguard.debug.sim.SimExtras.count(WHY[why]);
        if (why != OK) {
            if (SINCE.remove(g.getUUID()) != null && net.hfstack.rallyguard.debug.sim.SimExtras.running())
                net.hfstack.rallyguard.debug.sim.SimExtras.count("surr:streakReset");
            return;
        }
        long now = level.getGameTime();
        long since = SINCE.computeIfAbsent(g.getUUID(), k -> now);
        if (now - since < hold()) return;
        SINCE.remove(g.getUUID());
        surrender(level, g);
    }

    private static void surrender(ServerLevel level, Guard g) {
        g.getPersistentData().putBoolean(KEY, true);
        g.setTarget(null);
        GuardModes.postHere(g);
        // owned guards hunting it let it go now (not only at their next second)
        for (Mob m : level.getEntitiesOfClass(Mob.class, g.getBoundingBox().inflate(32.0D), x -> x instanceof Guard && x.getTarget() == g)) {
            m.setTarget(null);
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, g.getX(), g.getY() + g.getBbHeight() + 0.3D, g.getZ(),
                12, 0.3D, 0.2D, 0.3D, 0.0D);
        if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) {
            net.hfstack.rallyguard.debug.sim.SimExtras.count("surrendered");
            if (net.hfstack.rallyguard.debug.sim.SimExtras.get("surrenderAtS") < 0)
                net.hfstack.rallyguard.debug.sim.SimExtras.put("surrenderAtS", net.hfstack.rallyguard.debug.SimRunner.fightSeconds());
        }
    }

    private static final int OK = 0, NO_OWNER = 1, QUADS = 2, RATIO = 3;
    /** F684 sim counters, indexed by {@link #surroundedWhy}'s result (quadrants are checked before the ratio). */
    public static final String[] WHY = {"surr:ok", "surr:failNoOwner", "surr:failQuads", "surr:failRatio"};

    /** Sim tuning applies only while a simulation runs; the game always uses the rule as written. */
    private static long hold() {
        return net.hfstack.rallyguard.debug.sim.SimExtras.running() ? Math.max(1L, simHold) : HOLD_TICKS;
    }

    private static int ratio() {
        return net.hfstack.rallyguard.debug.sim.SimExtras.running() ? Math.max(1, simRatio) : 3;
    }

    static boolean surrounded(ServerLevel level, Guard g) {
        return surroundedWhy(level, g) == OK;
    }

    static int surroundedWhy(ServerLevel level, Guard g) {
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null) return NO_OWNER;
        double gx = g.getX(), gz = g.getZ();
        AABB box = g.getBoundingBox().inflate(R, 4.0D, R);
        int enemies = 0, allies = 0, quads = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, x -> x != g && x.isAlive())) {
            double dx = e.getX() - gx, dz = e.getZ() - gz;
            if (dx * dx + dz * dz > R * R) continue;
            if (e instanceof Guard o && !is(o) && owner.equals(GuardOwnership.getOwner(o))) {
                allies++;
            } else if (enemy(g, e)) {
                enemies++;
                quads |= 1 << ((dx >= 0 ? 1 : 0) + (dz >= 0 ? 2 : 0));
            }
        }
        if (Integer.bitCount(quads) < 3) return QUADS;
        return allies * ratio() < enemies ? OK : RATIO;
    }

    private static boolean enemy(Guard g, LivingEntity e) {
        if (e instanceof Guard o) return !is(o) && Factions.enemies(g, o);
        if (e instanceof Mob m && m.getTarget() == g) return true;
        return e instanceof Enemy;
    }

    /**
     * Any damage (LivingDamageEvent.Post, from VeterancyEvents): a surrendered attacker counts {@code postSurrenderHits}
     * (must stay 0); a surrendered owned victim hurt by a guard of the enemy side stops being surrendered.
     */
    public static void damaged(LivingEntity victim, @Nullable Entity by) {
        if (by != null && is(by) && net.hfstack.rallyguard.debug.sim.SimExtras.running())
            net.hfstack.rallyguard.debug.sim.SimExtras.count("postSurrenderHits");
        if (victim instanceof Guard g && is(g) && by instanceof Guard o && Factions.enemies(g, o)) {
            g.getPersistentData().remove(KEY);
            if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) net.hfstack.rallyguard.debug.sim.SimExtras.count("surrenderBroken");
        }
    }

    public static void forget(UUID id) {
        SINCE.remove(id);
    }

    public static void clearAll() {
        SINCE.clear();
    }
}
