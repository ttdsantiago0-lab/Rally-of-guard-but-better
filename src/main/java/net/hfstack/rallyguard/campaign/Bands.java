package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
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
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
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
 * attack caravans that pass near and, some mornings, raid the headquarters of a player who is online; guerrillas bring a
 * bomber. A <b>militia</b> attacks nobody first and hires out its people. The biome decides what they fight with (forest
 * archers, desert riders, snow marksmen, feudal shields). A band is only a record until a player comes near its camp;
 * what it steals is in the camp. All its people dead: it is over. Nobody is attacked while offline.
 */
public final class Bands {
    enum Kind {BANDITS, GUERRILLA, MILITIA}

    enum Culture {FOREST, DESERT, SNOW, PLAINS, WILD}

    private static final Map<Culture, String[]> NAMES = Map.of(
            Culture.FOREST, new String[]{"Arco Hendido", "La Linde Gris", "Los del Musgo", "Rama Rota"},
            Culture.DESERT, new String[]{"Jinetes de la Sal", "Viento Rojo", "Los Sin Pozo", "Cola de Escorpión"},
            Culture.SNOW, new String[]{"Los Callados", "Colmillo Blanco", "Aliento Frío", "La Última Hoguera"},
            Culture.PLAINS, new String[]{"Casa Almendral", "Mesnada del Trigo", "Los Condes Pobres", "Espiga Negra"},
            Culture.WILD, new String[]{"Los Sin Techo", "La Banda del Puente", "Mano Sucia", "Los Perdidos"});
    private static final int MAX_POWER = 14, SHOW = 80, KNOWN = 64, NEAR_PLAYER = 1000, MAX_NEAR = 3;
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
        final Set<UUID> members = new LinkedHashSet<>(), known = new LinkedHashSet<>();
        /** Player -> game time until which there is a truce (or, for a militia, a grudge). */
        final Map<UUID, Long> truce = new HashMap<>(), anger = new HashMap<>();

        boolean hostileTo(UUID player, long now) {
            if (kind == Kind.MILITIA) return anger.getOrDefault(player, 0L) > now;
            return truce.getOrDefault(player, 0L) <= now;
        }
    }

    private static final class Raid {
        Band band;
        UUID target;
        ServerLevel level;
        BlockPos goal;
        long until;
        final Set<UUID> men = new LinkedHashSet<>();
    }

    private static final List<Raid> RAIDS = new ArrayList<>();

    // ==== Who fights whom (WarRegistry asks) ====

    @Nullable
    static Band byId(ServerLevel level, @Nullable UUID id) {
        return id == null ? null : Book.get(level).bands.get(id);
    }

    /** Null when neither side is a band: then it is the players' own war or peace. */
    @Nullable
    public static Boolean hostile(ServerLevel level, UUID x, UUID y) {
        Map<UUID, Band> all = Book.get(level).bands;
        if (all.isEmpty()) return null;
        Band a = all.get(x), b = all.get(y);
        if (a == null && b == null) return null;
        if (a != null && b != null) return false;
        UUID player = a != null ? y : x;
        if (level.getServer().getPlayerList().getPlayer(player) == null && !net.hfstack.rallyguard.friends.WarRegistry.TEST_ONLINE.contains(player)) return false;
        return (a != null ? a : b).hostileTo(player, level.getServer().overworld().getGameTime());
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
            if (!b.dimension.equals(Kit.dimension(level)) || !b.hostileTo(owner, now) || Kit.flat(at, Vec3.atCenterOf(b.pos)) > 400.0D) continue;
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
        Holder<Biome> b = level.getUncachedNoiseBiome(p.getX() >> 2, Math.max(level.getSeaLevel(), p.getY()) >> 2, p.getZ() >> 2);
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

    /** A new band between 250 and 550 blocks from {@code around}; null if there is only water there. */
    @Nullable
    static Band found(ServerLevel level, Vec3 around, Kind kind) {
        for (int i = 0; i < 12; i++) {
            double a = level.random.nextDouble() * Math.PI * 2.0D, d = 250.0D + level.random.nextInt(300);
            BlockPos p = BlockPos.containing(around.x + Math.cos(a) * d, level.getSeaLevel(), around.z + Math.sin(a) * d);
            if (sea(level, p)) continue;
            return create(level, p, kind, culture(level, p));
        }
        return null;
    }

    static Band create(ServerLevel level, BlockPos p, Kind kind, Culture culture) {
        Band b = new Band();
        b.kind = kind;
        b.culture = culture;
        b.dimension = Kit.dimension(level);
        b.pos = p;
        b.power = 4 + level.random.nextInt(4);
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
        if (server.getTickCount() % 200 == 17) for (ServerLevel l : server.getAllLevels()) mercenaries(l);
    }

    private static void morning(MinecraftServer server, Book book, long day) {
        if (day % 3 == 0) for (Band b : book.bands.values()) if (!b.placed && b.power < MAX_POWER) b.power++;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            ServerLevel level = p.serverLevel();
            if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) continue;
            List<HqRegistry.Hq> seats = HqRegistry.get(level).ownedBy(p.getUUID()).stream().filter(h -> h.dimension.equals(Kit.dimension(level))).toList();
            if (seats.isEmpty()) continue; // whoever has nothing yet is left alone
            Vec3 home = Vec3.atCenterOf(seats.getFirst().pos);
            long near = book.bands.values().stream().filter(b -> b.dimension.equals(Kit.dimension(level)) && Kit.flat(home, Vec3.atCenterOf(b.pos)) < NEAR_PLAYER).count();
            if (near < MAX_NEAR && level.random.nextFloat() < 0.5F) {
                float k = level.random.nextFloat();
                found(level, home, k < 0.45F ? Kind.BANDITS : k < 0.7F ? Kind.GUERRILLA : Kind.MILITIA);
            }
            if (level.random.nextInt(100) >= RallyConfig.i(RallyConfig.RAID_CHANCE, 25)) continue;
            long now = server.overworld().getGameTime();
            book.bands.values().stream().filter(b -> b.kind != Kind.MILITIA && b.dimension.equals(Kit.dimension(level)) && b.hostileTo(p.getUUID(), now)
                            && Kit.flat(home, Vec3.atCenterOf(b.pos)) < NEAR_PLAYER)
                    .min(Comparator.comparingDouble(b -> Kit.flat(home, Vec3.atCenterOf(b.pos)))).ifPresent(b -> raid(level, b, p.getUUID(), seats.getFirst().pos));
        }
    }

    // ==== The camp ====

    static void step(ServerLevel level, Book book, Band b) {
        Vec3 at = Vec3.atCenterOf(b.pos);
        if (!level.isPositionEntityTicking(b.pos)) return;
        for (ServerPlayer p : level.players()) {
            if (Kit.flat(p.position(), at) > KNOWN || p.isSpectator() || !b.known.add(p.getUUID())) continue;
            book.setDirty();
            p.sendSystemMessage(Kit.text("bands.found." + b.kind.name().toLowerCase(Locale.ROOT), b.name).withStyle(b.kind == Kind.MILITIA ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        if (!b.placed) {
            if (Kit.nearestPlayer(level, at) <= SHOW) place(level, book, b);
            return;
        }
        if (b.treasury > 0) {
            SealedTributeBlock.spill(level, b.pos.offset(2, 0, 2), b.treasury);
            b.treasury = 0;
            book.setDirty();
        }
        for (UUID id : b.members) if (level.getEntity(id) instanceof Guard g) engage(level, b, g, 24.0D);
    }

    /** Guards see enemy guards by themselves; a hostile player has to be pointed out. */
    private static void engage(ServerLevel level, Band b, Guard g, double reach) {
        if (g.getTarget() != null) return;
        long now = level.getServer().overworld().getGameTime();
        ServerPlayer best = null;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative() || !p.isAlive() || !b.hostileTo(p.getUUID(), now) || g.distanceTo(p) > reach || !g.hasLineOfSight(p)) continue;
            if (best == null || g.distanceToSqr(p) < g.distanceToSqr(best)) best = p;
        }
        if (best != null) CommandTargeting.issue(g, best);
        else if (b.kind != Kind.MILITIA) {
            LivingEntity mule = Caravans.prey(level, g, reach, owner -> b.hostileTo(owner, now)); // a caravan passing by their camp
            if (mule != null) CommandTargeting.issue(g, mule);
        }
    }

    static boolean place(ServerLevel level, Book book, Band b) {
        BlockPos c = null;
        for (int i = 0; i < 24 && c == null; i++) {
            BlockPos q = Kit.ground(level, b.pos.getX() + (i == 0 ? 0 : level.random.nextInt(33) - 16), b.pos.getZ() + (i == 0 ? 0 : level.random.nextInt(33) - 16));
            if (q != null && level.isPositionEntityTicking(q)) c = q;
        }
        if (c == null) return false;
        b.pos = c;
        b.placed = true;
        put(level, c, Blocks.CAMPFIRE.defaultBlockState());
        Block wool = switch (b.culture) {
            case FOREST -> Blocks.GREEN_WOOL;
            case DESERT -> Blocks.ORANGE_WOOL;
            case SNOW -> Blocks.WHITE_WOOL;
            case PLAINS -> Blocks.RED_WOOL;
            case WILD -> Blocks.BROWN_WOOL;
        };
        int tents = Math.min(4, 1 + b.power / 4);
        for (int i = 0; i < tents; i++) {
            int dx = i % 2 == 0 ? 6 : -6, dz = i < 2 ? 5 : -5;
            BlockPos t = Kit.ground(level, c.getX() + dx, c.getZ() + dz);
            if (t == null || Math.abs(t.getY() - c.getY()) > 5) continue;
            for (int k = -1; k <= 1; k++) {
                put(level, t.offset(-1, 0, k), wool.defaultBlockState());
                put(level, t.offset(1, 0, k), wool.defaultBlockState());
                put(level, t.offset(0, 1, k), wool.defaultBlockState());
            }
        }
        BlockPos box = Kit.ground(level, c.getX() + 3, c.getZ() - 2);
        if (box != null && put(level, box, Blocks.BARREL.defaultBlockState()) && level.getBlockEntity(box) instanceof Container chest) {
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
        for (int i = 0; i < b.power; i++) {
            double a = Math.PI * 2.0D * i / b.power;
            BlockPos q = Kit.ground(level, c.getX() + Math.cos(a) * 4.5D, c.getZ() + Math.sin(a) * 4.5D);
            Guard g = soldier(level, b, q == null ? c.above() : q, i == 0 ? 3 : level.random.nextInt(2), i, false);
            if (g != null) b.members.add(g.getUUID());
        }
        book.setDirty();
        return true;
    }

    private static boolean put(ServerLevel level, BlockPos p, BlockState s) {
        return level.getBlockState(p).canBeReplaced() && level.getFluidState(p).isEmpty() && level.setBlockAndUpdate(p, s);
    }

    @Nullable
    private static Guard soldier(ServerLevel level, Band b, BlockPos at, int rank, int i, boolean raider) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
        if (g == null) return null;
        g.setOwnerId(b.id);
        g.setPersistenceRequired();
        g.setCustomName(Component.literal(b.name));
        if (raider) g.getPersistentData().putUUID(RAIDER, b.id);
        if (rank > 0) Veterancy.addXp(level, g, Veterancy.xpFor(rank));
        StanceRegistry.get(level).setStance(g.getUUID(), b.kind == Kind.MILITIA ? Stance.DEFENSIVE : Stance.AGGRESSIVE);
        GuardModes.postHere(g);
        boolean rides = b.culture == Culture.DESERT && i % 2 == 0;
        if (rides) {
            Horse h = EntityType.HORSE.spawn(level, at, MobSpawnType.COMMAND);
            if (h != null) {
                h.setTamed(true);
                h.setPersistenceRequired();
                g.startRiding(h, true);
            }
        }
        // Guard Villagers dresses a new guard a moment after it appears: the band's kit goes on afterwards.
        Kit.later(level.getServer(), 12, () -> dress(g, b, i, raider));
        return g;
    }

    private static void dress(Guard g, Band b, int i, boolean raider) {
        if (!g.isAlive() || g.isRemoved()) return;
        boolean bomber = b.kind == Kind.GUERRILLA && i == 1;
        Item hand = bomber ? Items.STONE_SWORD : switch (b.culture) {
            case FOREST -> i % 3 == 0 ? Items.STONE_AXE : Items.BOW;
            case DESERT -> i % 2 == 0 ? Items.BOW : Items.IRON_SWORD;
            case SNOW -> i % 4 == 0 ? Items.IRON_AXE : Items.CROSSBOW;
            case PLAINS -> i % 3 == 0 ? Items.CROSSBOW : Items.IRON_SWORD;
            case WILD -> i % 2 == 0 ? Items.STONE_SWORD : Items.BOW;
        };
        g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(hand));
        boolean shoots = hand == Items.BOW || hand == Items.CROSSBOW;
        g.setItemSlot(EquipmentSlot.OFFHAND, bomber ? new ItemStack(Items.TNT, 4) : shoots ? new ItemStack(Items.ARROW, 48) : b.culture == Culture.PLAINS && !bomber ? new ItemStack(Items.SHIELD) : ItemStack.EMPTY);
        Item[] kit = switch (b.culture) {
            case SNOW, FOREST -> new Item[]{Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE};
            case PLAINS -> new Item[]{Items.IRON_HELMET, Items.CHAINMAIL_CHESTPLATE};
            case DESERT -> new Item[]{Items.LEATHER_HELMET, Items.CHAINMAIL_CHESTPLATE};
            case WILD -> new Item[]{Items.AIR, Items.LEATHER_CHESTPLATE};
        };
        g.setItemSlot(EquipmentSlot.HEAD, new ItemStack(kit[0]));
        g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(kit[1]));
    }

    // ==== Raids ====

    static boolean raid(ServerLevel level, Band b, UUID target, BlockPos goal) {
        if (!level.isPositionEntityTicking(goal) || RAIDS.stream().anyMatch(r -> r.target.equals(target))) return false;
        BlockPos from = null;
        Vec3 dir = Vec3.atCenterOf(b.pos).subtract(Vec3.atCenterOf(goal)).multiply(1, 0, 1).normalize();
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
        int men = 3 + b.power / 4;
        for (int i = 0; i < men; i++) {
            BlockPos q = Kit.ground(level, from.getX() + (i % 3) * 2, from.getZ() + (i / 3) * 2);
            Guard g = soldier(level, b, q == null ? from : q, level.random.nextInt(2), i, true);
            if (g != null) r.men.add(g.getUUID());
        }
        if (r.men.isEmpty()) return false;
        RAIDS.add(r);
        Component where = Kit.heading(Vec3.atCenterOf(goal), Vec3.atCenterOf(from));
        Kit.later(level.getServer(), 60, () -> Kit.tell(level.getServer(), target, Kit.text("bands.raid", b.name, men, where).withStyle(ChatFormatting.RED)));
        Chronicle.add(level, "raid", b.name, Chronicle.playerName(level.getServer(), target));
        return true;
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
                g -> g.isAlive() && GuardOwnership.isOwnedBy(g, r.target)).isEmpty()) return false;
        int took = 0;
        for (BlockPos q : BlockPos.betweenClosed(r.goal.offset(-5, -3, -5), r.goal.offset(5, 4, 5))) {
            if (!(r.level.getBlockEntity(q) instanceof Container c)) continue;
            for (int i = 0; i < c.getContainerSize() && took < PLUNDER; i++) {
                if (c.getItem(i).is(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get())) took += c.removeItem(i, PLUNDER - took).getCount();
            }
            c.setChanged();
        }
        r.band.treasury += took;
        r.band.known.add(r.target); // now they know whom to look for
        Book.get(r.level).setDirty();
        Kit.tell(r.level.getServer(), r.target, (took > 0 ? Kit.text("bands.sacked", r.band.name, took) : Kit.text("bands.sacked_nothing", r.band.name)).withStyle(ChatFormatting.RED));
        RAIDS.remove(r);
        for (UUID id : r.men) if (r.level.getEntity(id) instanceof Guard g) leave(g);
        return true;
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
            s.append(Math.round(Kit.flat(g.position(), Vec3.atCenterOf(r.goal)))).append('/').append(Math.round(g.getHealth())).append(g.getTarget() == null ? "-" : "*").append(why(g)).append(' ');
        }
        return s.toString();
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
        if (sack(r)) return;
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

    private static void end(Raid r) {
        RAIDS.remove(r);
        if (r.men.isEmpty()) {
            Kit.tell(r.level.getServer(), r.target, Kit.text("bands.raid_beaten", r.band.name).withStyle(ChatFormatting.GREEN));
            r.band.power = Math.max(3, r.band.power - 1);
            Book.get(r.level).setDirty();
        } else for (UUID id : r.men) if (r.level.getEntity(id) instanceof Guard g) leave(g);
    }

    private static void leave(Guard g) {
        Entity mount = g.getVehicle();
        g.stopRiding();
        if (mount instanceof Horse) mount.discard();
        if (g.level() instanceof ServerLevel level) net.hfstack.rallyguard.event.GuardRosterCleanupHandler.forget(level, g.getUUID());
        g.discard();
    }

    /** A raider left in a chunk by a raid that is over. */
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.loadedFromDisk() || !(event.getEntity() instanceof Guard g) || !g.getPersistentData().hasUUID(RAIDER)) return;
        if (RAIDS.stream().noneMatch(r -> r.men.contains(g.getUUID()))) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Raid r : List.copyOf(RAIDS)) for (UUID id : r.men) if (r.level.getEntity(id) instanceof Guard g) leave(g);
        RAIDS.clear();
    }

    // ==== Blood ====

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Guard g) || !(g.level() instanceof ServerLevel level)) return;
        Band b = byId(level, GuardOwnership.getOwner(g));
        if (b == null) return;
        Entity by = event.getSource().getEntity();
        UUID killer = by instanceof Player p ? p.getUUID() : by instanceof Guard k ? GuardOwnership.getOwner(k) : null;
        if (b.kind == Kind.MILITIA && killer != null) b.anger.put(killer, level.getServer().overworld().getGameTime() + ANGER);
        Book book = Book.get(level);
        book.setDirty();
        if (!b.members.remove(g.getUUID()) || !b.members.isEmpty() || !b.placed) return;
        book.bands.remove(b.id);
        String who = killer == null ? "?" : Chronicle.playerName(level.getServer(), killer);
        level.getServer().getPlayerList().broadcastSystemMessage(Kit.text("bands.over", b.name, who).withStyle(ChatFormatting.GOLD), false);
        Chronicle.add(level, "band_over", b.name, who);
        if (by instanceof Guard k) Chronicle.deed(level, k, "camp");
    }

    // ==== Dealing with them ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("faccion")
                // operators: a band 40 blocks ahead, or a raid now, to see them without waiting for days
                .then(Commands.literal("aparecer").requires(s -> s.hasPermission(2)).then(Commands.argument("tipo", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("bandidos", "guerrilla", "milicia"), b)).executes(Bands::appear)))
                .then(Commands.literal("asalto").requires(s -> s.hasPermission(2)).executes(Bands::raidNow))
                .then(Commands.literal("lista").executes(Bands::list))
                .then(Commands.literal("tregua").then(Commands.argument("nombre", StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.suggest(names(c), b))
                        .executes(c -> deal(c, Bands::truce))))
                .then(Commands.literal("contratar").then(Commands.argument("nombre", StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.suggest(names(c), b))
                        .executes(c -> deal(c, Bands::contract)))));
    }

    private static int appear(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Kind kind = switch (StringArgumentType.getString(c, "tipo")) {
            case "guerrilla" -> Kind.GUERRILLA;
            case "milicia" -> Kind.MILITIA;
            default -> Kind.BANDITS;
        };
        BlockPos at = BlockPos.containing(p.position().add(p.getViewVector(1.0F).multiply(1, 0, 1).normalize().scale(40.0D)));
        Band b = create(p.serverLevel(), at, kind, culture(p.serverLevel(), at));
        learn(p.serverLevel(), b, p.getUUID());
        return Kit.ok(p, "bands.appears", b.name);
    }

    private static int raidNow(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        BlockPos goal = HqRegistry.get(level).ownedBy(p.getUUID()).stream().filter(h -> h.dimension.equals(Kit.dimension(level))).map(h -> h.pos)
                .min(Comparator.comparingDouble(h -> h.distSqr(p.blockPosition()))).orElse(p.blockPosition());
        Band b = Book.get(level).bands.values().stream().filter(x -> x.kind != Kind.MILITIA && x.dimension.equals(Kit.dimension(level)) && x.hostileTo(p.getUUID(), level.getServer().overworld().getGameTime()))
                .min(Comparator.comparingDouble(x -> x.pos.distSqr(goal))).orElseGet(() -> found(level, Vec3.atCenterOf(goal), Kind.BANDITS));
        return b != null && raid(level, b, p.getUUID(), goal) ? 1 : Kit.fail(p, "bands.no_raid");
    }

    private static List<String> names(CommandContext<CommandSourceStack> c) {
        ServerPlayer p = c.getSource().getPlayer();
        return p == null ? List.of() : Book.get(p.serverLevel()).bands.values().stream().filter(b -> b.known.contains(p.getUUID())).map(b -> b.name).toList();
    }

    private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        long now = p.server.overworld().getGameTime();
        int n = 0;
        for (Band b : Book.get(p.serverLevel()).bands.values()) {
            if (!b.known.contains(p.getUUID())) continue;
            n++;
            boolean hostile = b.hostileTo(p.getUUID(), now);
            Vec3 at = Vec3.atCenterOf(b.pos);
            var line = Kit.text("bands.line", b.name, Kit.text("bands.kind." + b.kind.name().toLowerCase(Locale.ROOT)), Kit.text("bands.culture." + b.culture.name().toLowerCase(Locale.ROOT)),
                    b.placed ? b.members.size() : b.power, Math.round(Kit.flat(p.position(), at)), Kit.heading(p.position(), at)).withStyle(hostile ? ChatFormatting.RED : ChatFormatting.GREEN);
            if (hostile) line.append(" ").append(Kit.button(Kit.text("bands.b.truce", cost(b)), "/faccion tregua " + b.name, false));
            else if (b.kind == Kind.MILITIA) line.append(" ").append(Kit.button(Kit.text("bands.b.hire", CONTRACT), "/faccion contratar " + b.name, false));
            p.sendSystemMessage(line);
        }
        return n == 0 ? Kit.fail(p, "bands.none") : n;
    }

    private static int cost(Band b) {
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
        if (!Markets.spend(p.serverLevel(), m, p.getUUID(), cost(b))) return Kit.fail(p, "market.poor", cost(b), m.reserve(p.getUUID()));
        long now = p.server.overworld().getGameTime();
        b.truce.put(p.getUUID(), Math.max(now, b.truce.getOrDefault(p.getUUID(), 0L)) + TRUCE);
        b.anger.remove(p.getUUID());
        Book.get(p.serverLevel()).setDirty();
        Chronicle.add(p.serverLevel(), "truce", p.getGameProfile().getName(), b.name);
        return Kit.ok(p, "bands.truce", b.name, TRUCE / DAY);
    }

    private static final int CONTRACT = 8, HIRED = 3, HIRED_DAYS = 3;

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
            Kit.later(level.getServer(), 12, () -> dress(g, b, k + 2, false));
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
        Band b = Book.get(p.serverLevel()).bands.values().stream().filter(x -> x.dimension.equals(Kit.dimension(p.serverLevel())) && !x.known.contains(p.getUUID())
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
        long day = -1;

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_bands");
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
                for (Tag e : t.getList("Members", Tag.TAG_COMPOUND)) b.members.add(((CompoundTag) e).getUUID("P"));
                for (Tag e : t.getList("Known", Tag.TAG_COMPOUND)) b.known.add(((CompoundTag) e).getUUID("P"));
                for (Tag e : t.getList("Truce", Tag.TAG_COMPOUND)) b.truce.put(((CompoundTag) e).getUUID("P"), ((CompoundTag) e).getLong("T"));
                for (Tag e : t.getList("Anger", Tag.TAG_COMPOUND)) b.anger.put(((CompoundTag) e).getUUID("P"), ((CompoundTag) e).getLong("T"));
                book.bands.put(b.id, b);
            }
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
                t.put("Members", ids(b.members));
                t.put("Known", ids(b.known));
                t.put("Truce", times(b.truce));
                t.put("Anger", times(b.anger));
                l.add(t);
            }
            tag.put("Bands", l);
            tag.putLong("Day", day);
            return tag;
        }
    }
}
