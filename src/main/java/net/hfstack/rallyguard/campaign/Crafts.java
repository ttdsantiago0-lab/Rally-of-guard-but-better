package net.hfstack.rallyguard.campaign;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * 2026-12-31: what the engineers know how to make by themselves, each by its trade. The shipwright: a pier and a ship (Small
 * Ships' if it is there). The mechanic, with Create: a windmill that grinds, sails and all. The siege engineer: a catapult
 * ({@link Catapults}). They take the wood and stone from chests within ten blocks or from the commander's own pack, and pay before starting.
 */
public final class Crafts {
    private static final Logger LOG = LogUtils.getLogger();
    private static final double STORE = 10.0D;

    record Need(String name, Predicate<ItemStack> what, int count) {
    }

    static Need planks(int n) {
        return new Need("planks", s -> s.is(ItemTags.PLANKS) || s.is(ItemTags.LOGS), n);
    }

    static Need stone(int n) {
        return new Need("stone", s -> s.is(Tags.Items.COBBLESTONES) || s.is(Tags.Items.STONES) || s.is(ItemTags.STONE_BRICKS), n);
    }

    static Need wool(int n) {
        return new Need("wool", s -> s.is(ItemTags.WOOL), n);
    }

    static Need iron(int n) {
        return new Need("iron", s -> s.is(Tags.Items.INGOTS_IRON), n);
    }

    static final class Job {
        final ServerLevel level;
        final UUID guard, owner;
        final BlockPos at;
        final Deque<Step> todo = new ArrayDeque<>();
        final Runnable done;
        final int each;
        int waited, left, placed;

        Job(ServerLevel level, UUID guard, UUID owner, BlockPos at, List<Step> steps, int each, int ticks, Runnable done) {
            this.level = level;
            this.guard = guard;
            this.owner = owner;
            this.at = at;
            this.each = each;
            this.left = ticks;
            this.done = done;
            todo.addAll(steps);
        }
    }

    record Step(BlockPos pos, BlockState state) {
    }

    private static final List<Job> JOBS = new ArrayList<>();

    static boolean working(UUID guard) {
        return JOBS.stream().anyMatch(j -> j.guard.equals(guard));
    }

    // ==== What it costs ====

    private static List<Container> stores(ServerLevel level, BlockPos c) {
        List<Container> out = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(c.offset((int) -STORE, -4, (int) -STORE), c.offset((int) STORE, 4, (int) STORE))) if (level.getBlockEntity(q) instanceof Container x) out.add(x);
        return out;
    }

    /** Null when it was paid; otherwise what is missing. */
    @Nullable
    static Component pay(ServerPlayer p, Guard g, Need... needs) {
        if (p.hasInfiniteMaterials()) return null;
        List<Container> from = new ArrayList<>(stores(p.serverLevel(), g.blockPosition()));
        from.add(p.getInventory());
        MutableComponent missing = null;
        for (Need n : needs) {
            int have = 0;
            for (Container c : from) for (int i = 0; i < c.getContainerSize(); i++) if (n.what.test(c.getItem(i))) have += c.getItem(i).getCount();
            if (have < n.count) missing = (missing == null ? Component.empty() : missing.append(", ")).append(Kit.text("craft.need." + n.name, n.count - have));
        }
        if (missing != null) return missing;
        for (Need n : needs) {
            int left = n.count;
            for (Container c : from) for (int i = 0; i < c.getContainerSize() && left > 0; i++) {
                if (!n.what.test(c.getItem(i))) continue;
                left -= c.removeItem(i, left).getCount();
                c.setChanged();
            }
        }
        return null;
    }

    /** {@code each} blocks every quarter of a second once the engineer is there, then {@code ticks} more of hammering. */
    static void start(Guard g, UUID owner, BlockPos at, List<Step> steps, int each, int ticks, Runnable done) {
        JOBS.add(new Job((ServerLevel) g.level(), g.getUUID(), owner, at, steps, each, ticks, done));
        CommandTargeting.disengage(g);
        GuardModes.postAndMove(g, Vec3.atBottomCenterOf(at), 1.1D);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 5 != 3) return;
        for (Job j : JOBS.isEmpty() ? List.<Job>of() : List.copyOf(JOBS)) work(j);
    }

    private static void work(Job j) {
        Guard g = j.level.getEntity(j.guard) instanceof Guard x && x.isAlive() ? x : null;
        if (g == null || !j.owner.equals(GuardOwnership.getOwner(g))) {
            JOBS.remove(j);
            Kit.tell(j.level.getServer(), j.owner, Kit.text("craft.lost"));
            return;
        }
        if (g.getTarget() != null) return;
        if (Kit.flat(g.position(), Vec3.atCenterOf(j.at)) > 5.0D && (j.waited += 5) < 400) {
            if (j.waited % 40 == 5) GuardModes.postAndMove(g, Vec3.atBottomCenterOf(j.at), 1.1D);
            return;
        }
        BlockPos last = null;
        for (int i = 0; i < j.each && !j.todo.isEmpty(); ) {
            Step s = j.todo.poll();
            BlockState was = j.level.getBlockState(s.pos);
            if (was.equals(s.state) || !was.canBeReplaced() && !was.is(Blocks.WATER)) continue; // nobody's block is replaced
            j.level.setBlock(s.pos, s.state, 3);
            last = s.pos;
            j.placed++;
            i++;
        }
        if (last != null) {
            var sound = j.level.getBlockState(last).getSoundType(j.level, last, g);
            j.level.playSound(null, last, sound.getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.9F);
            g.getLookControl().setLookAt(Vec3.atCenterOf(last));
        } else if ((j.left -= 5) % 10 < 5) {
            j.level.playSound(null, g.blockPosition(), j.left % 20 < 10 ? SoundEvents.WOOD_HIT : SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4F, 1.4F);
            j.level.sendParticles(ParticleTypes.CRIT, j.at.getX() + 0.5D, j.at.getY() + 1.0D, j.at.getZ() + 0.5D, 4, 0.6D, 0.4D, 0.6D, 0.1D);
        }
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (!j.todo.isEmpty() || j.left > 0) return;
        JOBS.remove(j);
        GuardModes.postHere(g);
        Trade.learn(j.level, g, 20.0D + j.placed * 0.6D);
        try {
            j.done.run();
        } catch (RuntimeException e) {
            LOG.warn("[rallyguard] an engineer's work could not be finished", e);
        }
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        JOBS.clear();
    }

    // ==== The shipwright ====

    private static boolean water(ServerLevel level, BlockPos p) {
        return level.getFluidState(p).is(FluidTags.WATER) && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && !level.getFluidState(p.above()).is(FluidTags.WATER);
    }

    /** The surface of the water the player looks at, or the nearest open water. */
    @Nullable
    private static BlockPos sea(ServerPlayer p, int room) {
        ServerLevel level = p.serverLevel();
        HitResult hit = level.clip(new ClipContext(p.getEyePosition(), p.getEyePosition().add(p.getViewVector(1.0F).scale(32.0D)), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, p));
        BlockPos at = BlockPos.containing(hit.getLocation());
        BlockPos best = null;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-14, -4, -14), at.offset(14, 3, 14))) {
            if (!water(level, q) || best != null && q.distSqr(at) >= best.distSqr(at)) continue;
            int n = 0;
            for (int x = -room; x <= room; x += room) for (int z = -room; z <= room; z += room) if (water(level, q.offset(x, 0, z))) n++;
            if (n == 9) best = q.immutable();
        }
        return best;
    }

    static int ship(ServerPlayer p, Guard g, String kind) {
        ServerLevel level = p.serverLevel();
        boolean mod = ModList.get().isLoaded("smallships");
        BlockPos at = sea(p, !mod ? 2 : kind.equals("galley") || kind.equals("galleon") || kind.equals("brigg") ? 7 : 5);
        if (at == null) return Kit.fail(p, "craft.no_water");
        EntityType<?> type = mod ? BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath("smallships", kind)).orElse(null) : EntityType.CHEST_BOAT;
        if (type == null) return Kit.fail(p, "craft.no_ship", kind);
        int size = switch (kind) {
            case "galley", "galleon", "brigg" -> 2;
            default -> 1;
        };
        Component missing = mod ? pay(p, g, planks(48 * size), wool(12 * size), iron(4 * size)) : pay(p, g, planks(12));
        if (missing != null) return Kit.fail(p, "craft.missing", missing, (int) STORE);
        BlockPos shore = p.blockPosition();
        float yaw = p.getYRot();
        start(g, p.getUUID(), shore, List.of(), 1, mod ? 200 * size : 80, () -> {
            Entity e = type.create(level);
            if (e == null) return;
            e.moveTo(at.getX() + 0.5D, at.getY() + 1.0D, at.getZ() + 0.5D, yaw, 0.0F);
            if (e instanceof Boat b) b.setVariant(Boat.Type.SPRUCE);
            level.addFreshEntity(e);
            level.sendParticles(ParticleTypes.SPLASH, e.getX(), e.getY(), e.getZ(), 120, 2.0D, 0.3D, 2.0D, 0.2D);
            level.playSound(null, at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.BLOCKS, 1.5F, 0.6F);
            Chronicle.add(level, "ship", p.getGameProfile().getName());
            Kit.ok(p, "craft.ship_done", e.getName());
        });
        return Kit.ok(p, "craft.ship", g.getDisplayName());
    }

    /** Three wide and up to sixteen long over the water ahead, on posts, with lamps. */
    static List<Step> pier(ServerLevel level, BlockPos from, Direction ahead) {
        List<Step> out = new ArrayList<>();
        int y = Integer.MIN_VALUE, edge = -1;
        for (int i = 1; i <= 6 && edge < 0; i++) for (int dy = 0; dy >= -3; dy--) if (water(level, from.relative(ahead, i).above(dy - 1))) {
            edge = i;
            y = from.getY() + dy - 1;
            break;
        }
        if (edge < 0) return out;
        Direction side = ahead.getClockWise();
        for (int i = edge; i < edge + 16; i++) {
            BlockPos row = from.relative(ahead, i).atY(y + 1);
            if (!water(level, row.below())) break;
            for (int w = -1; w <= 1; w++) {
                BlockPos q = row.relative(side, w);
                if (level.getBlockState(q).canBeReplaced()) out.add(new Step(q, w == 0 ? Stone.slab(Blocks.SPRUCE_SLAB, false) : Stone.slab(Blocks.OAK_SLAB, false)));
            }
            if ((i - edge) % 4 != 0) continue;
            for (int w = -1; w <= 1; w += 2) {
                BlockPos foot = row.relative(side, w * 2);
                for (int d = 0; d < 6; d++) {
                    BlockPos q = foot.below(d);
                    if (d > 0 && !level.getFluidState(q).is(FluidTags.WATER)) break;
                    out.add(new Step(q, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()));
                }
                out.add(new Step(foot.above(), Blocks.SPRUCE_FENCE.defaultBlockState()));
                if ((i - edge) % 8 == 0) out.add(new Step(foot.above(2), Blocks.LANTERN.defaultBlockState()));
            }
        }
        return out;
    }

    static int dock(ServerPlayer p, Guard g) {
        List<Step> steps = pier(p.serverLevel(), p.blockPosition(), p.getDirection());
        if (steps.size() < 9) return Kit.fail(p, "craft.no_shore");
        if (blocked(p, steps)) return Kit.fail(p, "protected");
        Component missing = pay(p, g, planks(Math.max(8, steps.size() / 2)));
        if (missing != null) return Kit.fail(p, "craft.missing", missing, (int) STORE);
        start(g, p.getUUID(), p.blockPosition(), steps, 2, 10, () -> Kit.ok(p, "craft.dock_done"));
        return Kit.ok(p, "craft.dock", g.getDisplayName());
    }

    static boolean blocked(ServerPlayer p, List<Step> steps) {
        for (int i = 0; i < steps.size(); i += 9) {
            BlockPos q = steps.get(i).pos;
            if (!p.serverLevel().mayInteract(p, q) || net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(p.serverLevel(), q, p.serverLevel().getBlockState(q), p)).isCanceled()) return true;
        }
        return false;
    }

    // ==== The mechanic ====

    private static BlockState create(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", id)).defaultBlockState();
    }

    static final int SAIL = 7, AXLE = 11;

    /** A post mill of stone and wood: sails to the north, a shaft down the middle, a millstone fed from a barrel into a chest. {@code base} is the middle of the ground floor. */
    static List<Step> mill(BlockPos base) {
        java.util.LinkedHashMap<BlockPos, BlockState> m = new java.util.LinkedHashMap<>();
        for (int y = -1; y <= 13; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            double r = Math.sqrt(x * x + z * z), wide = y < 5 ? 3.7D : y < 9 ? 3.2D : 2.9D;
            BlockPos q = base.offset(x, y, z);
            if (y == -1) {
                if (r <= 3.7D) m.put(q, (r < 3.0D ? Blocks.SPRUCE_PLANKS : Blocks.STONE_BRICKS).defaultBlockState());
                continue;
            }
            if (y >= 9 && y <= 12) { // the cap, square, in dark wood
                if (Math.abs(x) > 3 || Math.abs(z) > 3) continue;
                boolean shell = Math.abs(x) == 3 || Math.abs(z) == 3, corner = Math.abs(x) == 3 && Math.abs(z) == 3;
                if (y == 9) m.put(q, x == 0 && z == 0 ? create("shaft") : Blocks.DARK_OAK_PLANKS.defaultBlockState());
                else if (shell && !(x == 0 && y == AXLE && z == -3)) m.put(q, corner ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : y == AXLE && Math.abs(x) == 3 && z == 0 ? Blocks.GLASS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
                continue;
            }
            if (y == 13) {
                if (Math.abs(x) <= 4 && Math.abs(z) <= 4) m.put(q, Math.abs(x) == 4 || Math.abs(z) == 4 ? Stone.slab(Blocks.DARK_OAK_SLAB, false) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
                continue;
            }
            if (r > wide || r <= wide - 1.0D) continue;
            boolean door = z >= 3 && x == 0 && y <= 1, window = (y == 3 || y == 6) && (x == 0 || z == 0);
            if (door) continue;
            m.put(q, window ? Blocks.GLASS.defaultBlockState() : y == 0 || y == 4 ? Blocks.STONE_BRICKS.defaultBlockState() : y < 5 ? (Math.floorMod(x * 5 + y * 3 + z * 7, 6) == 0 ? Blocks.ANDESITE : Blocks.COBBLESTONE).defaultBlockState()
                    : Blocks.WHITE_TERRACOTTA.defaultBlockState());
        }
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.max(Math.abs(x), Math.abs(z)) <= 2) m.put(base.offset(x, 14, z), Math.max(Math.abs(x), Math.abs(z)) == 2 ? Stone.slab(Blocks.DARK_OAK_SLAB, false) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
        // the works
        Direction.Axis up = Direction.Axis.Y, along = Direction.Axis.Z;
        for (int y = 2; y < AXLE; y++) m.put(base.above(y), create("shaft").setValue(BlockStateProperties.AXIS, up));
        m.put(base.above(1), create("cogwheel").setValue(BlockStateProperties.AXIS, up));
        m.put(base.above(AXLE), create("gearbox").setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        for (int z = -1; z >= -2; z--) m.put(base.offset(0, AXLE, z), create("shaft").setValue(BlockStateProperties.AXIS, along));
        m.put(base.offset(1, 1, 0), create("millstone"));
        m.put(base.offset(1, 2, 0), Blocks.HOPPER.defaultBlockState());
        m.put(base.offset(1, 3, 0), Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(base.offset(1, 0, 0), Blocks.HOPPER.defaultBlockState().setValue(net.minecraft.world.level.block.HopperBlock.FACING, Direction.SOUTH));
        m.put(base.offset(1, 0, 1), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.WEST));
        m.put(base.offset(-2, 0, -1), Blocks.HAY_BLOCK.defaultBlockState());
        m.put(base.offset(-1, 0, -2), Blocks.HAY_BLOCK.defaultBlockState());
        m.put(base.offset(-2, 3, 0), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
        m.put(base.offset(-2, 2, 0), Blocks.SPRUCE_FENCE.defaultBlockState());
        m.put(base.offset(-2, 1, 0), Blocks.SPRUCE_FENCE.defaultBlockState());
        m.put(base.offset(-2, 0, 0), Blocks.SPRUCE_FENCE.defaultBlockState());
        // the sails last, then the bearing that turns them
        for (Step s : sails(base)) m.put(s.pos, s.state);
        m.put(base.offset(0, AXLE, -3), create("windmill_bearing").setValue(BlockStateProperties.FACING, Direction.NORTH));
        List<Step> out = new ArrayList<>();
        m.forEach((q, s) -> out.add(new Step(q, s)));
        out.sort(java.util.Comparator.comparingInt(s -> s.state.getBlock().toString().contains("sail") ? 1000 + s.pos.getY() : s.state.getBlock().toString().contains("bearing") ? 2000 : s.pos.getY()));
        return out;
    }

    private static List<Step> sails(BlockPos base) {
        List<Step> out = new ArrayList<>();
        BlockPos hub = base.offset(0, AXLE, -4);
        BlockState frame = create("sail_frame").setValue(BlockStateProperties.FACING, Direction.NORTH), white = create("white_sail").setValue(BlockStateProperties.FACING, Direction.NORTH);
        out.add(new Step(hub, frame));
        for (int arm = 0; arm < 4; arm++) for (int i = 1; i <= SAIL; i++) for (int w = 0; w <= (i == 1 ? 0 : 2); w++) {
            int a = arm == 0 ? i : arm == 2 ? -i : arm == 1 ? -w : w, b = arm == 1 ? i : arm == 3 ? -i : arm == 0 ? w : -w;
            out.add(new Step(hub.offset(a, b, 0), w == 0 ? frame : white));
        }
        return out;
    }

    static void turn(ServerLevel level, BlockPos base) {
        if (level.getBlockEntity(base.offset(0, AXLE, -3)) instanceof net.minecraft.world.level.block.entity.BlockEntity be && !(boolean) Reflect.get(be, "running")) Reflect.set(be, "assembleNextTick", true);
    }

    static int windmill(ServerPlayer p, Guard g) {
        ServerLevel level = p.serverLevel();
        if (!Blueprints.installed()) return Kit.fail(p, "plan.no_create");
        BlockPos mid = p.blockPosition().relative(p.getDirection(), 8), ground = Kit.ground(level, mid.getX(), mid.getZ());
        if (ground == null || Math.abs(ground.getY() - p.getBlockY()) > 4) return Kit.fail(p, "craft.no_room");
        List<Step> steps = mill(ground);
        for (Step s : steps) if (s.pos.getY() >= ground.getY() + 3 && !level.getBlockState(s.pos).canBeReplaced() && !level.getBlockState(s.pos).is(net.minecraft.tags.BlockTags.LEAVES)) return Kit.fail(p, "craft.no_room");
        if (blocked(p, steps)) return Kit.fail(p, "protected");
        Component missing = pay(p, g, planks(96), stone(64), wool(24), iron(8));
        if (missing != null) return Kit.fail(p, "craft.missing", missing, (int) STORE);
        for (Step s : steps) { // grass, flowers and leaves out of the way; the floor goes into the ground
            BlockState was = level.getBlockState(s.pos);
            if (was.is(net.minecraft.tags.BlockTags.LEAVES) || Grand.natural(was) && s.pos.getY() < ground.getY() + 3 && !was.isAir()) level.setBlock(s.pos, Blocks.AIR.defaultBlockState(), 2);
        }
        start(g, p.getUUID(), p.blockPosition(), steps, 10, 20, () -> {
            turn(level, ground);
            Chronicle.add(level, "mill", p.getGameProfile().getName());
            Kit.ok(p, "craft.mill_done");
        });
        return Kit.ok(p, "craft.mill", g.getDisplayName());
    }
}
