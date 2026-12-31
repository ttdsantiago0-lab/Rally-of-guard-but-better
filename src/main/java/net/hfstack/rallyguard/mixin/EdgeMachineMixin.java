package net.hfstack.rallyguard.mixin;

import net.hfstack.rallyguard.compat.Edge;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 2026-12-31: a machine (or totem, or spawner) waits until the land around it exists instead of making the whole server wait: {@link Edge}. */
@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity")
public abstract class EdgeMachineMixin {
    @Shadow
    @Final
    private BlockEntity blockEntity;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private void rallyguard$notYet(CallbackInfo ci) {
        if (blockEntity.getLevel() instanceof ServerLevel level && !Edge.ready(level, blockEntity.getBlockPos())) ci.cancel();
    }
}
