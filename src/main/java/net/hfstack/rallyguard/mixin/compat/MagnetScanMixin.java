package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.compat.MagnetScan;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

/**
 * 2026-12-31: Alex's Caves reads 2 x 1331 blocks every tick around every creature that wears or holds iron, looking for
 * magnets. Measured with the whole "veamos" pack: 80 guards in iron cost the server 20 of its 50 ms. The same answer
 * ("none") comes almost free when no chunk section in reach has a magnet at all ({@link MagnetScan}); otherwise the mod's
 * own search runs untouched, so magnets work exactly as before.
 */
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.entity.util.MagnetUtil", remap = false)
public abstract class MagnetScanMixin {

    @Inject(method = {"getNearbyAttractingMagnets", "getNearbyRepellingMagnets"}, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void rallyguard$noneInReach(BlockPos pos, ServerLevel level, int range, CallbackInfoReturnable<Stream<BlockPos>> cir) {
        if (!MagnetScan.anyNear(level, pos, range)) cir.setReturnValue(Stream.empty());
    }
}
