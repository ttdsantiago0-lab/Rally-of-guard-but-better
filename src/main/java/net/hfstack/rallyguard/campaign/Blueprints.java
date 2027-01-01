package net.hfstack.rallyguard.campaign;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import java.lang.reflect.Array;
import java.lang.reflect.Proxy;
import java.util.*;

/**
 * 2026-12-31 (MATRIZ 15.1): an engineer builds one of Create's schematics. The player places the schematic in the world as
 * for a Schematicannon and holds it for {@code /ingeniero plano}; the guard then works through it with Create's own printer
 * (same order, same materials, same safe block data), one block at a time, with materials from its backpack and the
 * containers within {@value #STORE} blocks. It never removes a block, so running the same schematic again repairs what a
 * battle broke. What is missing is skipped and listed at the end.
 */
public final class Blueprints {
    private static final Logger LOG = LogUtils.getLogger();
    static final int STORE = 10;
    private static final int MAX_SPAN = 64;
    private static final String CREATE = "com.simibubi.create.";

    static final class Job {
        final ServerLevel level;
        final UUID guard, owner;
        final Object printer;
        final BoundingBox box;
        final BlockPos store;
        final boolean free;
        final Map<String, ItemStack> missing = new LinkedHashMap<>();
        final Map<String, Integer> lacking = new LinkedHashMap<>();
        boolean ready;
        int placed, wait, stuck;

        Job(ServerLevel level, Guard g, UUID owner, Object printer, BoundingBox box, boolean free) {
            this.level = level;
            this.guard = g.getUUID();
            this.owner = owner;
            this.printer = printer;
            this.box = box;
            this.store = g.blockPosition();
            this.free = free;
        }
    }

    private static final List<Job> JOBS = new ArrayList<>();

    static boolean working(UUID guard) {
        return JOBS.stream().anyMatch(j -> j.guard.equals(guard));
    }

    static boolean installed() {
        return ModList.get().isLoaded("create");
    }

    /** From the command: the schematic in the player's hand, or the one the guard carries. */
    static int order(ServerPlayer p, Guard g) {
        if (!installed()) return Kit.fail(p, "plan.no_create");
        ItemStack plan = isPlan(p.getMainHandItem()) ? p.getMainHandItem() : isPlan(p.getOffhandItem()) ? p.getOffhandItem() : ItemStack.EMPTY;
        if (plan.isEmpty()) return Kit.fail(p, "plan.none");
        String why = start(p.serverLevel(), g, p.getUUID(), plan, p.hasInfiniteMaterials());
        if (why != null) return Kit.fail(p, why, MAX_SPAN);
        return Kit.ok(p, "plan.start", g.getDisplayName(), STORE);
    }

    private static boolean isPlan(ItemStack s) {
        return BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("create:schematic");
    }

    /** Null when the work has started, otherwise the message key of what is wrong. */
    static String start(ServerLevel level, Guard g, UUID owner, ItemStack plan, boolean free) {
        try {
            Object printer = Reflect.type(CREATE + "content.schematics.SchematicPrinter").getConstructor().newInstance();
            Reflect.call(printer, "loadSchematic", plan, level, true);
            if (!(boolean) Reflect.call(printer, "isLoaded")) return "plan.not_placed";
            if ((boolean) Reflect.call(printer, "isErrored") || (boolean) Reflect.call(printer, "isWorldEmpty")) return "plan.empty";
            BlockPos anchor = (BlockPos) Reflect.call(printer, "getAnchor");
            BoundingBox b = ((BoundingBox) Reflect.call(Reflect.get(printer, "blockReader"), "getBounds")).moved(anchor.getX(), anchor.getY(), anchor.getZ());
            if (b.getXSpan() > MAX_SPAN || b.getZSpan() > MAX_SPAN || b.getYSpan() > MAX_SPAN) return "plan.too_big";
            if (!b.getCenter().closerThan(g.blockPosition(), 48.0D)) return "plan.far";
            JOBS.add(new Job(level, g, owner, printer, b, free));
            CommandTargeting.disengage(g);
            return null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.warn("[rallyguard] Create's schematics can't be read", e);
            return "plan.no_create";
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (JOBS.isEmpty() || event.getServer().getTickCount() % 2 != 0) return;
        for (Job j : List.copyOf(JOBS)) {
            try {
                work(j);
            } catch (RuntimeException e) {
                LOG.warn("[rallyguard] a schematic could not be finished", e);
                end(j, true);
            }
        }
    }

    private static void work(Job j) {
        Guard g = j.level.getEntity(j.guard) instanceof Guard x && x.isAlive() ? x : null;
        if (g == null || !j.owner.equals(GuardOwnership.getOwner(g))) {
            end(j, false);
            return;
        }
        if (g.getTarget() != null) return;
        if (j.wait > 0) {
            j.wait -= 2;
            return;
        }
        // look for the next block that is still missing; never too many in one tick
        for (int i = 0; i < 400 && !j.ready; i++) {
            if (!(boolean) Reflect.call(j.printer, "advanceCurrentPos")) {
                end(j, true);
                return;
            }
            j.ready = wanted(j);
            j.stuck = 0;
        }
        if (!j.ready) return;
        BlockPos at = (BlockPos) Reflect.call(j.printer, "getCurrentTarget");
        Vec3 stand = beside(j, g, at);
        boolean near = Kit.flat(g.position(), stand) < 3.0D;
        if (!near && (j.stuck += 2) < 100) {
            if (j.stuck % 20 == 2 || g.getNavigation().isDone()) GuardModes.postAndMove(g, stand, 1.1D);
            return;
        }
        g.getLookControl().setLookAt(at.getX() + 0.5D, at.getY() + 0.5D, at.getZ() + 0.5D);
        if (inTheWay(j.level, at) && (j.stuck += 2) < 200) return;
        j.ready = false;
        put(j, g, at);
    }

    /** Where to stand for a block: just outside the building, on the side nearest to it. */
    private static Vec3 beside(Job j, Guard g, BlockPos at) {
        int w = at.getX() - j.box.minX(), e = j.box.maxX() - at.getX(), n = at.getZ() - j.box.minZ(), s = j.box.maxZ() - at.getZ();
        int x = at.getX(), z = at.getZ(), m = Math.min(Math.min(w, e), Math.min(n, s));
        if (m == w) x = j.box.minX() - 2;
        else if (m == e) x = j.box.maxX() + 2;
        else if (m == n) z = j.box.minZ() - 2;
        else z = j.box.maxZ() + 2;
        BlockPos ground = Kit.ground(j.level, x + 0.5D, z + 0.5D);
        return ground == null ? g.position() : Vec3.atBottomCenterOf(ground);
    }

    private static boolean inTheWay(ServerLevel level, BlockPos at) {
        return !level.getEntitiesOfClass(LivingEntity.class, new AABB(at)).isEmpty();
    }

    private static boolean wanted(Job j) {
        if (stage(j).equals("ENTITIES")) {
            BlockPos at = (BlockPos) Reflect.call(j.printer, "getCurrentTarget");
            return j.level.isLoaded(at) && !(boolean) Reflect.call(Reflect.call(j.printer, "getCurrentRequirement"), "isInvalid") && !already(j, at);
        }
        Class<?> face = Reflect.type(CREATE + "content.schematics.SchematicPrinter$PlacementPredicate");
        Object only = Proxy.newProxyInstance(face.getClassLoader(), new Class<?>[]{face}, (self, method, a) -> {
            if (method.getDeclaringClass() == Object.class) return method.getName().equals("equals") ? (Object) (self == a[0]) : method.getName().equals("hashCode") ? (Object) 0 : "rally";
            BlockState state = (BlockState) a[1], old = (BlockState) a[3], other = (BlockState) a[4];
            return !state.isAir() && old.canBeReplaced() && (other == null || other.canBeReplaced()) && !skip(state, (BlockEntity) a[2]);
        });
        return (boolean) Reflect.call(j.printer, "shouldPlaceCurrent", j.level, only)
                && !(boolean) Reflect.call(Reflect.call(j.printer, "getCurrentRequirement"), "isInvalid");
    }

    private static String stage(Job j) {
        return Reflect.call(j.printer, "getPrintStage").toString();
    }

    /** The halves that come with their other half (as in Create's schematicannon). */
    private static boolean skip(BlockState s, BlockEntity be) {
        if (s.is(Blocks.STRUCTURE_VOID)) return true;
        if (s.getBlock() instanceof PistonHeadBlock) return true;
        if (s.hasProperty(BlockStateProperties.BED_PART) && s.getValue(BlockStateProperties.BED_PART) == BedPart.HEAD) return true;
        if (s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) return true;
        return belt(s) && !part(s).equals("start");
    }

    private static boolean belt(BlockState s) {
        return BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString().equals("create:belt");
    }

    private static String part(BlockState s) {
        for (var p : s.getProperties()) if (p.getName().equals("part")) return ((net.minecraft.util.StringRepresentable) s.getValue(p)).getSerializedName();
        return "";
    }

    /** An entity of the plan (super glue, an item frame) that is there from an earlier run. */
    private static boolean already(Job j, BlockPos at) {
        boolean[] there = {false};
        handle(j, null, e -> there[0] = !j.level.getEntities((Entity) null, e.getBoundingBox().inflate(0.05D), o -> o.getType() == e.getType()
                && o.getBoundingBox().getCenter().distanceToSqr(e.getBoundingBox().getCenter()) < 0.01D).isEmpty());
        return there[0];
    }

    private interface Block3 {
        void at(BlockPos pos, BlockState state, BlockEntity be);
    }

    private static void handle(Job j, Block3 block, java.util.function.Consumer<Entity> entity) {
        Class<?> b = Reflect.type(CREATE + "content.schematics.SchematicPrinter$BlockTargetHandler"), e = Reflect.type(CREATE + "content.schematics.SchematicPrinter$EntityTargetHandler");
        Object onBlock = Proxy.newProxyInstance(b.getClassLoader(), new Class<?>[]{b}, (self, m, a) -> {
            if (block != null && m.getName().equals("handle")) block.at((BlockPos) a[0], (BlockState) a[1], (BlockEntity) a[2]);
            return null;
        });
        Object onEntity = Proxy.newProxyInstance(e.getClassLoader(), new Class<?>[]{e}, (self, m, a) -> {
            if (entity != null && m.getName().equals("handle")) entity.accept((Entity) a[1]);
            return null;
        });
        Reflect.call(j.printer, "handleCurrentTarget", onBlock, onEntity);
    }

    private static void put(Job j, Guard g, BlockPos at) {
        List<?> needs = (List<?>) Reflect.call(Reflect.call(j.printer, "getCurrentRequirement"), "getRequiredItems");
        if (!j.free && !pay(j, g, needs)) return;
        ServerPlayer owner = Kit.player(j.level.getServer(), j.owner);
        boolean[] refused = {false};
        BlockState[] done = {null};
        handle(j, (pos, state, be) -> {
            BlockSnapshot was = BlockSnapshot.create(j.level.dimension(), j.level, pos);
            place(j.level, pos, state, be, needs);
            if (EventHooks.onBlockPlace(owner == null ? g : owner, was, Direction.UP)) {
                was.restore();
                refused[0] = true;
            }
            done[0] = state;
        }, e -> {
            CompoundTag tag = new CompoundTag();
            if (!e.save(tag)) return;
            tag.remove("UUID");
            EntityType.loadEntityRecursive(tag, j.level, x -> x.level().addFreshEntity(x) ? x : null);
        });
        if (refused[0]) {
            if (!j.free) for (Object n : needs) giveBack(j, g, n);
            Kit.tell(j.level.getServer(), j.owner, Kit.text("protected"));
            end(j, true);
            return;
        }
        j.placed++;
        Trade.learn(j.level, g, 0.5D);
        j.wait = Math.max(3, 10 - 2 * Veterancy.rank(g));
        g.swing(InteractionHand.MAIN_HAND);
        if (done[0] != null) {
            var sound = done[0].getSoundType(j.level, at, g);
            j.level.playSound(null, at, sound.getPlaceSound(), SoundSource.BLOCKS, 0.8F, 0.9F);
        }
    }

    private static void place(ServerLevel level, BlockPos pos, BlockState state, BlockEntity be, List<?> needs) {
        ItemStack icon = needs.isEmpty() ? ItemStack.EMPTY : (ItemStack) Reflect.get(needs.get(0), "stack");
        if (belt(state)) {
            int n = Math.max(2, (int) Reflect.get(be, "beltLength"));
            Class<?> casing = Reflect.type(CREATE + "content.kinetics.belt.BeltBlockEntity$CasingType");
            Object none = Array.newInstance(casing, n);
            for (int i = 0; i < n; i++) Array.set(none, i, casing.getEnumConstants()[0]);
            try {
                Object throwing = Reflect.type(CREATE + "content.schematics.cannon.LaunchedItem$ForBelt")
                        .getConstructor(BlockPos.class, BlockPos.class, ItemStack.class, BlockState.class, none.getClass()).newInstance(pos, pos, icon, state, none);
                Reflect.call(throwing, "place", level);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            return;
        }
        Class<?> helper = Reflect.type(CREATE + "foundation.utility.BlockHelper");
        Object data = be == null ? null : Reflect.callStatic(helper, "prepareBlockEntityData", level, state, be);
        Reflect.callStatic(helper, "placeSchematicBlock", level, state, pos, icon, data);
    }

    // ==== Materials ====

    private static List<Container> stores(Job j, Guard g) {
        List<Container> out = new ArrayList<>();
        out.add(net.hfstack.rallyguard.combat.GuardPack.of(j.level, g.getUUID()));
        for (BlockPos c : List.of(j.store, g.blockPosition())) {
            for (BlockPos q : BlockPos.betweenClosed(c.offset(-STORE, -4, -STORE), c.offset(STORE, 4, STORE))) {
                if (j.level.getBlockEntity(q) instanceof Container x && !out.contains(x)) out.add(x);
            }
        }
        return out;
    }

    private static boolean pay(Job j, Guard g, List<?> needs) {
        List<Container> stores = stores(j, g);
        boolean all = true;
        for (Object n : needs) {
            ItemStack want = (ItemStack) Reflect.get(n, "stack");
            int have = 0;
            for (Container c : stores) for (int i = 0; i < c.getContainerSize(); i++) if (matches(n, c.getItem(i))) have += c.getItem(i).getCount();
            if (have >= want.getCount()) continue;
            all = false;
            String key = want.getDescriptionId();
            j.missing.putIfAbsent(key, want);
            j.lacking.merge(key, want.getCount(), Integer::sum);
        }
        if (!all) return false;
        for (Object n : needs) {
            if (!Reflect.get(n, "usage").toString().equals("CONSUME")) continue; // a tool: it only has to be there
            int left = ((ItemStack) Reflect.get(n, "stack")).getCount();
            for (Container c : stores) {
                for (int i = 0; i < c.getContainerSize() && left > 0; i++) if (matches(n, c.getItem(i))) left -= c.removeItem(i, left).getCount();
                c.setChanged();
            }
        }
        return true;
    }

    private static boolean matches(Object need, ItemStack s) {
        return !s.isEmpty() && (boolean) Reflect.call(need, "matches", s);
    }

    private static void giveBack(Job j, Guard g, Object need) {
        if (Reflect.get(need, "usage").toString().equals("CONSUME")) g.spawnAtLocation(((ItemStack) Reflect.get(need, "stack")).copy());
    }

    private static void end(Job j, boolean tell) {
        JOBS.remove(j);
        if (j.level.getEntity(j.guard) instanceof Guard g) GuardModes.postHere(g);
        if (!tell) return;
        MutableComponent line = Kit.text("plan.done", j.placed).withStyle(ChatFormatting.GOLD);
        if (!j.lacking.isEmpty()) {
            MutableComponent list = Component.empty();
            int i = 0;
            for (var e : j.lacking.entrySet()) {
                if (i++ == 6) {
                    list.append("...");
                    break;
                }
                if (i > 1) list.append(", ");
                list.append(Component.literal(e.getValue() + " ")).append(j.missing.get(e.getKey()).getHoverName());
            }
            line = Kit.text("plan.missing", j.placed, list).withStyle(ChatFormatting.YELLOW);
        }
        Kit.tell(j.level.getServer(), j.owner, line);
        last = "placed=" + j.placed + " missing=" + j.lacking;
    }

    /** Development: how the last job ended. */
    static String last = "";

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        JOBS.clear();
    }
}
