package net.hfstack.rallyguard.debug.sim;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * F127 (O9, sim only, measurement): "AI by distance". With the scenario tag {@code lod:ai:N:D} the mobs THIS run
 * spawned (both sides and their mounts) skip {@code Mob#serverAiStep} (via {@code mixin/sim/MobAiLodMixin}) on every
 * tick that is not their AI turn while they are more than D blocks (horizontal) from a fixed observer 16 blocks
 * behind blue's anchor. D = 0 = every sim mob (the lever's ceiling). Movement physics ({@code travel}, gravity,
 * knockback, pushing) still run every tick. No tag: {@link #active} stays false and the mixin only reads it.
 * <p>
 * "AI turn" = {@code ((tickCount + id) / 2) % N == 0}: vanilla alternates a full goal tick and a light one by
 * {@code (tickCount + id) % 2}, so each AI window of 2 ticks keeps one of each.
 * Counters are kept here (not one map update per mob per tick, which would itself cost) and written to the run's
 * extras at the end: {@code lod:skipped}, {@code lod:ran}, {@code lod:far}.
 * <p>
 * F267 (O8): {@code lod:ai:N:state:R} keys the skip on the mob's STATE instead of the distance: a mob is eligible
 * ("idle") only if it has no target or its target is more than R blocks away, AND {@code hurtTime == 0} AND its last
 * hurt-by-mob is more than 40 ticks old. Counters {@code lod:idle}, {@code lod:idleBlue}, {@code lod:idleRed}.
 */
public final class SimAiLod {
    private SimAiLod() {
    }

    /** Read by the mixin on every mob's AI step: true only during a sim run with a {@code lod:ai} tag. */
    public static boolean active;

    private static final IntOpenHashSet IDS = new IntOpenHashSet();
    /** F267: the red side's tracked ids (the rest of {@link #IDS} is blue: guards and their mounts). */
    private static final IntOpenHashSet RED = new IntOpenHashSet();
    private static int n = 1;
    private static double distSq, ox, oz;
    private static long skipped, ran, far;
    /** F267: state key on ({@code lod:ai:N:state:R}); squared target radius. */
    private static boolean state;
    private static double stateSq;
    private static long idleBlue, idleRed;
    /** F267: a hurt-by-mob more recent than this many ticks makes the mob "fighting". */
    private static final int HURT_RECENT_TICKS = 40;

    /** Start of a run: reads {@code lod:ai:N:D}; observer = (x, z). Always resets the previous run's state. */
    public static void begin(SimScenario s, double x, double z) {
        reset();
        String spec = s == null ? "" : s.tag("lod");
        if (!spec.startsWith("ai:")) return;
        String[] p = spec.substring(3).split(":");
        try {
            n = Math.max(1, Integer.parseInt(p[0]));
            if (p.length > 1 && "state".equals(p[1])) {
                double r = p.length > 2 ? Double.parseDouble(p[2]) : 8.0D;
                state = true;
                stateSq = r * r;
                distSq = -1.0D;
                SimExtras.put("lod:stateR", r);
            } else {
                double d = p.length > 1 ? Double.parseDouble(p[1]) : 0.0D;
                distSq = d <= 0 ? -1.0D : d * d;
            }
        } catch (NumberFormatException e) {
            SimExtras.put("lod:bad", 1.0D);
            return;
        }
        ox = x;
        oz = z;
        SimExtras.put("lod:n", n);
        SimExtras.put("lod:d", distSq < 0 ? 0.0D : Math.sqrt(distSq));
        active = true;
    }

    /** A mob the sim spawned (unit or mount): eligible for the skip. */
    public static void track(Entity e) {
        if (e != null) IDS.add(e.getId());
    }

    /** F267: as {@link #track(Entity)}, remembering the side (1 = red) for the idle counters. */
    public static void track(Entity e, int side) {
        if (e == null) return;
        IDS.add(e.getId());
        if (side == 1) RED.add(e.getId());
    }

    /** F267: idle = no target or a far one, not hurt now and not hurt by a mob in the last 40 ticks. */
    private static boolean idle(Mob mob) {
        net.minecraft.world.entity.LivingEntity t = mob.getTarget();
        if (t != null && t.isAlive() && mob.distanceToSqr(t) <= stateSq) return false;
        if (mob.hurtTime > 0) return false;
        return mob.tickCount - mob.getLastHurtByMobTimestamp() > HURT_RECENT_TICKS;
    }

    /** Called from the mixin: true = skip this tick's AI step. */
    public static boolean skip(Mob mob) {
        if (!IDS.contains(mob.getId()) || mob.level().isClientSide()) return false;
        if (state) {
            if (!idle(mob)) return false;
            if (RED.contains(mob.getId())) idleRed++;
            else idleBlue++;
        } else if (distSq >= 0) {
            double dx = mob.getX() - ox, dz = mob.getZ() - oz;
            if (dx * dx + dz * dz <= distSq) return false;
        }
        far++;
        if (((mob.tickCount + mob.getId()) / 2) % n == 0) {
            ran++;
            return false;
        }
        skipped++;
        return true;
    }

    /** End of a run, before {@code SimExtras.finish}: counters into the extras (also 0 for the control arm). */
    public static void report() {
        SimExtras.put("lod:skipped", skipped);
        SimExtras.put("lod:ran", ran);
        SimExtras.put("lod:far", far);
        SimExtras.put("lod:idle", idleBlue + idleRed);
        SimExtras.put("lod:idleBlue", idleBlue);
        SimExtras.put("lod:idleRed", idleRed);
        active = false;
    }

    public static void reset() {
        active = false;
        IDS.clear();
        RED.clear();
        state = false;
        stateSq = 0.0D;
        idleBlue = idleRed = 0;
        n = 1;
        distSq = -1.0D;
        skipped = ran = far = 0;
    }
}
