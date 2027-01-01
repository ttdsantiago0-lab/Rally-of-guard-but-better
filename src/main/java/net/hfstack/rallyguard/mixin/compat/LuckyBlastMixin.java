package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.friends.Bomber;
import net.hfstack.rallyguard.mixin.ExplosionLevel;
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
    /** Its real size is a field of its own; the one it gives the game is another. */
    private static float rallyguard$size(Explosion x) {
        try {
            return x.getClass().getField("size").getInt(x);
        } catch (ReflectiveOperationException e) {
            return Math.max(4.0F, x.radius());
        }
    }

    @Inject(method = {"doBlockExplosion*", "doOldBlockExplosion*"}, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void rallyguard$spareLand(CallbackInfo ci) {
        Explosion x = (Explosion) (Object) this;
        if (Bomber.spareLand(x.getDirectSourceEntity())) ci.cancel();
        else if (((ExplosionLevel) x).rallyguard$level() instanceof net.minecraft.server.level.ServerLevel level && net.hfstack.rallyguard.campaign.Bulwark.absorbs(level, x, x.center(), rallyguard$size(x))) ci.cancel();
    }
}
