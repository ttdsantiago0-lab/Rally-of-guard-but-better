package net.hfstack.rallyguard.mixin;

import net.hfstack.rallyguard.compat.FarMobs;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 2026-12-31: an animal or monster nobody is near thinks every few ticks instead of every tick ({@link FarMobs}); its body moves as always. */
@Mixin(Mob.class)
public abstract class FarMobMixin {
    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true, require = 0)
    private void rallyguard$farAway(CallbackInfo ci) {
        if (FarMobs.skip((Mob) (Object) this)) ci.cancel();
    }
}
