package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.GuardRoster;
import net.hfstack.rallyguard.veterancy.RareTrait;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2026-12-30 (D-0012, D-0013, TRIBUTO.md §2): the market. Every player has a reserve of Tribute in every market - a number, it
 * can't be carried: it is spent there, taken out by hand, sealed into crates, or sent to another market with a caravan.
 * With three working villagers around, the market also trades Tribute for goods and offers two guards looking for work a
 * day; players sell guards to each other. Breaking the table spills what it held; somebody else's market can only be
 * broken while its owner is online.
 */
public final class Markets {
    static final double REACH = 8.0D;
    static final int VILLAGE = 48, WORKERS = 3, WARES = 24;

    public static final class Market {
        public final UUID id, owner;
        public final String dimension;
        public final BlockPos pos;
        public String name;
        final Map<UUID, Integer> reserve = new LinkedHashMap<>();
        final List<Sale> sales = new ArrayList<>();
        final List<Aspirant> aspirants = new ArrayList<>();
        final List<Ware> wares = new ArrayList<>();
        long day = -1;

        Market(UUID id, UUID owner, String dimension, BlockPos pos, String name) {
            this.id = id;
            this.owner = owner;
            this.dimension = dimension;
            this.pos = pos;
            this.name = name;
        }

        public Vec3 at() {
            return Vec3.atBottomCenterOf(pos);
        }

        public int reserve(UUID p) {
            return reserve.getOrDefault(p, 0);
        }
    }

    record Sale(UUID seller, int price, String name, int rank, CompoundTag guard) {
    }

    record Aspirant(String name, int rank, String rare, int price) {
    }

    /** Anything a player leaves on the counter with a price. */
    record Ware(UUID seller, int price, ItemStack what) {
    }

    record Offer(String id, int tribute, Item item, int count) {
    }

    static final List<Offer> OFFERS = List.of(new Offer("esmeraldas", 1, Items.EMERALD, 5), new Offer("flechas", 1, Items.ARROW, 32),
            new Offer("hierro", 2, Items.IRON_INGOT, 16), new Offer("manzana", 2, Items.GOLDEN_APPLE, 1), new Offer("tnt", 3, Items.TNT, 4),
            new Offer("diamante", 4, Items.DIAMOND, 1), new Offer("netherita", 16, Items.NETHERITE_SCRAP, 1), new Offer("totem", 40, Items.TOTEM_OF_UNDYING, 1));
    private static final String[] NAMES = {"Aldo", "Berta", "Ciro", "Dalia", "Efraín", "Fermina", "Gaspar", "Hilda", "Ismael", "Jacinta", "Lázaro", "Mara",
            "Nicanor", "Olga", "Porfirio", "Remedios", "Saúl", "Tomasa", "Ulises", "Vera"};

    // ==== Opening and closing ====

    static Market open(ServerLevel level, BlockPos pos, ServerPlayer owner) {
        return open(level, pos, owner.getUUID(), owner.getGameProfile().getName());
    }

    static Market open(ServerLevel level, BlockPos pos, UUID owner, String who) {
        Book b = Book.get(level);
        int n = 1;
        for (Market m : b.markets.values()) if (m.owner.equals(owner)) n++;
        String name = who + "-" + n;
        while (b.named(name) != null) name = who + "-" + ++n;
        Market m = b.add(owner, Kit.dimension(level), pos.immutable(), name);
        Kit.tell(level.getServer(), owner, Kit.text("market.open", name).withStyle(net.minecraft.ChatFormatting.GOLD));
        return m;
    }

    static void close(ServerLevel level, BlockPos pos) {
        Book b = Book.get(level);
        Market m = b.at(Kit.dimension(level), pos);
        if (m == null) return;
        b.markets.remove(m.id);
        b.setDirty();
        int all = m.reserve.values().stream().mapToInt(Integer::intValue).sum();
        SealedTributeBlock.spill(level, pos, all);
        for (Sale s : m.sales) Travel.arrive(level, pos, s.guard); // unsold guards are still their owner's
        for (Ware w : m.wares) net.minecraft.world.level.block.Block.popResource(level, pos, w.what);
        for (UUID p : m.reserve.keySet()) Kit.tell(level.getServer(), p, Kit.text("market.lost", m.name, m.reserve(p)).withStyle(ChatFormatting.RED));
    }

    /** Nobody plunders the market of somebody who isn't there. */
    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!event.getState().is(ModBlocks.MARKET.get()) || !(event.getLevel() instanceof ServerLevel level)) return;
        Market m = Book.get(level).at(Kit.dimension(level), event.getPos());
        if (m == null || m.owner.equals(event.getPlayer().getUUID()) || event.getPlayer().hasPermissions(2)) return;
        if (level.getServer().getPlayerList().getPlayer(m.owner) == null) {
            event.setCanceled(true);
            if (event.getPlayer() instanceof ServerPlayer p) Kit.fail(p, "market.owner_away");
        }
    }

    @Nullable
    public static Market near(ServerPlayer p, double reach) {
        String dim = Kit.dimension(p.serverLevel());
        return Book.get(p.serverLevel()).markets.values().stream().filter(m -> m.dimension.equals(dim) && m.at().distanceTo(p.position()) <= reach)
                .min(Comparator.comparingDouble(m -> m.at().distanceTo(p.position()))).orElse(null);
    }

    // ==== The reserve ====

    static void deposit(ServerPlayer p, BlockPos pos, int n) {
        Market m = Book.get(p.serverLevel()).at(Kit.dimension(p.serverLevel()), pos);
        if (m == null) m = open(p.serverLevel(), pos, p); // placed by a machine or a structure: whoever uses it first runs it
        if (!Kit.pay(p, n)) return;
        credit(p.serverLevel(), m, p.getUUID(), n);
        Kit.ok(p, "market.deposit", n, m.reserve(p.getUUID()));
    }

    public static void credit(ServerLevel level, Market m, UUID who, int n) {
        if (n == 0) return;
        m.reserve.merge(who, n, Integer::sum);
        if (m.reserve.get(who) <= 0) m.reserve.remove(who);
        Book.get(level).setDirty();
    }

    public static boolean spend(ServerLevel level, Market m, UUID who, int n) {
        if (n < 0 || m.reserve(who) < n) return false;
        credit(level, m, who, -n);
        return true;
    }

    static boolean lively(ServerLevel level, Market m) {
        return level.getEntitiesOfClass(Villager.class, new AABB(m.pos).inflate(VILLAGE), v -> v.isAlive() && !v.isBaby()
                && v.getVillagerData().getProfession() != VillagerProfession.NONE && v.getVillagerData().getProfession() != VillagerProfession.NITWIT).size() >= WORKERS;
    }

    // ==== The counter (screen/MarketScreen) ====

    static void panel(ServerPlayer p, BlockPos pos) {
        Stall.open(p, pos);
    }

    static String quoted(String s) {
        return StringArgumentType.escapeIfRequired(s);
    }

    /** Two guards looking for work a day, better ones now and then. */
    static void refresh(ServerLevel level, Market m) {
        long day = level.getDayTime() / 24000L;
        if (m.day == day) return;
        m.day = day;
        m.aspirants.clear();
        var r = level.random;
        for (int i = 0; i < 2; i++) {
            int rank = r.nextFloat() < 0.1F ? 3 : r.nextFloat() < 0.3F ? 2 : r.nextInt(2);
            RareTrait rare = r.nextFloat() < 0.12F ? new RareTrait[]{RareTrait.ELITE_MARKSMAN, RareTrait.SURVIVOR, RareTrait.BORN_RIDER, RareTrait.SEA_WOLF, RareTrait.GUNSLINGER_HUNTER}[r.nextInt(5)] : null;
            m.aspirants.add(new Aspirant(NAMES[r.nextInt(NAMES.length)], rank, rare == null ? "" : rare.id(), 2 + rank * 3 + (rare == null ? 0 : 6)));
        }
        Book.get(level).setDirty();
    }

    /** What a guard is worth here, in Tribute: the Ledger's hiring value (emeralds), at the market's own 5 for 1. */
    static int worth(Guard g) {
        return Math.max(1, Math.round(Veterancy.hireValue(g) / 5.0F));
    }

    // ==== Commands ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mercado")
                .executes(c -> at(c, (p, m) -> {
                    panel(p, m.pos);
                    return 1;
                }))
                .then(Commands.literal("depositar").executes(c -> at(c, (p, m) -> {
                    int n = Kit.tribute(p);
                    if (n == 0) return Kit.fail(p, "no_tribute");
                    deposit(p, m.pos, n);
                    return n;
                })))
                .then(Commands.literal("retirar").then(Commands.argument("cantidad", IntegerArgumentType.integer(1, 252)).executes(c -> at(c, (p, m) -> {
                    int n = IntegerArgumentType.getInteger(c, "cantidad");
                    if (!spend(p.serverLevel(), m, p.getUUID(), n)) return Kit.fail(p, "market.poor", n, m.reserve(p.getUUID()));
                    Kit.give(p, new ItemStack(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get()), n);
                    return Kit.ok(p, "market.withdraw", n, m.reserve(p.getUUID()));
                }))))
                .then(Commands.literal("sellar").executes(c -> at(c, Markets::seal)))
                .then(Commands.literal("registrar").executes(c -> at(c, Markets::register)))
                .then(Commands.literal("nombre").then(Commands.argument("nombre", StringArgumentType.greedyString()).executes(c -> at(c, (p, m) -> {
                    String name = StringArgumentType.getString(c, "nombre").replace("\"", "").strip();
                    if (!m.owner.equals(p.getUUID())) return Kit.fail(p, "market.not_yours");
                    if (name.isEmpty() || name.length() > 24 || Book.get(p.serverLevel()).named(name) != null) return Kit.fail(p, "market.bad_name");
                    m.name = name;
                    Book.get(p.serverLevel()).setDirty();
                    return Kit.ok(p, "market.named", name);
                }))))
                .then(Commands.literal("cambiar").then(Commands.argument("oferta", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(OFFERS.stream().map(Offer::id), b)).executes(c -> at(c, (p, m) -> trade(p, m, StringArgumentType.getString(c, "oferta"))))))
                .then(Commands.literal("rareza").then(Commands.argument("numero", IntegerArgumentType.integer(1, Stall.SHOWN)).executes(c -> at(c, (p, m) -> rare(p, m, IntegerArgumentType.getInteger(c, "numero"))))))
                .then(Commands.literal("ofrecer").then(Commands.argument("precio", IntegerArgumentType.integer(1, 999)).executes(c -> at(c, (p, m) -> offer(p, m, IntegerArgumentType.getInteger(c, "precio"))))))
                .then(Commands.literal("llevar").then(Commands.argument("numero", IntegerArgumentType.integer(1, WARES)).executes(c -> at(c, (p, m) -> take(p, m, IntegerArgumentType.getInteger(c, "numero"))))))
                .then(Commands.literal("valorar").executes(c -> at(c, (p, m) -> {
                    List<Guard> g = Kit.chosen(p, 24.0D, 6);
                    if (g.isEmpty()) return Kit.fail(p, "no_guards");
                    for (Guard x : g) p.sendSystemMessage(Kit.text("market.value", x.getDisplayName(), Veterancy.rankComponent(Veterancy.rank(x)), worth(x)));
                    return g.size();
                })))
                .then(Commands.literal("vender").then(Commands.argument("precio", IntegerArgumentType.integer(1, 999)).executes(c -> at(c, (p, m) -> sell(p, m, IntegerArgumentType.getInteger(c, "precio"))))))
                .then(Commands.literal("comprar").then(Commands.argument("numero", IntegerArgumentType.integer(1, 99)).executes(c -> at(c, (p, m) -> buy(p, m, IntegerArgumentType.getInteger(c, "numero"))))))
                .then(Commands.literal("contratar").then(Commands.argument("numero", IntegerArgumentType.integer(1, 9)).executes(c -> at(c, (p, m) -> hire(p, m, IntegerArgumentType.getInteger(c, "numero")))))));
    }

    private interface Deal {
        int run(ServerPlayer p, Market m) throws CommandSyntaxException;
    }

    private static int at(CommandContext<CommandSourceStack> c, Deal what) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.MARKET)) return Kit.fail(p, "off");
        Market m = near(p, REACH);
        return m == null ? Kit.fail(p, "market.none", (int) REACH) : what.run(p, m);
    }

    private static int seal(ServerPlayer p, Market m) {
        ServerLevel level = p.serverLevel();
        if (m.reserve(p.getUUID()) < SealedTributeBlock.LOAD) return Kit.fail(p, "market.poor", SealedTributeBlock.LOAD, m.reserve(p.getUUID()));
        if (level.getEntitiesOfClass(Guard.class, new AABB(m.pos).inflate(32.0D), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, p.getUUID())).isEmpty()) {
            return Kit.fail(p, "market.unguarded");
        }
        if (!SealedTributeBlock.place(level, m.pos, SealedTributeBlock.LOAD)) return Kit.fail(p, "market.no_room");
        spend(level, m, p.getUUID(), SealedTributeBlock.LOAD);
        return Kit.ok(p, "market.sealed", SealedTributeBlock.LOAD, m.reserve(p.getUUID()));
    }

    private static int register(ServerPlayer p, Market m) {
        ServerLevel level = p.serverLevel();
        int total = 0;
        for (BlockPos q : BlockPos.betweenClosed(m.pos.offset(-5, -2, -5), m.pos.offset(5, 3, 5))) {
            if (!(level.getBlockEntity(q) instanceof SealedTributeBlock.Crate c) || c.amount <= 0) continue;
            total += c.amount;
            c.amount = 0; // nothing left to spill
            level.removeBlock(q, false);
        }
        if (total == 0) return Kit.fail(p, "market.no_crate");
        credit(level, m, p.getUUID(), total);
        return Kit.ok(p, "market.registered", total, m.reserve(p.getUUID()));
    }

    private static int trade(ServerPlayer p, Market m, String id) {
        Offer o = OFFERS.stream().filter(x -> x.id.equals(id)).findFirst().orElse(null);
        if (o == null) return Kit.fail(p, "market.no_offer");
        if (!lively(p.serverLevel(), m)) return Kit.fail(p, "market.quiet", WORKERS);
        if (!spend(p.serverLevel(), m, p.getUUID(), o.tribute)) return Kit.fail(p, "market.poor", o.tribute, m.reserve(p.getUUID()));
        Kit.give(p, new ItemStack(o.item), o.count);
        return Kit.ok(p, "market.traded", o.tribute, o.count, o.item.getDescription(), m.reserve(p.getUUID()));
    }

    private static int rare(ServerPlayer p, Market m, int number) {
        if (!lively(p.serverLevel(), m)) return Kit.fail(p, "market.quiet", WORKERS);
        Stall.Rare r = Stall.rare(p.serverLevel(), m).get(number - 1);
        if (!spend(p.serverLevel(), m, p.getUUID(), r.price())) return Kit.fail(p, "market.poor", r.price(), m.reserve(p.getUUID()));
        Kit.give(p, r.what(), r.what().getCount());
        return Kit.ok(p, "market.traded", r.price(), r.what().getCount(), r.what().getHoverName(), m.reserve(p.getUUID()));
    }

    /** What the player holds goes on the counter; whoever buys pays into the seller's reserve here. */
    private static int offer(ServerPlayer p, Market m, int price) {
        ItemStack s = p.getMainHandItem();
        if (s.isEmpty()) return Kit.fail(p, "stall.hand_empty");
        if (m.wares.size() >= WARES) return Kit.fail(p, "market.full");
        m.wares.add(new Ware(p.getUUID(), price, s.copy()));
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Book.get(p.serverLevel()).setDirty();
        return Kit.ok(p, "market.listed", m.wares.getLast().what.getHoverName(), price);
    }

    private static int take(ServerPlayer p, Market m, int number) {
        if (number > m.wares.size()) return Kit.fail(p, "market.no_offer");
        Ware w = m.wares.get(number - 1);
        boolean own = w.seller.equals(p.getUUID());
        if (!own && !spend(p.serverLevel(), m, p.getUUID(), w.price)) return Kit.fail(p, "market.poor", w.price, m.reserve(p.getUUID()));
        m.wares.remove(number - 1);
        Book.get(p.serverLevel()).setDirty();
        Kit.give(p, w.what, w.what.getCount());
        if (own) return Kit.ok(p, "market.taken_back", w.what.getHoverName());
        credit(p.serverLevel(), m, w.seller, w.price);
        Kit.tell(p.server, w.seller, Kit.text("market.sold", w.what.getHoverName(), p.getDisplayName(), w.price, m.name).withStyle(ChatFormatting.GOLD));
        return Kit.ok(p, "market.bought", w.what.getHoverName(), w.price);
    }

    // ==== Guards ====

    private static int sell(ServerPlayer p, Market m, int price) {
        List<Guard> g = Kit.chosen(p, 16.0D, 1);
        if (g.isEmpty()) return Kit.fail(p, "no_guards");
        if (m.sales.size() >= 12) return Kit.fail(p, "market.full");
        Guard x = g.getFirst();
        String name = x.getName().getString();
        int rank = Veterancy.rank(x);
        CompoundTag tag = Travel.pack(x);
        if (tag == null) return Kit.fail(p, "no_guards");
        m.sales.add(new Sale(p.getUUID(), price, name, rank, tag));
        Book.get(p.serverLevel()).setDirty();
        return Kit.ok(p, "market.listed", name, price);
    }

    private static int buy(ServerPlayer p, Market m, int number) {
        if (number > m.sales.size()) return Kit.fail(p, "market.no_offer");
        ServerLevel level = p.serverLevel();
        Sale s = m.sales.get(number - 1);
        boolean own = s.seller.equals(p.getUUID());
        if (!own && Kit.full(p, 1)) return Kit.fail(p, "full");
        if (!own && !spend(level, m, p.getUUID(), s.price)) return Kit.fail(p, "market.poor", s.price, m.reserve(p.getUUID()));
        Guard g = Travel.unpack(level, s.guard, m.at().add(1.0D, 0.0D, 1.0D));
        if (g == null) {
            if (!own) credit(level, m, p.getUUID(), s.price);
            return Kit.fail(p, "market.no_room");
        }
        m.sales.remove(s);
        Book.get(level).setDirty();
        if (own) return Kit.ok(p, "market.taken_back", s.name);
        net.hfstack.rallyguard.friends.GiftGuard.transfer(level, g, p.getUUID());
        credit(level, m, s.seller, s.price);
        Kit.tell(level.getServer(), s.seller, Kit.text("market.sold", s.name, p.getDisplayName(), s.price, m.name).withStyle(ChatFormatting.GOLD));
        return Kit.ok(p, "market.bought", s.name, s.price);
    }

    private static int hire(ServerPlayer p, Market m, int number) {
        ServerLevel level = p.serverLevel();
        if (!lively(level, m)) return Kit.fail(p, "market.quiet", WORKERS);
        refresh(level, m);
        if (number > m.aspirants.size()) return Kit.fail(p, "market.no_offer");
        if (Kit.full(p, 1)) return Kit.fail(p, "full");
        Aspirant a = m.aspirants.get(number - 1);
        if (!spend(level, m, p.getUUID(), a.price)) return Kit.fail(p, "market.poor", a.price, m.reserve(p.getUUID()));
        Guard g = recruit(level, m.pos.offset(1, 0, 1), p.getUUID(), a.name, a.rank, a.rare);
        if (g == null) {
            credit(level, m, p.getUUID(), a.price);
            return Kit.fail(p, "market.no_room");
        }
        m.aspirants.remove(a);
        Book.get(level).setDirty();
        return Kit.ok(p, "market.hired", a.name, a.price);
    }

    /** A new guard of {@code owner} with a name, a rank and maybe a rare trait. */
    @Nullable
    public static Guard recruit(ServerLevel level, BlockPos pos, UUID owner, String name, int rank, String rare) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, pos, MobSpawnType.COMMAND);
        if (g == null) return null;
        g.setOwnerId(owner);
        g.setPersistenceRequired();
        g.setCustomName(Component.literal(name));
        if (rank > 0) Veterancy.addXp(level, g, Veterancy.xpFor(rank));
        RareTrait t = rare.isEmpty() ? null : RareTrait.byId(rare);
        if (t != null) Veterancy.grantRare(level, g, t);
        GuardRoster.get(level).recordSnapshot(g.getUUID(), owner, name, false, GuardOwnership.describeMount(g), GuardOwnership.describeArmor(g),
                level.getGameTime(), Kit.dimension(level), g.blockPosition());
        net.hfstack.rallyguard.order.GuardModes.postHere(g);
        return g;
    }

    // ==== Saved ====

    public static final class Book extends SavedData {
        final Map<UUID, Market> markets = new LinkedHashMap<>();

        public static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_markets");
        }

        Market add(UUID owner, String dimension, BlockPos pos, String name) {
            Market m = new Market(UUID.randomUUID(), owner, dimension, pos, name);
            markets.put(m.id, m);
            setDirty();
            return m;
        }

        public Collection<Market> all() {
            return markets.values();
        }

        @Nullable
        Market at(String dimension, BlockPos pos) {
            for (Market m : markets.values()) if (m.pos.equals(pos) && m.dimension.equals(dimension)) return m;
            return null;
        }

        @Nullable
        Market named(String name) {
            for (Market m : markets.values()) if (m.name.equalsIgnoreCase(name)) return m;
            return null;
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Markets", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Market m = new Market(t.getUUID("Id"), t.getUUID("Owner"), t.getString("Dimension"), BlockPos.of(t.getLong("Pos")), t.getString("Name"));
                m.day = t.getLong("Day");
                for (Tag y : t.getList("Reserve", Tag.TAG_COMPOUND)) m.reserve.put(((CompoundTag) y).getUUID("P"), ((CompoundTag) y).getInt("N"));
                for (Tag y : t.getList("Sales", Tag.TAG_COMPOUND)) {
                    CompoundTag s = (CompoundTag) y;
                    m.sales.add(new Sale(s.getUUID("Seller"), s.getInt("Price"), s.getString("Name"), s.getInt("Rank"), s.getCompound("Guard")));
                }
                for (Tag y : t.getList("Wares", Tag.TAG_COMPOUND)) {
                    CompoundTag s = (CompoundTag) y;
                    ItemStack what = ItemStack.parseOptional(registries, s.getCompound("What"));
                    if (!what.isEmpty()) m.wares.add(new Ware(s.getUUID("Seller"), s.getInt("Price"), what));
                }
                for (Tag y : t.getList("Aspirants", Tag.TAG_COMPOUND)) {
                    CompoundTag s = (CompoundTag) y;
                    m.aspirants.add(new Aspirant(s.getString("Name"), s.getInt("Rank"), s.getString("Rare"), s.getInt("Price")));
                }
                b.markets.put(m.id, m);
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            for (Market m : markets.values()) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Id", m.id);
                t.putUUID("Owner", m.owner);
                t.putString("Dimension", m.dimension);
                t.putLong("Pos", m.pos.asLong());
                t.putString("Name", m.name);
                t.putLong("Day", m.day);
                ListTag r = new ListTag(), s = new ListTag(), a = new ListTag();
                m.reserve.forEach((p, n) -> {
                    CompoundTag e = new CompoundTag();
                    e.putUUID("P", p);
                    e.putInt("N", n);
                    r.add(e);
                });
                for (Sale x : m.sales) {
                    CompoundTag e = new CompoundTag();
                    e.putUUID("Seller", x.seller);
                    e.putInt("Price", x.price);
                    e.putString("Name", x.name);
                    e.putInt("Rank", x.rank);
                    e.put("Guard", x.guard);
                    s.add(e);
                }
                for (Aspirant x : m.aspirants) {
                    CompoundTag e = new CompoundTag();
                    e.putString("Name", x.name);
                    e.putInt("Rank", x.rank);
                    e.putString("Rare", x.rare);
                    e.putInt("Price", x.price);
                    a.add(e);
                }
                ListTag w = new ListTag();
                for (Ware x : m.wares) {
                    CompoundTag e = new CompoundTag();
                    e.putUUID("Seller", x.seller);
                    e.putInt("Price", x.price);
                    e.put("What", x.what.save(registries));
                    w.add(e);
                }
                t.put("Wares", w);
                t.put("Reserve", r);
                t.put("Sales", s);
                t.put("Aspirants", a);
                list.add(t);
            }
            tag.put("Markets", list);
            return tag;
        }
    }
}
