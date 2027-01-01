package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.campaign.Grand.Plan;
import net.hfstack.rallyguard.faction.Culture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.UUID;

/**
 * 2026-12-31 (David: villages that can be planned): a hamlet drawn whole - a square with a well and a bell, two streets, seven houses
 * each with its trade, two fields and lamps - or one house at a time, to make it grow. In the stone, wood and cloth of the
 * country. Settlers come with it; from then on it is a village like any other, that breeds, trades and can be walled.
 */
final class Hamlet {
    static final int REACH = 27;

    /** Those of two floors or more, and the open ones, are drawn by {@link Quarter}. */
    enum House {
        CASA(4, 4, 2), HERRERIA(4, 4, 1), TABERNA(4, 4, 1), BIBLIOTECA(4, 4, 1), GRANJA(4, 4, 1), ESTABLO(4, 4, 0), TALLER(4, 4, 1),
        CASONA(5, 5, 4), CUARTEL(5, 7, 0), CAPILLA(4, 8, 1), TORRE(3, 3, 0), PUESTOS(6, 3, 1), FUENTE(4, 4, 0), HUERTO(5, 5, 0);

        final int rx, rz, people;

        House(int rx, int rz, int people) {
            this.rx = rx;
            this.rz = rz;
            this.people = people;
        }

        /** What it costs beside a plain house. */
        int times() {
            return this == CASONA || this == CUARTEL ? 2 : this == CAPILLA ? 3 : 1;
        }
    }

    /** Draws as if everything looked north, and turns it. */
    record Frame(Plan p, int ox, int oz, Rotation turn) {
        void set(int x, int y, int z, BlockState s) {
            BlockPos q = new BlockPos(x, 0, z).rotate(turn);
            p.set(ox + q.getX(), y, oz + q.getZ(), s.rotate(turn));
        }

        void set(int x, int y, int z, Block b) {
            set(x, y, z, b.defaultBlockState());
        }
    }

    private Hamlet() {
    }

    static Rotation turn(Direction front) {
        return switch (front) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    static Plan house(Culture c, House kind, Direction front) {
        return house(c, kind, front, 0L);
    }

    /** {@code seed}: where it stands. No two alike, and the same one always there. */
    static Plan house(Culture c, House kind, Direction front, long seed) {
        Plan p = new Plan();
        p.reach = Math.max(kind.rx, kind.rz) + 2;
        if (kind.ordinal() >= House.CASONA.ordinal()) Quarter.draw(p, Stone.of(c), c, 0, 0, front, kind, seed);
        else house(p, Stone.of(c), c, 0, 0, front, kind, seed);
        return p;
    }

    static Block door(Stone s) {
        return s.wood() == Blocks.ACACIA_PLANKS ? Blocks.ACACIA_DOOR : s.wood() == Blocks.SPRUCE_PLANKS ? Blocks.SPRUCE_DOOR : Blocks.DARK_OAK_DOOR;
    }

    /** Nine by nine with its eaves: walls from -3 to 3, the door to the north. */
    private static void house(Plan p, Stone s, Culture c, int ox, int oz, Direction front, House kind, long seed) {
        net.minecraft.util.RandomSource rnd = net.minecraft.util.RandomSource.create(seed * 31L + 7L);
        int up = seed == 0L ? 0 : rnd.nextInt(2), look = seed == 0L ? 0 : rnd.nextInt(3), side = seed != 0L && rnd.nextBoolean() ? -1 : 1;
        Block tiles = seed != 0L && rnd.nextInt(3) == 0 ? s.trimStairs() : s.woodStairs(), ridge = tiles == s.woodStairs() ? s.wood() : s.trim(), cap = tiles == s.woodStairs() ? s.woodSlab() : s.trimSlab();
        Frame f = new Frame(p, ox, oz, turn(front));
        boolean flat = c == Culture.DESERT, open = kind == House.ESTABLO || kind == House.HERRERIA;
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int y = 0; y <= 10; y++) f.set(x, y, z, Blocks.AIR);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            f.set(x, -1, z, kind == House.ESTABLO ? Blocks.COARSE_DIRT : Math.abs(x) == 3 || Math.abs(z) == 3 ? s.trim() : s.wood());
            boolean edge = Math.abs(x) == 3 || Math.abs(z) == 3, corner = Math.abs(x) == 3 && Math.abs(z) == 3;
            for (int y = 0; y <= 3 + up; y++) {
                if (corner) f.set(x, y, z, s.log());
                else if (edge && !(open && z == -3 && y < 3)) f.set(x, y, z, y == 0 ? s.wall(x, y, z) : y == 3 + up ? s.log().defaultBlockState().setValue(BlockStateProperties.AXIS, Math.abs(x) == 3 ? Direction.Axis.Z : Direction.Axis.X).getBlock() : flat ? look == 1 ? s.wall2() : s.wall(x, y, z) : look == 1 ? s.trim() : look == 2 ? s.wall(x, y, z) : (x + z) % 2 == 0 || kind == House.CASA ? s.wood() : s.wall(x, y, z));
            }
        }
        // windows, with a box of something green under those of the front
        for (int z = -1; z <= 1; z += 2) for (int x = -3; x <= 3; x += 6) for (int y = 1; y <= 2; y++) f.set(x, y, z, y == 2 && kind != House.CASA ? s.wood() : s.glass());
        f.set(0, 1, 3, s.glass());
        f.set(0, 2, 3, s.glass());
        if (!open) {
            for (int x = -2; x <= 2; x += 4) {
                f.set(x, 1, -3, s.glass());
                f.set(x, 0, -4, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            }
            f.set(0, 0, -3, door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            f.set(0, 1, -3, door(s).defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
            f.set(0, 2, -3, s.wood());
        } else for (int x = -2; x <= 2; x++) if (x != 0) f.set(x, 0, -3, kind == House.ESTABLO ? s.fence() : s.wall());
        f.set(1, 2, -4, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
        f.set(-1, 2, -4, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
        f.set(1, 2, -3, s.wood());
        f.set(-1, 2, -3, s.wood());
        // the roof: a gable from side to side, or a terrace with its awning in the desert
        if (flat) {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                f.set(x, 4 + up, z, s.wall2());
                if (Math.abs(x) == 3 || Math.abs(z) == 3) f.set(x, 5 + up, z, (x + z) % 2 == 0 ? s.trim().defaultBlockState() : Stone.slab(s.trimSlab(), false));
                if (x >= -2 && x <= 0 && z >= 0 && z <= 2) f.set(x, 7 + up, z, (x + z) % 2 == 0 ? s.cloth() : s.cloth2());
            }
            for (int x : new int[]{-2, 0}) for (int z : new int[]{0, 2}) for (int y = 5; y <= 6; y++) f.set(x, y + up, z, s.fence());
        } else {
            for (int z = -4; z <= 4; z++) for (int x = -4; x <= 4; x++) {
                int w = Math.abs(x), y = 7 + up - w;
                if (w == 0) f.set(0, 8 + up, z, Stone.slab(cap, false));
                f.set(x, y, z, w == 0 ? ridge.defaultBlockState() : Stone.stair(tiles, x < 0 ? Direction.EAST : Direction.WEST, false));
                if (Math.abs(z) == 3) for (int k = 4 + up; k < y; k++) f.set(x, k, z, k == 5 + up && w == 0 ? s.glass() : s.wall(x, k, z));
                if (Math.abs(z) == 4 && w == 4) f.set(x, 3 + up, z, Stone.stair(tiles, x < 0 ? Direction.EAST : Direction.WEST, true));
            }
            f.set(2 * side, 8 + up, 1, Blocks.BRICKS);
            f.set(2 * side, 7 + up, 1, Blocks.BRICKS);
            f.set(2 * side, 9 + up, 1, Blocks.CAMPFIRE);
            f.set(2 * side, 6 + up, 1, Blocks.BRICKS);
        }
        f.set(0, 3 + up, 0, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        if (!flat) f.set(0, 4 + up, 0, s.wood());
        switch (kind) {
            case CASA -> {
                for (int x = -2; x <= 2; x += 4) bed(f, x, c);
                f.set(0, 0, 2, Blocks.BARREL);
                f.set(2, 0, -2, Blocks.CRAFTING_TABLE);
                f.set(-2, 0, -2, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
                f.set(0, 0, 0, s.cloth() == Blocks.RED_WOOL ? Blocks.RED_CARPET : Blocks.WHITE_CARPET);
            }
            case HERRERIA -> {
                f.set(-2, 0, 2, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
                f.set(-1, 0, 2, Blocks.GRINDSTONE);
                f.set(0, 0, 0, Blocks.ANVIL);
                f.set(2, 0, 2, Blocks.SMITHING_TABLE);
                f.set(2, 0, 0, Blocks.CAULDRON);
                f.set(1, 0, 2, Blocks.BARREL);
                bed(f, 2, -1, c);
            }
            case TABERNA -> {
                for (int x = -2; x <= 1; x++) f.set(x, 0, 1, x == 1 ? s.wood().defaultBlockState() : Stone.slab(s.woodSlab(), true));
                f.set(-2, 0, 2, Blocks.SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
                f.set(-1, 0, 2, Blocks.BREWING_STAND);
                f.set(0, 0, 2, Blocks.BARREL);
                f.set(1, 0, 2, Blocks.BARREL);
                f.set(0, 1, 2, Blocks.CAKE);
                for (int x = -2; x <= 2; x += 4) {
                    f.set(x, 0, -1, s.fence());
                    f.set(x, 1, -1, s.cloth() == Blocks.RED_WOOL ? Blocks.RED_CARPET : Blocks.WHITE_CARPET);
                }
                bed(f, 2, 1, c);
            }
            case BIBLIOTECA -> {
                for (int x = -2; x <= 2; x++) for (int y = 0; y <= 2; y++) if (x != 0) f.set(x, y, 2, Blocks.BOOKSHELF);
                f.set(-2, 0, 0, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
                f.set(2, 0, 0, Blocks.CARTOGRAPHY_TABLE);
                f.set(0, 0, 2, Blocks.BLUE_CARPET);
                bed(f, -2, -2, c);
            }
            case GRANJA -> {
                f.set(-2, 0, 2, Blocks.COMPOSTER);
                f.set(-1, 0, 2, Blocks.COMPOSTER);
                for (int x = 1; x <= 2; x++) for (int y = 0; y <= (x == 2 ? 1 : 0); y++) f.set(x, y, 2, Blocks.HAY_BLOCK);
                f.set(2, 0, 1, Blocks.HAY_BLOCK);
                bed(f, -2, -1, c);
            }
            case ESTABLO -> {
                for (int x = -2; x <= 2; x++) f.set(x, 0, 2, x % 2 == 0 ? Blocks.HAY_BLOCK : Blocks.AIR);
                f.set(-2, 0, 0, Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3));
                f.set(0, 0, -3, s.fence() == Blocks.ACACIA_FENCE ? Blocks.ACACIA_FENCE_GATE : s.fence() == Blocks.SPRUCE_FENCE ? Blocks.SPRUCE_FENCE_GATE : Blocks.DARK_OAK_FENCE_GATE);
            }
            case TALLER -> {
                f.set(-2, 0, 2, Blocks.LOOM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
                f.set(-1, 0, 2, Blocks.STONECUTTER);
                f.set(1, 0, 2, Blocks.FLETCHING_TABLE);
                f.set(2, 0, 2, Blocks.CRAFTING_TABLE);
                f.set(2, 0, 1, s.cloth());
                bed(f, -2, -1, c);
            }
        }
    }

    private static void bed(Frame f, int x, Culture c) {
        bed(f, x, 1, c);
    }

    static Block bedOf(Culture c) {
        return switch (c) {
            case FOREST -> Blocks.GREEN_BED;
            case DESERT -> Blocks.ORANGE_BED;
            case SNOW -> Blocks.LIGHT_BLUE_BED;
            case PLAINS -> Blocks.RED_BED;
            case WILD -> Blocks.BROWN_BED;
            case SEA -> Blocks.CYAN_BED;
            case ASH -> Blocks.BLACK_BED;
            case VOID -> Blocks.PURPLE_BED;
        };
    }

    private static void bed(Frame f, int x, int z, Culture c) {
        bed(f, x, 0, z, c);
    }

    /** Head to the south. */
    static void bed(Frame f, int x, int y, int z, Culture c) {
        f.set(x, y, z, bedOf(c).defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
        f.set(x, y, z + 1, bedOf(c).defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
    }

    static Plan draw(Culture c) {
        return draw(c, 0L);
    }

    /** Each village its own: what stands in the square, which trade has which house, how each one looks, and which way it all faces. */
    static Plan draw(Culture c, long seed) {
        net.minecraft.util.RandomSource rnd = net.minecraft.util.RandomSource.create(seed * 31L + 11L);
        Plan p = raw(c, seed, rnd);
        if (seed == 0L) return p;
        Rotation turn = Rotation.getRandom(rnd);
        Plan out = new Plan();
        out.reach = p.reach;
        p.blocks.forEach((q, b) -> {
            BlockPos t = new BlockPos(q.getX(), 0, q.getZ()).rotate(turn);
            out.set(t.getX(), q.getY(), t.getZ(), b.rotate(turn));
        });
        return out;
    }

    private static Plan raw(Culture c, long seed, net.minecraft.util.RandomSource rnd) {
        Stone s = Stone.of(c);
        Plan p = new Plan();
        p.reach = REACH;
        for (int x = -26; x <= 26; x++) for (int z = -26; z <= 26; z++) {
            if (Math.abs(x) + Math.abs(z) > 44) continue;
            for (int y = 0; y <= 13; y++) p.set(x, y, z, Blocks.AIR);
            double r = Math.sqrt(x * x + z * z);
            boolean street = Math.abs(x) <= 1 || Math.abs(z) <= 1;
            Block b = r < 7.4D ? (Math.abs(r - 6.6D) < 0.7D ? s.trim() : Math.floorMod(x + z, 2) == 0 ? s.floor() : s.floor2()) : street ? (Math.floorMod(x * 7 + z * 3, 5) == 0 ? s.wall2() : Blocks.DIRT_PATH)
                    : c == Culture.DESERT ? Blocks.SAND : c == Culture.SNOW ? Blocks.SNOW_BLOCK : Blocks.GRASS_BLOCK;
            p.set(x, -1, z, b);
            if (p.at(x, -2, z) == null) p.set(x, -2, z, c == Culture.DESERT ? Blocks.SANDSTONE : Blocks.DIRT);
        }
        // the well and the bell
        int heart = seed == 0L ? 0 : rnd.nextInt(3); // a well, a fountain or an old tree
        if (heart == 1) Quarter.fountain(new Frame(p, 0, 0, Rotation.NONE), s);
        if (heart == 2) Quarter.tree(new Frame(p, 0, 0, Rotation.NONE), s, rnd);
        if (heart == 0) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            int w = Math.max(Math.abs(x), Math.abs(z));
            if (w == 2) p.set(x, 0, z, Math.abs(x) == Math.abs(z) ? s.trim().defaultBlockState() : Stone.slab(s.trimSlab(), false));
            else {
                p.set(x, -3, z, s.dark());
                p.set(x, -2, z, Blocks.WATER);
                p.set(x, -1, z, Blocks.WATER);
            }
            if (Math.abs(x) == 2 && Math.abs(z) == 2) for (int y = 1; y <= 3; y++) p.set(x, y, z, s.fence());
            p.set(x, 4, z, w == 2 ? Stone.slab(s.woodSlab(), false) : s.wood().defaultBlockState());
            if (w <= 1) p.set(x, 5, z, w == 0 ? s.wood().defaultBlockState() : Stone.slab(s.woodSlab(), false));
        }
        p.set(0, 3, 0, Blocks.CHAIN);
        p.set(0, 2, 0, Blocks.CHAIN);
        }
        p.set(5, 0, 4, s.trim());
        p.set(5, 1, 4, Blocks.BELL);
        p.set(-5, 0, 4, Blocks.BARREL);
        for (int i = -2; i <= 2; i++) if (i != 0) { // benches
            p.set(i * 2, 0, -6, Stone.stair(s.woodStairs(), Direction.NORTH, false));
        }
        House[] kinds = {House.CASA, House.TABERNA, House.HERRERIA, House.CASA, House.BIBLIOTECA, House.CASA, House.TALLER, House.ESTABLO};
        if (seed != 0L) {
            java.util.List<House> l = new java.util.ArrayList<>(java.util.List.of(House.CASA, House.TABERNA, House.HERRERIA, House.CASA, House.BIBLIOTECA, rnd.nextBoolean() ? House.CASA : House.GRANJA, House.TALLER, House.ESTABLO));
            net.minecraft.Util.shuffle(l, rnd);
            kinds = l.toArray(House[]::new);
        }
        // two along each street: those of the north-south one look at it, those of the other too
        int[][] spots = {{6, -13}, {-6, -13}, {6, 13}, {-6, 13}, {17, -6}, {17, 6}, {-17, -6}, {-17, 6}};
        Direction[] look = {Direction.WEST, Direction.EAST, Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.NORTH, Direction.SOUTH, Direction.NORTH};
        for (int i = 0; i < spots.length; i++) house(p, s, c, spots[i][0], spots[i][1], look[i], kinds[i], seed == 0L ? 0L : rnd.nextLong() | 1L);
        // two fields at the far ends, fenced
        for (int side = -1; side <= 1; side += 2) for (int x = 3; x <= 11; x++) for (int z = 19; z <= 25; z++) {
            int fx = side * x, fz = side * z;
            boolean edge = x == 3 || x == 11 || z == 19 || z == 25;
            if (Math.abs(fx) + Math.abs(fz) > 36) continue;
            boolean last = Math.abs(fx) + Math.abs(fz) == 36 || edge;
            if (last) {
                p.set(fx, 0, fz, x == 3 && z == 22 ? Blocks.AIR : s.fence());
                continue;
            }
            if (z == 22) p.set(fx, -1, fz, Blocks.WATER);
            else {
                p.set(fx, -1, fz, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
                Block crop = side > 0 ? Blocks.WHEAT : z < 22 ? Blocks.CARROTS : Blocks.POTATOES;
                p.set(fx, 0, fz, crop.defaultBlockState().setValue(CropBlock.AGE, 3 + Math.floorMod(x * 5 + z, 5)));
            }
        }
        for (int[] l : new int[][]{{3, -9}, {-3, 9}, {9, 3}, {-9, -3}, {3, -18}, {-3, 18}, {22, 3}, {-22, -3}, {-3, -22}, {3, 17}}) { // lamps
            p.set(l[0], 0, l[1], s.trim());
            p.set(l[0], 1, l[1], s.fence());
            p.set(l[0], 2, l[1], s.fence());
            p.set(l[0], 3, l[1], s.light());
        }
        return p;
    }

    static void settle(ServerLevel level, BlockPos base, UUID owner, int people) {
        move(level, base, people);
        Kit.tell(level.getServer(), owner, Kit.text(people > 2 ? "work.hamlet_done" : "work.house_done", people).withStyle(net.minecraft.ChatFormatting.GOLD));
    }

    /** They move in. */
    static void move(ServerLevel level, BlockPos base, int people) {
        for (int i = 0; i < people; i++) {
            double a = Math.PI * 2.0D * i / people;
            Entity v = EntityType.VILLAGER.spawn(level, base.offset((int) Math.round(Math.cos(a) * 5.0D), 0, (int) Math.round(Math.sin(a) * 5.0D)), MobSpawnType.STRUCTURE);
            if (v instanceof net.minecraft.world.entity.Mob m) m.setPersistenceRequired();
        }
    }
}
