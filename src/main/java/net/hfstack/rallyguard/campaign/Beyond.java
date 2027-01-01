package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 2027-01-01 (David: "Nether sí; y cuando lleguen al End, una posibilidad en el tiempo de una facción allá"). The people of
 * the Ashes live where somebody goes in the Nether: camps with mines around them and a ballista of their own. Nobody lives in
 * the End until a player has been there and the dragon is dead; from the fourth morning on, one morning or another, the people
 * of the Void settle on the main island with a fortress, the strongest band there is. They know who woke them: now and then a
 * party steps out of thin air at the headquarters of whoever has been there and isn't their friend.
 */
public final class Beyond {
    private static final int MOST_ASH = 6, WAIT = 4;
    private static final float SETTLES = 0.22F, VISITS = 0.10F;

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 200 != 37 || !RallyConfig.on(RallyConfig.DIMENSIONS) || !RallyConfig.on(RallyConfig.BANDS)) return;
        Book book = Book.get(server.overworld());
        long day = server.overworld().getDayTime() / 24000L;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.isSpectator()) continue;
            if (p.level().dimension() == Level.END && book.been.add(p.getUUID())) {
                if (book.since < 0) book.since = day;
                book.setDirty();
            }
            if (p.level().dimension() == Level.NETHER && server.getTickCount() % 1200 == 37 && p.serverLevel().random.nextInt(4) == 0) ashes(p.serverLevel(), p.position());
        }
        if (book.day == day) return;
        boolean first = book.day < 0;
        book.day = day;
        book.setDirty();
        if (!first) morning(server, book, day);
    }

    /** A camp of the Ashes 130 to 300 blocks away, unless there is one about already. */
    static Bands.Band ashes(ServerLevel level, Vec3 at) {
        List<Bands.Band> all = Bands.Book.get(level).bands.values().stream().filter(b -> b.culture == Culture.ASH).toList();
        if (all.size() >= MOST_ASH || all.stream().anyMatch(b -> Kit.flat(at, Vec3.atCenterOf(b.pos)) < 500.0D)) return null;
        double a = level.random.nextDouble() * Math.PI * 2.0D, d = 130.0D + level.random.nextInt(170);
        BlockPos q = BlockPos.containing(at.x + Math.cos(a) * d, at.y, at.z + Math.sin(a) * d);
        Bands.Band b = Bands.create(level, q, level.random.nextInt(4) == 0 ? Bands.Kind.MILITIA : level.random.nextBoolean() ? Bands.Kind.BANDITS : Bands.Kind.GUERRILLA, Culture.ASH);
        b.power = Math.max(b.power, 7 + level.random.nextInt(4));
        b.treasury += 8;
        return b;
    }

    private static void morning(MinecraftServer server, Book book, long day) {
        ServerLevel end = server.getLevel(Level.END);
        if (end == null || book.since < 0) return;
        Bands.Band there = Bands.Book.get(end).bands.values().stream().filter(b -> b.culture == Culture.VOID && b.parent == null).findFirst().orElse(null);
        if (there == null) {
            if (book.settled) { // they were driven out: the wait starts again, longer
                book.settled = false;
                book.since = day + 6;
                return;
            }
            if (day - book.since < WAIT || end.random.nextFloat() >= SETTLES) return;
            if (settle(end) == null) return;
            book.settled = true;
            server.getPlayerList().broadcastSystemMessage(Kit.text("beyond.fires").withStyle(ChatFormatting.LIGHT_PURPLE), false);
            Chronicle.add(server.overworld(), "void", "");
            return;
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!book.been.contains(p.getUUID()) || server.overworld().random.nextFloat() >= VISITS || Diplomacy.fame(p.serverLevel(), p.getUUID(), Culture.VOID) >= 20) continue;
            long now = server.overworld().getGameTime();
            if (!there.hostileTo(p.getUUID(), now)) continue;
            visit(p.serverLevel(), there, p.getUUID());
        }
    }

    /** From nowhere, at the headquarters. */
    static boolean visit(ServerLevel level, Bands.Band b, UUID who) {
        HqRegistry.Hq h = HqRegistry.get(level).ownedBy(who).stream().filter(x -> x.dimension.equals(Kit.dimension(level))).findFirst().orElse(null);
        if (h == null || !Bands.raid(level, b, who, h.pos, 1)) return false;
        Kit.tell(level.getServer(), who, Kit.text("beyond.rift", b.name).withStyle(ChatFormatting.DARK_PURPLE));
        net.hfstack.rallyguard.power.Relics.sound(level, Vec3.atCenterOf(h.pos), net.minecraft.sounds.SoundEvents.END_PORTAL_SPAWN, 0.8F);
        return true;
    }

    /** On the main island, between the pillars and the edge; not while the dragon is alive. */
    static Bands.Band settle(ServerLevel end) {
        if (end.getDragonFight() != null && !end.getDragonFight().hasPreviouslyKilledDragon() || !end.getDragons().stream().filter(EnderDragon::isAlive).toList().isEmpty()) return null;
        double a = end.random.nextDouble() * Math.PI * 2.0D;
        BlockPos q = BlockPos.containing(Math.cos(a) * 70.0D, 62.0D, Math.sin(a) * 70.0D);
        Bands.Band b = Bands.create(end, q, Bands.Kind.GUERRILLA, Culture.VOID);
        b.power = 16 + end.random.nextInt(4);
        b.treasury = 28;
        Bands.dirty(end);
        return b;
    }

    /** What guards a camp beyond, once it stands: a belt of mines with a way in, and a ballista with somebody at it. */
    static void defend(ServerLevel level, Bands.Band b, BlockPos c) {
        if (b.culture == Culture.ASH) for (int i = 0, laid = 0; i < 90 && laid < 15; i++) {
            double a = Math.PI * 2.0D * i / 18 + 0.2D, r = 14.0D + i / 18 + level.random.nextInt(3); // more rounds where the ground is broken
            if (Math.abs(Math.sin(a)) < 0.25D) continue; // where their own come and go
            BlockPos q = Kit.ground(level, c.getX() + Math.cos(a) * r, c.getZ() + Math.sin(a) * r);
            var mine = ModBlocks.MINE.get().defaultBlockState();
            if (q == null || Math.abs(q.getY() - c.getY()) > 5 || !level.getBlockState(q).isAir() || !mine.canSurvive(level, q)) continue;
            level.setBlock(q, mine, Block.UPDATE_ALL);
            laid++;
            if (level.getBlockEntity(q) instanceof net.hfstack.rallyguard.block.MineBlockEntity be) be.setOwner(b.id);
        }
        if (b.power < 8) return;
        BlockPos q = Kit.ground(level, c.getX() + 8, c.getZ());
        if (q == null || Math.abs(q.getY() - c.getY()) > 4) return;
        Catapults.add(level, Catapults.Kind.BALLISTA, b.id, q, 0.0F);
        BlockPos box = Kit.ground(level, q.getX() + 2, q.getZ() + 2);
        if (box != null && Camps.put(level, box, net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState()) && level.getBlockEntity(box) instanceof net.minecraft.world.Container chest) {
            chest.setItem(0, new ItemStack(Items.ARROW, 64));
            chest.setItem(4, new ItemStack(b.culture == Culture.VOID ? Items.ENDER_PEARL : Items.BLAZE_ROD, 4 + level.random.nextInt(6)));
            chest.setItem(8, new ItemStack(b.culture == Culture.VOID ? Items.SHULKER_SHELL : Items.ANCIENT_DEBRIS, 1 + level.random.nextInt(2)));
            if (b.culture == Culture.VOID) chest.setItem(13, new ItemStack(Items.ELYTRA));
            chest.setChanged();
        }
        for (UUID id : b.members) if (level.getEntity(id) instanceof Guard g && !Chiefs.is(g) && !g.isPassenger() && !net.hfstack.rallyguard.power.Schools.is(g)) {
            g.moveTo(q.getX() + 1.5D, q.getY(), q.getZ() - 1.5D);
            net.hfstack.rallyguard.order.GuardModes.postHere(g);
            Kit.later(level.getServer(), 20, () -> g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.RAMROD.get())));
            break;
        }
    }

    static final class Book extends SavedData {
        final Set<UUID> been = new HashSet<>();
        long since = -1, day = -1;
        boolean settled;

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_beyond");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            b.since = tag.getLong("Since");
            b.day = tag.getLong("Day");
            b.settled = tag.getBoolean("Settled");
            for (var x : tag.getList("Been", net.minecraft.nbt.Tag.TAG_INT_ARRAY)) b.been.add(net.minecraft.nbt.NbtUtils.loadUUID(x));
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putLong("Since", since);
            tag.putLong("Day", day);
            tag.putBoolean("Settled", settled);
            net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
            for (UUID id : been) l.add(net.minecraft.nbt.NbtUtils.createUUID(id));
            tag.put("Been", l);
            return tag;
        }
    }
}
