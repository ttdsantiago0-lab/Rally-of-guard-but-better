package net.hfstack.rallyguard.campaign;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 2026-12-30: a plank of an engineer's bridge. No item, no drops; it falls apart by itself after {@value #LIFE} ticks. The
 * world keeps scheduled block ticks with the chunk, so a bridge left in an unloaded chunk goes when somebody comes back.
 */
public class PontoonBlock extends Block {
    public static final int LIFE = 20 * 60 * 8;

    public PontoonBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide()) level.scheduleTick(pos, this, LIFE);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.destroyBlock(pos, false);
    }
}
