package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.faction.Culture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** 2026-12-31: what the great works are made of in each country. */
record Stone(Block wall, Block wall2, Block worn, Block trim, Block trimStairs, Block trimSlab, Block column, Block seat, Block aisle, Block floor, Block floor2, Block wood, Block woodStairs, Block woodSlab, Block fence, Block log, Block cloth,
             Block cloth2, Block light, Block sand, Block sand2, Block glass, Block dark) {
    static Stone of(Culture c) {
        return switch (c) {
            case DESERT -> new Stone(Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE_STAIRS, Blocks.SMOOTH_RED_SANDSTONE_SLAB, Blocks.CHISELED_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS,
                    Blocks.SMOOTH_RED_SANDSTONE_STAIRS, Blocks.CUT_SANDSTONE, Blocks.CUT_RED_SANDSTONE, Blocks.ACACIA_PLANKS, Blocks.ACACIA_STAIRS, Blocks.ACACIA_SLAB, Blocks.ACACIA_FENCE, Blocks.STRIPPED_ACACIA_LOG, Blocks.ORANGE_WOOL, Blocks.WHITE_WOOL, Blocks.LANTERN,
                    Blocks.SAND, Blocks.RED_SAND, Blocks.ORANGE_STAINED_GLASS_PANE, Blocks.CUT_RED_SANDSTONE);
            case SNOW -> new Stone(Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.POLISHED_DIORITE, Blocks.POLISHED_DIORITE_STAIRS, Blocks.POLISHED_DIORITE_SLAB, Blocks.QUARTZ_PILLAR, Blocks.STONE_BRICK_STAIRS,
                    Blocks.POLISHED_DIORITE_STAIRS, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_DIORITE, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_FENCE, Blocks.STRIPPED_SPRUCE_LOG, Blocks.LIGHT_BLUE_WOOL, Blocks.WHITE_WOOL, Blocks.SOUL_LANTERN,
                    Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, Blocks.DEEPSLATE_BRICKS);
            case FOREST -> new Stone(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.STONE_BRICK_STAIRS,
                    Blocks.MOSSY_STONE_BRICK_STAIRS, Blocks.STONE_BRICKS, Blocks.MOSS_BLOCK, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_FENCE, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.GREEN_WOOL, Blocks.YELLOW_WOOL, Blocks.LANTERN,
                    Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.GREEN_STAINED_GLASS_PANE, Blocks.MOSSY_COBBLESTONE);
            case WILD -> new Stone(Blocks.DEEPSLATE_BRICKS, Blocks.POLISHED_DEEPSLATE, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.POLISHED_TUFF, Blocks.POLISHED_TUFF_STAIRS, Blocks.POLISHED_TUFF_SLAB, Blocks.CHISELED_DEEPSLATE, Blocks.DEEPSLATE_BRICK_STAIRS,
                    Blocks.POLISHED_TUFF_STAIRS, Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_TUFF, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_FENCE, Blocks.STRIPPED_SPRUCE_LOG, Blocks.PURPLE_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.LANTERN,
                    Blocks.GRAVEL, Blocks.COARSE_DIRT, Blocks.PURPLE_STAINED_GLASS_PANE, Blocks.POLISHED_BLACKSTONE_BRICKS);
            case SEA -> new Stone(Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.DIORITE, Blocks.DARK_PRISMARINE, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE_SLAB, Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE_BRICK_STAIRS,
                    Blocks.DARK_PRISMARINE_STAIRS, Blocks.PRISMARINE_BRICKS, Blocks.POLISHED_DIORITE, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_FENCE, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.CYAN_WOOL, Blocks.WHITE_WOOL, Blocks.LANTERN,
                    Blocks.SAND, Blocks.GRAVEL, Blocks.CYAN_STAINED_GLASS_PANE, Blocks.DEEPSLATE_TILES);
            case ASH -> new Stone(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.RED_NETHER_BRICK_STAIRS, Blocks.RED_NETHER_BRICK_SLAB, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,
                    Blocks.RED_NETHER_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE, Blocks.NETHER_BRICKS, Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_STAIRS, Blocks.CRIMSON_SLAB, Blocks.CRIMSON_FENCE, Blocks.STRIPPED_CRIMSON_STEM, Blocks.RED_WOOL, Blocks.BLACK_WOOL, Blocks.LANTERN,
                    Blocks.SOUL_SOIL, Blocks.BLACKSTONE, Blocks.RED_STAINED_GLASS_PANE, Blocks.NETHER_BRICKS);
            case VOID -> new Stone(Blocks.END_STONE_BRICKS, Blocks.PURPUR_BLOCK, Blocks.END_STONE, Blocks.PURPUR_BLOCK, Blocks.PURPUR_STAIRS, Blocks.PURPUR_SLAB, Blocks.PURPUR_PILLAR, Blocks.END_STONE_BRICK_STAIRS,
                    Blocks.PURPUR_STAIRS, Blocks.END_STONE_BRICKS, Blocks.PURPUR_BLOCK, Blocks.WARPED_PLANKS, Blocks.WARPED_STAIRS, Blocks.WARPED_SLAB, Blocks.WARPED_FENCE, Blocks.STRIPPED_WARPED_STEM, Blocks.PURPLE_WOOL, Blocks.MAGENTA_WOOL, Blocks.SOUL_LANTERN,
                    Blocks.END_STONE, Blocks.OBSIDIAN, Blocks.PURPLE_STAINED_GLASS_PANE, Blocks.OBSIDIAN);
            case PLAINS -> new Stone(Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SANDSTONE, Blocks.SMOOTH_QUARTZ, Blocks.SMOOTH_QUARTZ_STAIRS, Blocks.SMOOTH_QUARTZ_SLAB, Blocks.QUARTZ_PILLAR, Blocks.SMOOTH_SANDSTONE_STAIRS,
                    Blocks.SMOOTH_QUARTZ_STAIRS, Blocks.CUT_SANDSTONE, Blocks.POLISHED_DIORITE, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_FENCE, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.RED_WOOL, Blocks.WHITE_WOOL, Blocks.LANTERN,
                    Blocks.SAND, Blocks.RED_SAND, Blocks.RED_STAINED_GLASS_PANE, Blocks.STONE_BRICKS);
        };
    }

    static BlockState stair(Block b, Direction high, boolean upsideDown) {
        return b.defaultBlockState().setValue(StairBlock.FACING, high).setValue(StairBlock.HALF, upsideDown ? Half.TOP : Half.BOTTOM);
    }

    static BlockState slab(Block b, boolean top) {
        return b.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    /** A trapdoor flush with the floor above it. */
    BlockState woodTrap(Direction facing) {
        Block t = wood == Blocks.ACACIA_PLANKS ? Blocks.ACACIA_TRAPDOOR : wood == Blocks.SPRUCE_PLANKS ? Blocks.SPRUCE_TRAPDOOR : Blocks.DARK_OAK_TRAPDOOR;
        return t.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, facing).setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, Half.TOP);
    }

    /** The horizontal direction pointing away from the middle. */
    static Direction out(int x, int z) {
        return Math.abs(x) >= Math.abs(z) ? (x >= 0 ? Direction.EAST : Direction.WEST) : z >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** The wall with a little age in it; the same place always gives the same block. */
    Block wall(int x, int y, int z) {
        int h = Math.floorMod(x * 73856093 ^ y * 19349663 ^ z * 83492791, 11);
        return h < 7 ? wall : h < 9 ? wall2 : worn;
    }
}
