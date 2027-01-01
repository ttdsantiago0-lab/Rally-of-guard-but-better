package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.faction.Culture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * 2026-12-31: what a band builds, by culture. Tents always; from {@value #FENCED} people a fence with two gates, from
 * {@value #TOWERED} a watchtower. Small, made of blocks anyone can take, and only where there was nothing: it never
 * replaces a block of the world. What is left when the band is gone stays as a ruin.
 */
final class Camps {
    static final int FENCED = 8, TOWERED = 11;
    private static final int RING = 10;

    private Camps() {
    }

    /** Builds the camp around {@code c}; the top of the watchtower, or null. */
    @Nullable
    static BlockPos build(ServerLevel level, Culture culture, BlockPos c, int power) {
        put(level, c, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, false));
        BlockPos mark = Kit.ground(level, c.getX() - 1, c.getZ() - 4);
        if (mark != null && Math.abs(mark.getY() - c.getY()) < 4) Kin.totem(level, culture, mark);
        int tents = Math.min(4, 1 + power / 4);
        for (int i = 0; i < tents; i++) {
            BlockPos t = Kit.ground(level, c.getX() + (i % 2 == 0 ? 6 : -6), c.getZ() + (i < 2 ? 5 : -5));
            if (t == null || Math.abs(t.getY() - c.getY()) > 5) continue;
            switch (culture) {
                case FOREST -> ridge(level, t, Blocks.GREEN_WOOL, Blocks.SPRUCE_LOG);
                case DESERT -> awning(level, t);
                case SNOW -> dome(level, t);
                case PLAINS -> ridge(level, t, i % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL, Blocks.OAK_LOG);
                case WILD -> ruin(level, t);
                case ASH -> ridge(level, t, i % 2 == 0 ? Blocks.RED_WOOL : Blocks.BLACK_WOOL, Blocks.CRIMSON_STEM);
                case VOID -> ridge(level, t, i % 2 == 0 ? Blocks.PURPLE_WOOL : Blocks.BLACK_WOOL, Blocks.PURPUR_PILLAR);
                case SEA -> ridge(level, t, i % 2 == 0 ? Blocks.BLACK_WOOL : Blocks.CYAN_WOOL, Blocks.DARK_OAK_LOG);
            }
        }
        if (power >= FENCED) fence(level, culture, c);
        return power >= TOWERED ? tower(level, culture, c.offset(-RING + 2, 0, 0)) : null;
    }

    static boolean put(ServerLevel level, BlockPos p, BlockState s) {
        return level.getBlockState(p).canBeReplaced() && level.getFluidState(p).isEmpty() && level.setBlockAndUpdate(p, s);
    }

    private static boolean put(ServerLevel level, BlockPos p, Block b) {
        return put(level, p, b.defaultBlockState());
    }

    /** Two cloth walls and a ridge, with a log to sit on at the mouth. */
    private static void ridge(ServerLevel level, BlockPos t, Block cloth, Block log) {
        for (int k = -2; k <= 1; k++) for (int y = 0; y < 3; y++) {
            put(level, t.offset(y - 2, y, k), cloth);
            put(level, t.offset(2 - y, y, k), cloth);
        }
        put(level, t.offset(0, 0, -2), cloth); // closed at the back
        put(level, t.offset(0, 1, -2), cloth);
        put(level, t.offset(0, 0, 0), Blocks.HAY_BLOCK);
        put(level, t.offset(3, 0, 3), log);
    }

    /** A flat shade on four posts, open to the wind. */
    private static void awning(ServerLevel level, BlockPos t) {
        for (int x = -2; x <= 2; x += 4) for (int z = -2; z <= 2; z += 4) for (int y = 0; y < 2; y++) put(level, t.offset(x, y, z), Blocks.ACACIA_FENCE);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) put(level, t.offset(x, 2, z), (x & 1) == 0 ? Blocks.ORANGE_WOOL : Blocks.WHITE_WOOL);
        put(level, t.offset(1, 0, 1), Blocks.HAY_BLOCK);
        put(level, t.offset(-1, 0, 0), Blocks.RED_CARPET);
        put(level, t.offset(0, 0, 0), Blocks.RED_CARPET);
    }

    private static void dome(ServerLevel level, BlockPos t) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2, wall = Math.max(Math.abs(x), Math.abs(z)) == 2;
            if (wall && !corner && !(z == 2 && x == 0)) for (int y = 0; y < 2; y++) put(level, t.offset(x, y, z), Blocks.SNOW_BLOCK);
            if (!wall) put(level, t.offset(x, 2, z), Blocks.SNOW_BLOCK);
        }
        put(level, t, Blocks.GRAY_CARPET);
    }

    /** Broken walls of something older. */
    private static void ruin(ServerLevel level, BlockPos t) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            if (Math.max(Math.abs(x), Math.abs(z)) != 2 || z == 2 && x == 0) continue;
            int h = Math.floorMod(x * 7 + z * 13 + t.getX(), 4);
            for (int y = 0; y < h; y++) put(level, t.offset(x, y, z), (x + y + z) % 3 == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
        }
        put(level, t, Blocks.BROWN_CARPET);
    }

    private static void fence(ServerLevel level, Culture culture, BlockPos c) {
        for (int a = -RING; a <= RING; a++) {
            boolean post = Math.floorMod(a, 3) == 0;
            for (int side = 0; side < 4; side++) {
                int x = side == 0 ? -RING : side == 1 ? RING : a, z = side == 2 ? -RING : side == 3 ? RING : a;
                if (side >= 2 && Math.abs(a) <= 1) continue; // two gates
                BlockPos g = Kit.ground(level, c.getX() + x, c.getZ() + z);
                if (g == null || Math.abs(g.getY() - c.getY()) > 6 || !level.getBlockState(g.below()).isFaceSturdy(level, g.below(), Direction.UP)) continue;
                switch (culture) {
                    case FOREST -> stack(level, g, Blocks.SPRUCE_LOG, post ? 3 : 2);
                    case DESERT -> stack(level, g, post ? Blocks.CUT_SANDSTONE : Blocks.SANDSTONE_WALL, post ? 2 : 1);
                    case SNOW -> stack(level, g, post ? Blocks.SPRUCE_LOG : Blocks.SNOW_BLOCK, post ? 3 : 1);
                    case PLAINS -> stack(level, g, post ? Blocks.STRIPPED_OAK_LOG : Blocks.OAK_FENCE, post ? 3 : 2);
                    case SEA -> stack(level, g, post ? Blocks.DARK_OAK_LOG : Blocks.DARK_OAK_FENCE, post ? 3 : 1);
                    case ASH -> stack(level, g, post ? Blocks.BASALT : Blocks.NETHER_BRICK_FENCE, post ? 3 : 2);
                    case VOID -> {
                        stack(level, g, post ? Blocks.PURPUR_PILLAR : Blocks.END_STONE_BRICK_WALL, post ? 3 : 1);
                        if (post) put(level, g.above(3), Blocks.END_ROD); // there is no day where they live
                    }
                    case WILD -> stack(level, g, post ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE_WALL, post ? 2 : 1);
                }
            }
        }
    }

    private static void stack(ServerLevel level, BlockPos p, Block b, int n) {
        for (int y = 0; y < n; y++) if (!put(level, p.above(y), b)) return;
    }

    @Nullable
    private static BlockPos tower(ServerLevel level, Culture culture, BlockPos at) {
        BlockPos g = Kit.ground(level, at.getX(), at.getZ());
        if (g == null || Math.abs(g.getY() - at.getY()) > 5) return null;
        Block leg = culture == Culture.DESERT ? Blocks.CUT_SANDSTONE : culture == Culture.WILD ? Blocks.COBBLESTONE : culture == Culture.PLAINS ? Blocks.OAK_LOG : culture == Culture.ASH ? Blocks.BASALT : culture == Culture.VOID ? Blocks.PURPUR_PILLAR : Blocks.SPRUCE_LOG;
        Block floor = culture == Culture.DESERT ? Blocks.SMOOTH_SANDSTONE : culture == Culture.PLAINS ? Blocks.OAK_PLANKS : culture == Culture.ASH ? Blocks.RED_NETHER_BRICKS : culture == Culture.VOID ? Blocks.PURPUR_BLOCK : Blocks.SPRUCE_PLANKS;
        Block rail = culture == Culture.DESERT ? Blocks.SANDSTONE_WALL : culture == Culture.PLAINS ? Blocks.OAK_FENCE : culture == Culture.ASH ? Blocks.NETHER_BRICK_FENCE : culture == Culture.VOID ? Blocks.END_STONE_BRICK_WALL : Blocks.SPRUCE_FENCE;
        int h = 6;
        for (int y = -2; y < h; y++) {
            for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) put(level, g.offset(x, y, z), leg);
            if (y >= 0) {
                put(level, g.offset(0, y, -1), leg);
                put(level, g.offset(0, y, 0), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
            }
        }
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            if (x != 0 || z != 0) put(level, g.offset(x, h, z), floor);
            if (Math.max(Math.abs(x), Math.abs(z)) == 2) put(level, g.offset(x, h + 1, z), rail);
        }
        if (culture == Culture.VOID || culture == Culture.ASH) for (int x = -2; x <= 2; x += 4) for (int z = -2; z <= 2; z += 4) put(level, g.offset(x, h + 2, z), culture == Culture.VOID ? Blocks.END_ROD : Blocks.LANTERN);
        put(level, g.offset(0, h, 0), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
        return g.offset(1, h + 1, 1);
    }
}
