package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.friends.Bomber;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 2026-12-31: Lucky TNT's blast removes blocks by itself, without the event everybody else goes through; a guard's dynamite leaves the land alone. */
@Pseudo
@Mixin(targets = "luckytntlib.util.explosions.ImprovedExplosion", remap = false)
public abstract class LuckyBlastMixin {
    @Inject(method = {"doBlockExplosion*", "doOldBlockExplosion*"}, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void rallyguard$spareLand(CallbackInfo ci) {
        if (Bomber.spareLand(((Explosion) (Object) this).getDirectSourceEntity())) ci.cancel();
    }
}
