package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.friends.Bomber;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 2026-12-31: while a guard's dynamite does its thing, what it throws out (arrows, meteors, more dynamite) is that guard's too. */
@Pseudo
@Mixin(targets = {"luckytntlib.entity.LExplosiveProjectile", "luckytntlib.entity.PrimedLTNT"}, remap = false)
public abstract class LuckyEffectMixin {
    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void rallyguard$begin(CallbackInfo ci) {
        if (!((Entity) (Object) this).level().isClientSide()) Bomber.effect((Entity) (Object) this, true);
    }

    @Inject(method = "tick", at = @At("RETURN"), require = 0)
    private void rallyguard$end(CallbackInfo ci) {
        if (!((Entity) (Object) this).level().isClientSide()) Bomber.effect((Entity) (Object) this, false);
    }
}
