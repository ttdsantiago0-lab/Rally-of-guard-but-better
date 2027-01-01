package net.hfstack.rallyguard.mixin;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tallestegg.guardvillagers.common.entities.Guard;

/**
 * 2027-01-01: Guard Villagers' crossbow goal drops the guard's target whenever it stops, and Rally's own
 * ({@code combat/RangedFireGoal}, more urgent) makes it stop in the very tick it starts: a commanded guard with a crossbow
 * lost its enemy at once and hardly ever fired. For those guards only Rally's goal shoots.
 */
@Mixin(targets = "tallestegg.guardvillagers.common.entities.Guard$RangedCrossbowAttackPassiveGoal", remap = false)
public abstract class GuardCrossbowGoalMixin {
    @Shadow(remap = false)
    @Final
    private Guard mob;

    @Inject(method = "canUse()Z", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void rallyguard$leaveItToRally(CallbackInfoReturnable<Boolean> cir) {
        if (mob != null && RallyConfig.on(RallyConfig.RANGED_FIRE) && GuardOwnership.hasOwner(mob)) cir.setReturnValue(false);
    }
}
