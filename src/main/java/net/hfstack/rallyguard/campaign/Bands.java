package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.contract.Stance;
import net.hfstack.rallyguard.contract.StanceRegistry;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2026-12-30 (D-0018, D-0038, simple version): three kinds of armed bands, run by the same engine as the players' guards - a
 * band is an owner without a player. <b>Bandits</b> and <b>guerrillas</b> are hostile to everybody without a truce: they
 * attack caravans that pass near and, some mornings, raid the base of a player who is online if it is worth it ({@link Exposure}); guerrillas bring a
 * bomber. A <b>militia</b> attacks nobody first and hires out its people. The biome decides what they fight with (forest
 * archers, desert riders, snow marksmen, feudal shields). A band is only a record until a player comes near its camp;
 * what it steals is in the camp. All its people dead: it is over. Nobody is attacked while offline.
 * <p>
 * 2026-12-31: bands grow. A strong one takes a village no player has a headquarters in and lives off it (its garrison is a
 * band of its own with a {@code parent}: kill it and the village is free, and what it had collected is there); different
 * kinds are at war with each other, on the map while nobody looks and in the open when somebody does. A militia can be an
 * ally: it comes when a raid does.
 */
public final class Bands {
    enum Kind {BANDITS, GUERRILLA, MILITIA}

    private static final Map<Culture, String[]> NAMES = Map.of(
            Culture.FOREST, new String[]{"Arco Hendido", "La Linde Gris", "Los del Musgo", "Rama Rota"},
            Culture.DESERT, new String[]{"Jinetes de la Sal", "Viento Rojo", "Los Sin Pozo", "Cola de Escorpión"},
            Culture.SNOW, new String[]{"Los Callados", "Colmillo Blanco", "Aliento Frío", "La Última Hoguera"},
            Culture.PLAINS, new String[]{"Casa Almendral", "Mesnada del Trigo", "Los Condes Pobres", "Espiga Negra"},
            Culture.WILD, new String[]{"Los Sin Techo", "La Banda del Puente", "Mano Sucia", "Los Perdidos"},
            Culture.SEA, new String[]{"Hermandad de la Marea", "Los Ahogados", "Sal y Pólvora", "Viento en Contra"},
            Culture.ASH, new String[]{"La Brasa Muda", "Hijos del Basalto", "Cadena Roja", "Los Calcinados"},
            Culture.VOID, new String[]{"El Ojo Cerrado", "Los Sin Cielo", "Coro del Vacío", "La Última Orilla"});
    private static final int MAX_POWER = 16, TOP_POWER = 28, TAKES_TOWN = 9, MAX_TOWNS = 3, HELP = 4, SHOW = 80, KNOWN = 64, NEAR_PLAYER = 1000, MAX_NEAR = 3;
    static final int ALLY = 14, REST_DAYS = 2;
    private static final long DAY = 24000L, TRUCE = 7 * DAY, ANGER = 3 * DAY, RAID_TICKS = 9000L;
    private static final String MERC = "rallyguard:mercUntil", RAIDER = "rallyguard:raider";

    static final class Band {
        UUID id = UUID.randomUUID();
        Kind kind = Kind.BANDITS;
        Culture culture = Culture.WILD;
        String name = "", dimension = "";
        BlockPos pos = BlockPos.ZERO;
        int power = 4, treasury;
        boolean placed;
        /** Where the lookouts stand, and whether everybody has been given their duty ({@link Watch}). */
        final List<BlockPos> posts = new ArrayList<>();
        boolean posted;
        final Set<UUID> members = new LinkedHashSet<>(), known = new LinkedHashSet<>();
        /** Player -> game time until which there is a truce (or, for a militia, a grudge). */
        final Map<UUID, Long> truce = new HashMap<>(), anger = new HashMap<>();
        /** Player -> game time until which this militia comes to help. */
        final Map<UUID, Long> ally = new HashMap<>();
        /** The band this garrison belongs to; null for a band of its own. */
        @Nullable
        UUID parent;
        /** Villagers taken in raids, on their way to the camp. */
        final List<CompoundTag> captives = new ArrayList<>();

        boolean hostileTo(UUID player, long now) {
            if (kind == Kind.MILITIA) return anger.getOrDefault(player, 0L) > now;
            return truce.getOrDefault(player, 0L) <= now;
        }
    }

    /** The band itself, or the one its garrison answers to. */
    private static Band root(Book book, Band b) {
        Band up = b.parent == null ? null : book.bands.get(b.parent);
        return up == null ? b : up;
    }

    /** What decides a deal with a player: a garrison keeps its band's word. */
    static boolean hostileTo(Book book, Band b, UUID player, long now) {
        Band r = root(book, b);
        return r.hostileTo(player, now) || r.kind == Kind.MILITIA && book.level != null && r.truce.getOrDefault(player, 0L) <= now && Diplomacy.hated(book.level, player, r.culture);
    }

    static Band head(ServerLevel level, Band b) {
        return root(Book.get(level), b);
    }

    static void dirty(ServerLevel level) {
        Book.get(level).setDirty();
    }

    @Nullable
    static Band named(ServerLevel level, String name) {
        return Book.get(level).named(name);
    }

    /** Whoever takes up the vow: the nearest of that people, or new ones who come for it. */
    @Nullable
    static Band avenger(ServerLevel level, Vec3 home, Culture c) {
        Band b = Book.get(level).bands.values().stream().filter(x -> x.parent == null && x.culture == c && x.dimension.equals(Kit.dimension(level)) && Kit.flat(home, Vec3.atCenterOf(x.pos)) < 1500.0D)
                .min(Comparator.comparingDouble(x -> Kit.flat(home, Vec3.atCenterOf(x.pos)))).orElse(null);
        if (b == null) {
            b = found(level, home, Kind.GUERRILLA);
            if (b == null) return null;
            b.culture = c;
        }
        b.power = Math.min(TOP_POWER, b.power + 2);
        return b;
    }

    private static boolean rivals(Book book, Band a, Band b) {
        Band x = root(book, a), y = root(book, b);
        return x != y && x.kind != y.kind;
    }

    private static List<Band> towns(Book book, Band b) {
        return book.bands.values().stream().filter(x -> b.id.equals(x.parent)).toList();
    }

    private static final class Raid {
        Band band;
        UUID target;
        ServerLevel level;
        BlockPos goal;
        long until;
        final Set<UUID> men = new LinkedHashSet<>(), help = new LinkedHashSet<>();
        int way, came;
        BlockPos from;
        /** When they gave it up; 0 while they haven't. */
        long flee;
    }

    private static final List<Raid> RAIDS = new ArrayList<>();

    // ==== Who fights whom (WarRegistry asks) ====

    @Nullable
    static Band byId(ServerLevel level, @Nullable UUID id) {
        return id == null ? null : Book.get(level).bands.get(id);
    }

    public static boolean isBand(ServerLevel level, @Nullable UUID id) {
        return byId(level, id) != null;
    }

    /** Null when neither side is a band: then it is the players' own war or peace. */
    @Nullable
    public static Boolean hostile(ServerLevel level, UUID x, UUID y) {
        Book book = Book.get(level);
        Map<UUID, Band> all = book.bands;
        if (all.isEmpty()) return null;
        Band a = all.get(x), b = all.get(y);
        if (a == null && b == null) return null;
        if (a != null && b != null) return rivals(book, a, b);
        UUID player = a != null ? y : x;
        if (level.getServer().getPlayerList().getPlayer(player) == null && !net.hfstack.rallyguard.friends.WarRegistry.TEST_ONLINE.contains(player)) return false;
        return hostileTo(book, a != null ? a : b, player, level.getServer().overworld().getGameTime());
    }

    // ==== The road (Caravans asks) ====

    record Threat(String name, float chance, double strength, @Nullable Band band, Vec3 at) {
        /** What they took goes to their camp; loose marauders found a band with it. */
        void loot(ServerLevel level, int tribute) {
            Band b = band != null ? band : found(level, at, Kind.BANDITS);
            if (b == null) return;
            b.treasury += tribute;
            Book.get(level).setDirty();
        }
    }

    @Nullable
    static Threat threat(ServerLevel level, Vec3 at, UUID owner) {
        if (!RallyConfig.on(RallyConfig.BANDS)) return null;
        long now = level.getServer().overworld().getGameTime();
        Band best = null;
        for (Band b : Book.get(level).bands.values()) {
            if (!b.dimension.equals(Kit.dimension(level)) || !hostileTo(Book.get(level), b, owner, now) || Kit.flat(at, Vec3.atCenterOf(b.pos)) > 400.0D) continue;
            if (best == null || b.power > best.power) best = b;
        }
        if (best != null) return new Threat(best.name, 0.35F, 1.0D + best.power * 0.4D, best, at);
        return new Threat(Kit.text("bands.marauders").getString(), 0.10F, 1.5D + level.random.nextDouble() * 1.5D, null, at);
    }

    /** A guard that died where nobody was. */
    static void lost(ServerLevel level, UUID owner, CompoundTag guard) {
        if (!guard.hasUUID("UUID")) return;
        String name = Travel.name(guard, level.registryAccess());
        net.hfstack.rallyguard.event.GuardRosterCleanupHandler.forget(level, guard.getUUID("UUID"));
        if (!name.isEmpty()) Kit.tell(level.getServer(), owner, Kit.text("bands.fallen", name).withStyle(ChatFormatting.DARK_RED));
    }

    // ==== Bands come and grow ====

    static Culture culture(ServerLevel level, BlockPos p) {
        if (level.dimension() == net.minecraft.world.level.Level.NETHER) return Culture.ASH;
        if (level.dimension() == net.minecraft.world.level.Level.END) return Culture.VOID;
        Holder<Biome> b = level.getUncachedNoiseBiome(p.getX() >> 2, Math.max(level.getSeaLevel(), p.getY()) >> 2, p.getZ() >> 2);
        if (b.is(BiomeTags.IS_BEACH) || b.is(BiomeTags.IS_OCEAN) || b.is(Tags.Biomes.IS_MUSHROOM)) return Culture.SEA; // they live where the ships are
        if (b.is(Tags.Biomes.IS_SNOWY) || b.is(Tags.Biomes.IS_ICY)) return Culture.SNOW;
        if (b.is(Tags.Biomes.IS_DESERT) || b.is(BiomeTags.IS_BADLANDS)) return Culture.DESERT;
        if (b.is(BiomeTags.IS_FOREST) || b.is(BiomeTags.IS_TAIGA)) return Culture.FOREST;
        if (b.is(Tags.Biomes.IS_PLAINS)) return Culture.PLAINS;
        return Culture.WILD;
    }

    private static boolean sea(ServerLevel level, BlockPos p) {
        Holder<Biome> b = level.getUncachedNoiseBiome(p.getX() >> 2, level.getSeaLevel() >> 2, p.getZ() >> 2);
        return b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_RIVER) || b.is(BiomeTags.IS_BEACH);
    }

    /** Nobody camps nearer than this to where somebody lives, online or not. */
    static final double RESPECT = 200.0D;

    /** A new band between 250 and 550 blocks from {@code around}; null if there is only water there, or somebody's home. */
    @Nullable
    static Band found(ServerLevel level, Vec3 around, Kind kind) {
        BlockPos p = site(level, around, null, 250, 550);
        return p == null ? null : create(level, p, kind, culture(level, p));
    }

    /** Dry land between {@code min} and {@code max} blocks away, towards {@code dir} if there is one, away from everybody's home and from everybody. */
    @Nullable
    static BlockPos site(ServerLevel level, Vec3 around, @Nullable Vec3 dir, int min, int max) {
        for (int i = 0; i < 16; i++) {
            double a = dir == null ? level.random.nextDouble() * Math.PI * 2.0D : Math.atan2(dir.z, dir.x) + (level.random.nextDouble() - 0.5D) * (1.2D + i * 0.1D), d = min + level.random.nextInt(max - min);
            BlockPos p = BlockPos.containing(around.x + Math.cos(a) * d, level.getSeaLevel(), around.z + Math.sin(a) * d);
            if (!sea(level, p) && Kit.nearestPlayer(level, Vec3.atCenterOf(p)) > 120.0D && !lived(level, p, RESPECT)) return p;
        }
        return null;
    }

    /** Somebody's headquarters, bed or claimed chunks within {@code r} blocks. Nothing is loaded to know it. */
    static boolean lived(ServerLevel level, BlockPos p, double r) {
        String dim = Kit.dimension(level);
        Vec3 at = Vec3.atCenterOf(p);
        if (HqRegistry.get(level).all().stream().anyMatch(h -> h.dimension.equals(dim) && Kit.flat(at, Vec3.atCenterOf(h.pos)) < r)) return true;
        if (Book.get(level).homes.values().stream().anyMatch(h -> h.dimension.equals(dim) && Kit.flat(at, Vec3.atCenterOf(h.pos)) < r)) return true;
        if (!net.hfstack.rallyguard.compat.Claims.installed()) return false;
        for (int x = -(int) r; x <= r; x += 32) for (int z = -(int) r; z <= r; z += 32) if (net.hfstack.rallyguard.compat.Claims.of(level, p.offset(x, 0, z)) != null) return true;
        return false;
    }

    /** Where somebody wakes up, kept for when they are away. */
    static void remember(ServerLevel level, ServerPlayer p) {
        if (p.getRespawnPosition() == null) return;
        Town t = new Town(p.getRespawnDimension().location().toString(), p.getRespawnPosition().immutable());
        if (!t.equals(Book.get(level).homes.put(p.getUUID(), t))) Book.get(level).setDirty();
    }

    /** Room for one more in the world; when there isn't, one nobody ever heard of and far from everybody is forgotten. */
    static boolean room(ServerLevel level, Book book) {
        List<Band> own = book.bands.values().stream().filter(b -> b.parent == null).toList();
        if (own.size() < RallyConfig.i(RallyConfig.MAX_BANDS, 24)) return true;
        Band old = own.stream().filter(b -> !b.placed && b.known.isEmpty() && b.truce.isEmpty() && b.ally.isEmpty() && b.anger.isEmpty() && b.captives.isEmpty() && b.dimension.equals(Kit.dimension(level)) && towns(book, b).isEmpty()
                && Kit.nearestPlayer(level, Vec3.atCenterOf(b.pos)) > 1500.0D && !lived(level, b.pos, 1000.0D)).findFirst().orElse(null);
        if (old == null) return false;
        book.bands.remove(old.id);
        book.setDirty();
        return true;
    }

    static Band create(ServerLevel level, BlockPos p, Kind kind, Culture culture) {
        Band b = new Band();
        b.kind = kind;
        b.culture = culture;
        b.dimension = Kit.dimension(level);
        b.pos = p;
        b.power = level.random.nextInt(6) == 0 ? Forts.FROM + level.random.nextInt(4) : 4 + level.random.nextInt(4); // one in six is already a power in the land
        b.treasury = 3 + level.random.nextInt(8);
        String[] names = NAMES.get(culture);
        String base = names[level.random.nextInt(names.length)];
        b.name = base;
        for (int n = 2; Book.get(level).named(b.name) != null; n++) b.name = base + " " + n;
        Book.get(level).bands.put(b.id, b);
        Book.get(level).setDirty();
        return b;
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 17 || !RallyConfig.on(RallyConfig.BANDS)) return;
        Book book = Book.get(server.overworld());
        long day = server.overworld().getDayTime() / DAY;
        if (book.day != day) {
            if (book.day >= 0) morning(server, book, day);
            book.day = day;
            book.setDirty();
        }
        for (Band b : List.copyOf(book.bands.values())) {
            ServerLevel level = Kit.level(server, b.dimension);
            if (level != null) step(level, book, b);
        }
        for (Raid r : List.copyOf(RAIDS)) step(r);
        Scouts.step();
        if (server.getTickCount() % 400 == 17) for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            bell(p.serverLevel(), book, p.blockPosition());
            remember(p.serverLevel(), p);
        }
        if (server.getTickCount() % 100 == 57 && RallyConfig.on(RallyConfig.WORKS)) for (ServerLevel l : server.getAllLevels()) Walls.seek(l);
        if (server.getTickCount() % 200 == 17) for (ServerLevel l : server.getAllLevels()) mercenaries(l);
    }

    private static void morning(MinecraftServer server, Book book, long day) {
        if (day % 3 == 0) for (Band b : book.bands.values()) {
            if (b.parent == null && !b.placed && b.power < Math.min(TOP_POWER, MAX_POWER + 4 * towns(book, b).size())) b.power++;
        }
        for (Band b : book.bands.values()) if (b.parent != null) b.treasury = Math.min(PLUNDER, b.treasury + 2); // what the village gives them
        if (!server.getPlayerList().getPlayers().isEmpty()) politics(server, book);
        Diplomacy.morning(server, day);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) remember(p.serverLevel(), p);
        ServerLevel over = server.overworld();
        for (Band b : book.bands.values()) if (b.parent == null && !b.placed && b.dimension.equals(Kit.dimension(over)) && lived(over, b.pos, RESPECT * 0.75D)) { // somebody moved in next to where they were going to camp
            BlockPos q = site(over, Vec3.atCenterOf(b.pos), null, 250, 550);
            if (q != null) b.pos = q;
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) dawn(p.serverLevel(), book, p, day);
    }

    /** A player's morning: perhaps new neighbours, perhaps a raid. Whoever has no headquarters has neighbours too, from the third day on. */
    static void dawn(ServerLevel level, Book book, ServerPlayer p, long day) {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        Exposure.Base base = Exposure.base(level, p);
        if ((base == null || !base.hq()) && !Wilds.awake(day)) return;
        Vec3 home = base == null ? p.position() : Vec3.atCenterOf(base.pos());
        List<Kind> near = around(level, book, home, NEAR_PLAYER).stream().map(b -> b.kind).toList();
        if (near.size() < MAX_NEAR && level.random.nextFloat() < 0.5F && room(level, book)) found(level, home, next(near, level.random));
        if (base == null) return;
        Band b = raider(level, book, p.getUUID(), base, day);
        if (b == null || !Scouts.send(level, b, p.getUUID(), base.pos())) return;
        book.raided.put(p.getUUID(), day);
        book.setDirty();
        Exposure.Report r = Exposure.of(level, p.getUUID(), base, false);
        if (r != null) Kit.later(level.getServer(), 120, () -> Kit.tell(level.getServer(), p.getUUID(), Kit.text("risk.because", Exposure.because(r)).withStyle(ChatFormatting.GRAY)));
    }

    /** The bands of their own (no garrisons) around a place. */
    static List<Band> around(ServerLevel level, Book book, Vec3 at, double r) {
        return book.bands.values().stream().filter(b -> b.parent == null && b.dimension.equals(Kit.dimension(level)) && Kit.flat(at, Vec3.atCenterOf(b.pos)) < r).toList();
    }

    /** Who raids this base this morning, or null: how exposed it is decides ({@link Exposure}). */
    @Nullable
    static Band raider(ServerLevel level, Book book, UUID owner, Exposure.Base base, long day) {
        Long last = book.raided.putIfAbsent(owner, day); // a new base, and one that was just raided, is left alone for a couple of mornings
        if (last == null || day - last <= REST_DAYS || !level.isPositionEntityTicking(base.pos())) return null;
        Exposure.Report r = Exposure.of(level, owner, base, true);
        if (r == null || level.random.nextDouble() * 100.0D >= r.chance()) return null;
        long now = level.getServer().overworld().getGameTime();
        Vec3 home = Vec3.atCenterOf(base.pos());
        return around(level, book, home, NEAR_PLAYER).stream().filter(b -> b.kind != Kind.MILITIA && b.hostileTo(owner, now) && Diplomacy.dares(level, b, owner))
                .min(Comparator.comparingDouble(b -> Kit.flat(home, Vec3.atCenterOf(b.pos)))).orElse(null);
    }

    /** Enemies first, and one militia at most: a neighbourhood of three peaceful bands would never attack anybody. */
    static Kind next(List<Kind> near, RandomSource r) {
        if (!near.contains(Kind.BANDITS)) return Kind.BANDITS;
        if (near.contains(Kind.MILITIA)) return Kind.GUERRILLA;
        return near.contains(Kind.GUERRILLA) || r.nextBoolean() ? Kind.MILITIA : Kind.GUERRILLA;
    }

    // ==== Villages, and bands against bands ====

    /** Remembers the village bells players have been near; nothing is ever loaded to look for one. */
    private static void bell(ServerLevel level, Book book, BlockPos near) {
        level.getPoiManager().getInRange(t -> t.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.MEETING), near, 64, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY)
                .forEach(poi -> {
                    Town t = new Town(Kit.dimension(level), poi.getPos().immutable());
                    if (book.towns.stream().noneMatch(x -> x.dimension.equals(t.dimension) && x.pos.closerThan(t.pos, 96.0D))) {
                        book.towns.add(t);
                        book.setDirty();
                    }
                });
    }

    record Town(String dimension, BlockPos pos) {
    }

    /** One morning on the map: at most one village taken and one battle, always where nobody is looking. */
    static void politics(MinecraftServer server, Book book) {
        ServerLevel any = server.overworld();
        List<Band> free = new ArrayList<>(book.bands.values().stream().filter(b -> b.parent == null).toList());
        Collections.shuffle(free, new Random(any.random.nextLong()));
        for (Band b : free) {
            ServerLevel level = Kit.level(server, b.dimension);
            if (level == null || b.kind == Kind.MILITIA || b.power < TAKES_TOWN || towns(book, b).size() >= MAX_TOWNS || any.random.nextFloat() >= 0.35F) continue;
            Town t = book.towns.stream().filter(x -> x.dimension.equals(b.dimension) && x.pos.closerThan(b.pos, 900.0D) && open(level, book, x))
                    .min(Comparator.comparingDouble(x -> x.pos.distSqr(b.pos))).orElse(null);
            if (t == null) continue;
            garrison(level, book, b, t.pos);
            break;
        }
        for (Band a : free) {
            if (a.placed || any.random.nextFloat() >= 0.3F) continue;
            Band b = free.stream().filter(x -> !x.placed && x.dimension.equals(a.dimension) && rivals(book, a, x) && x.pos.closerThan(a.pos, 900.0D))
                    .min(Comparator.comparingDouble(x -> x.pos.distSqr(a.pos))).orElse(null);
            if (b == null) continue;
            boolean won = a.power * (0.5D + any.random.nextDouble()) >= b.power * (0.5D + any.random.nextDouble());
            battle(any, book, won ? a : b, won ? b : a);
            break;
        }
    }

    /** No garrison there yet, nobody near, and no player's headquarters: whoever lives in a village isn't robbed on the map. */
    private static boolean open(ServerLevel level, Book book, Town t) {
        if (book.bands.values().stream().anyMatch(b -> b.parent != null && b.dimension.equals(t.dimension) && b.pos.closerThan(t.pos, 96.0D))) return false;
        if (Kit.nearestPlayer(level, Vec3.atCenterOf(t.pos)) < 128.0D) return false;
        return HqRegistry.get(level).all().stream().noneMatch(h -> h.dimension.equals(t.dimension) && h.pos.closerThan(t.pos, 128.0D));
    }

    static Band garrison(ServerLevel level, Book book, Band b, BlockPos bell) {
        Band g = new Band();
        g.parent = b.id;
        g.kind = b.kind;
        g.culture = culture(level, bell);
        g.dimension = b.dimension;
        double a = level.random.nextDouble() * Math.PI * 2.0D;
        g.pos = bell.offset((int) Math.round(Math.cos(a) * 22.0D), 0, (int) Math.round(Math.sin(a) * 22.0D)); // at the edge, not on somebody's house
        g.power = 4 + level.random.nextInt(3);
        g.treasury = 4;
        g.name = b.name + " II";
        for (int n = 3; book.named(g.name) != null; n++) g.name = b.name + " " + "I".repeat(Math.min(n, 9));
        g.known.addAll(b.known);
        book.bands.put(g.id, g);
        book.setDirty();
        say(level.getServer(), b, Kit.text("bands.took_village", b.name).withStyle(ChatFormatting.GOLD));
        Chronicle.add(level, "village_taken", b.name, "");
        return g;
    }

    static void battle(ServerLevel level, Book book, Band won, Band lost) {
        won.power = Math.max(4, won.power - 1);
        lost.power -= 3;
        int spoils = lost.treasury / 2;
        lost.treasury -= spoils;
        won.treasury += spoils;
        Chronicle.add(level, "band_battle", won.name, lost.name);
        if (lost.power < 3) {
            for (Band g : towns(book, lost)) if (!g.placed) {
                g.parent = won.id;
                g.kind = won.kind;
            } else g.parent = null; // cut off, on its own
            won.treasury += lost.treasury;
            won.captives.addAll(lost.captives); // nobody's villager is lost with the band that took it
            book.bands.remove(lost.id);
            say(level.getServer(), lost, Kit.text("bands.wiped_out", won.name, lost.name).withStyle(ChatFormatting.GOLD));
        }
        book.setDirty();
    }

    /** To the players who know them. */
    private static void say(MinecraftServer server, Band b, Component line) {
        for (UUID id : b.known) Kit.tell(server, id, line);
    }

    // ==== The camp ====

    static void step(ServerLevel level, Book book, Band b) {
        Vec3 at = Vec3.atCenterOf(b.pos);
        if (!level.isPositionEntityTicking(b.pos)) return;
        for (ServerPlayer p : level.players()) {
            if (Kit.flat(p.position(), at) > KNOWN || p.isSpectator() || !b.known.add(p.getUUID())) continue;
            book.setDirty();
            p.sendSystemMessage(Kit.text("bands.found." + b.kind.name().toLowerCase(Locale.ROOT), b.name).withStyle(b.kind == Kind.MILITIA ? ChatFormatting.GREEN : ChatFormatting.RED));
            if (b.parent != null) p.sendSystemMessage(Kit.text("bands.holds_village").withStyle(ChatFormatting.GOLD));
        }
        if (!b.placed) {
            if (Kit.nearestPlayer(level, at) <= SHOW && !place(level, book, b) && level.dimension() != net.minecraft.world.level.Level.OVERWORLD) b.pos = b.pos.offset(level.random.nextInt(41) - 20, 0, level.random.nextInt(41) - 20); // lava, or nothing at all: a bit further
            return;
        }
        if (!b.captives.isEmpty()) {
            if (b.captives.removeIf(t -> Captives.cage(level, b.pos, t, b.id))) book.setDirty();
        }
        if (b.treasury > 0) {
            SealedTributeBlock.spill(level, b.pos.offset(2, 0, 2), b.treasury);
            b.treasury = 0;
            book.setDirty();
        }
        Watch.step(level, b);
    }

    /** Guards see enemy guards by themselves; a hostile player has to be pointed out. */
    static void engage(ServerLevel level, Band b, Guard g, double reach) {
        if (g.getTarget() != null) return;
        long now = level.getServer().overworld().getGameTime();
        ServerPlayer best = null;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative() || !p.isAlive() || !hostileTo(Book.get(level), b, p.getUUID(), now) || g.distanceTo(p) > reach || !g.hasLineOfSight(p)) continue;
            if (best == null || g.distanceToSqr(p) < g.distanceToSqr(best)) best = p;
        }
        if (best != null) CommandTargeting.issue(g, best);
        else if (b.kind != Kind.MILITIA) {
            LivingEntity mule = Caravans.prey(level, g, reach, owner -> hostileTo(Book.get(level), b, owner, now)); // a caravan passing by their camp
            if (mule != null) CommandTargeting.issue(g, mule);
        }
    }

    static boolean place(ServerLevel level, Book book, Band b) {
        BlockPos c = null;
        boolean strong = b.parent == null && b.power >= Forts.FROM && !level.dimensionType().hasCeiling();
        for (int i = strong ? -40 : 0; i < 24 && c == null; i++) {
            int wide = i < 0 ? b.culture == Culture.VOID ? 81 : 49 : 33;
            BlockPos q = Kit.ground(level, b.pos.getX() + (i == 0 ? 0 : level.random.nextInt(wide) - wide / 2), b.pos.getZ() + (i == 0 ? 0 : level.random.nextInt(wide) - wide / 2));
            if (q == null || !level.isPositionEntityTicking(q)) continue;
            if (i < 0 && Forts.fits(level, q) == Integer.MIN_VALUE) continue; // walls first
            if (i < 20 && !Kit.field(level, q)) continue; // somebody's roof or a slope only when there is nothing better
            c = q;
        }
        if (c == null) return false;
        b.pos = c;
        b.placed = true;
        if (b.parent == null && b.power >= Chiefs.CELLAR) Chiefs.cellar(level, b, c);
        List<BlockPos> walls = b.parent == null && b.power >= Forts.FROM && !level.dimensionType().hasCeiling() ? Forts.build(level, b.culture, c) : null; // the strong live behind stone
        BlockPos watch = Camps.build(level, b.culture, c, walls == null ? b.power : 7);
        BlockPos box = Kit.ground(level, c.getX() + 3, c.getZ() + (walls == null ? -2 : 3)); // in the yard, not on the hall's roof
        if (box != null && Camps.put(level, box, Blocks.BARREL.defaultBlockState()) && level.getBlockEntity(box) instanceof Container chest) {
            RandomSource r = level.random;
            chest.setItem(4, new ItemStack(Items.BREAD, 4 + r.nextInt(12)));
            chest.setItem(11, new ItemStack(Items.ARROW, 8 + r.nextInt(24)));
            chest.setItem(14, new ItemStack(Items.EMERALD, 2 + b.power / 2));
            int n = Math.min(b.treasury, 21);
            for (int i = 0; n > 0; i++) {
                int k = Math.min(7, n);
                chest.setItem(18 + i, new ItemStack(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get(), k));
                n -= k;
                b.treasury -= k;
            }
            chest.setChanged();
        }
        if (b.kind != Kind.MILITIA && b.parent == null && b.captives.isEmpty() && level.random.nextFloat() < 0.4F) Captives.cage(level, c, null, b.id);
        b.posts.clear();
        if (walls != null) b.posts.addAll(walls);
        else if (watch != null) b.posts.add(watch);
        for (int i = 0; i < b.power; i++) {
            double a = Math.PI * 2.0D * i / b.power;
            BlockPos q = Kit.ground(level, c.getX() + Math.cos(a) * 4.5D, c.getZ() + Math.sin(a) * 4.5D);
            if (i == b.power - 1 && watch != null) q = watch; // the lookout
            if (walls != null && i > 0 && i <= walls.size() + 1) q = walls.get((i - 1) % walls.size());
            if (walls != null && i > walls.size() + 1) q = Kit.ground(level, c.getX() - 7 + (i * 5) % 15, c.getZ() + 2 + (i * 3) % 7); // in the yard, not on the roof
            if (walls != null && i == 0) q = c.offset(0, 0, -8); // the chief, by the high seat
            Guard g = soldier(level, b, q == null ? c.above() : q, i == 0 ? 3 : level.random.nextInt(2) + seasoned(b.culture), i, false);
            if (g == null) continue;
            b.members.add(g.getUUID());
            if (i == 0 && b.parent == null) Chiefs.crown(level, b, g);
        }
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) Beyond.defend(level, b, c);

        book.setDirty();
        return true;
    }

    /** Those of the Nether are harder than anybody up here, and those of the End, than anybody. */
    static int seasoned(Culture c) {
        return c == Culture.VOID ? 2 : c == Culture.ASH ? 1 : 0;
    }

    @Nullable
    static Guard sailor(ServerLevel level, Band b, BlockPos at, int i) {
        return soldier(level, b, at, level.random.nextInt(2) + seasoned(b.culture), i, false);
    }

    @Nullable
    static Guard soldier(ServerLevel level, Band b, BlockPos at, int rank, int i, boolean raider) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
        if (g == null) return null;
        g.setOwnerId(b.id);
        g.setPersistenceRequired();
        g.setCustomName(Component.literal(b.name));
        if (raider) g.getPersistentData().putUUID(RAIDER, b.id);
        if (rank > 0) Veterancy.addXp(level, g, Veterancy.xpFor(rank));
        StanceRegistry.get(level).setStance(g.getUUID(), b.kind == Kind.MILITIA ? Stance.DEFENSIVE : Stance.AGGRESSIVE);
        GuardModes.postHere(g);
        if (Kin.rides(b, i) && at.getY() <= b.pos.getY() + 3) { // nobody rides on top of a wall
            Mob m = Kin.mount(level, b.culture, at, i);
            if (m != null) g.startRiding(m, true);
        }
        // Guard Villagers dresses a new guard a moment after it appears: the band's kit goes on afterwards.
        Kit.later(level.getServer(), 12, () -> {
            Kin.dress(g, b, i, raider);
            if (rank >= 2 && !g.getMainHandItem().isEmpty()) Veterancy.edit(level, g.getUUID()).weaponXp.merge(net.hfstack.rallyguard.veterancy.WeaponMastery.archetype(g.getMainHandItem()), 800.0D, Math::max);
        });
        return g;
    }

    // ==== Raids ====

    static boolean raid(ServerLevel level, Band b, UUID target, BlockPos goal) {
        return raid(level, b, target, goal, 0);
    }

    /** {@code more}: people than usual; with three or more, a captain of their own leads them. */
    static boolean raid(ServerLevel level, Band b, UUID target, BlockPos goal, int more) {
        return raid(level, b, target, goal, more, null);
    }

    static boolean raided(UUID target) {
        return RAIDS.stream().anyMatch(r -> r.target.equals(target));
    }

    /** {@code side}: where their scout told them to come from; null, from the side of their camp. */
    static boolean raid(ServerLevel level, Band b, UUID target, BlockPos goal, int more, @Nullable Vec3 side) {
        if (!level.isPositionEntityTicking(goal) || raided(target)) return false;
        BlockPos from = null;
        Vec3 dir = side != null ? side : Vec3.atCenterOf(b.pos).subtract(Vec3.atCenterOf(goal)).multiply(1, 0, 1).normalize();
        for (int i = 0; i < 16 && from == null; i++) { // from their camp's side, in loaded ground
            double a = Math.toRadians((i % 2 == 0 ? 1 : -1) * 15.0D * ((i + 1) / 2)), d = 52.0D - i;
            Vec3 v = dir.yRot((float) a).scale(d);
            BlockPos q = BlockPos.containing(goal.getX() + v.x, goal.getY(), goal.getZ() + v.z);
            if (level.isPositionEntityTicking(q)) from = Kit.ground(level, q.getX(), q.getZ());
        }
        if (from == null) return false;
        Raid r = new Raid();
        r.band = b;
        r.target = target;
        r.level = level;
        r.goal = goal;
        r.until = level.getGameTime() + RAID_TICKS;
        // as many as they think it takes: one more than the guards they have seen there
        int seen = level.getEntitiesOfClass(Guard.class, new net.minecraft.world.phys.AABB(goal).inflate(48.0D), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, target)).size();
        int men = Math.min(3 + b.power / 4, Math.max(2, seen + 1)) + more;
        for (int i = 0; i < men; i++) {
            BlockPos q = Kit.ground(level, from.getX() + (i % 3) * 2, from.getZ() + (i / 3) * 2);
            Guard g = soldier(level, b, q == null ? from : q, i == 0 && more >= 3 ? 3 : level.random.nextInt(2) + (more > 0 ? 1 : 0) + seasoned(b.culture), i, true);
            if (g != null) r.men.add(g.getUUID());
        }
        if (r.men.isEmpty()) return false;
        r.came = r.men.size();
        r.from = from;
        r.way = net.hfstack.rallyguard.force.Lessons.choose(level, tribe(b.culture), target.toString(), 3);
        if (r.way == 1 && r.men.size() >= 4) { // half of them from the other side
            Vec3 over = Vec3.atCenterOf(goal).add(Vec3.atCenterOf(goal).subtract(Vec3.atCenterOf(from)).multiply(1, 0, 1).yRot((level.random.nextBoolean() ? 1.0F : -1.0F) * 0.9F).scale(0.9D));
            BlockPos q = level.isPositionEntityTicking(BlockPos.containing(over)) ? Kit.ground(level, over.x, over.z) : null;
            int i = 0;
            if (q != null) for (UUID id : r.men) if (i++ % 2 == 1 && level.getEntity(id) instanceof Guard g) {
                Entity m = g.getVehicle() == null ? g : g.getVehicle();
                m.teleportTo(q.getX() + 0.5D + i % 3, q.getY(), q.getZ() + 0.5D + i / 3);
                GuardModes.postHere(g);
            }
        } else if (r.way == 2) for (UUID id : r.men) if (level.getEntity(id) instanceof Guard g) g.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, 500, 0, true, false)); // nobody sees them come
        RAIDS.add(r);
        Component where = Kit.heading(Vec3.atCenterOf(goal), Vec3.atCenterOf(from));
        Kit.later(level.getServer(), 60, () -> Kit.tell(level.getServer(), target, Kit.text("bands.raid", b.name, men, where).withStyle(ChatFormatting.RED)));
        Chronicle.add(level, "raid", b.name, Chronicle.playerName(level.getServer(), target));
        help(r, from);
        return true;
    }

    /** What a people learns, all its bands know. */
    private static UUID tribe(Culture c) {
        return UUID.nameUUIDFromBytes(("rallyguard:tribe:" + c.name()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** An allied militia sends people to the other side of the headquarters. */
    private static void help(Raid r, BlockPos from) {
        Book book = Book.get(r.level);
        long now = r.level.getServer().overworld().getGameTime();
        Band m = book.bands.values().stream().filter(b -> b.ally.getOrDefault(r.target, 0L) > now && b.dimension.equals(Kit.dimension(r.level)) && rivals(book, b, r.band))
                .min(Comparator.comparingDouble(b -> b.pos.distSqr(r.goal))).orElse(null);
        if (m == null) return;
        Vec3 away = Vec3.atCenterOf(r.goal).subtract(Vec3.atCenterOf(from)).multiply(1, 0, 1).normalize().scale(16.0D);
        BlockPos at = Kit.ground(r.level, r.goal.getX() + away.x, r.goal.getZ() + away.z);
        for (int i = 0; i < HELP; i++) {
            BlockPos q = at == null ? null : Kit.ground(r.level, at.getX() + (i % 2) * 2, at.getZ() + (i / 2) * 2);
            Guard g = soldier(r.level, m, q == null ? r.goal.above() : q, 1, i + 2, true);
            if (g == null) continue;
            r.help.add(g.getUUID());
            StanceRegistry.get(r.level).setStance(g.getUUID(), Stance.AGGRESSIVE);
            GuardModes.postAndMove(g, Vec3.atBottomCenterOf(r.goal), 1.1D);
        }
        Kit.later(r.level.getServer(), 80, () -> Kit.tell(r.level.getServer(), r.target, Kit.text("bands.help", m.name, r.help.size()).withStyle(ChatFormatting.GREEN)));
    }

    /** At the banner with nobody left to stop them: they take the Tribute lying around it and go. It ends in their camp. */
    private static boolean sack(Raid r) {
        Vec3 goal = Vec3.atCenterOf(r.goal);
        boolean there = false;
        for (UUID id : r.men) {
            if (!(r.level.getEntity(id) instanceof Guard g)) continue;
            if (g.getTarget() != null) return false;
            there |= Kit.flat(g.position(), goal) < 6.0D;
        }
        if (!there || !r.level.getEntitiesOfClass(Guard.class, new net.minecraft.world.phys.AABB(r.goal).inflate(24.0D, 10.0D, 24.0D),
                g -> g.isAlive() && (GuardOwnership.isOwnedBy(g, r.target) || r.help.contains(g.getUUID()))).isEmpty()) return false;
        int took = 0;
        for (BlockPos q : BlockPos.betweenClosed(r.goal.offset(-5, -3, -5), r.goal.offset(5, 4, 5))) {
            if (!(r.level.getBlockEntity(q) instanceof Container c)) continue;
            for (int i = 0; i < c.getContainerSize() && took < PLUNDER; i++) {
                if (c.getItem(i).is(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get())) took += c.removeItem(i, PLUNDER - took).getCount();
            }
            c.setChanged();
        }
        CompoundTag taken = took == 0 && r.level.random.nextFloat() < 0.5F ? Captives.take(r.level, r.goal, r.band.id) : null;
        if (taken != null) {
            r.band.captives.add(taken);
            String who = Captives.name(r.level, taken);
            Kit.tell(r.level.getServer(), r.target, Kit.text("captive.taken", r.band.name, who).withStyle(ChatFormatting.RED));
            Chronicle.add(r.level, "band_kidnap", r.band.name, who);
        }
        r.band.treasury += took;
        net.hfstack.rallyguard.force.Lessons.result(r.level, tribe(r.band.culture), r.target.toString(), r.way, true);
        Growth.setback(r.level, r.goal);
        past(r, 1);
        r.band.known.add(r.target); // now they know whom to look for
        Book.get(r.level).setDirty();
        Kit.tell(r.level.getServer(), r.target, (took > 0 ? Kit.text("bands.sacked_base", r.band.name, took) : Kit.text("bands.sacked_nothing", r.band.name)).withStyle(ChatFormatting.RED));
        RAIDS.remove(r);
        dismiss(r);
        return true;
    }

    /** How it went for whoever came: 0 beaten, 1 they took what they wanted. */
    private static void past(Raid r, int how) {
        Book.get(r.level).record.computeIfAbsent(r.target, k -> new int[2])[how]++;
        Book.get(r.level).setDirty();
    }

    private static final int PLUNDER = 21;

    static String why(Guard g) {
        return "{" + net.hfstack.rallyguard.morale.Morale.state(g) + " " + (g.level() instanceof ServerLevel l ? StanceRegistry.get(l).stanceOf(g.getUUID()) : "")
                + (net.hfstack.rallyguard.combat.GuardPack.isOutOfAmmo(g) ? " seco" : "") + (net.hfstack.rallyguard.tactics.Tactics.isRetreating(g) ? " retira" : "")
                + " " + g.getMainHandItem().getItem() + "}";
    }

    static String raidState() {
        StringBuilder s = new StringBuilder();
        for (Raid r : RAIDS) for (UUID id : r.men) if (r.level.getEntity(id) instanceof Guard g) {
            s.append(Math.round(Kit.flat(g.position(), Vec3.atCenterOf(r.goal)))).append('/').append(Math.round(g.getHealth())).append(g.getTarget() == null ? "-" : "*").append(why(g)).append('@').append(g.blockPosition().toShortString())
                    .append(g.getTarget() == null ? "" : " -> " + g.getTarget().getType().toShortString() + " " + g.getTarget().blockPosition().toShortString() + " a " + Math.round(g.distanceTo(g.getTarget())) + (g.getNavigation().isDone() ? " quieto" : " anda")).append(' ');
        }
        return s.toString();
    }

    static String helpState() {
        StringBuilder s = new StringBuilder();
        for (Raid r : RAIDS) for (UUID id : r.help) if (r.level.getEntity(id) instanceof Guard g) {
            s.append(g.blockPosition().toShortString()).append('/').append(Math.round(g.getHealth())).append(g.getTarget() == null ? "-" : "*").append(why(g)).append(' ');
        }
        return s.toString();
    }

    /** Self-test: those who came for this player. */
    static List<Guard> raiders(UUID target) {
        return RAIDS.stream().filter(r -> r.target.equals(target)).flatMap(r -> r.men.stream().map(r.level::getEntity)).filter(e -> e instanceof Guard g && g.isAlive()).map(e -> (Guard) e).toList();
    }

    static int helpers() {
        return RAIDS.stream().mapToInt(r -> r.help.size()).sum();
    }

    static int raidsLeft() {
        return RAIDS.size();
    }

    private static void step(Raid r) {
        r.men.removeIf(id -> !(r.level.getEntity(id) instanceof Guard g) || !g.isAlive());
        if (!r.men.isEmpty() && r.men.stream().allMatch(id -> r.level.getEntity(id) instanceof Guard g && net.hfstack.rallyguard.morale.Morale.state(g).broken())) {
            for (UUID id : r.men) if (r.level.getEntity(id) instanceof Guard g) leave(g); // they have had enough
            r.men.clear();
        }
        boolean online = r.level.getServer().getPlayerList().getPlayer(r.target) != null || net.hfstack.rallyguard.friends.WarRegistry.TEST_ONLINE.contains(r.target);
        if (r.men.isEmpty() || !online || r.level.getGameTime() > r.until || !r.level.isPositionEntityTicking(r.goal)) {
            end(r);
            return;
        }
        if (r.flee > 0L) {
            fleeing(r);
            return;
        }
        if (sack(r)) return;
        if (r.came >= 4 && r.men.size() * 5 <= r.came * 2) { // three in five have fallen: the rest run
            r.flee = r.level.getGameTime();
            Kit.tell(r.level.getServer(), r.target, Kit.text("bands.raid_flee", r.band.name).withStyle(ChatFormatting.GREEN));
            fleeing(r);
            return;
        }
        for (UUID id : r.help) { // they came to fight, not to wait for the first blow
            if (!(r.level.getEntity(id) instanceof Guard g) || !g.isAlive() || g.getTarget() != null) continue;
            r.men.stream().map(r.level::getEntity).filter(e -> e instanceof Guard m && m.isAlive() && g.distanceTo(m) < 24.0F && g.hasLineOfSight(m))
                    .map(e -> (Guard) e).min(Comparator.comparingDouble(g::distanceToSqr)).ifPresent(m -> CommandTargeting.issue(g, m));
        }
        for (UUID id : r.men) {
            if (!(r.level.getEntity(id) instanceof Guard g)) continue;
            engage(r.level, r.band, g, 20.0D);
            // They came for the headquarters: no trading shots from 45 blocks away for the whole morning.
            if (g.getTarget() != null && g.distanceTo(g.getTarget()) > 22.0D && Kit.flat(g.position(), Vec3.atCenterOf(r.goal)) > 12.0D) CommandTargeting.disengage(g);
            if (g.getTarget() == null && Kit.flat(g.position(), Vec3.atCenterOf(r.goal)) > 6.0D && (g.tickCount / 20) % 3 == 0) {
                Vec3 to = Vec3.atBottomCenterOf(r.goal), way = to.subtract(g.position()).multiply(1, 0, 1);
                Vec3 next = way.length() > 20.0D ? g.position().add(way.normalize().scale(20.0D)) : to;
                BlockPos f = Kit.ground(r.level, next.x, next.z);
                GuardModes.postAndMove(g, f == null ? to : Vec3.atBottomCenterOf(f), 1.0D);
            }
        }
    }

    /** Back where they came from; once out of reach, or after a quarter of a minute, they are gone. */
    private static void fleeing(Raid r) {
        boolean done = r.level.getGameTime() - r.flee > 300L;
        for (UUID id : List.copyOf(r.men)) {
            if (!(r.level.getEntity(id) instanceof Guard g)) continue;
            CommandTargeting.disengage(g);
            if (done || Kit.flat(g.position(), Vec3.atCenterOf(r.from)) < 5.0D) {
                leave(g);
                r.men.remove(id);
            } else if (r.level.getGameTime() == r.flee || g.getNavigation().isDone()) {
                StanceRegistry.get(r.level).setStance(id, Stance.PASSIVE);
                GuardModes.postAndMove(g, Vec3.atBottomCenterOf(r.from), 1.25D);
            }
        }
        if (r.men.isEmpty()) end(r);
    }

    private static void dismiss(Raid r) {
        for (UUID id : r.men) if (r.level.getEntity(id) instanceof Guard g) leave(g);
        for (UUID id : r.help) if (r.level.getEntity(id) instanceof Guard g) leave(g);
    }

    private static void end(Raid r) {
        RAIDS.remove(r);
        for (UUID id : r.help) if (r.level.getEntity(id) instanceof Guard g) leave(g);
        net.hfstack.rallyguard.force.Lessons.result(r.level, tribe(r.band.culture), r.target.toString(), r.way, false);
        if (r.men.isEmpty()) {
            Kit.tell(r.level.getServer(), r.target, Kit.text("bands.raid_beaten", r.band.name).withStyle(ChatFormatting.GREEN));
            r.band.power = Math.max(3, r.band.power - 1);
            past(r, 0);
            Book.get(r.level).setDirty();
        } else for (UUID id : r.men) if (r.level.getEntity(id) instanceof Guard g) leave(g);
    }

    static void leave(Guard g) {
        Entity mount = g.getVehicle();
        g.stopRiding();
        if (mount != null && mount.getPersistentData().getBoolean("rallyguard:bandMount")) mount.discard();
        if (g.level() instanceof ServerLevel level) net.hfstack.rallyguard.event.GuardRosterCleanupHandler.forget(level, g.getUUID());
        g.discard();
    }

    /** A raider left in a chunk by a raid that is over. */
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.loadedFromDisk() || !(event.getEntity() instanceof Guard g) || !g.getPersistentData().hasUUID(RAIDER)) return;
        if (RAIDS.stream().noneMatch(r -> r.men.contains(g.getUUID()) || r.help.contains(g.getUUID())) && !Scouts.has(g.getUUID()) && !Wilds.has(g.getUUID())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Raid r : List.copyOf(RAIDS)) dismiss(r);
        RAIDS.clear();
        Scouts.clear();
        Wilds.clear();
        Exposure.clear();
        Watch.clear();
    }

    /** Somebody of theirs was sent home unharmed. */
    static void thank(ServerLevel level, Band b, UUID player) {
        long now = level.getServer().overworld().getGameTime();
        Band r = root(Book.get(level), b);
        if (r.kind == Kind.MILITIA) r.anger.remove(player);
        Diplomacy.change(level, player, r.culture, 6);
        if (r.kind != Kind.MILITIA) r.truce.merge(player, now + 2 * DAY, (x, y) -> Math.max(x, now) + 2 * DAY);
        Book.get(level).setDirty();
    }

    // ==== Blood (the chief's own death: Chiefs) ====

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Guard g) || !(g.level() instanceof ServerLevel level)) return;
        Entity by = event.getSource().getEntity();
        fallen(level, g, by instanceof Player p ? p.getUUID() : by instanceof Guard k ? GuardOwnership.getOwner(k) : null, by);
    }

    /** One of a band's is no longer with it: dead, or taken. */
    static void fallen(ServerLevel level, Guard g, @Nullable UUID killer, @Nullable Entity by) {
        Band b = byId(level, GuardOwnership.getOwner(g));
        if (b == null) return;
        if (b.kind == Kind.MILITIA && killer != null && byId(level, killer) == null) b.anger.put(killer, level.getServer().overworld().getGameTime() + ANGER);
        Book book = Book.get(level);
        book.setDirty();
        if (killer != null) Diplomacy.killed(level, b, killer, Chiefs.is(g), g.getName().getString());
        if (!b.members.remove(g.getUUID()) || !b.members.isEmpty() || !b.placed) return;
        book.bands.remove(b.id);
        Captives.freeAll(level, b.pos, b.id);
        for (Band g2 : towns(book, b)) g2.parent = null; // each garrison is on its own now
        Band foe = killer == null ? null : book.bands.get(killer);
        String who = killer == null ? "?" : foe != null ? foe.name : Chronicle.playerName(level.getServer(), killer);
        if (b.id.equals(b.parent)) { // a crew at sea
            level.getServer().getPlayerList().broadcastSystemMessage(Kit.text("pirates.over", b.name, who).withStyle(ChatFormatting.GOLD), false);
            Chronicle.add(level, "pirates", who, b.name);
            return;
        }
        if (b.parent != null) {
            level.getServer().getPlayerList().broadcastSystemMessage(Kit.text("bands.village_free", b.name, who).withStyle(ChatFormatting.GOLD), false);
            Chronicle.add(level, "village_free", who, b.name);
            if (by instanceof Guard k && foe == null) Chronicle.deed(level, k, "camp");
            return;
        }
        level.getServer().getPlayerList().broadcastSystemMessage(Kit.text("bands.over", b.name, who).withStyle(ChatFormatting.GOLD), false);
        Chronicle.add(level, "band_over", b.name, who);
        if (by instanceof Guard k && foe == null) Chronicle.deed(level, k, "camp");
    }

    // ==== Dealing with them ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("faccion")
                // operators: a band 40 blocks ahead, or a raid now, to see them without waiting for days
                .then(Commands.literal("aparecer").requires(s -> s.hasPermission(2)).then(Commands.argument("tipo", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("bandidos", "guerrilla", "milicia", "fortaleza", "piratas", "ceniza", "vacio"), b)).executes(Bands::appear)))
                .then(Commands.literal("asalto").requires(s -> s.hasPermission(2)).executes(Bands::raidNow))
                .then(Commands.literal("lista").executes(Bands::list))
                .then(Commands.literal("riesgo").executes(c -> {
                    c.getSource().getPlayerOrException().sendSystemMessage(Exposure.line(c.getSource().getPlayerOrException()));
                    return 1;
                }))
                .then(Commands.literal("tregua").then(Commands.argument("nombre", StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.suggest(names(c), b))
                        .executes(c -> deal(c, Bands::truce))))
                .then(Commands.literal("contratar").then(Commands.argument("nombre", StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.suggest(names(c), b))
                        .executes(c -> deal(c, Bands::contract))))
                .then(Commands.literal("aliar").then(Commands.argument("nombre", StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.suggest(names(c), b))
                        .executes(c -> deal(c, Bands::alliance))))
                .then(Commands.literal("ocupar").requires(s -> s.hasPermission(2)).executes(Bands::occupyNow)));
    }

    private static int appear(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Kind kind = switch (StringArgumentType.getString(c, "tipo")) {
            case "guerrilla" -> Kind.GUERRILLA;
            case "milicia" -> Kind.MILITIA;
            default -> Kind.BANDITS;
        };
        if (StringArgumentType.getString(c, "tipo").equals("piratas")) return Pirates.appear(p.serverLevel(), p.position(), 45.0D, 5) == null ? Kit.fail(p, "craft.no_water") : 1;
        BlockPos at = BlockPos.containing(p.position().add(p.getViewVector(1.0F).multiply(1, 0, 1).normalize().scale(40.0D)));
        String which = StringArgumentType.getString(c, "tipo");
        if (which.equals("ceniza") || which.equals("vacio")) { // wherever one is, to see them
            Band x = create(p.serverLevel(), at, Kind.GUERRILLA, which.equals("ceniza") ? Culture.ASH : Culture.VOID);
            x.power = which.equals("ceniza") ? 10 : 17;
            learn(p.serverLevel(), x, p.getUUID());
            return Kit.ok(p, "bands.appears", x.name);
        }
        Band b = create(p.serverLevel(), at, kind, culture(p.serverLevel(), at));
        b.power = StringArgumentType.getString(c, "tipo").equals("fortaleza") ? Forts.FROM + 2 : Math.min(b.power, Forts.FROM - 1);
        learn(p.serverLevel(), b, p.getUUID());
        return Kit.ok(p, "bands.appears", b.name);
    }

    private static int raidNow(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos goal = HqRegistry.get(level).ownedBy(p.getUUID()).stream().filter(h -> h.dimension.equals(Kit.dimension(level))).map(h -> h.pos)
                .min(Comparator.comparingDouble(h -> h.distSqr(p.blockPosition()))).orElse(p.blockPosition());
        Band b = Book.get(level).bands.values().stream().filter(x -> x.parent == null && x.kind != Kind.MILITIA && x.dimension.equals(Kit.dimension(level)) && x.hostileTo(p.getUUID(), level.getServer().overworld().getGameTime()))
                .min(Comparator.comparingDouble(x -> x.pos.distSqr(goal))).orElseGet(() -> found(level, Vec3.atCenterOf(goal), Kind.BANDITS));
        return b != null && raid(level, b, p.getUUID(), goal) ? 1 : Kit.fail(p, "bands.no_raid");
    }

    static List<String> names(CommandContext<CommandSourceStack> c) {
        ServerPlayer p = c.getSource().getPlayer();
        return p == null ? List.of() : Book.get(p.serverLevel()).bands.values().stream().filter(b -> b.parent == null && b.known.contains(p.getUUID())).map(b -> b.name).toList();
    }

    private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        long now = p.server.overworld().getGameTime();
        int n = 0;
        for (Band b : Book.get(p.serverLevel()).bands.values()) {
            if (!b.known.contains(p.getUUID())) continue;
            n++;
            boolean hostile = hostileTo(Book.get(p.serverLevel()), b, p.getUUID(), now);
            Vec3 at = Vec3.atCenterOf(b.pos);
            var line = Kit.text("bands.line", b.name, Kit.text("bands.kind." + b.kind.name().toLowerCase(Locale.ROOT)), Kit.text("bands.culture." + b.culture.name().toLowerCase(Locale.ROOT)),
                    b.placed ? b.members.size() : b.power, Math.round(Kit.flat(p.position(), at)), Kit.heading(p.position(), at)).withStyle(hostile ? ChatFormatting.RED : ChatFormatting.GREEN);
            if (b.parent != null) {
                p.sendSystemMessage(line.append(" ").append(Kit.text("bands.holds_village").withStyle(ChatFormatting.GOLD)));
                continue;
            }
            int held = towns(Book.get(p.serverLevel()), b).size();
            if (held > 0) line.append(" ").append(Kit.text("bands.villages", held).withStyle(ChatFormatting.GOLD));
            if (hostile) line.append(" ").append(Kit.button(Kit.text("bands.b.truce", Diplomacy.price(p.serverLevel(), p.getUUID(), b.culture, cost(b))), "/faccion tregua " + b.name, false));
            else if (b.kind == Kind.MILITIA) line.append(" ").append(Kit.button(Kit.text("bands.b.hire", CONTRACT), "/faccion contratar " + b.name, false)).append(" ")
                    .append(b.ally.getOrDefault(p.getUUID(), 0L) > now ? Kit.text("bands.is_ally").withStyle(ChatFormatting.AQUA) : Kit.button(Kit.text("bands.b.ally", ALLY), "/faccion aliar " + b.name, false));
            p.sendSystemMessage(line);
        }
        return n == 0 ? Kit.fail(p, "bands.none") : n;
    }

    static int cost(Band b) {
        return 3 + b.power;
    }

    private interface Deal {
        int run(ServerPlayer p, Markets.Market m, Band b);
    }

    private static int deal(CommandContext<CommandSourceStack> c, Deal what) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Band b = Book.get(p.serverLevel()).named(StringArgumentType.getString(c, "nombre"));
        if (!RallyConfig.on(RallyConfig.BANDS)) return Kit.fail(p, "off");
        if (b == null || !b.known.contains(p.getUUID())) return Kit.fail(p, "bands.unknown");
        Markets.Market m = Markets.near(p, Markets.REACH);
        return m == null ? Kit.fail(p, "market.none", (int) Markets.REACH) : what.run(p, m, b);
    }

    private static int truce(ServerPlayer p, Markets.Market m, Band b) {
        int cost = Diplomacy.price(p.serverLevel(), p.getUUID(), b.culture, cost(b));
        if (!Markets.spend(p.serverLevel(), m, p.getUUID(), cost)) return Kit.fail(p, "market.poor", cost, m.reserve(p.getUUID()));
        Diplomacy.change(p.serverLevel(), p.getUUID(), b.culture, 2);
        long now = p.server.overworld().getGameTime();
        b.truce.put(p.getUUID(), Math.max(now, b.truce.getOrDefault(p.getUUID(), 0L)) + TRUCE);
        b.anger.remove(p.getUUID());
        Book.get(p.serverLevel()).setDirty();
        Chronicle.add(p.serverLevel(), "truce", p.getGameProfile().getName(), b.name);
        return Kit.ok(p, "bands.truce", b.name, TRUCE / DAY);
    }

    private static int alliance(ServerPlayer p, Markets.Market m, Band b) {
        long now = p.server.overworld().getGameTime();
        if (b.kind != Kind.MILITIA || b.hostileTo(p.getUUID(), now)) return Kit.fail(p, "bands.wont");
        int cost = Diplomacy.fame(p.serverLevel(), p.getUUID(), b.culture) >= 60 ? 0 : Diplomacy.price(p.serverLevel(), p.getUUID(), b.culture, ALLY);
        if (cost > 0 && !Markets.spend(p.serverLevel(), m, p.getUUID(), cost)) return Kit.fail(p, "market.poor", cost, m.reserve(p.getUUID()));
        Diplomacy.change(p.serverLevel(), p.getUUID(), b.culture, 4);
        b.ally.put(p.getUUID(), Math.max(now, b.ally.getOrDefault(p.getUUID(), 0L)) + TRUCE);
        Book.get(p.serverLevel()).setDirty();
        Chronicle.add(p.serverLevel(), "alliance", p.getGameProfile().getName(), b.name);
        return Kit.ok(p, "bands.ally", b.name, HELP, TRUCE / DAY);
    }

    /** Operators: the nearest hostile band takes the village the player is in, to see it without waiting for days. */
    private static int occupyNow(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        Book book = Book.get(level);
        bell(level, book, p.blockPosition());
        Town t = book.towns.stream().filter(x -> x.dimension.equals(Kit.dimension(level)) && x.pos.closerThan(p.blockPosition(), 96.0D)).findFirst().orElse(null);
        if (t == null) return Kit.fail(p, "bands.no_village");
        Band b = book.bands.values().stream().filter(x -> x.parent == null && x.kind != Kind.MILITIA && x.dimension.equals(t.dimension)).min(Comparator.comparingDouble(x -> x.pos.distSqr(t.pos)))
                .orElseGet(() -> found(level, Vec3.atCenterOf(t.pos), Kind.BANDITS));
        if (b == null) return Kit.fail(p, "bands.no_raid");
        learn(level, b, p.getUUID());
        garrison(level, book, b, t.pos);
        return 1;
    }

    static final int CONTRACT = 8, HIRED = 3, HIRED_DAYS = 3;

    private static int contract(ServerPlayer p, Markets.Market m, Band b) {
        ServerLevel level = p.serverLevel();
        if (b.kind != Kind.MILITIA || b.hostileTo(p.getUUID(), p.server.overworld().getGameTime())) return Kit.fail(p, "bands.wont");
        if (Kit.full(p, HIRED)) return Kit.fail(p, "full");
        if (!Markets.spend(level, m, p.getUUID(), CONTRACT)) return Kit.fail(p, "market.poor", CONTRACT, m.reserve(p.getUUID()));
        for (int i = 0; i < HIRED; i++) {
            int k = i;
            Guard g = Markets.recruit(level, m.pos.offset(1 + i, 0, 1), p.getUUID(), b.name, 1, "");
            if (g == null) continue;
            g.getPersistentData().putLong(MERC, level.getServer().overworld().getGameTime() + HIRED_DAYS * DAY);
            Kit.later(level.getServer(), 12, () -> Kin.dress(g, b, k + 2, false));
        }
        Chronicle.add(level, "contract", p.getGameProfile().getName(), b.name);
        return Kit.ok(p, "bands.contract", HIRED, b.name, HIRED_DAYS);
    }

    /** Hired people go home when their time is up. */
    private static void mercenaries(ServerLevel level) {
        long now = level.getServer().overworld().getGameTime();
        for (Guard g : List.copyOf(net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension()))) {
            if (!g.isAlive() || !g.getPersistentData().contains(MERC) || g.getPersistentData().getLong(MERC) > now || g.getTarget() != null || Travel.busy(g)) continue;
            Kit.tell(level.getServer(), GuardOwnership.getOwner(g), Kit.text("bands.contract_over", g.getDisplayName()).withStyle(ChatFormatting.GRAY));
            leave(g);
        }
    }

    // ==== News (Chronicle and Missions ask) ====

    @Nullable
    static Component rumour(ServerPlayer p) {
        Vec3 me = p.position();
        Band b = Book.get(p.serverLevel()).bands.values().stream().filter(x -> x.parent == null && x.dimension.equals(Kit.dimension(p.serverLevel())) && !x.known.contains(p.getUUID())
                        && Kit.flat(me, Vec3.atCenterOf(x.pos)) < 1500.0D)
                .min(Comparator.comparingDouble(x -> Kit.flat(me, Vec3.atCenterOf(x.pos)))).orElse(null);
        if (b == null) return null;
        learn(p.serverLevel(), b, p.getUUID());
        return Kit.text("rumour.band", b.name, Kit.text("bands.kind." + b.kind.name().toLowerCase(Locale.ROOT)), Kit.heading(me, Vec3.atCenterOf(b.pos)),
                Math.max(1, Math.round(Kit.flat(me, Vec3.atCenterOf(b.pos)) / 100.0D)) * 100);
    }

    static void learn(ServerLevel level, Band b, UUID player) {
        if (b.known.add(player)) Book.get(level).setDirty();
    }

    static List<Band> within(ServerLevel level, Vec3 at, double reach) {
        return Book.get(level).bands.values().stream().filter(b -> b.dimension.equals(Kit.dimension(level)) && Kit.flat(at, Vec3.atCenterOf(b.pos)) <= reach).toList();
    }

    // ==== Saved ====

    static final class Book extends SavedData {
        final Map<UUID, Band> bands = new LinkedHashMap<>();
        final List<Town> towns = new ArrayList<>();
        /** Player -> the day of the last raid on them (or of their first morning with a headquarters). */
        final Map<UUID, Long> raided = new HashMap<>();
        /** Player -> where they wake up, and raids beaten and suffered. */
        final Map<UUID, Town> homes = new HashMap<>();
        final Map<UUID, int[]> record = new HashMap<>();
        long day = -1;
        ServerLevel level;

        static Book get(ServerLevel level) {
            Book b = level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_bands");
            b.level = level.getServer().overworld();
            return b;
        }

        @Nullable
        Band named(String name) {
            for (Band b : bands.values()) if (b.name.equalsIgnoreCase(name.strip())) return b;
            return null;
        }

        private static ListTag times(Map<UUID, Long> m) {
            ListTag l = new ListTag();
            m.forEach((id, t) -> {
                CompoundTag e = new CompoundTag();
                e.putUUID("P", id);
                e.putLong("T", t);
                l.add(e);
            });
            return l;
        }

        private static ListTag ids(Set<UUID> s) {
            ListTag l = new ListTag();
            for (UUID id : s) {
                CompoundTag e = new CompoundTag();
                e.putUUID("P", id);
                l.add(e);
            }
            return l;
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book book = new Book();
            book.day = tag.getLong("Day");
            for (Tag x : tag.getList("Bands", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Band b = new Band();
                b.id = t.getUUID("Id");
                try {
                    b.kind = Kind.valueOf(t.getString("Kind"));
                    b.culture = Culture.valueOf(t.getString("Culture"));
                } catch (IllegalArgumentException e) {
                    continue; // written by a newer version
                }
                b.name = t.getString("Name");
                b.dimension = t.getString("Dimension");
                b.pos = BlockPos.of(t.getLong("Pos"));
                b.power = t.getInt("Power");
                b.treasury = t.getInt("Treasury");
                b.placed = t.getBoolean("Placed");
                b.posted = t.getBoolean("Posted");
                for (long q : t.getLongArray("Posts")) b.posts.add(BlockPos.of(q));
                for (Tag e : t.getList("Members", Tag.TAG_COMPOUND)) b.members.add(((CompoundTag) e).getUUID("P"));
                for (Tag e : t.getList("Known", Tag.TAG_COMPOUND)) b.known.add(((CompoundTag) e).getUUID("P"));
                for (Tag e : t.getList("Truce", Tag.TAG_COMPOUND)) b.truce.put(((CompoundTag) e).getUUID("P"), ((CompoundTag) e).getLong("T"));
                for (Tag e : t.getList("Ally", Tag.TAG_COMPOUND)) b.ally.put(((CompoundTag) e).getUUID("P"), ((CompoundTag) e).getLong("T"));
                for (Tag e : t.getList("Captives", Tag.TAG_COMPOUND)) b.captives.add((CompoundTag) e);
                if (t.hasUUID("Parent")) b.parent = t.getUUID("Parent");
                for (Tag e : t.getList("Anger", Tag.TAG_COMPOUND)) b.anger.put(((CompoundTag) e).getUUID("P"), ((CompoundTag) e).getLong("T"));
                if (b.id.equals(b.parent)) continue; // pirates: gone with their ship
                book.bands.put(b.id, b);
            }
            for (Tag e : tag.getList("Raided", Tag.TAG_COMPOUND)) book.raided.put(((CompoundTag) e).getUUID("P"), ((CompoundTag) e).getLong("T"));
            for (Tag x : tag.getList("Towns", Tag.TAG_COMPOUND)) book.towns.add(new Town(((CompoundTag) x).getString("Dimension"), BlockPos.of(((CompoundTag) x).getLong("Pos"))));
            for (Tag x : tag.getList("Homes", Tag.TAG_COMPOUND)) book.homes.put(((CompoundTag) x).getUUID("P"), new Town(((CompoundTag) x).getString("Dimension"), BlockPos.of(((CompoundTag) x).getLong("Pos"))));
            for (Tag x : tag.getList("Record", Tag.TAG_COMPOUND)) book.record.put(((CompoundTag) x).getUUID("P"), new int[]{((CompoundTag) x).getInt("Beaten"), ((CompoundTag) x).getInt("Sacked")});
            return book;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Band b : bands.values()) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Id", b.id);
                t.putString("Kind", b.kind.name());
                t.putString("Culture", b.culture.name());
                t.putString("Name", b.name);
                t.putString("Dimension", b.dimension);
                t.putLong("Pos", b.pos.asLong());
                t.putInt("Power", b.power);
                t.putInt("Treasury", b.treasury);
                t.putBoolean("Placed", b.placed);
                t.putBoolean("Posted", b.posted);
                t.putLongArray("Posts", b.posts.stream().mapToLong(BlockPos::asLong).toArray());
                t.put("Members", ids(b.members));
                t.put("Known", ids(b.known));
                t.put("Truce", times(b.truce));
                t.put("Anger", times(b.anger));
                t.put("Ally", times(b.ally));
                if (b.parent != null) t.putUUID("Parent", b.parent);
                ListTag held = new ListTag();
                held.addAll(b.captives);
                t.put("Captives", held);
                l.add(t);
            }
            tag.put("Bands", l);
            ListTag places = new ListTag();
            for (Town x : towns) {
                CompoundTag t = new CompoundTag();
                t.putString("Dimension", x.dimension);
                t.putLong("Pos", x.pos.asLong());
                places.add(t);
            }
            tag.put("Towns", places);
            tag.put("Raided", times(raided));
            ListTag beds = new ListTag(), past = new ListTag();
            homes.forEach((id, h) -> {
                CompoundTag t = new CompoundTag();
                t.putUUID("P", id);
                t.putString("Dimension", h.dimension);
                t.putLong("Pos", h.pos.asLong());
                beds.add(t);
            });
            record.forEach((id, n) -> {
                CompoundTag t = new CompoundTag();
                t.putUUID("P", id);
                t.putInt("Beaten", n[0]);
                t.putInt("Sacked", n[1]);
                past.add(t);
            });
            tag.put("Homes", beds);
            tag.put("Record", past);
            tag.putLong("Day", day);
            return tag;
        }
    }
}
