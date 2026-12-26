package net.hfstack.rallyguard.debug.sim;

import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.debug.SimProbe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

/**
 * F685 (O2, sim only): does a row of sandbags stop anything? Terrain {@code sandbags} ({@link SimArena#terrain}) lays one
 * continuous row 2 blocks in front of blue's line. Measures, only on that terrain (0 = measured):
 * {@code sandbagStops} (any projectile that hit a {@code rallyguard:sandbag} block; split {@code sandbagStopsRed} /
 * {@code sandbagStopsBlue} by the shooter's side), {@code redShots} (red projectiles that joined the level), and
 * {@code sandbagBlueAhead} (blue guard-seconds spent on red's side of the row: archers that stepped over it).
 */
public final class SimSandbags {
    private SimSandbags() {
    }

    private static boolean on;
    /** Row z and the sign of red's side (-1 = red at lower z). */
    private static int rowZ, toRed;

    /** Called by the runner before the terrain is placed, every run. */
    public static void begin(boolean sandbags, int z, int toRedSign) {
        on = sandbags;
        rowZ = z;
        toRed = toRedSign;
        if (!on) return;
        for (String k : new String[]{"sandbagStops", "sandbagStopsRed", "sandbagStopsBlue", "redShots", "sandbagBlueAhead"})
            SimExtras.put(k, 0.0D);
    }

    /** ProjectileImpactEvent (sim active). */
    public static void impact(Projectile p, HitResult hit) {
        if (!on || !(hit instanceof BlockHitResult bh) || hit.getType() != HitResult.Type.BLOCK) return;
        if (!p.level().getBlockState(bh.getBlockPos()).is(ModBlocks.SANDBAG.get())) return;
        SimExtras.count("sandbagStops");
        int side = SimProbe.sideOf(p.getOwner());
        if (side == 1) SimExtras.count("sandbagStopsRed");
        else if (side == 0) SimExtras.count("sandbagStopsBlue");
    }

    /** A red sim unit's projectile joined the level. */
    public static void redShot() {
        if (on) SimExtras.count("redShots");
    }

    /** Once a second. */
    public static void sample(List<LivingEntity> blue) {
        if (!on) return;
        for (Entity b : blue) {
            if (b.isAlive() && (b.getZ() - (rowZ + 0.5D)) * toRed > 0.5D) SimExtras.count("sandbagBlueAhead");
        }
    }
}
