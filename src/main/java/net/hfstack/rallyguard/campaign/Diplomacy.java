package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David, D-0018 and {@code docs/GUERRILLAS_Y_DIPLOMACIA.md} §4): every people remembers. What a player does to
 * the bands of a culture (killing, freeing, giving, trading) moves their name among all of it, from -100 to 100: with a good
 * one everything costs less, gifts come back and a militia joins for free; with a bad one even the peaceful ones attack.
 * <ul>
 *     <li><b>Pact</b>: a month without war, for those with a name. A <b>hostage</b> - one of your guards, who lives in their
 *     camp - makes it cheaper and seals it: break your word and the hostage stays with them.</li>
 *     <li><b>Betrayal</b>: a truce bought from bandits is worth what bandits are worth. The worse your name, the likelier.</li>
 *     <li><b>Revenge</b>: kill a chief and somebody of the blood swears it; some mornings later they come, more than usual
 *     and led by their own.</li>
 *     <li><b>Fear</b>: nobody raids somebody clearly stronger.</li>
 * </ul>
 */
public final class Diplomacy {
    private static final long DAY = 24000L;
    private static final int PACT_DAYS = 30, GIFTS = 30;

    static final class Vow {
        UUID player;
        Culture culture;
        String chief = "";
        long day;
    }

    static final class Hostage {
        UUID player, band;
        CompoundTag guard;
        long until;
    }

    // ==== A name among them ====

    static int fame(ServerLevel level, UUID player, Culture c) {
        return Book.get(level).fame.getOrDefault(player, Map.of()).getOrDefault(c, 0);
    }

    static void change(ServerLevel level, UUID player, Culture c, int by) {
        if (by == 0 || !RallyConfig.on(RallyConfig.DIPLOMACY)) return;
        Book b = Book.get(level);
        Map<Culture, Integer> m = b.fame.computeIfAbsent(player, k -> new EnumMap<>(Culture.class));
        int was = m.getOrDefault(c, 0), now = Math.clamp(was + by, -100, 100);
        m.put(c, now);
        b.setDirty();
        if (step(was) != step(now)) Kit.tell(level.getServer(), player, Kit.text("fame.now", culture(c), Kit.text("fame." + step(now))).withStyle(now > was ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    /** -2 hated, -1 disliked, 0, 1 respected, 2 a friend of theirs. */
    static int step(int fame) {
        return fame <= -60 ? -2 : fame <= -20 ? -1 : fame < 20 ? 0 : fame < 60 ? 1 : 2;
    }

    private static net.minecraft.network.chat.Component culture(Culture c) {
        return Kit.text("bands.culture." + c.name().toLowerCase(Locale.ROOT));
    }

    /** What a deal costs somebody with that name: from half to half as much again. */
    static int price(ServerLevel level, UUID player, Culture c, int n) {
        return Math.max(1, (int) Math.round(n * (1.0D - fame(level, player, c) / 200.0D)));
    }

    /** A militia attacks nobody first, except somebody all its people hate. */
    static boolean hated(ServerLevel level, UUID player, Culture c) {
        return RallyConfig.on(RallyConfig.DIPLOMACY) && fame(level, player, c) <= -60;
    }

    // ==== What they see one do (Bands tells) ====

    static void killed(ServerLevel level, Bands.Band b, UUID player, boolean chief, String name) {
        if (Bands.isBand(level, player) || !RallyConfig.on(RallyConfig.DIPLOMACY)) return;
        change(level, player, b.culture, chief ? -12 : b.kind == Bands.Kind.MILITIA ? -4 : -1);
        for (Bands.Band o : Bands.within(level, Vec3.atCenterOf(b.pos), 900.0D)) { // the enemy of my enemy
            if (o != b && o.parent == null && o.kind != b.kind && o.culture != b.culture) change(level, player, o.culture, chief ? 6 : level.random.nextInt(3) == 0 ? 1 : 0);
        }
        broken(level, b, player);
        if (!chief) return;
        Vow v = new Vow();
        v.player = player;
        v.culture = b.culture;
        v.chief = name;
        v.day = level.getServer().overworld().getDayTime() / DAY + 3 + level.random.nextInt(4);
        Book.get(level).vows.add(v);
        Book.get(level).setDirty();
        Kit.later(level.getServer(), 200, () -> Kit.tell(level.getServer(), player, Kit.text("vow.sworn", name).withStyle(ChatFormatting.DARK_RED)));
    }

    /** One's word broken: the truce is over, and the hostage is theirs. */
    private static void broken(ServerLevel level, Bands.Band b, UUID player) {
        Bands.Band r = Bands.head(level, b);
        long now = level.getServer().overworld().getGameTime();
        Long until = r.truce.get(player);
        if (until == null || until <= now) return;
        r.truce.remove(player);
        r.ally.remove(player);
        change(level, player, r.culture, -25);
        Kit.tell(level.getServer(), player, Kit.text("pact.you_broke", r.name).withStyle(ChatFormatting.RED));
        Book book = Book.get(level);
        for (Hostage h : List.copyOf(book.hostages)) if (h.player.equals(player) && h.band.equals(r.id)) {
            book.hostages.remove(h);
            r.power++;
            Kit.tell(level.getServer(), player, Kit.text("pact.hostage_lost", Travel.name(h.guard, level.registryAccess()), r.name).withStyle(ChatFormatting.DARK_RED));
            if (h.guard.hasUUID("UUID")) net.hfstack.rallyguard.event.GuardRosterCleanupHandler.forget(level, h.guard.getUUID("UUID"));
        }
        book.setDirty();
    }

    // ==== Mornings ====

    /** How strong somebody is, in a band's eyes: each guard counts more with its rank. */
    static double might(ServerLevel level, UUID player) {
        double d = 0.0D;
        for (Guard g : net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension())) if (g.isAlive() && GuardOwnership.isOwnedBy(g, player)) d += 1.0D + 0.4D * Veterancy.rank(g);
        return d;
    }

    /** Nobody raids somebody clearly stronger; the hated are an exception. */
    static boolean dares(ServerLevel level, Bands.Band b, UUID player) {
        return !RallyConfig.on(RallyConfig.DIPLOMACY) || hated(level, player, b.culture) || might(level, player) < 6.0D + b.power * 2.2D;
    }

    static void morning(MinecraftServer server, long day) {
        if (!RallyConfig.on(RallyConfig.DIPLOMACY)) return;
        ServerLevel any = server.overworld();
        Book book = Book.get(any);
        long now = any.getGameTime();
        for (Map<Culture, Integer> m : book.fame.values()) if (day % 4 == 0) m.replaceAll((c, n) -> n < 0 ? n + 1 : n > 60 ? n - 1 : n); // time heals, and forgets
        book.gifts.clear();
        for (Hostage h : List.copyOf(book.hostages)) if (now >= h.until) back(any, book, h);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            ServerLevel level = p.serverLevel();
            UUID id = p.getUUID();
            BlockPosHome home = home(level, id);
            if (home == null) continue;
            for (Vow v : List.copyOf(book.vows)) if (v.player.equals(id) && day >= v.day) {
                Bands.Band b = Bands.avenger(level, home.at, v.culture);
                if (b == null || !Bands.raid(level, b, id, net.minecraft.core.BlockPos.containing(home.at), 3)) {
                    v.day++;
                    continue;
                }
                book.vows.remove(v);
                Kit.tell(server, id, Kit.text("vow.comes", b.name, v.chief).withStyle(ChatFormatting.DARK_RED));
                Chronicle.add(level, "vengeance", b.name, v.chief, p.getGameProfile().getName());
                break;
            }
            for (Bands.Band b : Bands.within(level, home.at, 1000.0D)) {
                if (b.parent != null) continue;
                int fame = fame(level, id, b.culture);
                boolean word = b.truce.getOrDefault(id, 0L) > now, hostage = book.hostages.stream().anyMatch(h -> h.player.equals(id) && h.band.equals(b.id));
                float falls = (b.kind == Bands.Kind.BANDITS ? 0.06F : 0.03F) * (1.0F - fame / 100.0F);
                if (word && !hostage && b.kind != Bands.Kind.MILITIA && level.random.nextFloat() < falls && Kit.tribute(p) + b.power > 6) {
                    b.truce.remove(id);
                    Bands.dirty(level);
                    change(level, id, b.culture, -5);
                    Kit.tell(server, id, Kit.text("pact.betrayed", b.name).withStyle(ChatFormatting.DARK_RED));
                    Chronicle.add(level, "betrayal", b.name, p.getGameProfile().getName());
                    Bands.raid(level, b, id, net.minecraft.core.BlockPos.containing(home.at), 1);
                } else if (fame >= 60 && level.random.nextInt(8) == 0) { // friends send something now and then
                    int n = 2 + level.random.nextInt(4);
                    Kit.give(p, new net.minecraft.world.item.ItemStack(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get()), n);
                    Kit.tell(server, id, Kit.text("fame.gift", b.name, n).withStyle(ChatFormatting.GREEN));
                }
            }
        }
        book.setDirty();
    }

    record BlockPosHome(Vec3 at) {
    }

    @Nullable
    private static BlockPosHome home(ServerLevel level, UUID p) {
        return HqRegistry.get(level).ownedBy(p).stream().filter(h -> h.dimension.equals(Kit.dimension(level))).findFirst().map(h -> new BlockPosHome(Vec3.atCenterOf(h.pos))).orElse(null);
    }

    private static void back(ServerLevel any, Book book, Hostage h) {
        book.hostages.remove(h);
        HqRegistry.Hq q = HqRegistry.get(any).ownedBy(h.player).stream().findFirst().orElse(null);
        ServerLevel level = q == null ? any : Kit.level(any.getServer(), q.dimension);
        Travel.arrive(level == null ? any : level, q == null ? any.getSharedSpawnPos() : q.pos.offset(2, 0, 2), h.guard);
        Kit.tell(any.getServer(), h.player, Kit.text("pact.hostage_back", Travel.name(h.guard, any.registryAccess())).withStyle(ChatFormatting.GREEN));
    }

    // ==== Commands ====

    private interface Deal {
        int run(ServerPlayer p, Markets.Market m, Bands.Band b);
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> band(Deal what) {
        return Commands.argument("nombre", StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.suggest(Bands.names(c), b)).executes(c -> deal(c, what));
    }

    private static int deal(CommandContext<CommandSourceStack> c, Deal what) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Bands.Band b = Bands.named(p.serverLevel(), StringArgumentType.getString(c, "nombre"));
        if (!RallyConfig.on(RallyConfig.DIPLOMACY) || !RallyConfig.on(RallyConfig.BANDS)) return Kit.fail(p, "off");
        if (b == null || !b.known.contains(p.getUUID())) return Kit.fail(p, "bands.unknown");
        Markets.Market m = Markets.near(p, Markets.REACH);
        return m == null ? Kit.fail(p, "market.none", (int) Markets.REACH) : what.run(p, m, b);
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("faccion")
                .then(Commands.literal("fama").executes(Diplomacy::names))
                .then(Commands.literal("regalo").then(Commands.argument("tributo", IntegerArgumentType.integer(1, GIFTS)).then(band((p, m, b) -> 0).executes(c -> deal(c, (p, m, b) -> gift(p, m, b, IntegerArgumentType.getInteger(c, "tributo")))))))
                .then(Commands.literal("pacto").then(band((p, m, b) -> pact(p, m, b, null))))
                .then(Commands.literal("rehen").then(band(Diplomacy::hostage))));
    }

    private static int names(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        for (Culture k : Culture.values()) {
            int f = fame(p.serverLevel(), p.getUUID(), k);
            p.sendSystemMessage(Kit.text("fame.line", culture(k), Kit.text("fame." + step(f)), f).withStyle(f <= -20 ? ChatFormatting.RED : f >= 20 ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }
        Book b = Book.get(p.serverLevel());
        long vows = b.vows.stream().filter(v -> v.player.equals(p.getUUID())).count();
        if (vows > 0) p.sendSystemMessage(Kit.text("vow.count", vows).withStyle(ChatFormatting.DARK_RED));
        for (Hostage h : b.hostages) if (h.player.equals(p.getUUID())) {
            Bands.Band of = Bands.byId(p.serverLevel(), h.band);
            p.sendSystemMessage(Kit.text("pact.hostage_line", Travel.name(h.guard, p.registryAccess()), of == null ? "?" : of.name, Math.max(0, (h.until - p.server.overworld().getGameTime()) / DAY)).withStyle(ChatFormatting.GOLD));
        }
        return 1;
    }

    private static int gift(ServerPlayer p, Markets.Market m, Bands.Band b, int n) {
        ServerLevel level = p.serverLevel();
        Book book = Book.get(level);
        int given = book.gifts.getOrDefault(p.getUUID(), 0);
        if (given + n > GIFTS) return Kit.fail(p, "gift.enough", GIFTS - given);
        if (!Markets.spend(level, m, p.getUUID(), n)) return Kit.fail(p, "market.poor", n, m.reserve(p.getUUID()));
        book.gifts.put(p.getUUID(), given + n);
        b.treasury += n / 2;
        Bands.dirty(level);
        change(level, p.getUUID(), b.culture, Math.max(1, n * 3 / 2));
        return Kit.ok(p, "gift.given", b.name, n);
    }

    private static int pact(ServerPlayer p, Markets.Market m, Bands.Band b, @Nullable Guard hostage) {
        ServerLevel level = p.serverLevel();
        int fame = fame(level, p.getUUID(), b.culture);
        if (fame < (hostage == null ? 20 : -10)) return Kit.fail(p, "pact.no_name", b.name, hostage == null ? 20 : -10, fame);
        int cost = price(level, p.getUUID(), b.culture, (8 + b.power) * (hostage == null ? 2 : 1));
        if (!Markets.spend(level, m, p.getUUID(), cost)) return Kit.fail(p, "market.poor", cost, m.reserve(p.getUUID()));
        long until = p.server.overworld().getGameTime() + PACT_DAYS * DAY;
        b.truce.put(p.getUUID(), until);
        b.anger.remove(p.getUUID());
        if (b.kind == Bands.Kind.MILITIA) b.ally.put(p.getUUID(), until);
        Bands.dirty(level);
        Chronicle.add(level, "pact", p.getGameProfile().getName(), b.name);
        if (hostage != null) {
            net.minecraft.network.chat.Component who = hostage.getDisplayName();
            CompoundTag t = Travel.pack(hostage);
            if (t != null) {
                Hostage h = new Hostage();
                h.player = p.getUUID();
                h.band = b.id;
                h.guard = t;
                h.until = until;
                Book.get(level).hostages.add(h);
                Book.get(level).setDirty();
                change(level, p.getUUID(), b.culture, 10);
                return Kit.ok(p, "pact.hostage", who, b.name, PACT_DAYS);
            }
        }
        return Kit.ok(p, "pact.made", b.name, PACT_DAYS);
    }

    private static int hostage(ServerPlayer p, Markets.Market m, Bands.Band b) {
        Guard g = Kit.chosen(p, 32.0D, 40).stream().filter(x -> !Travel.busy(x) && !net.hfstack.rallyguard.power.Necromancer.risen(x)).max(Comparator.comparingInt(Veterancy::rank)).orElse(null);
        return g == null ? Kit.fail(p, "pact.no_guard") : pact(p, m, b, g);
    }

    // ==== Saved ====

    static final class Book extends SavedData {
        final Map<UUID, Map<Culture, Integer>> fame = new HashMap<>();
        final List<Vow> vows = new ArrayList<>();
        final List<Hostage> hostages = new ArrayList<>();
        final Map<UUID, Integer> gifts = new HashMap<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_diplomacy");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Fame", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Map<Culture, Integer> m = new EnumMap<>(Culture.class);
                for (Culture c : Culture.values()) if (t.contains(c.name())) m.put(c, t.getInt(c.name()));
                b.fame.put(t.getUUID("Player"), m);
            }
            for (Tag x : tag.getList("Vows", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Vow v = new Vow();
                v.player = t.getUUID("Player");
                v.culture = Culture.valueOf(t.getString("Culture"));
                v.chief = t.getString("Chief");
                v.day = t.getLong("Day");
                b.vows.add(v);
            }
            for (Tag x : tag.getList("Hostages", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Hostage h = new Hostage();
                h.player = t.getUUID("Player");
                h.band = t.getUUID("Band");
                h.guard = t.getCompound("Guard");
                h.until = t.getLong("Until");
                b.hostages.add(h);
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag f = new ListTag(), v = new ListTag(), h = new ListTag();
            fame.forEach((id, m) -> {
                CompoundTag t = new CompoundTag();
                t.putUUID("Player", id);
                m.forEach((c, n) -> t.putInt(c.name(), n));
                f.add(t);
            });
            for (Vow x : vows) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Player", x.player);
                t.putString("Culture", x.culture.name());
                t.putString("Chief", x.chief);
                t.putLong("Day", x.day);
                v.add(t);
            }
            for (Hostage x : hostages) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Player", x.player);
                t.putUUID("Band", x.band);
                t.put("Guard", x.guard);
                t.putLong("Until", x.until);
                h.add(t);
            }
            tag.put("Fame", f);
            tag.put("Vows", v);
            tag.put("Hostages", h);
            return tag;
        }
    }
}
