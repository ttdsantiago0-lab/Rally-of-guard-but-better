package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.campaign.Grand.Plan;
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
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-31: the grand coliseum David asked for (his photos gave the ideas: oval, four storeys of arches, cloth hanging round the
 * sand, big lattice gates with a loggia over them, a grate in the middle; the drawing is ours). Everything is measured by
 * {@link #depth}: how many blocks a column stands outside the oval of the sand, so walls, rows and galleries keep the same
 * width all round. Solid under the seats: no dark corner where monsters could be born.
 */
final class Amphitheatre {
    static final int A = 22, B = 14, WIDTH = 28, REACH_X = 56, REACH_Z = 48, BAYS = 48;
    private static final int STOREY = 7, ROW1 = 3, WALK = 10, ROW2 = 14, TOP = 21, WALK_Y = 12, TOP_Y = 22;
    /** How long the outer oval is up to each angle, to share it out in equal arches. */
    private static final double[] ARC = new double[3601];

    static {
        double px = A + WIDTH, pz = 0.0D;
        for (int i = 1; i < ARC.length; i++) {
            double t = Math.PI * 2.0D * i / (ARC.length - 1), x = (A + WIDTH) * Math.cos(t), z = (B + WIDTH) * Math.sin(t);
            ARC[i] = ARC[i - 1] + Math.hypot(x - px, z - pz);
            px = x;
            pz = z;
        }
    }

    private Amphitheatre() {
    }

    /** Blocks outside the oval of the sand (negative on it). */
    static double depth(double x, double z) {
        double lo = -B + 0.01D, hi = 60.0D;
        for (int i = 0; i < 22; i++) {
            double m = (lo + hi) / 2.0D, u = x / (A + m), v = z / (B + m);
            if (u * u + v * v > 1.0D) lo = m;
            else hi = m;
        }
        return lo + 0.001D; // on the axes the answer is a whole number: always the same side of it
    }

    /** Position along the oval, 0..1, from the east gate. */
    private static double along(double x, double z, double s) {
        double t = Math.atan2(z / (B + s), x / (A + s));
        if (t < 0.0D) t += Math.PI * 2.0D;
        double i = t / (Math.PI * 2.0D) * (ARC.length - 1);
        int k = Math.min((int) i, ARC.length - 2);
        return (ARC[k] + (ARC[k + 1] - ARC[k]) * (i - k)) / ARC[ARC.length - 1];
    }

    /** Blocks to the middle of the nearest of {@code n} equal shares, measured where the column stands. */
    private static double off(double u, int n, double s) {
        double around = Math.PI * (3.0D * (A + B + 2.0D * s) - Math.sqrt((3.0D * (A + s) + B + s) * (A + s + 3.0D * (B + s))));
        return (u * n - Math.rint(u * n)) / n * around;
    }

    static Plan draw(Culture culture) {
        Stone s = Stone.of(culture);
        Plan p = new Plan();
        p.reach = REACH_X;
        for (int x = -REACH_X; x <= REACH_X; x++) for (int z = -REACH_Z; z <= REACH_Z; z++) {
            double d = depth(x, z);
            if (d > 33.4D) continue;
            for (int y = 0; y <= (d > 29.5D ? 12 : 34); y++) p.set(x, y, z, Blocks.AIR);
            double u = along(x, z, d);
            if (d < 0.0D) sand(s, p, x, z, d);
            else if (d > 29.0D) p.set(x, -1, z, d > 32.4D || d <= 30.0D ? s.trim() : Math.floorMod(x + z, 3) == 0 ? s.floor2() : s.floor());
            else if (d < ROW1) podium(s, p, x, z, d, u);
            else if (d < 24.0D) stands(s, p, x, z, d, u);
            else front(s, p, x, z, d, u);
        }
        masts(s, p);
        stairways(s, p);
        gate(s, p, 1);
        gate(s, p, -1);
        cages(s, p);
        box(s, p);
        bench(s, p);
        below(s, p);
        return p;
    }

    private static void sand(Stone s, Plan p, int x, int z, double d) {
        double e = Math.sqrt((double) x * x / (A * A) + (double) z * z / (B * B));
        double a = Math.atan2(z * A / (double) B, x);
        boolean ring = d > -1.6D || e > 0.30D && e < 0.37D, ray = e > 0.37D && e < 0.80D && Math.abs(Math.sin(a * 6.0D)) < 0.16D;
        p.set(x, -1, z, ring || ray ? s.sand2() : s.sand());
        p.set(x, -2, z, s.dark());
    }

    /** The wall round the sand: pilasters, cloth hanging between them, a cornice and a walk with lights. */
    private static void podium(Stone s, Plan p, int x, int z, double d, double u) {
        double q = Math.abs(off(u, 44, 0.5D));
        boolean pilaster = q <= 0.62D;
        p.set(x, -1, z, s.trim());
        for (int y = 0; y <= 4; y++) p.set(x, y, z, d < 1.0D ? (pilaster ? s.column() : Blocks.AIR) : s.wall(x, y, z));
        if (d < 1.0D) {
            if (!pilaster) p.set(x, 0, z, Stone.slab(s.trimSlab(), false));
            p.set(x, 5, z, s.trim());
            p.set(x, 6, z, pilaster ? s.trim().defaultBlockState() : Stone.slab(s.trimSlab(), false));
            if (pilaster && Math.floorMod((int) Math.rint(u * 44.0D), 2) == 0) p.set(x, 7, z, s.light());
        } else {
            if (d < 2.0D) {
                for (int y = 1; y <= 4; y++) p.set(x, y, z, q < 1.5D && y > 1 || !pilaster && q < 1.75D ? s.cloth() : s.wall(x, y, z));
            }
            p.set(x, 5, z, d < 2.0D ? s.floor2() : s.floor());
        }
    }

    private static int bank(double d) {
        return d < WALK ? 6 + (int) Math.floor(d - ROW1) : d < ROW2 ? WALK_Y : d < TOP ? 16 + (int) Math.floor(d - ROW2) : TOP_Y;
    }

    private static boolean aisle(double u, double d) {
        return Math.abs(off(u + 1.0D / 24.0D, 12, d)) < 0.95D;
    }

    /** Two banks of seats with a walk between, and the gallery at the top. */
    private static void stands(Stone s, Plan p, int x, int z, double d, double u) {
        int h = bank(d);
        boolean aisle = aisle(u, d);
        Direction out = facing(x, z, d);
        p.set(x, -1, z, s.dark());
        for (int y = 0; y < h - 1; y++) p.set(x, y, z, d >= 23.0D ? (Math.abs(off(u, BAYS, d)) > 1.9D ? s.trim() : s.wall(x, y, z)) : s.dark()); // the back of the walks is seen from outside
        p.set(x, h - 1, z, s.wall());
        if (d >= WALK && d < ROW2) { // the walk, and the wall of the upper bank with cloth on it
            p.set(x, h, z, Math.floorMod((int) Math.floor(d), 2) == 0 ? s.floor2() : s.floor());
            if (d >= 13.0D) {
                double q = off(u, 48, d);
                for (int y = 13; y <= 15; y++) p.set(x, y, z, y == 15 ? s.trim() : Math.abs(q) < 0.8D ? s.cloth() : s.wall(x, y, z));
            }
            if (aisle && d >= 11.0D) { // steps up to the upper bank
                int top = 13 + (int) Math.floor(d - 11.0D);
                for (int y = 13; y < 16; y++) p.set(x, y, z, y < top ? s.wall() : Blocks.AIR);
                p.set(x, top, z, Stone.stair(s.aisle(), out, false));
            }
            return;
        }
        if (d >= TOP) {
            p.set(x, h, z, s.floor());
            if (d < 22.0D) { // the colonnade of the gallery, open to the sand
                double q = Math.abs(off(u, BAYS, d));
                boolean pier = q > 1.45D;
                for (int y = TOP_Y + 1; y <= TOP_Y + 3; y++) p.set(x, y, z, pier ? s.column() : Blocks.AIR);
                p.set(x, TOP_Y + 4, z, pier ? s.trim().defaultBlockState() : q > 0.75D ? Stone.slab(s.trimSlab(), true) : Blocks.AIR.defaultBlockState());
                if (!pier && !aisle) p.set(x, TOP_Y + 1, z, s.fence());
                p.set(x, TOP_Y + 5, z, s.trim());
            } else p.set(x, TOP_Y + 5, z, s.wood());
            return;
        }
        boolean cushion = !aisle && Math.floorMod(x * 31 + z * 17 + h * 7, 37) == 0;
        p.set(x, h, z, bank(d - 0.95D) < h ? Stone.stair(aisle ? s.aisle() : s.seat(), out, false) : (aisle ? s.trim() : s.wall(x, h, z)).defaultBlockState());
        if (cushion && bank(d - 0.95D) == h) p.set(x, h + 1, z, s.cloth() == Blocks.RED_WOOL ? Blocks.RED_CARPET : Blocks.WHITE_CARPET);
    }

    /** Which way is out, by the slope of the oval rather than the angle. */
    private static Direction facing(int x, int z, double d) {
        double nx = Math.abs(x) / ((A + d) * (A + d)), nz = Math.abs(z) / ((B + d) * (B + d));
        return nx >= nz ? (x >= 0 ? Direction.EAST : Direction.WEST) : z >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** Which way the arch's shoulder leans: up towards its own pier. */
    private static Direction curve(int x, int z, double d, double u) {
        Direction out = facing(x, z, d);
        boolean after = off(u, BAYS, d) > 0.0D; // the oval runs from east to south
        Direction on = out == Direction.EAST ? Direction.SOUTH : out == Direction.SOUTH ? Direction.WEST : out == Direction.WEST ? Direction.NORTH : Direction.EAST;
        return after ? on : on.getOpposite();
    }

    /** Four storeys: three of arches with a walk behind each, and an attic with windows, brackets and the cornice. */
    private static void front(Stone s, Plan p, int x, int z, double d, double u) {
        double q = Math.abs(off(u, BAYS, d));
        int bay = Math.floorMod((int) Math.rint(u * BAYS), BAYS);
        Direction out = facing(x, z, d);
        p.set(x, -1, z, d > 27.0D ? s.trim() : s.floor());
        if (d < 27.0D) { // the walks
            for (int k = 1; k <= 3; k++) p.set(x, k * STOREY - 1, z, d < 25.0D ? s.trim() : s.floor());
            p.set(x, TOP_Y, z, s.floor());
            p.set(x, TOP_Y - 1, z, s.wall());
            p.set(x, TOP_Y + 5, z, s.wood());
            if (d >= 25.0D && d < 26.0D && q < 0.55D) for (int k = 1; k <= 3; k++) p.set(x, k * STOREY - 2, z, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
            if (d >= 24.0D && d < 25.0D && q < 0.55D && bay % 2 == 0) p.set(x, TOP_Y + 4, z, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
            return;
        }
        boolean wall = d < 28.0D;
        for (int k = 0; k < 4; k++) {
            int y0 = k * STOREY;
            if (wall) {
                for (int y = 0; y < STOREY; y++) {
                    boolean open = k < 3 ? y <= 3 && q <= 1.55D || y == 4 && q <= 0.55D : y >= 2 && y <= 3 && q <= 0.6D || y == 4 && q <= 0.6D && bay % 2 == 0;
                    Block b = y == 6 ? s.trim() : k < 3 && (y == 4 && q <= 1.55D || y == 5 && q <= 0.55D) ? s.trim() : k == 3 && y == 0 ? s.wall2() : s.wall(x, y0 + y, z);
                    if (!open) p.set(x, y0 + y, z, k < 3 && y == 4 && q <= 1.55D ? Stone.stair(s.trimStairs(), curve(x, z, d, u), true) : b.defaultBlockState());
                    else if (k > 0 && k < 3 && y >= 2 && q <= 0.55D && bay % 3 == 1) p.set(x, y0 + y, z, y == 2 ? s.cloth2() : s.cloth()); // cloth hanging in every third arch
                }
                if (k == 1 || k == 2) if (q <= 1.55D) p.set(x, y0, z, s.fence()); // a rail in the arches one can fall from
            } else { // half columns, cornices and brackets stand out
                if (q > 2.2D) for (int y = 0; y < 6; y++) p.set(x, y0 + y, z, y == 0 ? s.trim() : y == 5 ? s.trim() : k == 3 ? s.wall2() : s.column());
                else if (k == 3) p.set(x, y0, z, Stone.slab(s.trimSlab(), false));
                p.set(x, y0 + 6, z, k == 3 ? s.trim().defaultBlockState() : Stone.stair(s.trimStairs(), out.getOpposite(), true));
                if (k == 3 && q <= 0.55D) p.set(x, y0 + 5, z, Stone.stair(s.trimStairs(), out.getOpposite(), true));
            }
        }
        int top = 4 * STOREY;
        p.set(x, top, z, q > 1.6D || !wall ? s.trim().defaultBlockState() : Stone.slab(s.trimSlab(), false));
        if (!wall) p.set(x, top + 1, z, q > 2.2D ? s.trim().defaultBlockState() : Math.floorMod((int) Math.rint(q * 2.0D), 2) == 0 ? Stone.slab(s.trimSlab(), false) : Blocks.AIR.defaultBlockState());
    }

    /** Masts round the crown, and cloth strung from one in four to the next over the gallery's edge. */
    private static void masts(Stone s, Plan p) {
        for (int i = 0; i < BAYS; i++) {
            int[] c = at((i + 0.5D) / BAYS, 27.6D);
            for (int y = 29; y <= 33; y++) p.set(c[0], y, c[1], y < 32 ? s.log().defaultBlockState() : s.fence().defaultBlockState());
            p.set(c[0], 34, c[1], i % 4 == 0 ? s.light().defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        for (int x = -REACH_X; x <= REACH_X; x++) for (int z = -REACH_Z; z <= REACH_Z; z++) {
            double d = depth(x, z);
            if (d < 15.5D || d >= 27.0D) continue;
            double u = along(x, z, d);
            int bay = Math.floorMod((int) Math.rint(u * BAYS), BAYS);
            if (bay % 4 != 2 && bay % 4 != 3) continue;
            p.set(x, d > 23.0D ? 31 : d > 19.0D ? 30 : 29, z, bay % 4 == 2 ? s.cloth() : s.cloth2());
        }
    }

    /** The block at a share of the oval and a depth. */
    private static int[] at(double u, double d) {
        double want = u * ARC[ARC.length - 1];
        int i = 0;
        while (i < ARC.length - 2 && ARC[i + 1] < want) i++;
        double t = Math.PI * 2.0D * i / (ARC.length - 1);
        return new int[]{(int) Math.round((A + d) * Math.cos(t)), (int) Math.round((B + d) * Math.sin(t))};
    }

    /** Twelve ways up, straight in from the outer walk to the one between the banks: the mouths seen from the sand. */
    private static void stairways(Stone s, Plan p) {
        for (int x = -REACH_X; x <= REACH_X; x++) for (int z = -REACH_Z; z <= REACH_Z; z++) {
            double d = depth(x, z);
            if (d < 13.0D || d >= 25.0D) continue;
            double q = Math.abs(off(along(x, z, d), 12, d));
            if (q > 2.6D) continue;
            if (Math.abs(z) < 6 || Math.abs(x) < 6 && z < 0) continue; // the gates' own way, and the box
            int step = 12 - (int) Math.floor(d - 12.0D); // the block one treads on
            Direction in = facing(x, z, d).getOpposite();
            boolean side = q > 1.6D;
            for (int y = step + 1; y <= step + 4; y++) if (y >= 0) p.set(x, y, z, side ? s.wall(x, y, z) : Blocks.AIR);
            if (side) continue;
            if (step >= 0) p.set(x, step, z, Stone.stair(s.seat(), in, false));
            else p.set(x, -1, z, s.floor());
            if (step + 5 < bank(d) || d < 14.0D) p.set(x, step + 5, z, s.trim());
            if (q < 0.55D && (int) Math.floor(d) % 5 == 1 && step + 4 > 0) p.set(x, step + 4, z, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        }
        // ladders between the walks, in four piers
        for (double u : new double[]{0.155D, 0.345D, 0.655D, 0.845D}) {
            int[] c = at(u, 24.4D);
            Direction in = facing(c[0], c[1], 24.0D).getOpposite();
            for (int y = 0; y <= TOP_Y; y++) {
                p.set(c[0] + in.getStepX(), y, c[1] + in.getStepZ(), s.wall());
                p.set(c[0], y, c[1], Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, in.getOpposite()));
            }
        }
    }

    /** East and west: a porch with a cloth roof and braziers, a vault through everything, and the lattice with a loggia over it. */
    private static void gate(Stone s, Plan p, int side) {
        for (int i = 20; i <= 56; i++) for (int v = -5; v <= 5; v++) {
            int x = side * i, w = Math.abs(v);
            double d = depth(x, v);
            if (d < 0.0D) continue;
            boolean porch = d > 28.0D;
            if (!porch) {
                for (int y = 0; y <= 7; y++) {
                    boolean open = w <= 2 && y <= 5 || w == 3 && y <= 4 || w <= 1 && y == 6;
                    if (open) p.set(x, y, v, Blocks.AIR);
                    else if (w <= 4 && (d < 27.0D || w >= 3)) p.set(x, y, v, w == 4 && Math.floorMod(i, 4) == 0 || y == 7 ? s.trim() : s.wall(x, y, v));
                }
                p.set(x, -1, v, w == 0 ? s.floor2() : w == 3 ? s.trim() : s.floor());
                if (w == 3 && Math.floorMod(i, 6) == 2) p.set(x, 4, v, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
                continue;
            }
            if (d > 33.0D) continue;
            p.set(x, -1, v, w <= 1 ? s.floor2() : s.floor());
            boolean post = (w == 4) && (d > 32.0D || d <= 29.0D);
            for (int y = 0; y <= 6; y++) if (post) p.set(x, y, v, y == 0 || y == 6 ? s.trim() : s.column());
            int roof = 9 - (w + 1) / 2;
            p.set(x, 7, v, w == 4 || w == 5 ? s.trim() : s.wood());
            for (int y = 8; y < roof; y++) p.set(x, y, v, s.wall());
            p.set(x, roof, v, w % 2 == 0 ? s.cloth() : s.cloth2());
        }
        // braziers in front
        for (int v = -7; v <= 7; v += 14) {
            p.set(side * 53, 0, v, s.trim());
            p.set(side * 53, 1, v, s.column());
            p.set(side * 53, 2, v, Blocks.CAMPFIRE);
        }
        // on the sand: a gatehouse taller than the wall, the lattice raised, and the loggia
        for (int v = -6; v <= 6; v++) for (int i = 21; i <= 25; i++) {
            int x = side * i, w = Math.abs(v);
            double d = depth(x, v);
            if (d < -0.4D) continue;
            for (int y = 0; y <= 12; y++) {
                boolean way = w <= 2 && y <= 5 || w == 3 && y <= 4 || w <= 1 && y == 6;
                boolean room = y >= 9 && y <= 11 && w <= 5 && i >= 23, window = y >= 9 && y <= (w == 1 || w == 4 ? 10 : 11) && w >= 1 && w <= 4 && i < 23;
                if (way) {
                    p.set(x, y, v, i == 23 && y >= 4 ? Blocks.IRON_BARS : Blocks.AIR);
                    continue;
                }
                if (room || window) {
                    p.set(x, y, v, y == 9 && window && i == 22 ? s.fence() : Blocks.AIR);
                    continue;
                }
                p.set(x, y, v, w == 6 || y == 8 || y == 12 ? s.trim() : w == 4 && y < 8 && i <= 22 ? s.column() : s.wall(x, y, v));
            }
            if (w % 2 == 0) p.set(x, 13, v, s.trim());
            else p.set(x, 13, v, Stone.slab(s.trimSlab(), false));
        }
        Direction in = side > 0 ? Direction.WEST : Direction.EAST;
        Block flag = side > 0 ? Blocks.BLUE_WALL_BANNER : Blocks.RED_WALL_BANNER;
        for (int v = -5; v <= 5; v += 10) for (int i = 20; i >= 18; i--) {
            if (p.at(side * i, 7, v) != null && !p.at(side * i, 7, v).isAir() || p.at(side * (i + 1), 7, v) == null || p.at(side * (i + 1), 7, v).isAir()) continue;
            p.set(side * i, 7, v, flag.defaultBlockState().setValue(WallBannerBlock.FACING, in));
            break;
        }
        p.set(side * 24, 11, 0, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        for (int v = -5; v <= 5; v += 10) for (int y = 9; y <= 10; y++) p.set(side * 25, y, v, Blocks.AIR); // into the loggia from the walk
    }

    /** Four lattice doors in the wall of the sand, a cage behind each. */
    private static void cages(Stone s, Plan p) {
        for (int qx = -1; qx <= 1; qx += 2) for (int qz = -1; qz <= 1; qz += 2) {
            for (int x = 11; x <= 15; x++) for (int z = 6; z <= 20; z++) {
                double d = depth(x, z);
                if (d < 0.0D || d >= 7.0D) continue;
                boolean edge = x == 11 || x == 15 || d >= 6.0D;
                for (int y = 0; y <= 3; y++) {
                    if (edge || y == 3) p.set(qx * x, y, qz * z, edge && x != 13 && d < 1.0D ? s.trim() : s.dark());
                    else p.set(qx * x, y, qz * z, d < 2.0D && d >= 1.0D ? Blocks.IRON_BARS : Blocks.AIR);
                }
                if (d >= 1.0D && !edge) p.set(qx * x, -1, qz * z, Blocks.COARSE_DIRT);
                if (x == 13 && d >= 5.0D && d < 6.0D) p.set(qx * x, 0, qz * z, Blocks.HAY_BLOCK);
                if (x == 13 && d >= 3.0D && d < 4.0D) p.set(qx * x, 2, qz * z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            }
        }
    }

    /** North, in the middle of the long side: the box, with its canopy and its throne. */
    private static void box(Stone s, Plan p) {
        for (int x = -7; x <= 7; x++) for (int z = -24; z <= -14; z++) {
            double d = depth(x, z);
            int w = Math.abs(x);
            if (d < 0.0D || d > 9.6D) continue;
            for (int y = 6; y <= 16; y++) p.set(x, y, z, Blocks.AIR);
            for (int y = 0; y <= 7; y++) if (d >= 1.0D || y == 7) p.set(x, y, z, y == 7 ? (w == 7 ? s.trim() : w <= 1 ? Blocks.RED_WOOL : s.wood()) : p.at(x, y, z) == null || p.at(x, y, z).isAir() ? s.wall(x, y, z) : p.at(x, y, z).getBlock());
            boolean front = d < 1.0D, sideWall = w == 7, back = d >= 8.6D;
            if (front) p.set(x, 8, z, w % 3 == 0 ? s.trim() : s.fence());
            if (sideWall && !front) p.set(x, 8, z, s.trim());
            if (back) for (int y = 8; y <= 13; y++) p.set(x, y, z, w % 3 == 1 ? s.cloth() : s.wall(x, y, z));
            boolean post = (w == 7 || w == 3) && (front || back);
            if (post) for (int y = 8; y <= 13; y++) p.set(x, y, z, y == 13 ? s.trim() : s.column());
            boolean rim = front || sideWall || back;
            p.set(x, rim ? 14 : 15, z, rim ? (Math.floorMod(x + z, 2) == 0 ? s.cloth() : s.cloth2()) : s.cloth());
            if (rim && !post && front) p.set(x, 13, z, w % 2 == 0 ? s.cloth2().defaultBlockState() : Blocks.AIR.defaultBlockState()); // a valance
        }
        int back = -21;
        p.set(0, 8, back, Stone.stair(s.woodStairs(), Direction.NORTH, false));
        for (int x = -1; x <= 1; x++) for (int y = 8; y <= 10; y++) p.set(x, y, back - 1, x == 0 && y == 10 ? Blocks.GOLD_BLOCK : s.wood());
        for (int x = -1; x <= 1; x += 2) {
            p.set(x, 8, back, Blocks.GOLD_BLOCK);
            p.set(x, 9, back, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
            p.set(x * 4, 8, back + 1, Stone.stair(s.woodStairs(), Direction.NORTH, false));
            p.set(x * 5, 8, back + 1, Stone.stair(s.woodStairs(), Direction.NORTH, false));
            p.set(x * 5, 13, back + 3, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
            // from the lower rows into it
            p.set(x * 7, 8, -19, Blocks.AIR);
            p.set(x * 7, 9, -19, Blocks.AIR);
        }
        for (int x = -4; x <= 4; x += 8) p.set(x, 8, back + 3, x < 0 ? Blocks.BARREL : Blocks.FLOWERING_AZALEA);
        // what hides under its carpet: a ladder down to the strongroom
        for (int y = -7; y <= 6; y++) {
            for (Direction o : Direction.Plane.HORIZONTAL) if (y > -4 || o == Direction.NORTH) p.set(5 + o.getStepX(), y, -19 + o.getStepZ(), s.dark());
            p.set(5, y, -19, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
        }
        p.set(5, 7, -19, s.woodTrap(Direction.SOUTH));
        for (int x = -5; x <= 5; x += 10) for (int z = -19; z <= -17; z += 2) p.set(x, 8, z, Blocks.RED_CARPET);
    }

    /** South, facing it: the judges' bench and the bell. */
    private static void bench(Stone s, Plan p) {
        for (int x = -3; x <= 3; x++) {
            int z = 14;
            while (depth(x, z) < 1.0D) z++;
            p.set(x, 6, z + 1, Math.abs(x) == 3 ? s.trim() : s.wood());
            if (Math.abs(x) == 2) p.set(x, 7, z + 1, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
            if (x == 0) p.set(x, 7, z + 1, Blocks.BELL);
        }
    }

    private static final int FLOOR = -7;

    private static void room(Plan p, Stone s, int x0, int z0, int x1, int z1, int high) {
        for (int x = Math.min(x0, x1) - 1; x <= Math.max(x0, x1) + 1; x++) for (int z = Math.min(z0, z1) - 1; z <= Math.max(z0, z1) + 1; z++) for (int y = FLOOR - 1; y <= FLOOR + high; y++) {
            boolean shell = x < Math.min(x0, x1) || x > Math.max(x0, x1) || z < Math.min(z0, z1) || z > Math.max(z0, z1) || y < FLOOR || y == FLOOR + high;
            BlockState was = p.at(x, y, z);
            if (shell && was != null && (was.isAir() || was.is(Blocks.LADDER))) continue;
            p.set(x, y, z, shell ? (y < FLOOR ? s.floor() : s.dark()) : Blocks.AIR);
        }
    }

    /** Under the sand: a long passage and a cross one, sixteen cells, the pit of the lift under the grate, and the strongroom. */
    private static void below(Stone s, Plan p) {
        for (int k = 0; k < 16; k++) {
            int qx = k % 2 == 0 ? 1 : -1, qz = k % 4 < 2 ? 1 : -1, c = 4 + 4 * (k / 4);
            room(p, s, qx * c, qz * 4, qx * (c + 2), qz * 6, 3);
        }
        room(p, s, -27, -1, 27, 1, 4);
        room(p, s, -1, -9, 1, 9, 4);
        room(p, s, 2, -19, 7, -13, 3); // the strongroom
        for (int k = 0; k < 16; k++) {
            int qx = k % 2 == 0 ? 1 : -1, qz = k % 4 < 2 ? 1 : -1, c = 4 + 4 * (k / 4);
            for (int i = 0; i < 3; i++) for (int z = 2; z <= 3; z++) for (int y = 0; y < 3; y++) p.set(qx * (c + i), FLOOR + y, qz * z, z == 3 ? (i == 1 && y < 2 ? Blocks.AIR : Blocks.IRON_BARS) : Blocks.AIR);
            p.set(qx * (c + 1), FLOOR, qz * 6, k % 3 == 0 ? Blocks.CAULDRON : Blocks.HAY_BLOCK);
            for (int y = 1; y < 3; y++) p.set(qx * c, FLOOR + y, qz * 6, Blocks.CHAIN);
            if (k % 3 == 1) p.set(qx * (c + 2), FLOOR, qz * 5, Blocks.BONE_BLOCK);
        }
        for (int i = -25; i <= 25; i += 5) if (Math.abs(i) > 3) p.set(i, FLOOR + 3, 0, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        for (int i = -7; i <= 7; i += 14) p.set(0, FLOOR + 3, i, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        p.set(-1, FLOOR, 9, Blocks.SMITHING_TABLE);
        p.set(0, FLOOR, 9, Blocks.ANVIL);
        p.set(1, FLOOR, 9, Blocks.GRINDSTONE);
        // the lift: open up to the grate in the middle of the sand
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            boolean edge = Math.max(Math.abs(x), Math.abs(z)) == 3;
            if (edge) {
                p.set(x, -1, z, s.trim());
                for (int y = -3; y <= -2; y++) p.set(x, y, z, s.dark());
                continue;
            }
            for (int y = -3; y <= -2; y++) p.set(x, y, z, Blocks.AIR);
            p.set(x, -1, z, Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP));
            if (Math.abs(x) == 2 && Math.abs(z) == 2) for (int y = FLOOR; y <= -2; y++) p.set(x, y, z, y > FLOOR + 3 ? Blocks.CHAIN.defaultBlockState() : s.column().defaultBlockState());
        }
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) p.set(x, FLOOR, z, Stone.slab(s.woodSlab(), false));
        // ways down for whoever works here: beside both gates
        for (int side = -1; side <= 1; side += 2) {
            int x = side * 28;
            for (int y = FLOOR; y <= 0; y++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                if (y < 0 && !(a == -side && b == 0 && y < FLOOR + 2) && !(a == 0 && b == 0)) p.set(x + a, y, b, y == -1 ? p.at(x + a, -1, b).getBlock() : s.dark());
            }
            for (int y = FLOOR; y <= -2; y++) p.set(x, y, 0, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, side > 0 ? Direction.WEST : Direction.EAST));
            p.set(x, -1, 0, s.woodTrap(side > 0 ? Direction.WEST : Direction.EAST));
        }
        // the strongroom's chest, and the thin wall to the passages
        p.set(6, FLOOR, -13, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        for (int x = 5; x <= 7; x += 2) {
            p.set(x, FLOOR, -13, Blocks.GOLD_BLOCK);
            p.set(x, FLOOR + 1, -13, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
        }
        p.set(4, FLOOR + 2, -16, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        for (int z = -12; z <= -10; z++) for (int y = FLOOR; y < FLOOR + 2; y++) p.set(1, y, z, z == -11 ? Blocks.CRACKED_STONE_BRICKS : Blocks.AIR);
        for (int y = FLOOR; y < FLOOR + 2; y++) for (int z = -13; z <= -12; z++) p.set(1, y, z, Blocks.AIR);
        for (int y = FLOOR; y < FLOOR + 2; y++) p.set(1, y, -13, Blocks.AIR);
    }

    /** Where the public sits: {@code n} seats spread over the lower bank, relative to the base, y included. */
    static List<BlockPos> seats(int n) {
        List<BlockPos> out = new ArrayList<>();
        for (int i = 0; i < n * 2 && out.size() < n; i++) {
            double u = (i * 0.618034D) % 1.0D, d = ROW1 + 0.5D + i * 5 % 7;
            int[] c = at(u, d);
            double e = depth(c[0], c[1]);
            if (Math.abs(c[1]) < 8 || Math.abs(c[0]) < 9 && c[1] < 0 || aisle(along(c[0], c[1], e), e) || e < ROW1 || e >= WALK) continue;
            out.add(new BlockPos(c[0], bank(e) + 1, c[1]));
        }
        return out;
    }

    static void finish(ServerLevel level, BlockPos base, UUID owner) {
        net.hfstack.rallyguard.friends.Arena.found(level, owner, base.below(), B - 2, A - 2, seats(28).stream().map(base::offset).toList());
        if (level.getBlockEntity(base.offset(6, FLOOR, -13)) instanceof Container chest) {
            chest.setItem(11, new ItemStack(ModItems.TRIBUTE.get(), 14));
            chest.setItem(12, new ItemStack(ModItems.WAR_STANDARD.get()));
            chest.setItem(13, new ItemStack(ModItems.seal(Bands.culture(level, base), false)));
            chest.setItem(15, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
            chest.setItem(4, new ItemStack(Items.SPECTRAL_ARROW, 64));
        }
        Kit.tell(level.getServer(), owner, Kit.text("work.coliseum_done").withStyle(net.minecraft.ChatFormatting.GOLD));
        Kit.tell(level.getServer(), owner, Kit.text("work.amphitheatre_secret").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE, net.minecraft.ChatFormatting.ITALIC));
    }
}
