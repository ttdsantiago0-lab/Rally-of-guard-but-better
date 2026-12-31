package net.hfstack.rallyguard.campaign;

import com.mojang.serialization.MapCodec;
import net.hfstack.rallyguard.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 2026-12-30 (TRIBUTO.md §2, D-0029): the sealed load, {@value #LOAD} Tribute in a crate. There is no item of it: broken, it
 * spills its Tribute; whole, it only moves by what moves blocks (Carry On, Create contraptions) or by a Rally caravan. The
 * amount lives in the block entity, which those mods take along: whoever removes the block entity first (they do) gets no
 * spill, so a load is never duplicated.
 */
public class SealedTributeBlock extends BaseEntityBlock {
    public static final int LOAD = 49;
    public static final MapCodec<SealedTributeBlock> CODEC = simpleCodec(SealedTributeBlock::new);

    public SealedTributeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Crate(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level instanceof ServerLevel sl && level.getBlockEntity(pos) instanceof Crate c && c.amount > 0) {
            int n = c.amount;
            c.amount = 0;
            Kit.drop(sl, Vec3.atCenterOf(pos), n);
        }
        super.onRemove(state, level, pos, next, moved);
    }

    /** Puts a crate with {@code amount} Tribute in the nearest free spot beside {@code at}; false if there is none. */
    public static boolean place(ServerLevel level, BlockPos at, int amount) {
        BlockPos best = null;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 2, 2))) {
            if (p.equals(at) || !level.getBlockState(p).canBeReplaced() || !level.getFluidState(p).isEmpty() || level.getBlockState(p.below()).canBeReplaced()) continue;
            if (best == null || p.distSqr(at) < best.distSqr(at)) best = p.immutable();
        }
        if (best == null || !level.setBlockAndUpdate(best, ModBlocks.SEALED_TRIBUTE.get().defaultBlockState())) return false;
        if (level.getBlockEntity(best) instanceof Crate c) c.set(amount);
        return true;
    }

    /** Everything as crates of {@value #LOAD}, the rest (or what finds no room) loose on the ground. */
    public static void spill(ServerLevel level, BlockPos at, int amount) {
        while (amount >= LOAD && place(level, at, LOAD)) amount -= LOAD;
        if (amount > 0) Kit.drop(level, Vec3.atCenterOf(at), amount);
    }

    public static class Crate extends BlockEntity {
        int amount;

        public Crate(BlockPos pos, BlockState state) {
            super(ModBlocks.SEALED_TRIBUTE_ENTITY.get(), pos, state);
        }

        void set(int n) {
            amount = n;
            setChanged();
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            amount = tag.getInt("Tribute");
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putInt("Tribute", amount);
        }
    }
}
