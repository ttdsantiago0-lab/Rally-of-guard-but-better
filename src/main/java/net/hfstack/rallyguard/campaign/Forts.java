package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 2026-12-31: where a strong band lives. A curtain wall with a walk behind its battlements, four round towers, a gatehouse and
 * a keep with the chief's seat, in the stone of the country. The walls follow the ground. Only where the land is natural and
 * level enough; otherwise it is a camp like the others.
 */
final class Forts {
    static final int FROM = 12, R = 14;

    private Forts() {
    }

    private static int floor(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        while (level.getBlockState(new BlockPos(x, y - 1, z)).is(net.minecraft.tags.BlockTags.LOGS) || level.getBlockState(new BlockPos(x, y - 1, z)).is(net.minecraft.tags.BlockTags.LEAVES)) y--;
        return y;
    }

    /** The highest floor under the walls, or {@link Integer#MIN_VALUE} where there is no room for them. */
    static int fits(ServerLevel level, BlockPos c) {
        int low = 999, high = -999;
        for (int x = -R - 4; x <= R + 4; x += 3) for (int z = -R - 4; z <= R + 4; z += 3) {
            BlockPos q = c.offset(x, 0, z);
            if (!level.isLoaded(q)) return Integer.MIN_VALUE;
            int y = floor(level, q.getX(), q.getZ());
            if (y <= level.getMinBuildHeight() + 1) return Integer.MIN_VALUE; // the void has a very even floor
            low = Math.min(low, y);
            high = Math.max(high, y);
            for (int k = -2; k <= 8; k++) if (!Grand.natural(level.getBlockState(new BlockPos(q.getX(), y + k, q.getZ())))) return Integer.MIN_VALUE;
        }
        if (high - low > (level.dimension() == net.minecraft.world.level.Level.END ? 11 : 7) || !level.getFluidState(new BlockPos(c.getX(), low - 1, c.getZ())).isEmpty()) return Integer.MIN_VALUE;
        return high;
    }

    /** The posts of its lookouts, or null when it can't stand here. {@code c} is the middle of the yard. */
    @Nullable
    static List<BlockPos> build(ServerLevel level, Culture culture, BlockPos c) {
        int high = fits(level, c);
        if (high == Integer.MIN_VALUE) return null;
        Stone s = Stone.of(culture);
        int base = c.getY(), top = Math.max(base, high - 1) + 5; // the walk on the wall
        List<BlockPos> posts = new ArrayList<>();
        for (int x = -R - 1; x <= R + 1; x++) for (int z = -R - 1; z <= R + 1; z++) { // trees out of the yard
            for (int y = 0; y < 16; y++) {
                BlockPos q = c.offset(x, y, z);
                BlockState was = level.getBlockState(q);
                if (was.is(net.minecraft.tags.BlockTags.LOGS) || was.is(net.minecraft.tags.BlockTags.LEAVES)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        for (int a = -R; a <= R; a++) for (int side = 0; side < 4; side++) { // the wall: two thick, battlements outside, a walk inside
            boolean gate = side == 2 && Math.abs(a) <= 1;
            for (int in = 0; in <= 2; in++) {
                int out = R - in, x = side == 0 ? out : side == 1 ? -out : a, z = side == 2 ? out : side == 3 ? -out : a;
                int g = floor(level, c.getX() + x, c.getZ() + z);
                if (in < 2) for (int y = g - 2; y < top; y++) {
                    if (gate && y >= g && y < g + 4) {
                        level.setBlock(at(c, x, y, z), (in == 1 && y == g + 3 ? Blocks.IRON_BARS : Blocks.AIR).defaultBlockState(), 2);
                        continue;
                    }
                    level.setBlock(at(c, x, y, z), (y == g || y == top - 2 ? s.wall2() : s.wall(x, y, z)).defaultBlockState(), 2);
                }
                level.setBlock(at(c, x, top, z), (in == 0 ? s.wall() : in == 1 ? s.floor() : s.wood()).defaultBlockState(), 2);
                if (in == 0) level.setBlock(at(c, x, top + 1, z), (Math.floorMod(a, 2) == 0 ? s.wall() : Blocks.AIR).defaultBlockState(), 2);
                if (in == 0 && culture == Culture.VOID && Math.floorMod(a, 6) == 0) level.setBlock(at(c, x, top + 2, z), Blocks.END_ROD.defaultBlockState(), 2); // no day there
                if (in == 2 && Math.floorMod(a, 4) == 0 && Math.abs(a) < R - 3 && !(side == 2 && a == 0)) for (int y = g; y < top; y++) level.setBlock(at(c, x, y, z), s.log().defaultBlockState(), 2); // posts under the walk
            }
        }
        for (int i = 0; i < 4; i++) { // the towers
            int tx = (i % 2 == 0 ? 1 : -1) * R, tz = (i < 2 ? 1 : -1) * R;
            int g = floor(level, c.getX() + tx, c.getZ() + tz) - 3;
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double r = Math.sqrt(x * x + z * z);
                if (r > 4.3D) continue;
                boolean shell = r > 2.6D && r <= 3.6D;
                for (int y = Math.min(g, base - 3); y <= top + 5; y++) {
                    if (r > 3.6D && y < top + 4) continue;
                    BlockState b;
                    if (y == top + 4) b = (r > 3.6D ? Stone.slab(s.trimSlab(), true) : s.wood().defaultBlockState());
                    else if (y == top + 5) b = r > 3.0D ? (Math.floorMod(x + z, 2) == 0 ? s.trim() : Blocks.AIR).defaultBlockState() : Blocks.AIR.defaultBlockState();
                    else if (shell) b = (y == top + 1 || y == top + 2) && (x == 0 || z == 0) ? Blocks.AIR.defaultBlockState() : s.wall(x, y, z).defaultBlockState();
                    else b = (y < base ? s.wall() : y == top ? s.wood() : Blocks.AIR).defaultBlockState();
                    level.setBlock(at(c, tx + x, y, tz + z), b, 2);
                }
            }
            if (culture == Culture.VOID) for (int x = -4; x <= 4; x += 8) for (int z = -1; z <= 1; z++) if (!level.getBlockState(at(c, tx + x, top + 5, tz + z)).isAir()) level.setBlock(at(c, tx + x, top + 6, tz + z), Blocks.END_ROD.defaultBlockState(), 2);
            for (int y = top + 1; y <= top + 4; y++) level.setBlock(at(c, tx, y, tz - 2), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH), 2);
            level.setBlock(at(c, tx, top + 3, tz), s.light().defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
            posts.add(at(c, tx, top + 5, tz));
        }
        for (int side = -1; side <= 1; side += 2) { // stairs up to the walk beside the gate, and its fires
            for (int k = 0; k < 14; k++) {
                int x = side * (3 + k), z = R - 3, g = floor(level, c.getX() + x, c.getZ() + z), y = g + k;
                if (y > top) break;
                level.setBlock(at(c, x, y, z), Stone.stair(s.woodStairs(), side > 0 ? Direction.EAST : Direction.WEST, false), 2);
                for (int d = g; d < y; d++) level.setBlock(at(c, x, d, z), (d == y - 1 ? s.wood() : k % 3 == 0 ? s.log() : Blocks.AIR).defaultBlockState(), 2);
                for (int d = 1; d <= 2; d++) level.setBlock(at(c, x, y + d, z), Blocks.AIR.defaultBlockState(), 2);
            }
            int g = floor(level, c.getX() + side * 3, c.getZ() + R + 1);
            level.setBlock(at(c, side * 2, g + 2, R + 1), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH), 2);
            level.setBlock(at(c, side * 3, top - 1, R + 1), banner(culture).defaultBlockState().setValue(WallBannerBlock.FACING, Direction.SOUTH), 2);
            posts.add(at(c, side * 3, top + 1, R - 1));
        }
        keep(level, s, culture, c, base);
        // fences and bars join up
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-R, -2, -R), c.offset(R, 14, R))) {
            BlockState b = level.getBlockState(q);
            if (!(b.getBlock() instanceof net.minecraft.world.level.block.CrossCollisionBlock)) continue;
            BlockState then = Block.updateFromNeighbourShapes(b, level, q);
            if (then != b && !then.isAir()) level.setBlock(q.immutable(), then, 2);
        }
        return posts;
    }

    static Block banner(Culture c) {
        return switch (c) {
            case FOREST -> Blocks.GREEN_WALL_BANNER;
            case DESERT -> Blocks.ORANGE_WALL_BANNER;
            case SNOW -> Blocks.LIGHT_BLUE_WALL_BANNER;
            case PLAINS -> Blocks.RED_WALL_BANNER;
            case WILD -> Blocks.PURPLE_WALL_BANNER;
            case SEA -> Blocks.BLACK_WALL_BANNER;
            case ASH -> Blocks.RED_WALL_BANNER;
            case VOID -> Blocks.MAGENTA_WALL_BANNER;
        };
    }

    private static BlockPos at(BlockPos c, int x, int y, int z) {
        return new BlockPos(c.getX() + x, y, c.getZ() + z);
    }

    /** Against the north wall: a hall with a high seat, a loft and a stepped roof. */
    private static void keep(ServerLevel level, Stone s, Culture culture, BlockPos c, int y0) {
        int cz = -7;
        for (int x = -5; x <= 5; x++) for (int z = -4; z <= 4; z++) {
            boolean shell = Math.abs(x) == 5 || Math.abs(z) == 4, corner = Math.abs(x) == 5 && Math.abs(z) == 4;
            for (int y = -3; y <= 9; y++) {
                BlockState b;
                if (y < 0) b = (y == -1 && !shell ? s.wood() : s.wall()).defaultBlockState();
                else if (corner) b = s.column().defaultBlockState();
                else if (shell) {
                    boolean door = z == 4 && Math.abs(x) <= 1 && y <= 2, window = (y == 2 || y == 3 || y == 6) && (Math.abs(x) == 5 && Math.abs(z) == 2 || z == 4 && Math.abs(x) == 3);
                    b = door ? Blocks.AIR.defaultBlockState() : window ? s.glass().defaultBlockState() : (y == 0 || y == 4 ? s.trim() : y > 4 ? s.wood() : s.wall(x, y, z)).defaultBlockState();
                } else b = (y == 8 ? s.wood() : Blocks.AIR).defaultBlockState();
                if (y == 9 && !shell) b = Blocks.AIR.defaultBlockState();
                level.setBlock(at(c, x, y0 + y, cz + z), b, 2);
            }
        }
        for (int k = 0; k <= 5; k++) for (int x = -6; x <= 6; x++) for (int side = -1; side <= 1; side += 2) { // the roof
            int z = side * (5 - k);
            level.setBlock(at(c, x, y0 + 9 + k, cz + z), k == 5 ? Stone.slab(s.woodSlab(), false) : Stone.stair(s.woodStairs(), side > 0 ? Direction.NORTH : Direction.SOUTH, false), 2);
            if (Math.abs(x) == 5) for (int in = 5 - k - 1; in >= 0; in--) for (int m = -1; m <= 1; m += 2) level.setBlock(at(c, x, y0 + 9 + k, cz + m * in), s.wood().defaultBlockState(), 2);
        }
        for (int x = -1; x <= 1; x++) for (int z = -2; z <= 4; z++) level.setBlock(at(c, x, y0, cz + z), (x == 0 ? Blocks.RED_CARPET : Blocks.BLACK_CARPET).defaultBlockState(), 2);
        level.setBlock(at(c, 0, y0, cz - 3), Stone.stair(s.woodStairs(), Direction.NORTH, false), 2);
        for (int side = -1; side <= 1; side += 2) {
            level.setBlock(at(c, side, y0, cz - 3), s.log().defaultBlockState(), 2);
            level.setBlock(at(c, side, y0 + 1, cz - 3), s.light().defaultBlockState(), 2);
            level.setBlock(at(c, side * 2, y0 + 3, cz - 3), banner(culture).defaultBlockState().setValue(WallBannerBlock.FACING, Direction.SOUTH), 2);
            level.setBlock(at(c, side * 4, y0, cz - 3), Blocks.BARREL.defaultBlockState(), 2);
            level.setBlock(at(c, side * 4, y0, cz + 2), Blocks.HAY_BLOCK.defaultBlockState(), 2);
            level.setBlock(at(c, side * 3, y0 + 7, cz), s.light().defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
        }
        BlockPos box = at(c, 4, y0, cz);
        level.setBlock(box, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 2);
        if (level.getBlockEntity(box) instanceof Container chest) {
            var r = level.random;
            chest.setItem(4, new ItemStack(ModItems.TRIBUTE.get(), 7));
            chest.setItem(5, new ItemStack(ModItems.TRIBUTE.get(), 1 + r.nextInt(7)));
            chest.setItem(11, new ItemStack(Items.EMERALD, 16 + r.nextInt(24)));
            chest.setItem(13, new ItemStack(Items.DIAMOND, 2 + r.nextInt(4)));
            chest.setItem(15, new ItemStack(Items.GOLDEN_APPLE, 2 + r.nextInt(3)));
            chest.setItem(22, new ItemStack(ModItems.MINE.get(), 2 + r.nextInt(4)));
        }
    }
}
