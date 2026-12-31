package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.compat.CaveDimension;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 2026-12-31: Alex's Caves notes the current dimension on EVERY chunk lookup of the server (each block read, path and
 * collision), behind a global lock and into a thread-local. Measured with the whole pack and four players in a natural
 * world: 13 % of the tick. Nearly always it is the value already noted by the same thread, and then nothing has to be done
 * ({@link CaveDimension}). {@link CompatMixinPlugin} also takes the lock off the method, which only guarded that write.
 */
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.level.biome.ACWorldSeedHolder", remap = false)
public abstract class CaveDimensionMixin {

    @Inject(method = "setDimension", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void rallyguard$alreadyNoted(ResourceKey<Level> dimension, CallbackInfo ci) {
        if (CaveDimension.noted(dimension)) ci.cancel();
    }

    @Inject(method = "reset", at = @At("HEAD"), remap = false, require = 0)
    private static void rallyguard$forget(CallbackInfo ci) {
        CaveDimension.forget();
    }
}
