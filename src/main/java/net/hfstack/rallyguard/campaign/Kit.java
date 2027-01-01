package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.GuardRoster;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommanderSelection;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** 2026-12-30: small shared pieces of the campaign modules (market, caravans, missions, engineers, bands). */
public final class Kit {
    // ==== Text ====

    public static MutableComponent text(String key, Object... args) {
        return Component.translatable("message.rallyguard.campaign." + key, args);
    }

    public static int fail(ServerPlayer p, String key, Object... args) {
        p.sendSystemMessage(text(key, args).withStyle(ChatFormatting.GRAY));
        return 0;
    }

    public static int ok(ServerPlayer p, String key, Object... args) {
        p.sendSystemMessage(text(key, args).withStyle(ChatFormatting.GOLD));
        return 1;
    }

    /** A chat button; {@code suggest} leaves the command in the chat box to finish instead of running it. */
    public static MutableComponent button(Component label, String command, boolean suggest) {
        return Component.literal("[").append(label).append("]").withStyle(s -> s.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(suggest ? ClickEvent.Action.SUGGEST_COMMAND : ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(command))));
    }

    /** A line for an owner who may be offline (then it is lost: the state itself tells the story later). */
    public static void tell(MinecraftServer server, @Nullable UUID owner, Component line) {
        ServerPlayer p = owner == null ? null : server.getPlayerList().getPlayer(owner);
        if (p != null) p.sendSystemMessage(line);
    }

    // ==== Tribute in hand ====

    public static int tribute(ServerPlayer p) {
        return p.getInventory().countItem(ModItems.TRIBUTE.get());
    }

    /** Takes {@code n} Tribute from the inventory, all or nothing. */
    public static boolean pay(ServerPlayer p, int n) {
        if (tribute(p) < n) return false;
        p.getInventory().clearOrCountMatchingItems(s -> s.is(ModItems.TRIBUTE.get()), n, p.inventoryMenu.getCraftSlots());
        p.containerMenu.broadcastChanges();
        return true;
    }

    public static void give(ServerPlayer p, ItemStack kind, int n) {
        while (n > 0) {
            ItemStack s = kind.copyWithCount(Math.min(n, kind.getMaxStackSize()));
            n -= s.getCount();
            if (!p.getInventory().add(s) || !s.isEmpty()) p.drop(s, false);
        }
    }

    public static void drop(ServerLevel level, Vec3 at, int tribute) {
        while (tribute > 0) {
            ItemStack s = new ItemStack(ModItems.TRIBUTE.get());
            s.setCount(Math.min(tribute, s.getMaxStackSize()));
            tribute -= s.getCount();
            Containers.dropItemStack(level, at.x, at.y + 0.5D, at.z, s);
        }
    }

    // ==== Guards ====

    /** The player's selected guards within {@code reach}, nearest first; with none selected, those within 10 blocks. */
    public static List<Guard> chosen(ServerPlayer p, double reach, int max) {
        Set<UUID> selected = CommanderSelection.of(p.getUUID());
        List<Guard> out = new ArrayList<>(p.serverLevel().getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(reach),
                g -> g.isAlive() && GuardOwnership.isOwnedBy(g, p.getUUID()) && !net.hfstack.rallyguard.friends.Duels.inDuel(g)
                        && !Travel.busy(g) && (selected.isEmpty() ? g.distanceToSqr(p) <= 100.0D : selected.contains(g.getUUID()))));
        out.sort(Comparator.comparingDouble(g -> g.distanceToSqr(p)));
        return out.size() > max ? new ArrayList<>(out.subList(0, max)) : out;
    }

    public static boolean full(ServerPlayer p, int more) {
        int cap = RallyConfig.i(RallyConfig.MAX_GUARDS_PER_PLAYER, 20);
        return cap > 0 && GuardRoster.get(p.serverLevel()).countOwnedBy(p.getUUID()) + more > cap;
    }

    // ==== Places ====

    @Nullable
    public static ServerLevel level(MinecraftServer server, String dimension) {
        for (ServerLevel l : server.getAllLevels()) if (l.dimension().location().toString().equals(dimension)) return l;
        return null;
    }

    public static String dimension(ServerLevel level) {
        return level.dimension().location().toString();
    }

    /** Dry ground at x, z of a loaded chunk, or null over water or lava. */
    @Nullable
    public static BlockPos ground(ServerLevel level, double x, double z) {
        if (level.dimensionType().hasCeiling()) return cave(level, x, z);
        BlockPos p = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, 0, z));
        if (p.getY() <= level.getMinBuildHeight() + 1) return null; // nothing under it
        return level.getFluidState(p.below()).isEmpty() && level.getFluidState(p).isEmpty() ? p : null;
    }

    /** Under a roof there are many floors: the one nearest in height to whoever is nearest. */
    @Nullable
    private static BlockPos cave(ServerLevel level, double x, double z) {
        double near = Double.MAX_VALUE, y = 64.0D;
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.distanceToSqr(x, p.getY(), z) < near) {
            near = p.distanceToSqr(x, p.getY(), z);
            y = p.getY();
        }
        for (Vec3 eye : TEST_EYES) if (near == Double.MAX_VALUE) y = eye.y;
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos((int) Math.floor(x), 0, (int) Math.floor(z));
        if (!level.isLoaded(q)) return null;
        for (int i = 0; i < 90; i++) for (int s = -1; s <= 1; s += 2) {
            int at = (int) y + i * s;
            if (at < level.getMinBuildHeight() + 2 || at > level.getMinBuildHeight() + level.dimensionType().logicalHeight() - 6) continue;
            q.setY(at);
            if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty() || !level.getFluidState(q).isEmpty() || !level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty()
                    || !level.getBlockState(q.above(2)).getCollisionShape(level, q.above(2)).isEmpty()) continue;
            if (level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP)) return q.immutable();
        }
        return null;
    }

    /** Open ground with room for a few tents: earth, sand, stone or snow - nobody's roof - and roughly level. */
    public static boolean field(ServerLevel level, BlockPos p) {
        for (int[] d : new int[][]{{0, 0}, {5, 0}, {-5, 0}, {0, 5}, {0, -5}}) {
            BlockPos q = ground(level, p.getX() + d[0], p.getZ() + d[1]);
            if (q == null || Math.abs(q.getY() - p.getY()) > 3) return false;
            var s = level.getBlockState(q.below());
            if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) continue;
            if (!s.is(net.minecraft.tags.BlockTags.DIRT) && !s.is(net.minecraft.tags.BlockTags.SAND) && !s.is(net.minecraft.tags.BlockTags.SNOW) && !s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                    && !s.is(net.minecraft.tags.BlockTags.TERRACOTTA) && !s.is(net.neoforged.neoforge.common.Tags.Blocks.GRAVELS)) return false;
        }
        return true;
    }

    /** A camp of a band that is this player's enemy. */
    public static boolean enemyCamp(ServerLevel level, Vec3 at, UUID owner, double r) {
        return Bands.within(level, at, r).stream().anyMatch(b -> !b.id.equals(owner) && net.hfstack.rallyguard.friends.WarRegistry.atWar(level, owner, b.id));
    }

    public static double flat(Vec3 a, Vec3 b) {
        double dx = a.x - b.x, dz = a.z - b.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    /** Self-test only: places that count as somebody looking, and stand-ins for players who are "online". */
    static final List<Vec3> TEST_EYES = new ArrayList<>();
    static final java.util.Map<UUID, ServerPlayer> TEST_PLAYERS = new java.util.HashMap<>();

    @Nullable
    static ServerPlayer player(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        return p != null || TEST_PLAYERS.isEmpty() ? p : TEST_PLAYERS.get(id);
    }

    /** Distance to the nearest player who isn't a spectator, or infinity. */
    public static double nearestPlayer(ServerLevel level, Vec3 at) {
        double best = Double.MAX_VALUE;
        for (ServerPlayer p : level.players()) if (!p.isSpectator()) best = Math.min(best, flat(p.position(), at));
        for (Vec3 eye : TEST_EYES) best = Math.min(best, flat(eye, at));
        return best;
    }

    /** "north-east", and so on, from one place to another. */
    public static Component heading(Vec3 from, Vec3 to) {
        String[] names = {"s", "sw", "w", "nw", "n", "ne", "e", "se"};
        double angle = Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
        return text("dir." + names[Math.floorMod((int) Math.round(angle / 45.0D), 8)]);
    }

    // ==== Later ====

    private record Task(int at, Runnable what) {
    }

    private static final List<Task> TASKS = new ArrayList<>();

    /** Runs {@code what} in {@code ticks} server ticks; forgotten if the server stops first. */
    public static void later(MinecraftServer server, int ticks, Runnable what) {
        TASKS.add(new Task(server.getTickCount() + ticks, what));
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (TASKS.isEmpty()) return;
        int now = event.getServer().getTickCount();
        List<Task> due = TASKS.stream().filter(t -> t.at <= now).toList();
        TASKS.removeAll(due);
        for (Task t : due) t.what.run();
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        TASKS.clear();
    }

}
