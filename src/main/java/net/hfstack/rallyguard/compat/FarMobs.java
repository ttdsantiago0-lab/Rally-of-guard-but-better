package net.hfstack.rallyguard.compat;

import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import tallestegg.guardvillagers.common.entities.Guard;

/**
 * 2026-12-31: with the whole pack and four players apart, a thousand creatures take most of the tick and a good part is thinking:
 * goals, targets, paths. One that is more than {@link #FAR} blocks from every player, with no target, nobody on it and no
 * lead, thinks one tick in {@code farMobThinkEvery}. Guards, villagers, bosses and anything in a fight never do.
 */
public final class FarMobs {
    static final double FAR = 48.0D * 48.0D;

    private static long looked = -1L;
    private static int every = 3;

    private FarMobs() {
    }

    public static boolean skip(Mob m) {
        if (looked != m.level().getGameTime() / 100L) {
            looked = m.level().getGameTime() / 100L;
            every = RallyConfig.i(RallyConfig.FAR_MOBS, 3);
        }
        if (every <= 1 || (m.tickCount + m.getId()) % every == 0 || m.tickCount < 40) return false;
        MobCategory c = m.getType().getCategory();
        if (c == MobCategory.MISC || m instanceof Guard || m instanceof net.minecraft.world.entity.npc.AbstractVillager || m.getTarget() != null || m.getLastHurtByMob() != null || m.isVehicle() || m.isPassenger() || m.isLeashed()) return false;
        if (m.getMaxHealth() > 100.0F || net.hfstack.rallyguard.debug.sim.SimAiLod.active || net.hfstack.rallyguard.debug.SimRunner.running()) return false;
        for (Player p : m.level().players()) if (p.distanceToSqr(m) < FAR) return false;
        return !m.level().players().isEmpty();
    }
}
