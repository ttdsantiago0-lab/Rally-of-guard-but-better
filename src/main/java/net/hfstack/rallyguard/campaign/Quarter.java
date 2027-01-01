package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.campaign.Hamlet.Frame;
import net.hfstack.rallyguard.campaign.Hamlet.House;
import net.hfstack.rallyguard.faction.Culture;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * 2027-01-01 (David: villages one can add modules to, each unlike the next): what makes a village more than a handful of
 * cottages. A house of two floors, a barracks with eight beds, a chapel with its bell tower, a watchtower, a row of stalls, a
 * fountain and a kitchen garden. Everything looks north and the frame turns it; the place it stands on decides its details.
 */
final class Quarter {
    private Quarter() {
    }

    static void draw(Grand.Plan p, Stone s, Culture c, int ox, int oz, Direction front, House kind, long seed) {
        Frame f = new Frame(p, ox, oz, Hamlet.turn(front));
        RandomSource r = RandomSource.create(seed * 31L + 13L);
        for (int x = -kind.rx; x <= kind.rx; x++) for (int z = -kind.rz; z <= kind.rz; z++) for (int y = 0; y <= (kind == House.CAPILLA ? 19 : kind == House.CASONA ? 15 : kind == House.TORRE ? 14 : 10); y++) f.set(x, y, z, Blocks.AIR);
        switch (kind) {
            case CASONA -> manor(f, s, c, r);
            case CUARTEL -> barracks(f, s, c, r);
            case CAPILLA -> chapel(f, s, c, r);
            case TORRE -> tower(f, s, r);
            case PUESTOS -> stalls(f, s, r);
            case FUENTE -> {
                for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (x * x + z * z <= 18) f.set(x, -1, z, x * x + z * z > 12 ? s.trim() : Math.floorMod(x + z, 2) == 0 ? s.floor() : s.floor2());
                fountain(f, s);
            }
            case HUERTO -> garden(f, s, r);
            default -> {
            }
        }
    }

    // ==== A body: floors of four, timber over stone, and a roof ====

    /** Walls from -hx to hx and -hz to hz; the door in the middle of the north side. Returns where the roof starts. */
    private static int body(Frame f, Stone s, int hx, int hz, int floors, boolean flat, RandomSource r) {
        Block fill = flat ? s.wall2() : r.nextInt(3) == 0 ? s.wood() : s.trim();
        for (int k = 0; k < floors; k++) for (int x = -hx; x <= hx; x++) for (int z = -hz; z <= hz; z++) {
            int y0 = k * 4;
            boolean ex = Math.abs(x) == hx, ez = Math.abs(z) == hz;
            f.set(x, y0 - 1, z, ex || ez ? k == 0 ? s.trim() : s.log() : s.wood());
            if (!ex && !ez) continue;
            int along = ex ? z + hz : x + hx;
            boolean post = ex && ez || k > 0 && along % 3 == 0;
            for (int y = 0; y < 3; y++) {
                boolean pane = !post && along % 3 != 0 && y == 1 && (k > 0 || along % 3 == 1);
                f.set(x, y0 + y, z, post ? s.log() : pane ? s.glass() : k == 0 ? s.wall(x, y, z) : fill);
            }
            f.set(x, y0 + 3, z, s.log());
        }
        int top = floors * 4;
        for (int x = -hx; x <= hx; x++) for (int z = -hz; z <= hz; z++) f.set(x, top - 1, z, Math.abs(x) == hx || Math.abs(z) == hz ? s.log() : s.wood());
        f.set(0, 0, -hz, Hamlet.door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        f.set(0, 1, -hz, Hamlet.door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        for (int x = -1; x <= 1; x += 2) {
            f.set(x, 1, -hz, s.wall());
            f.set(x, 1, -hz - 1, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
        }
        for (int k = 0; k < floors; k++) f.set(0, k * 4 + 2, 0, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        return top;
    }

    /** A gable whose ridge runs from front to back, a step beyond the walls; in the desert, a terrace. */
    private static void roof(Frame f, Stone s, int hx, int z0, int z1, int top, boolean flat, Block fill, RandomSource r) {
        if (flat) {
            for (int x = -hx; x <= hx; x++) for (int z = z0; z <= z1; z++) if (Math.abs(x) == hx || z == z0 || z == z1) f.set(x, top, z, (x + z) % 2 == 0 ? s.trim().defaultBlockState() : Stone.slab(s.trimSlab(), false));
            return;
        }
        boolean tiled = r.nextInt(3) == 0;
        Block step = tiled ? s.trimStairs() : s.woodStairs(), full = tiled ? s.trim() : s.wood(), cap = tiled ? s.trimSlab() : s.woodSlab();
        for (int z = z0 - 1; z <= z1 + 1; z++) for (int x = -hx - 1; x <= hx + 1; x++) {
            int w = Math.abs(x), y = top + hx - w;
            if (w == 0) {
                f.set(0, y, z, full);
                f.set(0, y + 1, z, Stone.slab(cap, false));
            } else f.set(x, y, z, Stone.stair(step, x < 0 ? Direction.EAST : Direction.WEST, false));
            if (z == z0 || z == z1) for (int k = top; k < y; k++) f.set(x, k, z, k == top + 1 && w <= 1 && hx >= 3 ? s.glass() : w % 3 == 0 ? s.log() : fill);
        }
    }

    private static void chimney(Frame f, int x, int z, int to) {
        for (int y = 0; y <= to; y++) f.set(x, y, z, Blocks.BRICKS);
        f.set(x, to + 1, z, Blocks.CAMPFIRE);
    }

    private static void ladder(Frame f, int x, int z, int from, int to) {
        for (int y = from; y <= to; y++) f.set(x, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
    }

    private static Block carpet(Stone s) {
        return s.cloth() == Blocks.RED_WOOL ? Blocks.RED_CARPET : s.cloth() == Blocks.GREEN_WOOL ? Blocks.GREEN_CARPET : s.cloth() == Blocks.CYAN_WOOL ? Blocks.CYAN_CARPET : Blocks.WHITE_CARPET;
    }

    // ==== Each one ====

    private static void manor(Frame f, Stone s, Culture c, RandomSource r) {
        boolean flat = c == Culture.DESERT;
        int top = body(f, s, 4, 4, 2, flat, r);
        roof(f, s, 4, -4, 4, top, flat, s.trim(), r);
        int side = r.nextBoolean() ? 1 : -1;
        if (!flat) chimney(f, 3 * side, 1, top + 3);
        ladder(f, -3 * side, 3, 0, 4);
        for (int x = -3; x <= 3; x += 2) if (x != -3 * side) Hamlet.bed(f, x, 4, 1, c);
        f.set(3 * side, 0, 0, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, side > 0 ? Direction.WEST : Direction.EAST));
        f.set(3 * side, 0, 2, Blocks.BARREL);
        f.set(0, 0, 2, s.fence());
        f.set(0, 1, 2, carpet(s));
        for (int x = -1; x <= 1; x += 2) f.set(x, 0, 2, Stone.stair(s.woodStairs(), x < 0 ? Direction.WEST : Direction.EAST, false));
        f.set(-3 * side, 0, -3, Blocks.CRAFTING_TABLE);
        f.set(2 * side, 4, -3, Blocks.BOOKSHELF);
        f.set(3 * side, 4, -3, Blocks.BOOKSHELF);
        // a balcony over the door
        for (int x = -2; x <= 2; x++) {
            f.set(x, 3, -5, Stone.slab(s.woodSlab(), true));
            f.set(x, 4, -5, s.fence());
        }
        f.set(0, 4, -4, Blocks.AIR);
        f.set(0, 5, -4, Blocks.AIR);
        for (int x = -4; x <= 4; x++) if (Math.abs(x) >= 2 && r.nextInt(3) > 0) f.set(x, 0, -5, (r.nextBoolean() ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
    }

    private static void barracks(Frame f, Stone s, Culture c, RandomSource r) {
        boolean flat = c == Culture.DESERT;
        int top = body(f, s, 4, 6, 1, flat, r);
        roof(f, s, 4, -6, 6, top, flat, s.wall2(), r);
        if (!flat) chimney(f, 3, -5, top + 2);
        for (int z = -3; z <= 3; z += 2) for (int x = -1; x <= 1; x += 2) bunk(f, x, z, c);
        for (int z = -6; z <= 5; z++) if (z > -6) f.set(0, 0, z, carpet(s));
        f.set(-3, 0, 5, Blocks.BARREL);
        f.set(3, 0, 5, Blocks.BARREL);
        f.set(-2, 0, 5, Blocks.BARREL);
        f.set(2, 0, 5, Blocks.GRINDSTONE);
        f.set(-3, 0, -5, Blocks.FLETCHING_TABLE);
        f.set(-2, 0, -5, Blocks.SMITHING_TABLE);
        for (int x = -3; x <= 3; x += 6) { // the colours at the door, and something to shoot at
            f.set(x, 0, -7, s.fence());
            f.set(x, 1, -7, s.fence());
            f.set(x, 2, -7, s.cloth());
        }
        f.set(4 + 1, 0, 0, Blocks.TARGET);
        f.set(4 + 1, 0, 2, Blocks.HAY_BLOCK);
        f.set(4 + 1, 1, 2, Blocks.TARGET);
    }

    /** Across the aisle: the feet to it, the head to the wall. */
    private static void bunk(Frame f, int side, int z, Culture c) {
        BlockState b = Hamlet.bedOf(c).defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, side < 0 ? Direction.WEST : Direction.EAST);
        f.set(2 * side, 0, z, b.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
        f.set(3 * side, 0, z, b.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
    }

    private static void chapel(Frame f, Stone s, Culture c, RandomSource r) {
        // the nave, from the door to the altar
        for (int x = -3; x <= 3; x++) for (int z = -7; z <= 7; z++) {
            boolean ex = Math.abs(x) == 3, ez = z == -7 || z == 7;
            f.set(x, -1, z, ex || ez ? s.trim() : x == 0 ? s.floor2() : s.floor());
            if (!ex && !ez) continue;
            boolean post = ex && Math.floorMod(z, 3) == 1 || ex && ez;
            for (int y = 0; y < 5; y++) f.set(x, y, z, post ? s.column() : ex && y >= 1 && y <= 3 && Math.floorMod(z, 3) == 2 ? s.glass() : s.wall(x, y, z));
        }
        boolean flat = c == Culture.DESERT;
        if (flat) for (int x = -3; x <= 3; x++) for (int z = -7; z <= 7; z++) f.set(x, 5, z, s.wall2());
        roof(f, s, 3, -2, 7, flat ? 6 : 5, flat, s.wall2(), r);
        // the tower over the door
        for (int x = -3; x <= 3; x++) for (int z = -7; z <= -3; z++) {
            if (Math.abs(x) == 3) continue;
            boolean edge = Math.abs(x) == 2 || z == -7 || z == -3, corner = Math.abs(x) == 2 && (z == -7 || z == -3);
            for (int y = 5; y <= 12; y++) {
                if (y == 9) f.set(x, y, z, s.wood());
                else if (edge) f.set(x, y, z, corner ? s.column() : y >= 10 && y <= 11 ? y == 10 ? s.fence() : Blocks.AIR : y == 7 && (x == 0 || z == -5) ? s.glass() : s.wall(x, y, z));
            }
            for (int k = 0; k <= 2; k++) {
                int w = Math.max(Math.abs(x), Math.abs(z + 5));
                if (w == 2 - k) f.set(x, 13 + k * 2, z, s.wood());
                if (w == 2 - k) f.set(x, 14 + k * 2, z, s.wood());
            }
        }
        f.set(0, 19, -5, s.fence());
        f.set(0, 12, -5, s.wood());
        f.set(0, 11, -5, Blocks.BELL.defaultBlockState().setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT, net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
        ladder(f, 1, -4, 0, 9);
        f.set(0, 0, -7, Hamlet.door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        f.set(0, 1, -7, Hamlet.door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        for (int y = 3; y <= 4; y++) f.set(0, y, -7, s.glass());
        for (int x = -1; x <= 1; x += 2) f.set(x, 1, -8, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
        for (int z = -1; z <= 3; z += 2) for (int x = -2; x <= 2; x++) if (x != 0) f.set(x, 0, z, Stone.stair(s.woodStairs(), Direction.NORTH, false));
        for (int z = -2; z <= 6; z++) f.set(0, 0, z, carpet(s));
        for (int x = -1; x <= 1; x++) f.set(x, 0, 6, s.trim());
        f.set(0, 1, 6, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        for (int x = -1; x <= 1; x += 2) f.set(x, 1, 6, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 3).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        f.set(-2, 0, 6, Blocks.BREWING_STAND);
        f.set(0, 4, 2, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        f.set(0, 5, 2, s.wood());
    }

    private static void tower(Frame f, Stone s, RandomSource r) {
        int h = 8 + r.nextInt(3);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            boolean edge = Math.abs(x) == 2 || Math.abs(z) == 2, corner = Math.abs(x) == 2 && Math.abs(z) == 2;
            f.set(x, -1, z, s.trim());
            f.set(x, h, z, s.wood());
            if (edge) for (int y = 0; y < h; y++) f.set(x, y, z, corner ? s.log() : y % 4 == 2 && (x == 0 || z == 0) ? Blocks.AIR : s.wall(x, y, z));
        }
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.max(Math.abs(x), Math.abs(z)) == 3) {
            f.set(x, h, z, Stone.slab(s.trimSlab(), true));
            f.set(x, h + 1, z, Math.floorMod(x + z, 2) == 0 ? s.wall() : Blocks.AIR);
        }
        f.set(0, 0, -2, Hamlet.door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        f.set(0, 1, -2, Hamlet.door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        f.set(0, 2, -2, s.wall());
        ladder(f, 0, 1, 0, h);
        f.set(0, h - 1, 2, s.wall());
        f.set(0, h - 2, 2, s.wall());
        f.set(-1, 0, 1, Blocks.BARREL);
        f.set(1, 3, 0, s.light());
        f.set(1, 2, 0, Stone.slab(s.woodSlab(), true));
        for (int x = -2; x <= 2; x += 4) { // a roof on two posts, and a fire to see by
            f.set(x, h + 1, 2, s.fence());
            f.set(x, h + 2, 2, s.fence());
            f.set(x, h + 3, 2, s.light());
        }
    }

    private static void stalls(Frame f, Stone s, RandomSource r) {
        for (int x = -6; x <= 6; x++) for (int z = -3; z <= 3; z++) f.set(x, -1, z, Math.floorMod(x * 5 + z * 3, 4) == 0 ? s.wall2() : Blocks.DIRT_PATH);
        Block[][] goods = {{Blocks.PUMPKIN, Blocks.MELON, Blocks.HAY_BLOCK}, {Blocks.BARREL, Blocks.SMOKER, Blocks.CAKE}, {Blocks.LOOM, s.cloth(), s.cloth2()}, {Blocks.FLOWER_POT, Blocks.POTTED_POPPY, Blocks.POTTED_DANDELION}, {Blocks.CARTOGRAPHY_TABLE, Blocks.BOOKSHELF, Blocks.LANTERN}};
        int first = r.nextInt(goods.length);
        for (int i = -1; i <= 1; i++) {
            int cx = i * 4;
            Block a = i == 0 ? s.cloth2() : s.cloth();
            for (int x = -1; x <= 1; x += 2) {
                for (int y = 0; y < 3; y++) f.set(cx + x, y, 2, s.fence());
                for (int y = 0; y < 2; y++) f.set(cx + x, y, 0, s.fence());
            }
            for (int x = -1; x <= 1; x++) {
                f.set(cx + x, 3, 2, x == 0 ? Blocks.WHITE_WOOL : a);
                f.set(cx + x, 3, 1, x == 0 ? Blocks.WHITE_WOOL : a);
                f.set(cx + x, 2, 0, x == 0 ? Blocks.WHITE_WOOL : a);
                f.set(cx + x, 2, -1, x == 0 ? Blocks.WHITE_WOOL.defaultBlockState() : a.defaultBlockState());
            }
            f.set(cx, 0, 0, Stone.slab(s.woodSlab(), true));
            Block[] g = goods[Math.floorMod(first + i, goods.length)];
            f.set(cx, 1, 0, g[2] == Blocks.HAY_BLOCK || g[2] == s.cloth2() ? Blocks.FLOWER_POT : g[2]);
            f.set(cx - 1, 0, 1, g[0] == Blocks.FLOWER_POT ? Blocks.COMPOSTER : g[0]);
            f.set(cx + 1, 0, 1, g[1] == Blocks.POTTED_POPPY ? Blocks.MOSS_BLOCK : g[1]);
            f.set(cx, 2, 1, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        }
    }

    static void fountain(Frame f, Stone s) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            int w = Math.max(Math.abs(x), Math.abs(z));
            boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
            f.set(x, -2, z, s.dark());
            f.set(x, -1, z, w == 2 ? s.trim() : s.dark());
            f.set(x, 0, z, w == 2 ? corner ? s.trim().defaultBlockState() : Stone.slab(s.trimSlab(), false) : w == 1 ? Blocks.WATER.defaultBlockState() : s.column().defaultBlockState());
        }
        f.set(0, 1, 0, s.column());
        f.set(0, 2, 0, s.column());
        for (Direction d : Direction.Plane.HORIZONTAL) f.set(d.getStepX(), 2, d.getStepZ(), Stone.stair(s.trimStairs(), d.getOpposite(), true));
        f.set(0, 3, 0, s.trim());
        f.set(0, 4, 0, s.light());
    }

    /** An old tree with a bench round it. */
    static void tree(Frame f, Stone s, RandomSource r) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            int w = Math.max(Math.abs(x), Math.abs(z));
            f.set(x, -1, z, w == 2 ? s.trim() : Blocks.GRASS_BLOCK);
            if (w == 2) f.set(x, 0, z, Math.abs(x) == Math.abs(z) ? s.trim().defaultBlockState() : Stone.slab(s.trimSlab(), false));
        }
        Block log = s.wood() == Blocks.ACACIA_PLANKS ? Blocks.ACACIA_LOG : s.wood() == Blocks.SPRUCE_PLANKS ? Blocks.SPRUCE_LOG : Blocks.OAK_LOG, leaf = log == Blocks.ACACIA_LOG ? Blocks.ACACIA_LEAVES : log == Blocks.SPRUCE_LOG ? Blocks.SPRUCE_LEAVES : Blocks.OAK_LEAVES;
        int h = 6 + r.nextInt(2);
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int y = h - 2; y <= h + 3; y++) {
            double d = Math.sqrt(x * x + z * z + (y - h) * (y - h) * 2.2D);
            if (d < 4.1D - r.nextDouble() * 0.8D) f.set(x, y, z, leaf.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }
        for (int y = 0; y <= h; y++) f.set(0, y, 0, log);
        f.set(1, 0, 0, log);
        f.set(0, 0, 1, log);
        for (int[] q : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) f.set(q[0], h - 3, q[1], s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    private static void garden(Frame f, Stone s, RandomSource r) {
        Block[] crops = {Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES};
        int first = r.nextInt(3);
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
            boolean edge = Math.abs(x) == 5 || Math.abs(z) == 5;
            f.set(x, -2, z, Blocks.DIRT);
            if (edge) {
                f.set(x, -1, z, s.trim());
                f.set(x, 0, z, z == -5 && x == 0 ? Blocks.AIR : Math.abs(x) == 5 && Math.abs(z) == 5 ? s.log() : s.fence());
                if (Math.abs(x) == 5 && Math.abs(z) == 5) f.set(x, 1, z, s.light());
                continue;
            }
            if (x == 0) f.set(x, -1, z, z % 3 == 0 ? s.wall2() : Blocks.DIRT_PATH);
            else if (z == 0) f.set(x, -1, z, Blocks.WATER);
            else {
                f.set(x, -1, z, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
                f.set(x, 0, z, crops[(first + (x > 0 ? 1 : 0) + (z > 0 ? 1 : 0)) % 3].defaultBlockState().setValue(CropBlock.AGE, 2 + r.nextInt(6)));
            }
        }
        f.set(0, -1, 0, s.trim());
        f.set(0, 0, 4, Blocks.COMPOSTER);
        // something for the crows to look at
        f.set(0, 0, 0, s.fence());
        f.set(0, 1, 0, Blocks.HAY_BLOCK);
        f.set(0, 2, 0, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
    }
}
