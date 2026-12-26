package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.item.SpearItem;
import net.minecraft.world.entity.LivingEntity;
import tallestegg.guardvillagers.common.entities.Guard;

/**
 * F679: the spear gives owned guards its extra block of reach. Guard Villagers' {@code GuardMeleeGoal#canPerformAttack}
 * tests a fixed box ({@code mobHitBox(guard).inflate(0.65)} against the target's box); {@code mixin/sim/GuardMeleeSyncMixin}
 * repeats that test grown by {@link #EXTRA} when {@link #applies} - owned guard, a {@link SpearItem} in the main hand,
 * the key {@code [items] spearReach} on (and the spear item itself, {@code [items] spear}). In a sim run the tag
 * {@code spear:reach} forces it on, {@code off:spearReach} off, no tag = the key. Off = exactly as before.
 */
public final class SpearReach {
    private SpearReach() {
    }

    /** Extra blocks of reach, as the spear's +1 {@code ENTITY_INTERACTION_RANGE} for players. */
    public static final double EXTRA = 1.0D;

    /** Set by SimExtras.begin: TRUE = tag {@code spear:reach}, FALSE = tag {@code off:spearReach}, null = config key.
     *  Back to null at batch end (SimRunner.finishBatch). */
    public static Boolean simForce = null;

    public static boolean applies(Guard guard) {
        if (guard == null || !(guard.getMainHandItem().getItem() instanceof SpearItem)) return false;
        if (!RallyConfig.on(RallyConfig.ITEM_SPEAR)) return false;
        Boolean forced = net.hfstack.rallyguard.debug.sim.SimExtras.running() ? simForce : null;
        if (forced != null ? !forced : !RallyConfig.on(RallyConfig.ITEM_SPEAR_REACH)) return false;
        return GuardOwnership.getOwner(guard) != null; // never a plain GV guard
    }

    /** A blow GV is about to strike (its canPerformAttack said yes): sim telemetry {@code meleeHitDist} for blue. */
    public static void hit(Guard guard, LivingEntity enemy) {
        if (guard == null || enemy == null || !net.hfstack.rallyguard.debug.sim.SimExtras.running()) return;
        if (net.hfstack.rallyguard.debug.SimProbe.sideOf(guard) != 0) return;
        net.hfstack.rallyguard.debug.sim.SimExtras.meleeHit(guard.distanceTo(enemy));
    }
}
