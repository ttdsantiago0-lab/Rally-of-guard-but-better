package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2026-12-30 (D-0012, D-0014, TRIBUTO.md §7): caravans. {@code /caravana enviar <market> <tribute>} next to a market: a mule
 * with the load and up to {@value #MAX_ESCORT} selected guards walk to the other market. The caravan is a record (from, to,
 * how far it has come, load, escort): with nobody near, only the number moves and no chunk is loaded; when a player comes
 * within {@value #SHOW} blocks, the mule and its guards are really there, and when everybody leaves they are a record
 * again. Kill the mule and the load spills in crates. Out of sight, every {@value #RISK_EVERY} blocks somebody may attack
 * ({@code Bands}); what they take ends in their camp. It only moves, and can only be attacked, while its owner is online.
 */
public final class Caravans {
    static final int MAX_ESCORT = 6, SHOW = 64, HIDE = 88, RISK_EVERY = 250, MIN_ROUTE = 48;
    /** Blocks per second out of sight: a loaded mule's walk. */
    static final double SPEED = 2.6D;
    private static final String TAG = "rallyguard:caravan";

    static final class Caravan {
        UUID id = UUID.randomUUID(), owner, market;
        String dimension = "", from = "", to = "";
        Vec3 start = Vec3.ZERO, end = Vec3.ZERO;
        int cargo;
        double done, nextRisk = RISK_EVERY;
        /** A trading round: the markets it goes to in turn, for as long as it is let; and where it is in it. */
        final List<UUID> round = new ArrayList<>();
        int stop, earned;
        /** Guards while the caravan is only a record. */
        final List<CompoundTag> stored = new ArrayList<>();
        /** Guards while it is in the world. */
        final Set<UUID> live = new LinkedHashSet<>();
        @Nullable
        UUID mule;
        boolean shown;
        double best;
        int still;

        double length() {
            return Math.max(1.0D, Kit.flat(start, end));
        }

        Vec3 at(double d) {
            double k = Math.min(1.0D, d / length());
            return new Vec3(start.x + (end.x - start.x) * k, 0, start.z + (end.z - start.z) * k);
        }

        /** How far along the way {@code p} is. */
        double along(Vec3 p) {
            double dx = end.x - start.x, dz = end.z - start.z;
            return Math.max(0.0D, Math.min(length(), ((p.x - start.x) * dx + (p.z - start.z) * dz) / length()));
        }
    }

    // ==== Commands ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("caravana")
                .then(Commands.literal("enviar").then(Commands.argument("mercado", StringArgumentType.string())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Markets.Book.get(c.getSource().getLevel()).all().stream().map(m -> Markets.quoted(m.name)), b))
                        .then(Commands.argument("tributo", IntegerArgumentType.integer(1, 9999)).executes(Caravans::send))))
                .then(Commands.literal("ruta").then(Commands.argument("tributo", IntegerArgumentType.integer(5, 9999)).then(Commands.argument("mercados", StringArgumentType.greedyString())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(List.of(String.join(" > ", Markets.Book.get(c.getSource().getLevel()).all().stream().map(m -> m.name).toList())), b)).executes(Caravans::round))))
                .then(Commands.literal("parar").executes(Caravans::halt))
                .then(Commands.literal("lista").executes(Caravans::list)));
    }

    private static int send(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.CARAVANS)) return Kit.fail(p, "off");
        Markets.Market from = Markets.near(p, Markets.REACH), to = Markets.Book.get(level).named(StringArgumentType.getString(c, "mercado"));
        int n = IntegerArgumentType.getInteger(c, "tributo");
        if (from == null) return Kit.fail(p, "market.none", (int) Markets.REACH);
        if (to == null || to == from || !to.dimension.equals(from.dimension)) return Kit.fail(p, "caravan.no_market");
        if (Kit.flat(from.at(), to.at()) < MIN_ROUTE) return Kit.fail(p, "caravan.near", MIN_ROUTE);
        if (!Markets.spend(level, from, p.getUUID(), n)) return Kit.fail(p, "market.poor", n, from.reserve(p.getUUID()));
        List<Guard> escort = net.hfstack.rallyguard.order.CommanderSelection.of(p.getUUID()).isEmpty() ? List.of() : Kit.chosen(p, 32.0D, MAX_ESCORT);
        Caravan v = create(level, p.getUUID(), from, to, n);
        escort.forEach(g -> enlist(v, g));
        show(level, v, from.at());
        Kit.ok(p, "caravan.leaves", n, to.name, Math.round(v.length()), escort.size(), Math.max(1, Math.round(v.length() / SPEED / 60.0D)));
        if (escort.isEmpty()) Kit.fail(p, "caravan.alone");
        return 1;
    }

    /** From the market here round the others and back, over and over; what it carries is its stock, and each stop leaves a profit. */
    private static int round(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.CARAVANS)) return Kit.fail(p, "off");
        Markets.Market from = Markets.near(p, Markets.REACH);
        int n = IntegerArgumentType.getInteger(c, "tributo");
        if (from == null) return Kit.fail(p, "market.none", (int) Markets.REACH);
        List<Markets.Market> stops = new ArrayList<>(List.of(from));
        for (String s : StringArgumentType.getString(c, "mercados").split(">")) {
            Markets.Market m = Markets.Book.get(level).named(s.strip());
            if (m == null || !m.dimension.equals(from.dimension)) return Kit.fail(p, "caravan.no_market");
            if (m != stops.getLast()) stops.add(m);
        }
        if (stops.size() > 2 && stops.getLast() == from) stops.removeLast();
        if (stops.size() < 2) return Kit.fail(p, "caravan.no_market");
        for (int i = 0; i < stops.size(); i++) if (Kit.flat(stops.get(i).at(), stops.get((i + 1) % stops.size()).at()) < MIN_ROUTE) return Kit.fail(p, "caravan.near", MIN_ROUTE);
        if (Book.get(level).caravans.stream().filter(v -> v.owner.equals(p.getUUID()) && !v.round.isEmpty()).count() >= 2) return Kit.fail(p, "caravan.two");
        if (!Markets.spend(level, from, p.getUUID(), n)) return Kit.fail(p, "market.poor", n, from.reserve(p.getUUID()));
        List<Guard> escort = net.hfstack.rallyguard.order.CommanderSelection.of(p.getUUID()).isEmpty() ? List.of() : Kit.chosen(p, 32.0D, MAX_ESCORT);
        Caravan v = create(level, p.getUUID(), from, stops.get(1), n);
        stops.forEach(m -> v.round.add(m.id));
        v.stop = 1;
        escort.forEach(g -> enlist(v, g));
        show(level, v, from.at());
        if (escort.isEmpty()) Kit.fail(p, "caravan.alone");
        return Kit.ok(p, "caravan.round", stops.size(), n, escort.size());
    }

    /** They finish the leg they are on, and stay there. */
    private static int halt(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int n = 0;
        for (Caravan v : Book.get(p.serverLevel()).caravans) if (v.owner.equals(p.getUUID()) && !v.round.isEmpty()) {
            v.round.clear();
            n++;
        }
        Book.get(p.serverLevel()).setDirty();
        return n == 0 ? Kit.fail(p, "caravan.none") : Kit.ok(p, "caravan.halt", n);
    }

    /** What a leg leaves: more the longer it is and the more stock there was to sell. */
    static int profit(Caravan v) {
        return (int) Math.clamp(Math.round(v.length() / 300.0D * Math.min(3.0D, 0.5D + v.cargo / 20.0D)), 1, 12);
    }

    private static boolean next(ServerLevel level, Book b, Caravan v) {
        if (v.round.isEmpty()) return false;
        int won = profit(v);
        Markets.Market here = Markets.Book.get(level).markets.get(v.market), to = null;
        for (int i = 0; i < v.round.size() && (to == null || to == here); i++) to = Markets.Book.get(level).markets.get(v.round.get(v.stop = (v.stop + 1) % v.round.size()));
        if (here == null || to == null || to == here) return false;
        Markets.credit(level, here, v.owner, won);
        v.earned += won;
        for (UUID id : v.live) if (level.getEntity(id) instanceof Guard g) Chronicle.deed(level, g, "road");
        Kit.tell(level.getServer(), v.owner, Kit.text("caravan.sold", here.name, won, v.earned, to.name).withStyle(ChatFormatting.GREEN));
        v.market = to.id;
        v.from = here.name;
        v.to = to.name;
        v.start = here.at();
        v.end = to.at();
        v.done = 0.0D;
        v.best = 0.0D;
        v.still = 0;
        v.nextRisk = RISK_EVERY;
        b.setDirty();
        return true;
    }

    static Caravan create(ServerLevel level, UUID owner, Markets.Market from, Markets.Market to, int cargo) {
        Caravan v = new Caravan();
        v.owner = owner;
        v.market = to.id;
        v.dimension = from.dimension;
        v.from = from.name;
        v.to = to.name;
        v.start = from.at();
        v.end = to.at();
        v.cargo = cargo;
        Book.get(level).add(v);
        return v;
    }

    static void enlist(Caravan v, Guard g) {
        Travel.setBusy(g, "caravan:" + v.id);
        v.live.add(g.getUUID());
    }

    private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int n = 0;
        for (Caravan v : Book.get(p.serverLevel()).caravans) {
            if (!v.owner.equals(p.getUUID())) continue;
            n++;
            Vec3 at = v.at(v.done);
            p.sendSystemMessage(Kit.text("caravan.line", v.from, v.to, v.cargo, Math.round(100.0D * v.done / v.length()), v.stored.size() + v.live.size(), Math.round(at.x), Math.round(at.z)));
        }
        return n == 0 ? Kit.fail(p, "caravan.none") : n;
    }

    // ==== Every second ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 11) return;
        Book b = Book.get(server.overworld());
        for (Caravan v : List.copyOf(b.caravans)) {
            ServerLevel level = Kit.level(server, v.dimension);
            if (level != null) step(level, b, v, Kit.player(server, v.owner) != null);
        }
    }

    static void step(ServerLevel level, Book b, Caravan v, boolean ownerOnline) {
        b.setDirty();
        if (!ownerOnline) {
            if (v.shown) hide(level, v);
            return;
        }
        if (!v.shown) {
            v.done = Math.min(v.length(), v.done + SPEED);
            if (v.done >= v.nextRisk && v.done < v.length() - 32.0D) {
                v.nextRisk += RISK_EVERY;
                if (ambush(level, b, v)) return;
            }
            if (v.done >= v.length()) {
                arrive(level, b, v);
                return;
            }
            Vec3 at = v.at(v.done);
            if (Kit.nearestPlayer(level, at) <= SHOW && level.isPositionEntityTicking(BlockPos.containing(at))) {
                BlockPos g = Kit.ground(level, at.x, at.z);
                if (g != null) show(level, v, Vec3.atBottomCenterOf(g)); // over water it goes on as a record until the other shore
            }
            return;
        }
        Entity e = v.mule == null ? null : level.getEntity(v.mule);
        if (!(e instanceof Mule mule) || !mule.isAlive()) { // its chunk went away (a death ends the caravan in onDeath)
            hide(level, v);
            return;
        }
        v.done = Math.max(v.done, v.along(mule.position()));
        if (v.length() - v.along(mule.position()) < 5.0D) {
            arrive(level, b, v);
            return;
        }
        if (Kit.nearestPlayer(level, mule.position()) > HIDE) {
            hide(level, v);
            return;
        }
        walk(level, v, mule);
    }

    private static void walk(ServerLevel level, Caravan v, Mule mule) {
        double d = v.along(mule.position());
        boolean fight = false;
        int i = 0;
        for (UUID id : List.copyOf(v.live)) {
            if (!(level.getEntity(id) instanceof Guard g) || !g.isAlive()) continue;
            if (g.getTarget() != null) {
                fight = true;
                continue;
            }
            double angle = Math.toRadians(60.0D * i++);
            Vec3 spot = mule.position().add(Math.cos(angle) * 3.5D, 0.0D, Math.sin(angle) * 3.5D).add(v.end.subtract(v.start).multiply(1, 0, 1).normalize().scale(2.0D));
            if (Kit.flat(g.position(), spot) > 3.0D) GuardModes.postAndMove(g, spot, Kit.flat(g.position(), spot) > 10.0D ? 1.2D : 0.9D);
            if (Kit.flat(g.position(), mule.position()) > 24.0D) g.teleportTo(mule.getX(), mule.getY(), mule.getZ());
        }
        if (fight) { // the mule waits behind its guards
            mule.getNavigation().stop();
            v.still = 0;
            return;
        }
        Vec3 next = v.at(d + 12.0D);
        BlockPos g = Kit.ground(level, next.x, next.z);
        if (g != null) mule.getNavigation().moveTo(g.getX() + 0.5D, g.getY(), g.getZ() + 0.5D, 1.35D);
        if (d > v.best + 1.0D) {
            v.best = d;
            v.still = 0;
        } else if (++v.still >= 12) { // a wall, a ravine, a river: it finds its way a little further on
            for (double skip = 6.0D; skip <= 48.0D; skip += 6.0D) {
                Vec3 q = v.at(d + skip);
                BlockPos f = level.isPositionEntityTicking(BlockPos.containing(q)) ? Kit.ground(level, q.x, q.z) : null;
                if (f == null) continue;
                mule.teleportTo(f.getX() + 0.5D, f.getY(), f.getZ() + 0.5D);
                break;
            }
            v.still = 0;
        }
    }

    // ==== In the world, or only a record ====

    static void show(ServerLevel level, Caravan v, Vec3 at) {
        Mule mule = EntityType.MULE.create(level);
        if (mule == null) return;
        mule.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        mule.setTamed(true);
        mule.setChest(true);
        mule.setPersistenceRequired();
        mule.goalSelector.removeAllGoals(goal -> true); // no grazing or wandering: the caravan walks it
        mule.setCustomName(Kit.text("caravan.name", v.to));
        mule.getPersistentData().putUUID(TAG, v.id);
        v.mule = mule.getUUID(); // before it joins: a caravan mule nobody knows is removed on sight
        v.shown = true;
        v.best = v.along(at);
        v.still = 0;
        if (level.addFreshEntity(mule)) Carts.hitch(level, mule, v.cargo);
        for (CompoundTag t : v.stored) {
            Guard g = Travel.unpack(level, t, at.add(level.random.nextDouble() * 4.0D - 2.0D, 0.0D, level.random.nextDouble() * 4.0D - 2.0D));
            if (g != null) v.live.add(g.getUUID());
        }
        v.stored.clear();
        Book.get(level).setDirty();
    }

    static void hide(ServerLevel level, Caravan v) {
        v.shown = false;
        Entity mule = v.mule == null ? null : level.getEntity(v.mule);
        v.mule = null;
        if (mule != null) mule.discard();
        for (UUID id : List.copyOf(v.live)) {
            if (!(level.getEntity(id) instanceof Guard g)) continue;
            CompoundTag t = Travel.pack(g);
            v.live.remove(id);
            if (t != null) v.stored.add(t);
        }
        Book.get(level).setDirty();
    }

    /** A guard of a caravan that leaves with its chunk comes along as a record; its copy in the chunk is then a stranger. */
    @SubscribeEvent
    public void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Guard g) || g.getRemovalReason() != Entity.RemovalReason.UNLOADED_TO_CHUNK) return;
        Caravan v = of(level, g);
        if (v == null || !v.live.contains(g.getUUID()) || !v.shown) return;
        CompoundTag t = new CompoundTag();
        t.putString("id", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(g.getType()).toString());
        g.saveWithoutId(t);
        v.live.remove(g.getUUID());
        v.stored.add(t);
        Book.get(level).setDirty();
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof Mule m && m.getPersistentData().hasUUID(TAG)) {
            Caravan v = Book.get(level).byId(m.getPersistentData().getUUID(TAG));
            if (v == null || !m.getUUID().equals(v.mule)) event.setCanceled(true);
        } else if (event.getEntity() instanceof Guard g && event.loadedFromDisk()) {
            Caravan v = of(level, g);
            if (v != null && v.stored.stream().anyMatch(t -> t.hasUUID("UUID") && t.getUUID("UUID").equals(g.getUUID()))) event.setCanceled(true);
        }
    }

    @Nullable
    private static Caravan of(ServerLevel level, Guard g) {
        String b = g.getPersistentData().getString(Travel.BUSY);
        if (!b.startsWith("caravan:")) return null;
        return Book.get(level).byId(UUID.fromString(b.substring(8)));
    }

    // ==== The end of the road ====

    static void arrive(ServerLevel level, Book b, Caravan v) {
        if (next(level, b, v)) return;
        Markets.Market m = Markets.Book.get(level).markets.get(v.market);
        if (m == null) { // the market is gone: the load waits there for whoever comes
            if (!level.isPositionEntityTicking(BlockPos.containing(v.end))) return;
            SealedTributeBlock.spill(level, BlockPos.containing(v.end), v.cargo);
        } else Markets.credit(level, m, v.owner, v.cargo);
        b.caravans.remove(v);
        b.setDirty();
        Entity mule = v.mule == null ? null : level.getEntity(v.mule);
        if (mule != null) mule.discard();
        for (UUID id : v.live) if (level.getEntity(id) instanceof Guard g) Chronicle.deed(level, g, "road");
        release(level, v, BlockPos.containing(v.end));
        Kit.tell(level.getServer(), v.owner, Kit.text(m == null ? "caravan.no_market_left" : "caravan.arrives", v.cargo, v.to).withStyle(ChatFormatting.GOLD));
        Chronicle.add(level, "caravan_arrives", Chronicle.playerName(level.getServer(), v.owner), String.valueOf(v.cargo), v.to);
    }

    /** The escort is free again: the ones in the world where they stand, the others at {@code at}. */
    private static void release(ServerLevel level, Caravan v, BlockPos at) {
        for (UUID id : v.live) {
            if (level.getEntity(id) instanceof Guard g) {
                Travel.setBusy(g, null);
                GuardModes.postHere(g);
            }
        }
        for (CompoundTag t : v.stored) Travel.arrive(level, at, t);
        v.live.clear();
        v.stored.clear();
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof Guard g) {
            Caravan v = of(level, g);
            if (v != null) v.live.remove(g.getUUID());
            return;
        }
        if (!(event.getEntity() instanceof Mule m) || !m.getPersistentData().hasUUID(TAG)) return;
        Book b = Book.get(level);
        Caravan v = b.byId(m.getPersistentData().getUUID(TAG));
        if (v == null || !m.getUUID().equals(v.mule)) return;
        b.caravans.remove(v);
        b.setDirty();
        SealedTributeBlock.spill(level, m.blockPosition(), v.cargo);
        release(level, v, m.blockPosition());
        Entity by = event.getSource().getEntity();
        Kit.tell(level.getServer(), v.owner, Kit.text("caravan.killed", v.cargo, m.blockPosition().getX(), m.blockPosition().getZ()).withStyle(ChatFormatting.RED));
        Chronicle.add(level, "caravan_robbed", Chronicle.playerName(level.getServer(), v.owner), String.valueOf(v.cargo), by == null ? "?" : by.getName().getString());
    }

    /** The mule's own drops only: what it carried is in the crates. */
    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Mule m && m.getPersistentData().hasUUID(TAG)) event.setCanceled(true);
    }

    /** The nearest caravan mule in sight whose owner {@code hostile} says is fair game. */
    @Nullable
    static LivingEntity prey(ServerLevel level, Guard g, double reach, java.util.function.Predicate<UUID> hostile) {
        Mule best = null;
        for (Mule m : level.getEntitiesOfClass(Mule.class, g.getBoundingBox().inflate(reach), x -> x.isAlive() && x.getPersistentData().hasUUID(TAG))) {
            Caravan v = Book.get(level).byId(m.getPersistentData().getUUID(TAG));
            if (v == null || !hostile.test(v.owner) || !g.hasLineOfSight(m) || (best != null && g.distanceToSqr(m) >= g.distanceToSqr(best))) continue;
            best = m;
        }
        return best;
    }

    /** Whoever touches the mule answers to the escort. */
    @SubscribeEvent
    public void onHurt(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Mule m) || !(m.level() instanceof ServerLevel level) || !m.getPersistentData().hasUUID(TAG)) return;
        Caravan v = Book.get(level).byId(m.getPersistentData().getUUID(TAG));
        if (v == null || !(event.getSource().getEntity() instanceof LivingEntity by) || by.getUUID().equals(v.owner)) return;
        for (UUID id : v.live) if (level.getEntity(id) instanceof Guard g && g.getTarget() == null && CommandTargeting.wouldAccept(g, by)) CommandTargeting.issue(g, by);
        if (m.getHealth() + event.getNewDamage() >= m.getMaxHealth()) {
            Kit.tell(level.getServer(), v.owner, Kit.text("caravan.attacked", by.getDisplayName(), m.getBlockX(), m.getBlockZ()).withStyle(ChatFormatting.RED));
        }
    }

    /** Nobody rides it away or opens its (empty) saddlebags. */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Mule m && m.getPersistentData().hasUUID(TAG)) {
            event.setCanceled(true);
            event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }
    }

    // ==== Out of sight ====

    /** True if the caravan ended here. */
    private static boolean ambush(ServerLevel level, Book b, Caravan v) {
        Bands.Threat t = Bands.threat(level, v.at(v.done), v.owner);
        if (t == null || level.random.nextFloat() >= t.chance()) return false;
        Fight f = fight(strengths(level, v), t.strength(), level.random);
        Iterator<CompoundTag> it = v.stored.iterator();
        int dead = 0;
        for (int i = 0; it.hasNext(); i++) {
            CompoundTag g = it.next();
            if (!f.dead[i]) continue;
            it.remove();
            dead++;
            Bands.lost(level, v.owner, g);
        }
        Kit.tell(level.getServer(), v.owner, Kit.text(f.won ? "caravan.fought" : "caravan.lost", t.name(), dead, v.cargo).withStyle(f.won ? ChatFormatting.YELLOW : ChatFormatting.RED));
        if (f.won) return false;
        b.caravans.remove(v);
        t.loot(level, v.cargo);
        release(level, v, BlockPos.containing(v.start));
        Chronicle.add(level, "caravan_robbed", Chronicle.playerName(level.getServer(), v.owner), String.valueOf(v.cargo), t.name());
        return true;
    }

    private static double[] strengths(ServerLevel level, Caravan v) {
        double[] s = new double[v.stored.size()];
        var ranks = net.hfstack.rallyguard.contract.VeterancyRegistry.get(level);
        for (int i = 0; i < s.length; i++) s[i] = 1.0D + 0.35D * (v.stored.get(i).hasUUID("UUID") ? ranks.rankOf(v.stored.get(i).getUUID("UUID")) : 0);
        return s;
    }

    record Fight(boolean won, boolean[] dead) {
    }

    /** Nobody watching: odds by strength (Lanchester-like, exponent 1.5), and the losses that go with them. */
    static Fight fight(double[] ours, double theirs, RandomSource r) {
        double e = Arrays.stream(ours).sum();
        double p = e <= 0.0D ? 0.15D : Math.pow(e, 1.5D) / (Math.pow(e, 1.5D) + Math.pow(theirs, 1.5D)); // a lone mule sometimes slips by
        boolean won = r.nextDouble() < p;
        boolean[] dead = new boolean[ours.length];
        double loss = won ? Math.min(0.35D, 0.12D * theirs / Math.max(1.0D, e)) : 0.4D;
        for (int i = 0; i < dead.length; i++) dead[i] = r.nextDouble() < loss / ours[i];
        return new Fight(won, dead);
    }

    /** Everybody becomes a record before the world is saved. */
    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Caravan v : Book.get(event.getServer().overworld()).caravans) {
            ServerLevel level = Kit.level(event.getServer(), v.dimension);
            if (level != null && v.shown) hide(level, v);
        }
    }

    // ==== Saved ====

    static final class Book extends SavedData {
        final List<Caravan> caravans = new ArrayList<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_caravans");
        }

        void add(Caravan v) {
            caravans.add(v);
            setDirty();
        }

        @Nullable
        Caravan byId(UUID id) {
            for (Caravan v : caravans) if (v.id.equals(id)) return v;
            return null;
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Caravans", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Caravan v = new Caravan();
                v.id = t.getUUID("Id");
                v.owner = t.getUUID("Owner");
                v.market = t.getUUID("Market");
                v.dimension = t.getString("Dimension");
                v.from = t.getString("From");
                v.to = t.getString("To");
                v.start = new Vec3(t.getDouble("SX"), t.getDouble("SY"), t.getDouble("SZ"));
                v.end = new Vec3(t.getDouble("EX"), t.getDouble("EY"), t.getDouble("EZ"));
                v.cargo = t.getInt("Cargo");
                v.done = t.getDouble("Done");
                v.nextRisk = t.getDouble("Risk");
                v.shown = t.getBoolean("Shown");
                v.stop = t.getInt("Stop");
                v.earned = t.getInt("Earned");
                for (Tag g : t.getList("Round", Tag.TAG_COMPOUND)) v.round.add(((CompoundTag) g).getUUID("G"));
                if (t.hasUUID("Mule")) v.mule = t.getUUID("Mule");
                for (Tag g : t.getList("Stored", Tag.TAG_COMPOUND)) v.stored.add((CompoundTag) g);
                for (Tag g : t.getList("Live", Tag.TAG_COMPOUND)) v.live.add(((CompoundTag) g).getUUID("G"));
                b.caravans.add(v);
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Caravan v : caravans) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Id", v.id);
                t.putUUID("Owner", v.owner);
                t.putUUID("Market", v.market);
                t.putString("Dimension", v.dimension);
                t.putString("From", v.from);
                t.putString("To", v.to);
                t.putDouble("SX", v.start.x);
                t.putDouble("SY", v.start.y);
                t.putDouble("SZ", v.start.z);
                t.putDouble("EX", v.end.x);
                t.putDouble("EY", v.end.y);
                t.putDouble("EZ", v.end.z);
                t.putInt("Cargo", v.cargo);
                t.putDouble("Done", v.done);
                t.putDouble("Risk", v.nextRisk);
                t.putBoolean("Shown", v.shown);
                t.putInt("Stop", v.stop);
                t.putInt("Earned", v.earned);
                ListTag round = new ListTag();
                for (UUID id : v.round) {
                    CompoundTag e = new CompoundTag();
                    e.putUUID("G", id);
                    round.add(e);
                }
                t.put("Round", round);
                if (v.mule != null) t.putUUID("Mule", v.mule);
                ListTag s = new ListTag(), g = new ListTag();
                s.addAll(v.stored);
                for (UUID id : v.live) {
                    CompoundTag e = new CompoundTag();
                    e.putUUID("G", id);
                    g.add(e);
                }
                t.put("Stored", s);
                t.put("Live", g);
                l.add(t);
            }
            tag.put("Caravans", l);
            return tag;
        }
    }
}
