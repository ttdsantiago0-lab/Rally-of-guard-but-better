package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2026-12-30 (D-0026, VETERANIA.md §6): the engineer - an owned guard with a shovel in either hand. {@code /ingeniero puente}
 * bridges the gap ahead of the player (up to {@value #GAP} blocks, two wide, gone by itself in 8 minutes);
 * {@code /ingeniero parapeto} puts five sandbags across the player's front, from its backpack or a container within 8
 * blocks; {@code trinchera} digs a trench of {@value #TRENCH}; {@code plano} builds a Create schematic ({@link Blueprints});
 * {@code manivela} and {@code canon} post it at a machine ({@link Duties}); {@code libre} ends that; {@code operar} posts it at a Create Radars network ({@link CreateRadars}). By itself, it digs its way out (earth only) when it can't get to its post. Houses and walls are the works of a crew ({@link Grand}). Every
 * block is placed in the owner's name, so claims say no.
 */
public final class Engineers {
    static final int GAP = 6;
    private static final int WIDE = 5;
    private static final int TRENCH = 9;

    private static final class Job {
        final ServerLevel level;
        final UUID guard, owner;
        final Deque<BlockPos> todo;
        final boolean bags, dig;
        int waited, placed;

        Job(ServerLevel level, UUID guard, UUID owner, Collection<BlockPos> todo, boolean bags, boolean dig) {
            this.level = level;
            this.guard = guard;
            this.owner = owner;
            this.todo = new ArrayDeque<>(todo);
            this.bags = bags;
            this.dig = dig;
        }
    }

    private static final List<Job> JOBS = new ArrayList<>();
    private static final Map<Guard, Vec3> SEEN = new WeakHashMap<>();
    private static final Map<Guard, Integer> STUCK = new WeakHashMap<>();

    public static boolean is(Guard g) {
        return g.getMainHandItem().is(ItemTags.SHOVELS) || g.getOffhandItem().is(ItemTags.SHOVELS);
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ingeniero")
                .then(Commands.literal("puente").executes(c -> order(c, "puente")))
                .then(Commands.literal("parapeto").executes(c -> order(c, "parapeto")))
                .then(Commands.literal("trinchera").executes(c -> order(c, "trinchera")))
                .then(Commands.literal("plano").executes(c -> order(c, "plano")))
                .then(Commands.literal("manivela").executes(c -> order(c, "manivela")))
                .then(Commands.literal("canon").executes(c -> order(c, "canon")))
                // 2026-12-31: what each trade makes by itself (Crafts, Catapults)
                .then(Commands.literal("muelle").executes(c -> order(c, "muelle")))
                .then(Commands.literal("molino").executes(c -> order(c, "molino")))
                .then(Commands.literal("barco").executes(c -> ship(c, "cog")).then(Commands.argument("tipo", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(List.of("cog", "drakkar", "dhow", "caravel", "galley", "brigg", "galleon"), b))
                        .executes(c -> ship(c, com.mojang.brigadier.arguments.StringArgumentType.getString(c, "tipo")))))
                .then(Commands.literal("catapulta").executes(c -> order(c, "catapulta")).then(Commands.literal("fuego").executes(c -> Catapults.fire(c.getSource().getPlayerOrException())))
                        .then(Commands.literal("quitar").executes(c -> Catapults.remove(c.getSource().getPlayerOrException()))))
                .then(Commands.literal("torreta").executes(c -> order(c, "torreta")))
                .then(Commands.literal("radar").executes(c -> order(c, "radar")))
                .then(Commands.literal("trabuquete").executes(c -> order(c, "trabuquete")))
                .then(Commands.literal("escudo").executes(c -> order(c, "escudo")))
                .then(Commands.literal("bomba").executes(c -> order(c, "bomba")))
                .then(Commands.literal("operar").executes(c -> order(c, "operar")))
                .then(Commands.literal("libre").executes(Engineers::release)));
    }

    /** An engineer at the player's orders that isn't in the middle of something: a selected one first, then the nearest. */
    /** {@code gunner}: somebody with a ramrod will do as well, and before. */
    @Nullable
    static Guard idle(ServerPlayer p, boolean gunner, int rank) {
        Set<UUID> selected = net.hfstack.rallyguard.order.CommanderSelection.of(p.getUUID());
        return p.serverLevel().getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(24.0D), x -> x.isAlive() && GuardOwnership.isOwnedBy(x, p.getUUID()) && (is(x) || gunner && Gunner.is(x)) && !Travel.busy(x)
                && !Blueprints.working(x.getUUID()) && !Crafts.working(x.getUUID()) && !Duties.has(x) && !Bulwark.has(x) && !Grand.working(x.getUUID()) && JOBS.stream().noneMatch(j -> j.guard.equals(x.getUUID()))).stream()
                .min(Comparator.comparingDouble(x -> (net.hfstack.rallyguard.veterancy.Veterancy.rank(x) < rank ? 1.0E6D : 0.0D) + (gunner && !Gunner.is(x) ? 40000.0D : 0.0D) + (selected.contains(x.getUUID()) ? 0.0D : 10000.0D) + x.distanceToSqr(p))).orElse(null);
    }

    private static int order(CommandContext<CommandSourceStack> c, String what) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.ENGINEERS)) return Kit.fail(p, "off");
        ServerLevel level = p.serverLevel();
        Guard g = idle(p, what.equals("canon"), Trade.need(what));
        if (g == null) return Kit.fail(p, "engineer.none");
        if (!Trade.able(p, g, what, false)) return 0;
        if (what.equals("plano")) return Blueprints.order(p, g);
        if (what.equals("manivela") || what.equals("canon")) return Duties.order(p, g, what.equals("canon"));
        if (what.equals("muelle")) return Crafts.dock(p, g);
        if (what.equals("molino")) return Crafts.windmill(p, g);
        if (what.equals("catapulta")) return Catapults.build(p, g);
        if (what.equals("torreta")) return Catapults.build(p, g, Catapults.Kind.BALLISTA);
        if (what.equals("trabuquete")) return Catapults.build(p, g, Catapults.Kind.TREBUCHET);
        if (what.equals("operar")) return Duties.operate(p, g);
        if (what.equals("escudo")) return Bulwark.order(p, g);
        if (what.equals("bomba")) return Bulwark.demolish(p, g);
        if (what.equals("radar")) return Catapults.build(p, g, Catapults.Kind.RADAR);
        boolean bags = what.equals("parapeto"), dig = what.equals("trinchera");
        if (dig && !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return Kit.fail(p, "off");
        List<BlockPos> todo = bags ? parapet(level, p.blockPosition(), p.getDirection()) : dig ? trench(level, p.blockPosition(), p.getDirection()) : gap(level, p.blockPosition(), p.getDirection());
        if (todo.isEmpty()) return Kit.fail(p, bags ? "engineer.no_room" : dig ? "engineer.no_earth" : "engineer.no_gap", GAP);
        if (bags && bags(level, g) == 0) return Kit.fail(p, "engineer.no_bags");
        JOBS.add(new Job(level, g.getUUID(), p.getUUID(), todo, bags, dig));
        CommandTargeting.disengage(g);
        return Kit.ok(p, bags ? "engineer.parapet" : dig ? "engineer.trench" : "engineer.bridge", g.getDisplayName(), todo.size());
    }

    private static int ship(CommandContext<CommandSourceStack> c, String kind) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.ENGINEERS)) return Kit.fail(p, "off");
        Guard g = idle(p, false, Trade.need("barco"));
        return g == null ? Kit.fail(p, "engineer.none") : Trade.able(p, g, "barco", false) ? Crafts.ship(p, g, kind) : 0;
    }

    private static int release(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int n = 0;
        for (Guard g : p.serverLevel().getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(24.0D), x -> GuardOwnership.isOwnedBy(x, p.getUUID()) && (Duties.has(x) || Bulwark.has(x)))) {
            Duties.clear(g);
            Bulwark.clear(g);
            GuardModes.follow(g);
            n++;
        }
        return n == 0 ? Kit.fail(p, "duty.nobody") : Kit.ok(p, "duty.free", n);
    }

    /** A line of earth across the player's front, one block deep: a guard in it shows only its head and shoulders. */
    static List<BlockPos> trench(ServerLevel level, BlockPos from, Direction ahead) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos line = from.relative(ahead, 2);
        for (int i = -TRENCH / 2; i <= TRENCH / 2; i++) {
            BlockPos p = line.relative(ahead.getClockWise(), i);
            for (int dy = 2; dy >= -4; dy--) {
                BlockPos q = p.above(dy);
                if (level.getBlockState(q).getCollisionShape(level, q).isEmpty()) continue;
                if (earth(level, q) && level.getFluidState(q.above()).isEmpty() && solid(level, q.below())) out.add(q);
                break;
            }
        }
        return out;
    }

    private static boolean earth(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).is(BlockTags.MINEABLE_WITH_SHOVEL) && level.getBlockEntity(p) == null;
    }

    /** The planks of a two-wide bridge from the edge ahead of {@code from} to the other side, or none. */
    static List<BlockPos> gap(ServerLevel level, BlockPos from, Direction ahead) {
        BlockPos floor = from.below();
        int edge = 0;
        while (edge <= 4 && solid(level, floor.relative(ahead, edge))) edge++;
        if (edge == 0 || edge > 4) return List.of();
        int far = edge;
        while (far < edge + GAP && !solid(level, floor.relative(ahead, far))) far++;
        if (!solid(level, floor.relative(ahead, far)) || far == edge) return List.of();
        List<BlockPos> out = new ArrayList<>();
        for (int i = edge; i < far; i++) {
            for (int side = 0; side < 2; side++) {
                BlockPos p = floor.relative(ahead, i).relative(ahead.getClockWise(), side);
                if (level.getBlockState(p).canBeReplaced()) out.add(p);
            }
        }
        return out;
    }

    private static boolean solid(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).isFaceSturdy(level, p, Direction.UP);
    }

    static List<BlockPos> parapet(ServerLevel level, BlockPos from, Direction ahead) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos line = from.relative(ahead, 3);
        for (int i = -WIDE / 2; i <= WIDE / 2; i++) {
            BlockPos p = line.relative(ahead.getClockWise(), i);
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos q = p.above(dy);
                if (level.getBlockState(q).canBeReplaced() && level.getFluidState(q).isEmpty() && solid(level, q.below())) {
                    out.add(q);
                    break;
                }
            }
        }
        return out;
    }

    // ==== Work ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        int t = event.getServer().getTickCount();
        if (t % 5 == 2) for (Job j : List.copyOf(JOBS)) work(j);
        if (t % 40 == 9 && RallyConfig.on(RallyConfig.ENGINEERS)) for (ServerLevel l : event.getServer().getAllLevels()) free(l);
    }

    private static void work(Job j) {
        Guard g = j.level.getEntity(j.guard) instanceof Guard x && x.isAlive() ? x : null;
        BlockPos next = j.todo.peek();
        ServerPlayer owner = Kit.player(j.level.getServer(), j.owner);
        if (g == null || next == null || (j.waited += 5) > 20 * 40) {
            JOBS.remove(j);
            if (g != null) GuardModes.postHere(g);
            if (g != null) Trade.learn(j.level, g, j.placed * 1.2D);
            Kit.tell(j.level.getServer(), j.owner, Kit.text(j.placed > 0 ? "engineer.done" : "engineer.gave_up", j.placed));
            return;
        }
        if (g.getTarget() != null) return; // first things first
        Vec3 at = Vec3.atCenterOf(next);
        if (g.position().distanceTo(at) > 5.0D) {
            if (j.waited % 40 == 0 || g.getNavigation().isDone()) {
                BlockPos stand = next;
                for (Direction d : Direction.Plane.HORIZONTAL) if (solid(j.level, next.relative(d)) || solid(j.level, next.relative(d).below())) stand = next.relative(d);
                GuardModes.postAndMove(g, Vec3.atBottomCenterOf(solid(j.level, stand) ? stand.above() : stand), 1.1D);
            }
            return;
        }
        j.todo.poll();
        g.getLookControl().setLookAt(at.x, at.y, at.z);
        if (j.dig) {
            if (!earth(j.level, next) || !allowed(j.level, g, next)) return;
            j.level.destroyBlock(next, true, g);
            j.placed++;
            g.swing(is(g) && g.getOffhandItem().is(ItemTags.SHOVELS) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            return;
        }
        if (!j.level.getBlockState(next).canBeReplaced()) return;
        BlockState s = (j.bags ? ModBlocks.SANDBAG : ModBlocks.PONTOON).get().defaultBlockState();
        if (j.bags && !takeBag(j.level, g)) {
            j.todo.clear();
            return;
        }
        BlockSnapshot was = BlockSnapshot.create(j.level.dimension(), j.level, next);
        j.level.setBlockAndUpdate(next, s);
        if (EventHooks.onBlockPlace(owner == null ? g : owner, was, Direction.UP)) {
            was.restore();
            if (j.bags) GuardPack.of(j.level, g.getUUID()).addItem(new ItemStack(ModItems.SANDBAG.get()));
            j.todo.clear();
            Kit.tell(j.level.getServer(), j.owner, Kit.text("protected"));
            return;
        }
        j.placed++;
        g.swing(is(g) && g.getOffhandItem().is(ItemTags.SHOVELS) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        var sound = s.getSoundType(j.level, next, g);
        j.level.playSound(null, next, sound.getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.9F);
    }

    private static List<Container> stores(ServerLevel level, Guard g) {
        List<Container> out = new ArrayList<>();
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        out.add(pack);
        BlockPos c = g.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-8, -3, -8), c.offset(8, 3, 8))) if (level.getBlockEntity(q) instanceof Container x) out.add(x);
        return out;
    }

    private static int bags(ServerLevel level, Guard g) {
        int n = 0;
        for (Container c : stores(level, g)) n += c.countItem(ModItems.SANDBAG.get());
        return n;
    }

    private static boolean takeBag(ServerLevel level, Guard g) {
        for (Container c : stores(level, g)) {
            for (int i = 0; i < c.getContainerSize(); i++) {
                if (!c.getItem(i).is(ModItems.SANDBAG.get())) continue;
                c.removeItem(i, 1);
                c.setChanged();
                return true;
            }
        }
        return false;
    }

    // ==== Digging out ====

    /** An engineer with a post it hasn't got any nearer to in 8 s digs the earth in its way, two blocks at a time. */
    private static void free(ServerLevel level) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (!g.isAlive() || g.isPassenger() || !is(g)) continue;
            BlockPos post = CommandTargeting.postOf(g);
            Vec3 was = SEEN.put(g, g.position());
            boolean stuck = post != null && g.getTarget() == null && was != null && was.distanceTo(g.position()) < 0.5D && Vec3.atBottomCenterOf(post).distanceTo(g.position()) > 4.0D;
            int n = stuck ? STUCK.merge(g, 1, Integer::sum) : 0;
            if (!stuck) STUCK.remove(g);
            if (n < 4) continue;
            dig(level, g, post);
            GuardModes.postAndMove(g, Vec3.atBottomCenterOf(post), 1.0D);
        }
    }

    static int dig(ServerLevel level, Guard g, BlockPos post) {
        Vec3 d = Vec3.atBottomCenterOf(post).subtract(g.position());
        Direction ahead = Direction.getNearest(d.x, 0.0D, d.z);
        BlockPos feet = g.blockPosition(), wall = feet.relative(ahead);
        // up a step at a time out of a pit, straight ahead otherwise
        boolean up = post.getY() > feet.getY() || !level.getBlockState(wall).getCollisionShape(level, wall).isEmpty();
        List<BlockPos> what = up ? List.of(feet.above(2), wall.above(), wall.above(2)) : List.of(wall, wall.above());
        int n = 0;
        for (BlockPos p : what) {
            BlockState s = level.getBlockState(p);
            if (s.getCollisionShape(level, p).isEmpty() || !s.is(BlockTags.MINEABLE_WITH_SHOVEL) || level.getBlockEntity(p) != null) continue;
            if (!allowed(level, g, p)) continue;
            level.destroyBlock(p, true, g);
            n++;
        }
        if (n > 0) g.swing(InteractionHand.MAIN_HAND);
        return n;
    }

    private static boolean allowed(ServerLevel level, Guard g, BlockPos p) {
        UUID owner = GuardOwnership.getOwner(g);
        ServerPlayer player = owner == null ? null : Kit.player(level.getServer(), owner);
        if (player == null) return owner != null && net.hfstack.rallyguard.friends.WarRegistry.TEST_ONLINE.contains(owner);
        var e = new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, p, level.getBlockState(p), player);
        return !net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(e).isCanceled();
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        JOBS.clear();
    }

    /** Development: a job as the command would give it. */
    static void testJob(ServerLevel level, Guard g, List<BlockPos> todo, boolean bags) {
        JOBS.add(new Job(level, g.getUUID(), GuardOwnership.getOwner(g), todo, bags, false));
    }

    @Nullable
    static Integer testPlaced(Guard g) {
        for (Job j : JOBS) if (j.guard.equals(g.getUUID())) return j.placed;
        return null;
    }
}
