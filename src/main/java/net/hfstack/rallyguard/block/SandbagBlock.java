package net.hfstack.rallyguard.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * F670: the sandbag - almost a full block (15/16; it was half a block until 2026-12-30: F685 measured that
 * it stopped ~5 % of the bolts, because enemies aim about one block up). Arrows and bullets clip against the collision shape
 * ({@code ClipContext.Block.COLLIDER}), so a shot below its top stops; a guard behind it still sees over it: vanilla
 * {@code LivingEntity#hasLineOfSight} clips eye to eye (1.21.1 source), and a guard's eyes (1.62) and arrows (1.52) leave above it.
 */
public class SandbagBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 15.0D, 16.0D);

    public SandbagBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rallyguard.sandbag").withStyle(ChatFormatting.GRAY));
    }
}
