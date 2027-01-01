package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.campaign.Bulwark;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 2027-01-01: ShieldGrid lets its owner through and throws everything else out - his guards, their mounts, their arrows and the villagers of the town too. */
@Pseudo
@Mixin(targets = "com.munur35.modum.shield.ShieldHandler", remap = false)
public abstract class ShieldGridMixin {
    @Inject(method = "shouldBypassShield", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void rallyguard$ours(Entity entity, @Coerce Object shield, CallbackInfoReturnable<Boolean> cir) {
        if (Bulwark.passes(entity, shield)) cir.setReturnValue(true);
    }
}
