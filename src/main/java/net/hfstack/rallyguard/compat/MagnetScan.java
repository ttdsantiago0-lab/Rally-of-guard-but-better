package net.hfstack.rallyguard.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.HashSet;
import java.util.Set;

/** 2026-12-31: whether any chunk section within reach holds a block of Alex's Caves that could be a magnet (asks the palettes, not the blocks). */
public final class MagnetScan {
    private static Set<Block> magnets;

    private MagnetScan() {
    }

    public static boolean anyNear(ServerLevel level, BlockPos pos, int range) {
        if (magnets == null) {
            Set<Block> found = new HashSet<>();
            for (Block b : BuiltInRegistries.BLOCK) {
                ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b);
                if (id.getNamespace().equals("alexscaves") && (id.getPath().contains("neodymium") || id.getPath().contains("magnet"))) found.add(b); // more than the mod looks for: never fewer
            }
            magnets = found;
        }
        for (int cx = pos.getX() - range >> 4; cx <= pos.getX() + range >> 4; cx++) {
            for (int cz = pos.getZ() - range >> 4; cz <= pos.getZ() + range >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) return true; // not our business: let the mod look
                int low = Math.max(0, chunk.getSectionIndex(pos.getY() - range)), high = Math.min(chunk.getSectionsCount() - 1, chunk.getSectionIndex(pos.getY() + range));
                for (int i = low; i <= high; i++) {
                    LevelChunkSection s = chunk.getSection(i);
                    if (!s.hasOnlyAir() && s.maybeHas(state -> magnets.contains(state.getBlock()))) return true;
                }
            }
        }
        return false;
    }
}
