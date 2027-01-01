package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.GuardRoster;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.debug.sim.SimExtras;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 2026-12-30 (David, friends' version; a small D-0029): once per Minecraft day the village around a player's oldest
 * loaded headquarters leaves physical Tribute in a chest next to it - 1 per {@code villagersPerTribute} working
 * villagers (at least 1), only while one of that player's guards defends it. Anyone can open that chest: stealing it is
 * the reason to go to war. Then the owner's guards beyond {@code wagesFreeGuards} are paid out of the same chest; after
 * {@code wagesGraceDays} unpaid mornings in a row the extra guards are weak and slow for the day, and everybody
 * likes it less ({@code campaign/Loyalty}).
 * <p>
 * A headquarters whose chunk isn't loaded at dawn is settled when it loads (one day only, never a backlog). The very
 * first day a headquarters is seen nothing is paid: the first Tribute comes the next morning.
 * <p>
 * 2026-12-31: every other village with a headquarters and a guard of theirs pays too (wages are still owed once).
 */
public final class VillageTribute {

    private static final int CHECK_EVERY = 100;
    private static final double RADIUS = 48.0D;
    private static final double RIVAL_RADIUS = 64.0D;
    private static final int CHEST_REACH = 4;
    private static final int DAY = 24000;

    /** What one morning gave: Tribute left in the chest, wages owed, whether they were paid, unpaid mornings so far. */
    public record Payday(int workers, boolean guarded, boolean rival, int tribute, int wages, boolean paid, int unpaidDays,
                         int weakened, @Nullable BlockPos chest) {
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % CHECK_EVERY != 0 || SimExtras.running()) return;
        boolean tribute = RallyConfig.on(RallyConfig.VILLAGE_TRIBUTE), wages = RallyConfig.on(RallyConfig.WAGES);
        if (!tribute && !wages) return;
        ServerLevel overworld = server.overworld();
        long day = overworld.getDayTime() / DAY;
        Ledger ledger = Ledger.get(overworld);
        List<Seat> seats = seats(overworld);
        Set<UUID> done = new HashSet<>();
        for (Seat seat : seats) { // oldest first
            Account account = ledger.of(seat.owner(), day);
            if (account.day == day) done.add(seat.owner());
            ServerLevel level = levelOf(server, seat.dimension());
            if (level == null || !level.isPositionEntityTicking(seat.pos())) continue; // the next oldest one, or later today
            Account own = ledger.of(seat.id(), day);
            if (done.contains(seat.owner())) { // another village of theirs
                if (own.day == day || !tribute) continue;
                own.day = day;
                ledger.setDirty();
                if (!ownVillage(seat, seats)) tell(server, seat, income(level, seat, seats));
                continue;
            }
            done.add(seat.owner());
            own.day = day;
            account.day = day;
            ledger.setDirty();
            Payday pay = settle(level, seat, seats, ledger, day);
            tell(server, seat, pay);
            if (wages && pay != null) net.hfstack.rallyguard.campaign.Loyalty.payday(level, seat.owner(), pay.paid(), pay.unpaidDays());
        }
    }

    // ==== One morning ====

    /** One headquarters, in creation order (its place in {@link #seats} is its age). */
    private record Seat(UUID id, UUID owner, String name, String dimension, BlockPos pos) {
    }

    /** Every headquarters of every player, oldest first. HqRegistry only lists them per owner; its save keeps the order. */
    private static List<Seat> seats(ServerLevel level) {
        List<Seat> out = new ArrayList<>();
        ListTag list = HqRegistry.get(level).save(new CompoundTag(), level.registryAccess()).getList("Hqs", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            out.add(new Seat(t.getUUID("Id"), t.getUUID("Owner"), t.getString("Name"), t.getString("Dim"),
                    new BlockPos(t.getInt("X"), t.getInt("Y"), t.getInt("Z"))));
        }
        return out;
    }

    @Nullable
    private static ServerLevel levelOf(MinecraftServer server, String dimension) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.dimension().location().toString().equals(dimension)) return level;
        }
        return null;
    }

    /** An older headquarters of the same owner already collects from this village. */
    private static boolean ownVillage(Seat seat, List<Seat> seats) {
        for (Seat other : seats) {
            if (other.id().equals(seat.id())) return false;
            if (other.owner().equals(seat.owner()) && other.dimension().equals(seat.dimension()) && other.pos().distSqr(seat.pos()) < 4 * RADIUS * RADIUS) return true;
        }
        return false;
    }

    /** What a village leaves in the chest of the headquarters there, if one of the owner's guards defends it. */
    private static Payday income(ServerLevel level, Seat seat, List<Seat> seats) {
        AABB area = new AABB(seat.pos()).inflate(RADIUS);
        int workers = level.getEntitiesOfClass(Villager.class, area, VillageTribute::works).size();
        boolean guarded = !level.getEntitiesOfClass(Guard.class, area, g -> g.isAlive() && GuardOwnership.isOwnedBy(g, seat.owner())).isEmpty();
        boolean rival = olderRival(seat, seats);
        int tribute = 0;
        BlockPos chest = findChest(level, seat.pos());
        if (RallyConfig.on(RallyConfig.VILLAGE_TRIBUTE) && workers > 0 && guarded && !rival) {
            tribute = Math.max(1, workers / Math.max(1, RallyConfig.i(RallyConfig.VILLAGERS_PER_TRIBUTE, 1)));
            if (chest == null) chest = placeChest(level, seat.pos());
            int left = chest != null && level.getBlockEntity(chest) instanceof Container c ? insert(c, tribute) : tribute;
            if (left > 0) drop(level, seat.pos(), left);
        }
        return new Payday(workers, guarded, rival, tribute, 0, true, 0, 0, chest);
    }

    /** Tribute in, wages out, for one headquarters whose surroundings are loaded. */
    private static Payday settle(ServerLevel level, Seat seat, List<Seat> seats, Ledger ledger, long day) {
        Payday in = income(level, seat, seats);
        BlockPos chest = in.chest();

        Account account = ledger.of(seat.owner(), day);
        int wages = 0, weakened = 0;
        boolean paid = true;
        if (RallyConfig.on(RallyConfig.WAGES)) {
            List<Guard> loaded = loadedGuards(level.getServer(), seat.owner());
            int free = RallyConfig.i(RallyConfig.WAGES_FREE_GUARDS, 8), per = Math.max(1, RallyConfig.i(RallyConfig.GUARDS_PER_WAGE, 4));
            int extra = Math.max(0, Math.max(loaded.size(), GuardRoster.get(level).countOwnedBy(seat.owner())) - free);
            wages = (extra + per - 1) / per;
            paid = wages == 0 || (chest != null && level.getBlockEntity(chest) instanceof Container c && take(c, wages));
            account.unpaid = paid ? 0 : account.unpaid + 1;
            if (!paid && account.unpaid >= RallyConfig.i(RallyConfig.WAGES_GRACE_DAYS, 3)) {
                for (Guard g : loaded.subList(Math.min(free, loaded.size()), loaded.size())) {
                    g.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, DAY, 0, true, false));
                    g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DAY, 0, true, false));
                    weakened++;
                }
            }
            ledger.setDirty();
        }
        return new Payday(in.workers(), in.guarded(), in.rival(), in.tribute(), wages, paid, account.unpaid, weakened, chest);
    }

    /** A grown villager with a trade. MCA's villagers extend {@link Villager}; the wandering trader does not. */
    private static boolean works(Villager v) {
        if (!v.isAlive() || v.isBaby() || net.hfstack.rallyguard.compat.McaMobCompat.standIn(v)) return false;
        VillagerProfession p = v.getVillagerData().getProfession();
        return p != VillagerProfession.NONE && p != VillagerProfession.NITWIT;
    }

    /** A village pays one owner: the one whose headquarters there is oldest. */
    private static boolean olderRival(Seat seat, List<Seat> seats) {
        for (Seat other : seats) {
            if (other.id().equals(seat.id())) return false;
            if (!other.owner().equals(seat.owner()) && other.dimension().equals(seat.dimension())
                    && other.pos().distSqr(seat.pos()) < RIVAL_RADIUS * RIVAL_RADIUS) return true;
        }
        return false;
    }

    /** The owner's loaded guards, in a stable order so the same ones are always the free ones. */
    private static List<Guard> loadedGuards(MinecraftServer server, UUID owner) {
        List<Guard> out = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            out.addAll(level.getEntities(EntityTypeTest.forClass(Guard.class),
                    g -> g.isAlive() && GuardOwnership.isOwnedBy(g, owner)));
        }
        out.sort(Comparator.comparing(Entity::getUUID));
        return out;
    }

    // ==== The chest ====

    /** The nearest vanilla chest or barrel within {@link #CHEST_REACH} blocks of the headquarters. */
    @Nullable
    private static BlockPos findChest(ServerLevel level, BlockPos at) {
        BlockPos best = null;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-CHEST_REACH, -CHEST_REACH, -CHEST_REACH), at.offset(CHEST_REACH, CHEST_REACH, CHEST_REACH))) {
            BlockEntity be = level.getBlockEntity(p);
            if (!(be instanceof ChestBlockEntity) && !(be instanceof BarrelBlockEntity)) continue;
            if (best == null || p.distSqr(at) < best.distSqr(at)) best = p.immutable();
        }
        return best;
    }

    /** Puts a chest on solid ground in the nearest free spot beside the headquarters; null if there is none. */
    @Nullable
    private static BlockPos placeChest(ServerLevel level, BlockPos at) {
        BlockPos best = null;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 1, 2))) {
            if (p.getX() == at.getX() && p.getZ() == at.getZ()) continue; // never in the banner's own column
            if (!level.getBlockState(p).canBeReplaced() || !level.getFluidState(p).isEmpty()) continue;
            if (!level.getBlockState(p.above()).isAir()) continue; // or it could not be opened
            BlockPos under = p.below();
            if (!level.getBlockState(under).isFaceSturdy(level, under, net.minecraft.core.Direction.UP)) continue;
            if (best == null || p.distSqr(at) < best.distSqr(at)) best = p.immutable();
        }
        if (best == null || !level.setBlockAndUpdate(best, Blocks.CHEST.defaultBlockState())) return null;
        return best;
    }

    /** Puts {@code n} Tribute in the container; returns how many did not fit. */
    private static int insert(Container c, int n) {
        ItemStack one = new ItemStack(ModItems.TRIBUTE.get());
        int cap = Math.min(one.getMaxStackSize(), c.getMaxStackSize());
        for (int pass = 0; pass < 2; pass++) { // started stacks first, then empty slots
            for (int i = 0; i < c.getContainerSize() && n > 0; i++) {
                ItemStack s = c.getItem(i);
                if (pass == 0 ? !s.is(ModItems.TRIBUTE.get()) : !s.isEmpty()) continue;
                int put = Math.min(n, cap - s.getCount());
                if (put <= 0) continue;
                c.setItem(i, one.copyWithCount(s.getCount() + put));
                n -= put;
            }
        }
        c.setChanged();
        return n;
    }

    private static int count(Container c) {
        int n = 0;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            if (s.is(ModItems.TRIBUTE.get())) n += s.getCount();
        }
        return n;
    }

    /** Takes {@code n} Tribute, all or nothing. */
    private static boolean take(Container c, int n) {
        if (count(c) < n) return false;
        for (int i = 0; i < c.getContainerSize() && n > 0; i++) {
            if (!c.getItem(i).is(ModItems.TRIBUTE.get())) continue;
            n -= c.removeItem(i, n).getCount();
        }
        c.setChanged();
        return true;
    }

    private static void drop(ServerLevel level, BlockPos at, int n) {
        while (n > 0) {
            ItemStack s = new ItemStack(ModItems.TRIBUTE.get());
            s.setCount(Math.min(n, s.getMaxStackSize()));
            n -= s.getCount();
            Containers.dropItemStack(level, at.getX() + 0.5D, at.getY() + 1.0D, at.getZ() + 0.5D, s);
        }
    }

    // ==== The owner's morning line ====

    private static void tell(MinecraftServer server, Seat seat, Payday p) {
        ServerPlayer owner = server.getPlayerList().getPlayer(seat.owner());
        if (owner == null) return;
        MutableComponent line = Component.empty();
        if (p.tribute() > 0) line.append(Component.translatable("message.rallyguard.tribute.received", p.tribute(), p.workers()));
        else if (p.workers() > 0 && RallyConfig.on(RallyConfig.VILLAGE_TRIBUTE)) {
            line.append(Component.translatable(p.rival() ? "message.rallyguard.tribute.rival" : "message.rallyguard.tribute.unguarded"));
        }
        if (p.wages() > 0) {
            if (!line.getSiblings().isEmpty()) line.append(" ");
            if (p.paid()) line.append(Component.translatable("message.rallyguard.wages.paid", p.wages()));
            else {
                line.append(Component.translatable(p.weakened() > 0 ? "message.rallyguard.wages.weak" : "message.rallyguard.wages.unpaid",
                        p.wages(), p.unpaidDays()));
            }
        }
        if (line.getSiblings().isEmpty()) return; // nothing happened: no daily noise
        owner.sendSystemMessage(Component.literal("[" + seat.name() + "] ").withStyle(ChatFormatting.GOLD)
                .append(line.withStyle(p.paid() ? ChatFormatting.YELLOW : ChatFormatting.RED)));
    }

    // ==== Saved per owner ====

    private static final class Account {
        long day;
        int unpaid;
    }

    /** The last day settled and the unpaid mornings of every owner; overworld-backed like {@link HqRegistry}. */
    private static final class Ledger extends SavedData {
        private static final String DATA_ID = "rallyguard_village_tribute";
        private final Map<UUID, Account> accounts = new LinkedHashMap<>();

        static Ledger get(ServerLevel anyLevel) {
            return anyLevel.getServer().overworld().getDataStorage().computeIfAbsent(
                    new SavedData.Factory<>(Ledger::new, Ledger::load, null), DATA_ID);
        }

        private static Ledger load(CompoundTag tag, HolderLookup.Provider registries) {
            Ledger ledger = new Ledger();
            ListTag list = tag.getList("Accounts", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag t = list.getCompound(i);
                Account a = new Account();
                a.day = t.getLong("Day");
                a.unpaid = t.getInt("Unpaid");
                ledger.accounts.put(t.getUUID("Owner"), a);
            }
            return ledger;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            for (Map.Entry<UUID, Account> e : accounts.entrySet()) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Owner", e.getKey());
                t.putLong("Day", e.getValue().day);
                t.putInt("Unpaid", e.getValue().unpaid);
                list.add(t);
            }
            tag.put("Accounts", list);
            return tag;
        }

        /** The owner's account; a new one starts today, so its first Tribute comes tomorrow morning. */
        Account of(UUID owner, long today) {
            Account a = accounts.get(owner);
            if (a == null) {
                a = new Account();
                a.day = today;
                accounts.put(owner, a);
                setDirty();
            }
            return a;
        }
    }

    // ==== Self test ====

    /** Builds a village scene around {@code at} (open, solid ground), runs several mornings and removes all it placed. */
    public static List<String> selfTest(ServerLevel level, BlockPos at) {
        List<String> out = new ArrayList<>();
        List<Entity> made = new ArrayList<>();
        Map<BlockPos, net.minecraft.world.level.block.state.BlockState> before = new HashMap<>();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 1, 2))) before.put(p.immutable(), level.getBlockState(p));
        UUID owner = UUID.randomUUID(), rival = UUID.randomUUID();
        String dim = level.dimension().location().toString();
        HqRegistry hqs = HqRegistry.get(level);
        HqRegistry.Hq hq = hqs.create(owner, "Test", dim, at), late = hqs.create(rival, "Rival", dim, at.offset(10, 0, 0));
        Ledger ledger = Ledger.get(level);
        BlockPos chest = null;
        try {
            int already = level.getEntitiesOfClass(Villager.class, new AABB(at).inflate(RADIUS), VillageTribute::works).size();
            for (int i = 0; i < 7; i++) {
                Entity made0 = EntityType.byString("mca:male_villager").map(t -> (Entity) t.create(level)).orElseGet(() -> EntityType.VILLAGER.create(level)); // with MCA, its own people
                Villager v = made0 instanceof Villager w ? w : null;
                if (v == null) continue;
                v.setNoAi(true);
                v.setVillagerData(v.getVillagerData().setProfession(VillagerProfession.FARMER).setLevel(2));
                put(level, v, at.offset(i - 3, 0, 5), made);
            }
            int workers = already + 7;
            int expected = Math.max(1, workers / Math.max(1, RallyConfig.i(RallyConfig.VILLAGERS_PER_TRIBUTE, 1)));

            Payday p = settle(level, seatOf(level, hq), seats(level), ledger, 0);
            check(out, "tribute: no guard, no Tribute", p.tribute() == 0 && !p.guarded() && p.workers() == workers, p);

            guard(level, owner, at.offset(3, 0, 3), made);
            guard(level, rival, at.offset(12, 0, 3), made);
            p = settle(level, seatOf(level, hq), seats(level), ledger, 1);
            chest = p.chest();
            check(out, "tribute: " + workers + " workers give " + expected + " in a chest", p.tribute() == expected && chest != null
                    && level.getBlockEntity(chest) instanceof Container c && count(c) == expected, p);
            check(out, "wages: few guards cost nothing", p.wages() == 0 && p.paid(), p);

            Payday r = settle(level, seatOf(level, late), seats(level), ledger, 1);
            check(out, "tribute: the village pays only its oldest headquarters", r.rival() && r.tribute() == 0, r);

            int free = RallyConfig.i(RallyConfig.WAGES_FREE_GUARDS, 8);
            if (free <= 40) {
                for (int i = 1; i < free + 2; i++) guard(level, owner, at.offset(i % 8 - 4, 0, 7 + i / 8), made);
                p = settle(level, seatOf(level, hq), seats(level), ledger, 2);
                check(out, "wages: 2 extra guards cost 1, taken from the chest", p.wages() == 1 && p.paid() && chest != null
                        && level.getBlockEntity(chest) instanceof Container c && count(c) == 2 * expected - 1, p);

                for (Entity e : made) if (e instanceof Villager) e.discard(); // no village any more, and an empty chest
                if (chest != null && level.getBlockEntity(chest) instanceof Container c) c.clearContent();
                int grace = Math.max(1, RallyConfig.i(RallyConfig.WAGES_GRACE_DAYS, 3));
                if (already == 0 && grace <= 30) {
                    boolean early = false;
                    for (int d = 1; d <= grace; d++) {
                        p = settle(level, seatOf(level, hq), seats(level), ledger, 2 + d);
                        early |= d < grace && p.weakened() > 0;
                    }
                    List<Guard> mine = loadedGuards(level.getServer(), owner);
                    long weak = mine.stream().filter(g -> g.hasEffect(MobEffects.WEAKNESS) && g.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)).count();
                    check(out, "wages: weak only after " + grace + " unpaid mornings, and only the extra guards",
                            !early && !p.paid() && p.unpaidDays() == grace && weak == 2 && mine.size() == free + 2, p);
                    if (chest != null && level.getBlockEntity(chest) instanceof Container c) insert(c, 1);
                    p = settle(level, seatOf(level, hq), seats(level), ledger, 99);
                    check(out, "wages: paying once clears the debt", p.paid() && p.unpaidDays() == 0, p);
                }
            }
        } catch (RuntimeException e) {
            out.add("FAIL tribute: " + e);
        } finally {
            for (Entity e : made) e.discard();
            if (chest != null && level.getBlockEntity(chest) instanceof Container c) c.clearContent();
            before.forEach((pos, state) -> {
                if (level.getBlockState(pos) != state) level.setBlockAndUpdate(pos, state);
            });
            hqs.delete(hq);
            hqs.delete(late);
            ledger.accounts.remove(owner);
            ledger.accounts.remove(rival);
            ledger.setDirty();
        }
        return out;
    }

    private static Seat seatOf(ServerLevel level, HqRegistry.Hq hq) {
        for (Seat s : seats(level)) if (s.id().equals(hq.id)) return s;
        throw new IllegalStateException("headquarters not registered");
    }

    private static void guard(ServerLevel level, UUID owner, BlockPos pos, List<Entity> made) {
        Guard g = GuardEntityType.GUARD.get().create(level);
        if (g == null) return;
        g.setOwnerId(owner);
        g.setNoAi(true);
        put(level, g, pos, made);
    }

    private static void put(ServerLevel level, Entity e, BlockPos pos, List<Entity> made) {
        e.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        e.setInvulnerable(true);
        if (level.addFreshEntity(e)) made.add(e);
    }

    private static void check(List<String> out, String what, boolean ok, Payday got) {
        out.add(ok ? "PASS " + what : "FAIL " + what + " -> " + got);
    }
}
