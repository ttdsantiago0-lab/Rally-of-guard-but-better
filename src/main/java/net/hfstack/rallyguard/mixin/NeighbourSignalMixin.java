package net.hfstack.rallyguard.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 2026-12-31: a chest, vault or machine at the very edge of the loaded land tells its neighbours that it changed; when the
 * neighbour's chunk is promised but not made yet, the game stops the WHOLE server until it is (seen: 3.8 s, a trial chamber's
 * vault while four players explored). The only thing lost by not waiting is a comparator in land nobody has seen.
 */
@Mixin(Level.class)
public abstract class NeighbourSignalMixin {
    @Inject(method = "updateNeighbourForOutputSignal", at = @At("HEAD"), cancellable = true, require = 0)
    private void rallyguard$neverWait(BlockPos pos, Block block, CallbackInfo ci) {
        if (!((Object) this instanceof ServerLevel level)) return;
        int x = pos.getX(), z = pos.getZ(), cx = x >> 4, cz = z >> 4;
        for (int i = 0; i < 4; i++) {
            int nx = (i == 0 ? x + 2 : i == 1 ? x - 2 : x) >> 4, nz = (i == 2 ? z + 2 : i == 3 ? z - 2 : z) >> 4;
            if ((nx != cx || nz != cz) && level.getChunkSource().getChunkNow(nx, nz) == null && !net.hfstack.rallyguard.compat.Edge.aboard(level, nx, nz)) {
                ci.cancel();
                return;
            }
        }
    }
}
