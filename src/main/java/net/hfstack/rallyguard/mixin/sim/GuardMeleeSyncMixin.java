package net.hfstack.rallyguard.mixin.sim;

import net.hfstack.rallyguard.combat.MeleeWindows;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tallestegg.guardvillagers.common.entities.Guard;

/**
 * F193/F232 (O7; game default since F232, key {@code [combat] meleeSync}; sim tags {@code melee:sync} /
 * {@code off:meleeSync} force it): an owned guard holds its melee blow while the target is inside
 * its half-second invulnerability window ({@link MeleeWindows}). Why a mixin: {@code GuardMeleeGoal#checkAndPerformAttack}
 * spends the 20-tick cooldown as soon as {@code canPerformAttack} says yes, and the damage events arrive only after that
 * (the swing is already lost); no public API can hold the blow. Answering "not yet" from {@code canPerformAttack} keeps
 * the cooldown, so the blow lands on the first free tick. Only ever ADDS a "no"; {@code KickGoal} is untouched.
 * Verified against Guard Villagers' 1.21.1 source: {@code public static class GuardMeleeGoal extends MeleeAttackGoal},
 * field {@code public final Guard guard}, {@code protected boolean canPerformAttack(LivingEntity mob)}.
 * {@code require = 0}: if Guard Villagers changes {@code canPerformAttack}, the piece switches itself off instead of
 * crashing the game. The package name {@code sim} is historical (kept so the mixin config stays unchanged).
 * <p>F679 (key {@code [items] spearReach}; sim tags {@code spear:reach} / {@code off:spearReach} force it): a second,
 * equally narrow answer at RETURN - an owned guard holding a {@code SpearItem} in its main hand also says "yes" when the
 * target's box is within GV's own reach test grown by 1 block ({@link net.hfstack.rallyguard.combat.SpearReach}). Only
 * ever turns a "no" into "yes" when GV's own conditions (cooldown ready, line of sight) hold; it never sees the window's
 * "no" (that one cancels at HEAD, so RETURN is not reached). Why a mixin: GV's {@code canPerformAttack} uses a fixed box
 * ({@code mobHitBox(...).inflate(0.65)} with {@code DEFAULT_ATTACK_REACH}) and never reads
 * {@code ENTITY_INTERACTION_RANGE}, so no attribute or event can lengthen a guard's blow. The class extends
 * {@code MeleeAttackGoal} (GV's goal's own superclass) only to reach the protected {@code isTimeToAttack} and {@code mob}
 * (both used the same way by GV's 1.21.1 {@code canPerformAttack}).
 */
// remap = false: as GuardRaiseShieldMixin (Guard Villagers' own class; the name is the Mojang one at runtime)
@Mixin(targets = "tallestegg.guardvillagers.common.entities.Guard$GuardMeleeGoal", remap = false)
public abstract class GuardMeleeSyncMixin extends MeleeAttackGoal {

    @Shadow(remap = false)
    @Final
    public Guard guard;

    @Shadow(remap = false)
    protected abstract AABB mobHitBox(LivingEntity mob);

    protected GuardMeleeSyncMixin(PathfinderMob mob, double speed, boolean memory) {
        super(mob, speed, memory); // never called: mixins are not instantiated
    }

    @Inject(method = "canPerformAttack", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void rallyguard$holdInWindow(LivingEntity enemy, CallbackInfoReturnable<Boolean> cir) {
        if (MeleeWindows.hold(guard, enemy)) cir.setReturnValue(false);
    }

    /** F679: the spear's extra block (see the class comment); also records the sim's {@code meleeHitDist}. */
    @Inject(method = "canPerformAttack", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private void rallyguard$spearReach(LivingEntity enemy, CallbackInfoReturnable<Boolean> cir) {
        boolean yes = cir.getReturnValueZ();
        if (!yes && enemy != null && net.hfstack.rallyguard.combat.SpearReach.applies(guard) && this.isTimeToAttack()
                && this.mobHitBox(this.mob).inflate(0.65D + net.hfstack.rallyguard.combat.SpearReach.EXTRA)
                        .intersects(this.mobHitBox(enemy))
                && this.mob.getSensing().hasLineOfSight(enemy)) {
            yes = true;
            cir.setReturnValue(true);
            // F693 (sim telemetry only): a blow that only the spear's extra block allowed.
            if (net.hfstack.rallyguard.debug.sim.SimExtras.running())
                net.hfstack.rallyguard.debug.sim.SimExtras.count("act:spearReach");
        }
        if (yes) net.hfstack.rallyguard.combat.SpearReach.hit(guard, enemy); // GV strikes right after a "yes"
    }
}
