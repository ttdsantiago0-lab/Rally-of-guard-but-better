package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.campaign.Grand.Plan;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.faction.Culture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-31 (David): walls round a village or a headquarters. Eight sides, as wide as what they have to go round: every bed, workshop and
 * bell within 56 blocks, and eight blocks more. They follow the ground, with a walk one can go all the way round, a tower at every
 * corner - room on top for a ballista, a store below - and gates where the paths come out. What somebody built in their way stays, and
 * the wall leaves the gap.
 */
final class Walls {
    static final int MARGIN = 7, HIGH = 6, SMALLEST = 17, WIDEST = 66;
    private static final double D = Math.sqrt(0.5D);
    private static final double[][] SIDES = {{1, 0}, {D, D}, {0, 1}, {-D, D}, {-1, 0}, {-D, -D}, {0, -1}, {D, -D}};

    static final class Ring {
        BlockPos mid;
        /** How far out each of the eight sides stands. */
        final double[] far = new double[8];
        Plan plan;
        int length, gaps;
        /** How high the walk is over the ground, and how many gates at most (David, 2027-01-01: his to choose). */
        int high = HIGH, doors = 4;
        final List<BlockPos> gates = new ArrayList<>(), towers = new ArrayList<>();
        final Map<BlockPos, Direction> faces = new HashMap<>();
    }

    private Walls() {
    }

    /** Signed distance to the outer face: negative inside. */
    private static double out(Ring r, double x, double z) {
        double most = -999.0D;
        for (int i = 0; i < 8; i++) most = Math.max(most, x * SIDES[i][0] + z * SIDES[i][1] - r.far[i]);
        return most;
    }

    /** The bell nearest to somebody, or their headquarters. */
    @Nullable
    static BlockPos heart(ServerLevel level, BlockPos near, @Nullable UUID owner) {
        BlockPos bell = level.getPoiManager().getInRange(t -> t.is(PoiTypes.MEETING), near, 56, PoiManager.Occupancy.ANY).map(p -> p.getPos().immutable()).min(java.util.Comparator.comparingDouble(p -> p.distSqr(near))).orElse(null);
        if (bell != null || owner == null) return bell;
        return HqRegistry.get(level).ownedBy(owner).stream().filter(h -> h.dimension.equals(Kit.dimension(level)) && h.pos.closerThan(near, 56.0D)).map(h -> h.pos).findFirst().orElse(null);
    }

    static Ring ring(ServerLevel level, BlockPos heart) {
        Ring r = new Ring();
        List<BlockPos> all = new ArrayList<>(level.getPoiManager().getInRange(t -> true, heart, 56, PoiManager.Occupancy.ANY).map(p -> p.getPos().immutable()).filter(p -> Math.abs(p.getY() - heart.getY()) < 24).toList());
        List<BlockPos> known = List.copyOf(all);
        for (int x = -60; x <= 60; x += 2) for (int z = -60; z <= 60; z += 2) { // fields, sheds and yards that are nobody's bed or bench
            int gx = heart.getX() + x, gz = heart.getZ() + z;
            if (!level.isLoaded(new BlockPos(gx, 0, gz)) || known.stream().noneMatch(p -> Math.abs(p.getX() - gx) < 14 && Math.abs(p.getZ() - gz) < 14)) continue;
            BlockPos top = new BlockPos(gx, level.getHeight(Heightmap.Types.WORLD_SURFACE, gx, gz) - 1, gz);
            BlockState s = level.getBlockState(top);
            if (!s.is(Blocks.DIRT_PATH) && (!Grand.natural(s) || s.is(net.minecraft.tags.BlockTags.CROPS))) all.add(top);
        }
        double sx = heart.getX(), sz = heart.getZ();
        for (BlockPos p : all) {
            sx += p.getX();
            sz += p.getZ();
        }
        r.mid = BlockPos.containing(sx / (all.size() + 1), heart.getY(), sz / (all.size() + 1));
        for (int i = 0; i < 8; i++) {
            double most = 0.0D;
            for (BlockPos p : all) most = Math.max(most, (p.getX() - r.mid.getX()) * SIDES[i][0] + (p.getZ() - r.mid.getZ()) * SIDES[i][1]);
            r.far[i] = Math.min(WIDEST, Math.max(SMALLEST, most + MARGIN));
        }
        // no side so far out that its neighbours never let it show
        for (int i = 0; i < 8; i++) {
            double a = r.far[(i + 7) % 8], b = r.far[(i + 1) % 8];
            r.far[i] = Math.min(r.far[i], (a + b) * D - 5.0D);
        }
        return r;
    }

    /** One traced on the map: the wall goes round all the points, as tight as eight straight sides can. */
    static Ring traced(ServerLevel level, List<net.minecraft.world.phys.Vec3> points, int high, int doors) {
        Ring r = new Ring();
        r.high = Math.clamp(high, 4, 10);
        r.doors = Math.clamp(doors, 1, 4);
        double sx = 0.0D, sz = 0.0D;
        for (var v : points) {
            sx += v.x / points.size();
            sz += v.z / points.size();
        }
        r.mid = BlockPos.containing(sx, ground(level, (int) sx, (int) sz), sz);
        for (int i = 0; i < 8; i++) {
            double most = 0.0D;
            for (var v : points) most = Math.max(most, (v.x - r.mid.getX()) * SIDES[i][0] + (v.z - r.mid.getZ()) * SIDES[i][1]);
            r.far[i] = Math.clamp(most, SMALLEST, WIDEST);
        }
        for (int i = 0; i < 8; i++) r.far[i] = Math.min(r.far[i], (r.far[(i + 7) % 8] + r.far[(i + 1) % 8]) * D - 5.0D);
        return r;
    }

    private static int ground(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        while (y > level.getMinBuildHeight() + 2) { // trees and water don't count
            BlockState s = level.getBlockState(new BlockPos(x, y - 1, z));
            if (!s.is(net.minecraft.tags.BlockTags.LOGS) && !s.is(net.minecraft.tags.BlockTags.LEAVES) && s.getFluidState().isEmpty() && !s.canBeReplaced()) break;
            y--;
        }
        return y;
    }

    private static long key(int x, int z) {
        return BlockPos.asLong(x, 0, z);
    }

    /** Draws it (relative to {@code r.mid}); false where the ground isn't loaded or falls too far. */
    static boolean draw(ServerLevel level, Ring r, Culture culture) {
        Stone s = Stone.of(culture);
        Plan p = r.plan = new Plan();
        int reach = (int) Math.ceil(java.util.Arrays.stream(r.far).max().orElse(30.0D)) + 5;
        p.reach = reach;
        BlockPos m = r.mid;
        Map<Long, Integer> floor = new HashMap<>(), walk = new HashMap<>();
        for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
            double d = out(r, x, z);
            if (d > 0.0D || d <= -3.0D) continue;
            if (!level.isLoaded(m.offset(x, 0, z))) return false;
            int g = ground(level, m.getX() + x, m.getZ() + z);
            floor.put(key(x, z), g);
        }
        for (var e : floor.entrySet()) { // as high as the highest ground near it, so nobody steps over from a bank
            BlockPos q = BlockPos.of(e.getKey());
            int top = e.getValue();
            for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) top = Math.max(top, floor.getOrDefault(key(q.getX() + dx, q.getZ() + dz), -999));
            if (top - e.getValue() > 16) return false;
            walk.put(e.getKey(), top + r.high);
        }
        for (boolean moved = true; moved; ) { // a walk goes up one step at a time
            moved = false;
            for (var e : walk.entrySet()) {
                BlockPos q = BlockPos.of(e.getKey());
                int most = -999;
                for (Direction o : Direction.Plane.HORIZONTAL) most = Math.max(most, walk.getOrDefault(key(q.getX() + o.getStepX(), q.getZ() + o.getStepZ()), -999));
                if (most - 1 > e.getValue()) {
                    e.setValue(most - 1);
                    moved = true;
                }
            }
        }
        gates(level, r);
        for (var e : floor.entrySet()) {
            BlockPos q = BlockPos.of(e.getKey());
            int x = q.getX(), z = q.getZ(), g = e.getValue(), w = walk.get(e.getKey());
            double d = out(r, x, z);
            boolean face = d > -1.0D;
            if (face) r.length++;
            if (built(level, m.getX() + x, g, m.getZ() + z, w + 2)) {
                r.gaps++;
                continue;
            }
            for (int y = g - 2; y < w; y++) p.set(x, y - m.getY(), z, y == w - 1 ? (face ? s.trim() : s.floor()) : y <= g ? s.wall2() : s.wall(x, y, z));
            for (int y = w; y <= w + 3; y++) p.set(x, y - m.getY(), z, Blocks.AIR);
            if (face) {
                p.set(x, w - m.getY(), z, s.wall(x, w, z));
                if (Math.floorMod(x + z, 3) != 0) p.set(x, w + 1 - m.getY(), z, s.wall(x, w + 1, z));
                else p.set(x, w + 1 - m.getY(), z, Stone.slab(s.trimSlab(), false));
            } else if (d <= -2.0D && Math.floorMod(x * 3 + z * 5, 23) == 0) p.set(x, w - m.getY(), z, s.light());
        }
        for (BlockPos g : r.gates) gate(level, r, s, g, floor, walk, culture);
        for (int i = 0; i < 8; i++) { // corners
            double a = r.far[i], b = r.far[(i + 1) % 8];
            double[] u = SIDES[i], v = SIDES[(i + 1) % 8];
            double det = u[0] * v[1] - u[1] * v[0], cx = (a * v[1] - b * u[1]) / det, cz = (u[0] * b - v[0] * a) / det;
            BlockPos t = BlockPos.containing(cx - Math.signum(cx) * 1.2D, 0, cz - Math.signum(cz) * 1.2D);
            if (r.towers.stream().anyMatch(o -> o.distSqr(t) < 81.0D) || r.gates.stream().anyMatch(o -> o.atY(0).distSqr(t) < 49.0D)) continue;
            tower(level, r, s, t, walk);
        }
        return true;
    }

    private static boolean built(ServerLevel level, int x, int from, int z, int to) {
        for (int y = from - 2; y <= to; y++) {
            BlockState b = level.getBlockState(new BlockPos(x, y, z));
            if (!Grand.natural(b) && !b.is(Blocks.DIRT_PATH) && !b.is(Blocks.FARMLAND)) return true;
        }
        return false;
    }

    /** Where paths cross one of the four straight sides; if there are none, in the middle of those sides. */
    private static void gates(ServerLevel level, Ring r) {
        BlockPos m = r.mid;
        for (int side = 0; side < 8; side += 2) {
            boolean alongZ = side % 4 == 0;
            int far = (int) Math.floor(r.far[side]) * (side >= 4 ? -1 : 1), best = Integer.MIN_VALUE, score = Integer.MAX_VALUE;
            for (int a = -60; a <= 60; a++) {
                int x = alongZ ? far : a, z = alongZ ? a : far;
                boolean room = true;
                for (int k = -5; k <= 5 && room; k += 5) room = out(r, alongZ ? far : a + k, alongZ ? a + k : far) > -1.6D && out(r, alongZ ? far : a + k, alongZ ? a + k : far) <= 0.01D;
                if (!room) continue;
                boolean path = false;
                for (int in = 0; in < 7 && !path; in++) {
                    int px = m.getX() + x - (alongZ ? Integer.signum(far) * in : 0), pz = m.getZ() + z - (alongZ ? 0 : Integer.signum(far) * in);
                    path = level.getBlockState(new BlockPos(px, ground(level, px, pz) - 1, pz)).is(Blocks.DIRT_PATH);
                }
                int cost = Math.abs(a) + (path ? 0 : 500);
                if (cost < score) {
                    score = cost;
                    best = a;
                }
            }
            if (best == Integer.MIN_VALUE) continue;
            BlockPos g = new BlockPos(alongZ ? far : best, 0, alongZ ? best : far);
            r.gates.add(g);
            r.faces.put(g, side == 0 ? Direction.EAST : side == 2 ? Direction.SOUTH : side == 4 ? Direction.WEST : Direction.NORTH);
        }
        while (r.gates.size() > Math.max(1, r.doors)) r.faces.remove(r.gates.removeLast());
    }

    private static void gate(ServerLevel level, Ring r, Stone s, BlockPos g, Map<Long, Integer> floor, Map<Long, Integer> walk, Culture culture) {
        Direction out = r.faces.get(g);
        Direction side = out.getClockWise();
        int f = floor.getOrDefault(key(g.getX(), g.getZ()), r.mid.getY()), w = 0;
        for (int in = 0; in <= 2; in++) f = Math.max(f, floor.getOrDefault(key(g.getX() - out.getStepX() * in, g.getZ() - out.getStepZ() * in), f));
        for (int k = -4; k <= 4; k++) w = Math.max(w, walk.getOrDefault(key(g.getX() + side.getStepX() * k, g.getZ() + side.getStepZ() * k), 0));
        if (w == 0) return;
        int y0 = r.mid.getY();
        for (int k = -4; k <= 4; k++) for (int in = -1; in <= 3; in++) {
            int x = g.getX() + side.getStepX() * k - out.getStepX() * in, z = g.getZ() + side.getStepZ() * k - out.getStepZ() * in, a = Math.abs(k);
            boolean wall = in >= 0 && in <= 2;
            if (built(level, r.mid.getX() + x, f, r.mid.getZ() + z, w + 5)) continue;
            if (a <= 1) { // the way through
                r.plan.set(x, f - 1 - y0, z, s.floor2());
                for (int y = f - 4; y < f - 1; y++) r.plan.set(x, y - y0, z, s.wall());
                for (int y = f; y < f + 4; y++) r.plan.set(x, y - y0, z, y == f + 3 && (a == 1 || in == 1) && wall ? (in == 1 ? Blocks.IRON_BARS : s.trim()) : Blocks.AIR);
                if (wall) for (int y = f + 4; y < w; y++) r.plan.set(x, y - y0, z, y == f + 4 || y == w - 1 ? s.trim() : s.wall(x, y, z));
                continue;
            }
            boolean pier = a <= 4 && in <= 2 && (in >= 0 || a >= 3);
            if (!pier) continue;
            int top = a >= 3 ? w + 4 : w; // two turrets over it
            for (int y = f - 3; y < top; y++) {
                boolean hollow = a >= 3 && in == 1 && y >= w && y < w + 2 || a == 3 && in >= 0 && in < 2 && y >= w && y < w + 2;
                r.plan.set(x, y - y0, z, hollow ? Blocks.AIR : a == 2 && y < f + 4 ? s.column() : y == w - 1 || y == top - 1 ? s.trim() : s.wall(x, y, z));
            }
            if (a >= 3) r.plan.set(x, top - y0, z, Math.floorMod(x + z, 2) == 0 ? s.wall2().defaultBlockState() : Stone.slab(s.trimSlab(), false));
        }
        Block flag = switch (culture) {
            case FOREST -> Blocks.GREEN_WALL_BANNER;
            case DESERT -> Blocks.ORANGE_WALL_BANNER;
            case SNOW -> Blocks.LIGHT_BLUE_WALL_BANNER;
            case PLAINS -> Blocks.RED_WALL_BANNER;
            case WILD -> Blocks.GRAY_WALL_BANNER;
            case SEA -> Blocks.CYAN_WALL_BANNER;
            case ASH -> Blocks.RED_WALL_BANNER;
            case VOID -> Blocks.PURPLE_WALL_BANNER;
        };
        for (int k = -2; k <= 2; k += 4) {
            int x = g.getX() + side.getStepX() * k + out.getStepX(), z = g.getZ() + side.getStepZ() * k + out.getStepZ();
            r.plan.set(x, f + 3 - y0, z, flag.defaultBlockState().setValue(WallBannerBlock.FACING, out));
            r.plan.set(g.getX() + side.getStepX() * k - out.getStepX() * 3, f + 2 - y0, g.getZ() + side.getStepZ() * k - out.getStepZ() * 3, Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, out.getOpposite()));
        }
    }

    /** Round, hollow, three floors: a way in from the yard, the wall's walk through the second, and a roof for a ballista. */
    private static void tower(ServerLevel level, Ring r, Stone s, BlockPos t, Map<Long, Integer> walk) {
        BlockPos m = r.mid;
        int low = 999, w = -999;
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            if (dx * dx + dz * dz > 17 || !level.isLoaded(m.offset(t.getX() + dx, 0, t.getZ() + dz))) continue;
            low = Math.min(low, ground(level, m.getX() + t.getX() + dx, m.getZ() + t.getZ() + dz));
            w = Math.max(w, walk.getOrDefault(key(t.getX() + dx, t.getZ() + dz), -999));
        }
        if (w < 0 || w - low > 24) return;
        int door = ground(level, m.getX() + t.getX() - Integer.signum(t.getX()) * 4, m.getZ() + t.getZ() - Integer.signum(t.getZ()) * 4), top = w + 4;
        door = Math.max(low, Math.min(door, w - 4));
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) if (dx * dx + dz * dz <= 17 && built(level, m.getX() + t.getX() + dx, low, m.getZ() + t.getZ() + dz, top + 1)) return;
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            double d = Math.sqrt(dx * dx + dz * dz);
            int x = t.getX() + dx, z = t.getZ() + dz;
            if (d > 4.2D) continue;
            boolean rim = d > 3.3D, shell = d > 2.3D && !rim;
            if (rim) { // it widens under the battlements
                p(r, x, top - 1, z, Stone.stair(s.trimStairs(), Stone.out(dx, dz).getOpposite(), true));
                p(r, x, top, z, s.wall(x, top, z).defaultBlockState());
                p(r, x, top + 1, z, Math.floorMod(x + z, 2) == 0 ? s.wall(x, top + 1, z).defaultBlockState() : Stone.slab(s.trimSlab(), false));
                continue;
            }
            for (int y = low - 2; y < top; y++) {
                boolean way = shell && (y == w || y == w + 1) && out(r, x, z) <= -1.0D && out(r, x, z) > -3.0D; // the walk goes through
                boolean in = shell && (y == door || y == door + 1) && out(r, x, z) < -3.0D && Math.abs(dx + Integer.signum(t.getX()) * 2) <= 1 && Math.abs(dz + Integer.signum(t.getZ()) * 2) <= 1;
                boolean slit = shell && y == w + 1 && (dx == 0 || dz == 0) && out(r, x, z) > -1.0D;
                if (shell) p(r, x, y, z, (way || in || slit ? Blocks.AIR : y == w - 1 || y == top - 1 ? s.trim() : s.wall(x, y, z)).defaultBlockState());
                else p(r, x, y, z, (y < door ? s.wall() : y == w - 1 ? s.floor() : Blocks.AIR).defaultBlockState());
            }
            p(r, x, top - 1, z, s.floor().defaultBlockState());
            for (int y = top; y <= top + 4; y++) p(r, x, y, z, Blocks.AIR.defaultBlockState());
        }
        // a ladder against the outer side, from the door to the roof
        Direction in = Math.abs(t.getX()) >= Math.abs(t.getZ()) ? (t.getX() > 0 ? Direction.WEST : Direction.EAST) : t.getZ() > 0 ? Direction.NORTH : Direction.SOUTH;
        int lx = t.getX() - in.getStepX() * 2, lz = t.getZ() - in.getStepZ() * 2;
        for (int y = door; y < top; y++) {
            p(r, lx - in.getStepX(), y, lz - in.getStepZ(), s.wall().defaultBlockState());
            p(r, lx, y, lz, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, in));
        }
        p(r, t.getX(), w - 2, t.getZ(), s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        p(r, t.getX(), top - 2, t.getZ(), s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        Direction by = in.getClockWise();
        p(r, t.getX() + by.getStepX() * 2, w, t.getZ() + by.getStepZ() * 2, Blocks.BARREL.defaultBlockState());
        p(r, t.getX() + by.getStepX() * 2, door, t.getZ() + by.getStepZ() * 2, Blocks.HAY_BLOCK.defaultBlockState());
        r.towers.add(new BlockPos(t.getX(), top - m.getY(), t.getZ()));
    }

    private static void p(Ring r, int x, int y, int z, BlockState s) {
        r.plan.set(x, y - r.mid.getY(), z, s);
    }

    // ==== Asked for, and found ====

    static int emeralds(Ring r) {
        return 8 + r.length * r.high / (4 * HIGH);
    }

    static int tribute(Ring r) {
        return 1 + r.length / 24;
    }

    private record Quote(BlockPos heart, long until) {
    }

    private static final Map<UUID, Quote> QUOTES = new HashMap<>();

    /** Says what it costs; the second time within half a minute, builds it. */
    static int order(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos heart = heart(level, p.blockPosition(), p.getUUID());
        if (heart == null) return Kit.fail(p, "wall.no_village");
        if (Grand.busy(p.getUUID())) return Kit.fail(p, "work.busy");
        return order(p, ring(level, heart), heart);
    }

    static int order(ServerPlayer p, Ring r, BlockPos heart) {
        ServerLevel level = p.serverLevel();
        if (!draw(level, r, Bands.culture(level, heart))) return Kit.fail(p, "wall.ground");
        if (r.gaps * 3 > r.length * 2) return Kit.fail(p, "wall.already");
        for (BlockPos t : r.towers) if (!Grand.allowed(level, p, r.mid.offset(t.getX(), 0, t.getZ()))) return Kit.fail(p, "protected");
        Quote q = QUOTES.get(p.getUUID());
        boolean plans = Grand.drawings(p, "wall");
        tallestegg.guardvillagers.common.entities.Guard master = Engineers.idle(p, false, Trade.need("muralla"));
        if (master == null) return Kit.fail(p, "engineer.none");
        if (!Trade.able(p, master, "muralla", plans)) return 0;
        int half = plans ? 2 : 1, rank = net.hfstack.rallyguard.veterancy.Veterancy.rank(master), e = Trade.price(emeralds(r) / half, rank), t = Trade.price((tribute(r) + half - 1) / half, rank);
        if (q == null || !q.heart.equals(heart) || q.until < level.getGameTime()) {
            QUOTES.put(p.getUUID(), new Quote(heart, level.getGameTime() + 600));
            return Kit.ok(p, "wall.quote", r.length, r.towers.size(), r.gates.size(), e, t);
        }
        if (!Grand.charge(p, e, t)) return Kit.fail(p, "work.poor", e, t);
        QUOTES.remove(p.getUUID());
        Grand.raise(level, r.mid, r.plan, () -> Kit.tell(level.getServer(), p.getUUID(), Kit.text("wall.done", r.towers.size()).withStyle(net.minecraft.ChatFormatting.GOLD)));
        Grand.hire(p.getUUID(), master, true);
        Chronicle.add(level, "wall", p.getGameProfile().getName());
        return Kit.ok(p, "wall.start");
    }

    /** Villages already looked at, walled or not. */
    static final class Seen extends net.minecraft.world.level.saveddata.SavedData {
        final java.util.Set<Long> bells = new java.util.HashSet<>();

        static Seen get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(new Factory<>(Seen::new, (t, r) -> {
                Seen s = new Seen();
                for (long l : t.getLongArray("Bells")) s.bells.add(l);
                return s;
            }, null), "rallyguard_walled");
        }

        @Override
        public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
            tag.putLongArray("Bells", bells.stream().mapToLong(Long::longValue).toArray());
            return tag;
        }
    }

    /** One village in three, before anybody gets near enough to see it done: nobody has lived round its bell for more than five minutes. */
    static void seek(ServerLevel level) {
        if (Grand.busy() || level.players().isEmpty()) return;
        ServerPlayer p = level.players().get(level.random.nextInt(level.players().size()));
        Seen seen = Seen.get(level);
        BlockPos bell = level.getPoiManager().getInRange(t -> t.is(PoiTypes.MEETING), p.blockPosition(), 176, PoiManager.Occupancy.ANY).map(x -> x.getPos().immutable())
                .filter(b -> !seen.bells.contains(b.asLong())).min(java.util.Comparator.comparingDouble(b -> b.distSqr(p.blockPosition()))).orElse(null);
        if (bell == null) return;
        double near = Kit.nearestPlayer(level, net.minecraft.world.phys.Vec3.atCenterOf(bell));
        boolean lived = level.isLoaded(bell) && level.getChunkAt(bell).getInhabitedTime() > 6000L;
        if (near > 104.0D && !lived) for (int x = -72; x <= 72; x += 16) for (int z = -72; z <= 72; z += 16) if (!level.isLoaded(bell.offset(x, 0, z))) return; // still far: later
        seen.bells.add(bell.asLong());
        seen.setDirty();
        if (near < 96.0D || lived || level.random.nextInt(3) != 0 || HqRegistry.get(level).all().stream().anyMatch(h -> h.dimension.equals(Kit.dimension(level)) && h.pos.closerThan(bell, 128.0D))) return;
        wild(level, bell);
    }

    /** A village nobody has seen yet may have been walled long ago. */
    static boolean wild(ServerLevel level, BlockPos bell) {
        Ring r = ring(level, bell);
        if (!draw(level, r, Bands.culture(level, bell)) || r.gaps * 6 > r.length || r.towers.size() < 5) return false;
        Grand.raise(level, r.mid, r.plan, () -> {
        });
        return true;
    }
}
