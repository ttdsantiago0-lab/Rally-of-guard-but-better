package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2027-01-01 (David: "mejora conducción aérea"): a guard at the helm of a ship of Create Aeronautics. {@code /piloto} seats
 * one by the nearest steering wheel; from there it only has what a player has: it turns the wheel, moves the throttle
 * levers, and the ship does what it was built to do. Nothing is pushed or teleported. Every ship is different, so it learns
 * this one as it goes: what each lever works (by following its redstone; {@code /piloto palanca} tells it otherwise),
 * which way the wheel turns it, which end goes first. It slows down before it arrives and stops short of ground, buildings
 * and other ships. If it leaves the seat the throttle closes.
 */
public final class Pilots {
    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final String TAG = "rallyguard:pilot", ROLE = "rallyguard:lever";
    private static final double SEARCH = 24.0D, SEAT = 4.5D;

    enum Course {HOLD, GO, FOLLOW}

    enum Works {THRUST, LIFT}

    private static final class Lever {
        BlockPos pos;
        Works works;
        /** A signal stops what it works (an analog transmission, a clutch), and a clutch knows only yes and no. */
        boolean brake, binary;
        /** Nobody said so: it was guessed. */
        boolean guess;
        int set = -1;
    }

    static final class Helm {
        UUID owner;
        String dimension;
        BlockPos wheel;
        Course course = Course.HOLD;
        Vec3 to;
        double height = Double.NaN;
        final List<Lever> levers = new ArrayList<>();
        // learnt
        int turn = 1, nose = 1;
        // what it sees
        Vec3 last;
        double yaw, rate, rateBefore, ahead, climb, speed, speedBefore;
        // what it does
        double power, lift, wheelAt, ask;
        boolean arrived, blocked, told, still;
        int wrongTurn, backwards, runaway, dead, flips;
        double over = Double.NaN;
        long overUntil;
        double wanted, free = 999.0D;

        boolean has(Works w) {
            return levers.stream().anyMatch(l -> l.works == w);
        }
    }

    static final Map<UUID, Helm> HELMS = new HashMap<>();

    static boolean ready() {
        return RallyConfig.on(RallyConfig.PILOTS) && Decks.ready() && Seats.ready();
    }

    private static String id(BlockState s) {
        return BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();
    }

    private static boolean wheel(BlockEntity b) {
        return b != null && id(b.getBlockState()).equals("simulated:steering_wheel");
    }

    private static boolean lever(BlockEntity b) {
        return b != null && (id(b.getBlockState()).equals("simulated:throttle_lever") || id(b.getBlockState()).equals("create:analog_lever"));
    }

    // ==== Getting to know the ship ====

    /** Follows the redstone from a lever to the first machine it works. */
    @Nullable
    private static Lever read(ServerLevel level, BlockEntity b, boolean alone) {
        Lever l = new Lever();
        l.pos = b.getBlockPos();
        Deque<BlockPos> todo = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>(List.of(l.pos));
        for (Direction d : Direction.values()) todo.add(l.pos.relative(d));
        boolean first = true;
        BlockState own = b.getBlockState();
        for (int n = 0; n < 160 && !todo.isEmpty(); n++) {
            BlockPos q = todo.removeFirst();
            if (!seen.add(q)) continue;
            BlockState s = level.getBlockState(q);
            switch (id(s)) {
                case "aeronautics:adjustable_burner", "aeronautics:steam_vent" -> l.works = Works.LIFT;
                case "simulated:analog_transmission" -> {
                    l.works = Works.THRUST;
                    l.brake = true;
                }
                case "create:clutch" -> {
                    l.works = Works.THRUST;
                    l.brake = l.binary = true;
                }
                default -> {
                    boolean wire = s.getBlock() instanceof RedStoneWireBlock, on = wire || s.getBlock() instanceof DiodeBlock;
                    boolean held = !on && seen.size() <= 7 && s.isRedstoneConductor(level, q) && q.equals(l.pos.relative(attached(own))); // what it is fixed to carries its signal
                    if (on || held) for (Direction d : Direction.values()) {
                        todo.add(q.relative(d));
                        if (wire && d.getAxis().isHorizontal()) {
                            todo.add(q.relative(d).above());
                            todo.add(q.relative(d).below());
                        }
                    }
                }
            }
            if (l.works != null) break;
        }
        String said = b.getPersistentData().getString(ROLE);
        if (said.equals("none")) return null;
        if (!said.isEmpty()) l.works = Works.valueOf(said);
        else if (l.works == null) {
            if (!alone) return null;
            l.works = Works.THRUST;
            l.guess = true;
        }
        if (l.guess && inverted(own)) l.brake = true;
        return l;
    }

    private static Direction attached(BlockState s) {
        if (!s.hasProperty(BlockStateProperties.ATTACH_FACE)) return Direction.DOWN;
        return switch (s.getValue(BlockStateProperties.ATTACH_FACE)) {
            case FLOOR -> Direction.DOWN;
            case CEILING -> Direction.UP;
            case WALL -> s.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? s.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite() : Direction.DOWN;
        };
    }

    private static boolean inverted(BlockState s) {
        return s.hasProperty(BlockStateProperties.INVERTED) ? s.getValue(BlockStateProperties.INVERTED)
                : s.getProperties().stream().anyMatch(p -> p.getName().equals("inverted") && Boolean.TRUE.equals(s.getValue(p)));
    }

    private static void study(ServerLevel level, Object ship, Helm h) {
        h.levers.clear();
        List<BlockEntity> all = Decks.machines(level, ship).stream().filter(Pilots::lever).toList();
        for (BlockEntity b : all) {
            Lever l = read(level, b, all.size() == 1);
            if (l != null) h.levers.add(l);
        }
        for (Lever l : h.levers) if (l.works == Works.LIFT) h.lift = value(level, l);
    }

    // ==== The controls ====

    private static double value(ServerLevel level, Lever l) {
        if (!lever(level.getBlockEntity(l.pos))) return 0.0D;
        int s = (int) Reflect.call(level.getBlockEntity(l.pos), "getState");
        return (l.brake ? 15 - s : s) / 15.0D;
    }

    /** Moves the lever as a hand would: the signal it gives is the one that lets that much through. */
    private static boolean move(ServerLevel level, Lever l, double much) {
        BlockEntity b = level.getBlockEntity(l.pos);
        if (!lever(b)) return false;
        int out = l.binary ? (much > 0.03D ? 15 : 0) : (int) Math.round(Mth.clamp(much, 0.0D, 1.0D) * 15.0D);
        if (l.brake) out = 15 - out;
        int now = (int) Reflect.call(b, "getState");
        if (now == out) return false;
        if (id(b.getBlockState()).equals("simulated:throttle_lever")) Reflect.call(b, "setSignal", inverted(b.getBlockState()) ? 15 - out : out);
        else for (int i = now; i != out; i += Integer.signum(out - now)) Reflect.call(b, "changeState", out < now);
        l.set = out;
        return true;
    }

    /** Degrees to either side, as far as that wheel goes. */
    private static void turn(ServerLevel level, Helm h, double share) {
        BlockEntity b = level.getBlockEntity(h.wheel);
        if (!wheel(b)) return;
        int limit = (int) Reflect.call(Reflect.get(b, "angleInput"), "getValue");
        float angle = (float) (Mth.clamp(share, -1.0D, 1.0D) * limit * h.turn);
        h.wheelAt = angle;
        if (Math.abs((float) Reflect.get(b, "targetAngleToUpdate") - angle) < limit * 0.04F && (angle != 0.0F || (float) Reflect.get(b, "targetAngleToUpdate") == 0.0F)) return;
        Reflect.set(b, "targetAngleToUpdate", angle);
        Reflect.call(b, "notifyUpdate");
    }

    private static void release(ServerLevel level, Helm h) {
        try {
            if (Decks.at(level, h.wheel) == null) return;
            for (Lever l : h.levers) if (l.works == Works.THRUST) move(level, l, 0.0D);
            turn(level, h, 0.0D);
            if (wheel(level.getBlockEntity(h.wheel))) Reflect.call(level.getBlockEntity(h.wheel), "stopHolding");
        } catch (RuntimeException e) {
            LOG.warn("[PILOT] release", e);
        }
    }

    // ==== Flying ====

    private static double yaw(Vec3 v) {
        return Math.toDegrees(Math.atan2(-v.x, v.z));
    }

    private static Vec3 bow(ServerLevel level, Object ship, Helm h) {
        BlockState s = level.getBlockState(h.wheel);
        Direction d = s.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? s.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite() : Direction.NORTH; // the wheel faces whoever holds it
        Vec3 v = Decks.turned(ship, Vec3.atLowerCornerOf(d.getNormal())).multiply(h.nose, 0.0D, h.nose);
        return v.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : v.normalize();
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !ready()) return;
        long now = level.getGameTime();
        if (now % 40 == 21) for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) if (g.getPersistentData().contains(TAG) && !HELMS.containsKey(g.getUUID())) load(level, g);
        if (HELMS.isEmpty()) return;
        String here = Kit.dimension(level);
        for (Map.Entry<UUID, Helm> x : List.copyOf(HELMS.entrySet())) {
            Helm h = x.getValue();
            if (!h.dimension.equals(here)) continue;
            try {
                fly(level, x.getKey(), h, now);
            } catch (RuntimeException | LinkageError e) { // another version of those mods: hands off
                LOG.warn("[PILOT] leaves the helm", e);
                leave(level, x.getKey(), h);
            }
        }
    }

    private static void leave(ServerLevel level, UUID id, Helm h) {
        HELMS.remove(id);
        release(level, h);
        if (level.getEntity(id) instanceof Guard g) g.getPersistentData().remove(TAG);
    }

    private static void fly(ServerLevel level, UUID id, Helm h, long now) {
        if (!(level.getEntity(id) instanceof Guard g)) return;
        Object ship = Decks.at(level, h.wheel);
        if (!g.isAlive() || !g.isPassenger() || !h.owner.equals(GuardOwnership.getOwner(g)) || ship == null || !wheel(level.getBlockEntity(h.wheel))) {
            leave(level, id, h);
            Kit.tell(level.getServer(), h.owner, Kit.text("pilot.left", g.getDisplayName()).withStyle(ChatFormatting.RED));
            return;
        }
        Vec3 at = Decks.centre(ship), bow = bow(level, ship, h);
        double yaw = yaw(bow);
        if (h.last == null) {
            h.last = at;
            h.yaw = yaw;
            if (h.to == null) h.to = at;
            if (Double.isNaN(h.height)) h.height = at.y;
        }
        Vec3 v = at.subtract(h.last).scale(20.0D); // blocks per second
        h.ahead += (v.dot(bow) - h.ahead) * 0.2D;
        h.climb += (v.y - h.climb) * 0.1D;
        h.speed += (v.horizontalDistance() - h.speed) * 0.2D;
        h.rate += (Mth.wrapDegrees(yaw - h.yaw) * 20.0D - h.rate) * 0.2D; // degrees per second
        h.last = at;
        h.yaw = yaw;
        int rank = Veterancy.rank(g), beat = Math.max(3, 9 - rank);
        if ((now + id.hashCode()) % beat != 0) return;
        if (now % 400 < beat) study(level, ship, h); // somebody rebuilt it meanwhile

        AABB box = Decks.bounds(ship);
        double half = Math.max(box.getXsize(), box.getZsize()) / 2.0D;
        boolean follows = h.course == Course.FOLLOW;
        if (follows) {
            ServerPlayer p = Kit.player(level.getServer(), h.owner);
            if (p == null || p.level() != level) h.to = at;
            else {
                Vec3 there = Decks.world(level, p.position());
                if (box.inflate(2.0D).contains(there)) h.to = at; // aboard: nobody to follow
                else {
                    h.to = there;
                    h.height = there.y + 8.0D;
                }
            }
        }
        double far = Kit.flat(h.to, at), near = half + (follows ? 10.0D : h.course == Course.GO ? 4.0D : 6.0D);
        if (far < near) {
            if (!h.arrived && h.course == Course.GO) {
                Kit.tell(level.getServer(), h.owner, Kit.text("pilot.arrived", g.getDisplayName()).withStyle(ChatFormatting.GREEN));
                h.course = Course.HOLD;
                save(g, h);
            }
            h.arrived = true;
        } else if (far > near + 10.0D || h.course == Course.GO) h.arrived = false;
        boolean going = !h.arrived;
        double off = Mth.wrapDegrees(yaw(h.to.subtract(at)) - yaw), most = 5.0D + 1.5D * rank;
        double want = going ? Mth.clamp((far - near) * (0.14D + 0.02D * rank), 1.0D, most) * (Math.abs(off) > 60.0D ? 0.3D : Math.abs(off) > 25.0D ? 0.6D : 1.0D) : 0.0D;

        // Never into anything
        h.free = 999.0D;
        double top = Double.NaN;
        if (going || h.speed > 0.5D) {
            double look = 10.0D + h.speed * (3.0D + 0.4D * rank);
            double[] a = ahead(level, ship, box, bow, half, look), b = h.speed > 1.0D ? ahead(level, ship, box, v.multiply(1, 0, 1).normalize(), half, look) : a;
            if (b != null && (a == null || b[0] < a[0])) a = b;
            if (a != null) {
                h.free = a[0];
                top = a[1];
                want = Math.min(want, h.free < 5.0D ? 0.0D : (h.free - 4.0D) * 0.2D);
            }
        }
        if (!Double.isNaN(top) && h.has(Works.LIFT)) {
            h.over = top + 6.0D + at.y - box.minY;
            h.overUntil = now + 300;
        }
        boolean stuck = going && h.free < 5.0D; // with a lever for the height it also tries to rise over it
        if (stuck && !h.blocked) Kit.tell(level.getServer(), h.owner, Kit.text("pilot.blocked", g.getDisplayName()).withStyle(ChatFormatting.YELLOW));
        h.blocked = stuck || h.blocked && h.free < 9.0D;
        h.wanted = want;

        // Throttle
        if (want <= 0.0D || h.ahead > want * 1.4D + 0.5D) h.power = 0.0D;
        else h.power = Mth.clamp(h.power + Mth.clamp((want - h.ahead) * 0.05D, -0.2D, 0.1D), 0.07D, 1.0D);
        boolean moved = false;
        for (Lever l : h.levers) if (l.works == Works.THRUST) moved |= move(level, l, h.power);

        // Wheel: where it will point in a moment, not where it points
        double soon = off - h.rate * (1.2D + 0.1D * rank);
        h.ask = !going || Math.abs(soon) < 3.0D && Math.abs(off) < 5.0D ? 0.0D : Mth.clamp(soon / 35.0D, -1.0D, 1.0D);
        turn(level, h, h.ask);

        // Height
        if (h.has(Works.LIFT)) {
            double goal = now < h.overUntil ? Math.max(h.height, h.over) : h.height, up = Mth.clamp((goal - at.y) * 0.2D, -2.0D, 2.5D);
            h.lift = Mth.clamp(h.lift + Mth.clamp((up - h.climb) * 0.02D, -0.04D, 0.04D), 0.0D, 1.0D);
            for (Lever l : h.levers) if (l.works == Works.LIFT) moved |= move(level, l, h.lift);
        }
        if (moved) g.swing(InteractionHand.MAIN_HAND);
        learn(level, g, h, beat);
    }

    private static void learn(ServerLevel level, Guard g, Helm h, int beat) {
        double gain = h.rate - h.rateBefore;
        h.rateBefore = h.rate;
        // It turns the other way, and ever faster or as fast
        if (Math.abs(h.ask) > 0.3D && h.rate * h.ask < 0.0D && Math.abs(h.rate) > 0.6D && gain * h.ask <= 0.0D) h.wrongTurn += beat;
        else h.wrongTurn = Math.max(0, h.wrongTurn - beat);
        if (h.wrongTurn > 50) {
            h.turn = -h.turn;
            h.wrongTurn = 0;
        }
        h.backwards = h.power > 0.25D && h.ahead < -0.5D && h.free > 900.0D ? h.backwards + beat : 0;
        if (h.backwards > 100) { // it goes the other end first
            h.nose = -h.nose;
            h.backwards = 0;
            h.ahead = -h.ahead;
        }
        h.runaway = h.power == 0.0D && h.speed > 0.8D && h.speed >= h.speedBefore - 0.002D * beat ? h.runaway + beat : 0;
        h.speedBefore = h.speed;
        if (h.runaway > 120 && h.flips < 2) { // closed, and it gathers way: that lever works the other way round
            for (Lever l : h.levers) if (l.works == Works.THRUST && l.guess) l.brake = !l.brake;
            h.flips++;
            h.runaway = 0;
        }
        h.dead = h.power > 0.9D && h.speed < 0.15D ? h.dead + beat : 0;
        if (h.dead > 300 && !h.told) {
            h.told = true;
            Kit.tell(level.getServer(), h.owner, Kit.text("pilot.dead", g.getDisplayName()).withStyle(ChatFormatting.YELLOW));
        }
    }

    /** {free blocks before the first thing in the way, how high it is}, or null. Chunks that aren't there stop it too: nobody sails into the dark. */
    @Nullable
    private static double[] ahead(ServerLevel level, Object ship, AABB box, Vec3 dir, double half, double look) {
        Vec3 c = box.getCenter(), side = new Vec3(-dir.z, 0.0D, dir.x);
        for (double s = half * 0.5D; s <= half + look; s += 2.0D) for (int lane = -2; lane <= 2; lane++) {
            double w = lane * 0.5D * Math.min(box.getXsize(), box.getZsize()) / 2.0D;
            int x = Mth.floor(c.x + dir.x * s + side.x * w), z = Mth.floor(c.z + dir.z * s + side.z * w);
            LevelChunk k = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
            if (k == null) return new double[]{Math.max(0.0D, s - half), Double.NaN};
            int top = k.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15);
            if (top + 1 < box.minY - 1.5D) continue;
            if (top > box.maxY + 2.0D) { // perhaps only something above it
                boolean hit = false;
                BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
                for (int y = Mth.floor(box.minY - 1.5D); y <= box.maxY + 1.0D && !hit; y++) hit = k.getBlockState(q.set(x, y, z)).blocksMotion();
                if (!hit) continue;
            }
            return new double[]{Math.max(0.0D, s - half), top};
        }
        for (Object o : Decks.near(level, box.move(dir.scale(look)).minmax(box))) {
            if (o == ship) continue;
            AABB b = Decks.bounds(o);
            if (b.intersects(box.inflate(0.5D))) continue; // moored to it, or towed
            double d = b.getCenter().subtract(c).multiply(1, 0, 1).dot(dir) - half - Math.max(b.getXsize(), b.getZsize()) / 2.0D;
            if (d < look) return new double[]{Math.max(0.0D, d), b.maxY};
        }
        return null;
    }

    // ==== Kept with the guard ====

    private static void save(Guard g, Helm h) {
        CompoundTag t = new CompoundTag();
        t.putUUID("Owner", h.owner);
        t.putLong("Wheel", h.wheel.asLong());
        t.putString("Course", h.course.name());
        if (h.to != null) {
            t.putDouble("X", h.to.x);
            t.putDouble("Z", h.to.z);
        }
        if (!Double.isNaN(h.height)) t.putDouble("Y", h.height);
        t.putInt("Turn", h.turn);
        t.putInt("Nose", h.nose);
        g.getPersistentData().put(TAG, t);
    }

    private static void load(ServerLevel level, Guard g) {
        CompoundTag t = g.getPersistentData().getCompound(TAG);
        BlockPos w = BlockPos.of(t.getLong("Wheel"));
        Object ship = Decks.at(level, w);
        if (!t.hasUUID("Owner") || ship != null && !g.isPassenger()) g.getPersistentData().remove(TAG);
        if (!t.hasUUID("Owner") || ship == null || !g.isPassenger() || !wheel(level.getBlockEntity(w))) return;
        Helm h = take(level, g, t.getUUID("Owner"), w, ship);
        h.course = Course.valueOf(t.getString("Course"));
        if (t.contains("X")) h.to = new Vec3(t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z"));
        if (t.contains("Y")) h.height = t.getDouble("Y");
        h.turn = t.getInt("Turn") < 0 ? -1 : 1;
        h.nose = t.getInt("Nose") < 0 ? -1 : 1;
        save(g, h);
    }

    private static Helm take(ServerLevel level, Guard g, UUID owner, BlockPos wheel, Object ship) {
        HELMS.entrySet().removeIf(x -> x.getValue().wheel.equals(wheel));
        Helm h = new Helm();
        h.owner = owner;
        h.dimension = Kit.dimension(level);
        h.wheel = wheel;
        study(level, ship, h);
        Reflect.call(level.getBlockEntity(wheel), "startHolding");
        HELMS.put(g.getUUID(), h);
        save(g, h);
        return h;
    }

    // ==== Orders ====

    /** The steering wheel the player means: the one it looks at, or the nearest. */
    @Nullable
    private static BlockEntity find(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (p.pick(6.0D, 1.0F, false) instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK && wheel(level.getBlockEntity(b.getBlockPos())) && Decks.at(level, b.getBlockPos()) != null) return level.getBlockEntity(b.getBlockPos());
        Vec3 me = Decks.world(level, p.position());
        BlockEntity best = null;
        double near = SEARCH * SEARCH;
        for (Object ship : Decks.near(level, new AABB(me, me).inflate(SEARCH))) for (BlockEntity b : Decks.machines(level, ship)) {
            if (!wheel(b)) continue;
            double d = Decks.world(level, b.getBlockPos()).distanceToSqr(me);
            if (d >= near) continue;
            near = d;
            best = b;
        }
        return best;
    }

    static int sit(ServerPlayer p) {
        if (!ready()) return Kit.fail(p, "pilot.none");
        ServerLevel level = p.serverLevel();
        BlockEntity w = find(p);
        if (w == null) return Kit.fail(p, "pilot.no_wheel");
        Object ship = Decks.at(level, w.getBlockPos());
        UUID whose = Decks.owner(ship);
        if (whose != null && !whose.equals(p.getUUID()) && !WarRegistry.allied(level, p.getUUID(), whose)) return Kit.fail(p, "pilot.foreign");
        Direction back = w.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Vec3 stand = Vec3.atCenterOf(w.getBlockPos().relative(back));
        List<BlockPos> seats = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(w.getBlockPos().offset(-4, -2, -4), w.getBlockPos().offset(4, 2, 4))) if (Seats.isSeat(level.getBlockState(q)) && q.closerToCenterThan(Vec3.atCenterOf(w.getBlockPos()), SEAT)) seats.add(q.immutable());
        if (seats.isEmpty()) return Kit.fail(p, "pilot.no_seat");
        seats.sort(Comparator.comparingDouble(q -> Vec3.atCenterOf(q).distanceToSqr(stand)));
        Guard g = null;
        for (BlockPos q : seats) { // somebody already sits there
            for (Entity s : level.getEntities((Entity) null, new AABB(q).inflate(0.1D), e -> e.getFirstPassenger() instanceof Guard x && GuardOwnership.isOwnedBy(x, p.getUUID()))) if (g == null) g = (Guard) s.getFirstPassenger();
            if (g != null) break;
        }
        if (g == null) {
            List<Guard> men = Seats.waiting(p);
            if (men.isEmpty()) men = Kit.chosen(p, 32.0D, 20).stream().filter(x -> !x.isPassenger()).toList();
            Guard best = men.stream().max(Comparator.comparingInt(Veterancy::rank)).orElse(null);
            if (best == null) return Kit.fail(p, "seats.nobody");
            for (BlockPos q : seats) if (Seats.sit(level, q, best)) {
                g = best;
                break;
            }
            if (g == null) return Kit.fail(p, "seats.full");
        }
        return aboard(p, level, g, w, ship);
    }

    private static int aboard(ServerPlayer p, ServerLevel level, Guard g, BlockEntity w, Object ship) {
        HELMS.remove(g.getUUID());
        Helm h = take(level, g, p.getUUID(), w.getBlockPos(), ship);
        long gas = h.levers.stream().filter(l -> l.works == Works.THRUST).count(), up = h.levers.size() - gas;
        Kit.ok(p, "pilot.on", g.getDisplayName());
        if (gas == 0) Kit.fail(p, "pilot.no_throttle");
        else Kit.ok(p, "pilot.levers", gas, up);
        if (up == 0) Kit.fail(p, "pilot.no_lift");
        return 1;
    }

    /** The helm of this player's it means: the ship it is on, or the nearest. */
    @Nullable
    static Map.Entry<UUID, Helm> mine(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 me = Decks.world(level, p.position());
        return HELMS.entrySet().stream().filter(x -> x.getValue().owner.equals(p.getUUID()) && x.getValue().dimension.equals(Kit.dimension(level)) && level.getEntity(x.getKey()) instanceof Guard)
                .min(Comparator.comparingDouble(x -> Decks.world(level, x.getValue().wheel).distanceToSqr(me))).orElse(null);
    }

    static int order(ServerPlayer p, Course what, @Nullable Vec3 to) {
        if (!ready()) return Kit.fail(p, "pilot.none");
        Map.Entry<UUID, Helm> x = mine(p);
        if (x == null) {
            if (sit(p) == 0) return 0;
            x = mine(p);
            if (x == null) return 0;
        }
        ServerLevel level = p.serverLevel();
        Guard g = (Guard) level.getEntity(x.getKey());
        Helm h = x.getValue();
        Object ship = Decks.at(level, h.wheel);
        if (ship == null) return Kit.fail(p, "pilot.no_wheel");
        Vec3 at = Decks.centre(ship);
        h.course = what;
        h.to = what == Course.HOLD || to == null ? at : to;
        if (what == Course.HOLD) h.height = at.y;
        h.arrived = h.blocked = h.told = false;
        save(g, h);
        if (what == Course.GO) return Kit.ok(p, "pilot.go", g.getDisplayName(), (int) h.to.x, (int) h.to.z, Math.round(Kit.flat(h.to, at)));
        return Kit.ok(p, what == Course.HOLD ? "pilot.hold" : "pilot.follow", g.getDisplayName());
    }

    private static int look(ServerPlayer p) {
        HitResult hit = p.pick(256.0D, 1.0F, false);
        Vec3 to = p.getEyePosition().add(p.getViewVector(1.0F).multiply(1, 0, 1).normalize().scale(200.0D)); // at the sky: that way
        if (hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK && Decks.at(p.level(), b.getBlockPos()) == null) to = hit.getLocation();
        return order(p, Course.GO, to);
    }

    private static int home(ServerPlayer p) {
        String here = Kit.dimension(p.serverLevel());
        HqRegistry.Hq q = HqRegistry.get(p.serverLevel()).ownedBy(p.getUUID()).stream().filter(x -> x.dimension.equals(here)).min(Comparator.comparingDouble(x -> x.pos.distToCenterSqr(p.position()))).orElse(null);
        return q == null ? Kit.fail(p, "pilot.no_hq") : order(p, Course.GO, Vec3.atCenterOf(q.pos));
    }

    private static int height(ServerPlayer p, int y) {
        Map.Entry<UUID, Helm> x = ready() ? mine(p) : null;
        if (x == null) return Kit.fail(p, "pilot.nobody");
        if (!x.getValue().has(Works.LIFT)) return Kit.fail(p, "pilot.no_lift");
        x.getValue().height = y;
        save((Guard) p.serverLevel().getEntity(x.getKey()), x.getValue());
        return Kit.ok(p, "pilot.height", y);
    }

    /** What the lever it looks at is for, when the redstone doesn't say it. */
    private static int role(ServerPlayer p, String role) {
        ServerLevel level = p.serverLevel();
        if (!(p.pick(6.0D, 1.0F, false) instanceof BlockHitResult b) || !lever(level.getBlockEntity(b.getBlockPos()))) return Kit.fail(p, "pilot.look_lever");
        BlockEntity e = level.getBlockEntity(b.getBlockPos());
        e.getPersistentData().putString(ROLE, role);
        e.setChanged();
        Object ship = Decks.at(level, b.getBlockPos());
        if (ship != null) for (Helm h : HELMS.values()) if (Decks.at(level, h.wheel) == ship) study(level, ship, h);
        return Kit.ok(p, "pilot.role." + role.toLowerCase(Locale.ROOT));
    }

    private static int down(ServerPlayer p) {
        Map.Entry<UUID, Helm> x = ready() ? mine(p) : null;
        if (x == null) return Kit.fail(p, "pilot.nobody");
        ServerLevel level = p.serverLevel();
        Component name = level.getEntity(x.getKey()).getDisplayName();
        leave(level, x.getKey(), x.getValue());
        return Kit.ok(p, "pilot.off", name);
    }

    private interface Order {
        int run(ServerPlayer p);
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> run(Order o) {
        return c -> o.run(c.getSource().getPlayerOrException());
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("piloto").executes(run(Pilots::sit))
                .then(Commands.literal("aqui").executes(run(Pilots::sit)))
                .then(Commands.literal("ir").executes(run(Pilots::look)).then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    return order(p, Course.GO, new Vec3(IntegerArgumentType.getInteger(c, "x") + 0.5D, p.getY(), IntegerArgumentType.getInteger(c, "z") + 0.5D));
                }))))
                .then(Commands.literal("cuartel").executes(run(Pilots::home)))
                .then(Commands.literal("seguir").executes(run(p -> order(p, Course.FOLLOW, null))))
                .then(Commands.literal("quieto").executes(run(p -> order(p, Course.HOLD, null))))
                .then(Commands.literal("altura").then(Commands.argument("y", IntegerArgumentType.integer(-64, 1000)).executes(c -> height(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "y")))))
                .then(Commands.literal("palanca").then(Commands.literal("gas").executes(run(p -> role(p, "THRUST")))).then(Commands.literal("altura").executes(run(p -> role(p, "LIFT")))).then(Commands.literal("nada").executes(run(p -> role(p, "none")))))
                .then(Commands.literal("dejar").executes(run(Pilots::down))));
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        HELMS.clear();
    }
}
