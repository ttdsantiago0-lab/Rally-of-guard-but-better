package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.friends.TandemSaddle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 2026-12-31: Ice and Fire takes whoever rides a tame dragon with its owner for prey in its mouth; under the tandem saddle they sit behind ({@link TandemSaddle}). */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.entity.DragonBaseEntity", remap = false)
public abstract class TandemSaddleMixin {
    @Inject(method = "updatePreyInMouth", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void rallyguard$sitBehind(Entity passenger, CallbackInfo ci) {
        if (TandemSaddle.seat((LivingEntity) (Object) this, passenger)) ci.cancel();
    }
}
