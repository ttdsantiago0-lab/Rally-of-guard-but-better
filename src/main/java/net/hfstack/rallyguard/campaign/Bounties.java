package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-31: wanted. The markets pay for the heads of the bands' chiefs, more the stronger the band, to whoever gets there first; the
 * poster says which way. A player may put a price on another, and it is paid only for a fall in open war.
 */
public final class Bounties {
    static final int SHOWN = 5, LEAST = 3, MOST = 640;
    private static final double REACH = 2500.0D;

    record Price(UUID on, UUID by, int n) {
    }

    /** What the markets give for a band's chief. */
    static int worth(Bands.Band b) {
        return Math.min(24, 3 + b.power * 2 / 3);
    }

    /** The heads a market pays for: bands at large around it, nearest first. */
    static List<Bands.Band> wanted(ServerLevel level, Vec3 from) {
        return Bands.Book.get(level).bands.values().stream()
                .filter(b -> b.kind != Bands.Kind.MILITIA && b.parent == null && b.dimension.equals(Kit.dimension(level)) && Kit.flat(from, Vec3.atCenterOf(b.pos)) < REACH)
                .sorted(Comparator.comparingDouble(b -> Kit.flat(from, Vec3.atCenterOf(b.pos)))).limit(SHOWN).toList();
    }

    private static void reward(ServerLevel level, UUID who, int n) {
        ServerPlayer p = Kit.player(level.getServer(), who);
        if (p == null) {
            Book.get(level).owed.merge(who, n, Integer::sum);
            Book.get(level).setDirty();
        } else {
            Kit.give(p, new ItemStack(ModItems.TRIBUTE.get()), n);
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        Entity by = event.getSource().getEntity();
        UUID killer = by instanceof Player p ? p.getUUID() : by instanceof Guard k ? GuardOwnership.getOwner(k) : null;
        if (killer == null || Bands.isBand(level, killer)) return;
        if (event.getEntity() instanceof Guard g && Chiefs.is(g)) {
            Bands.Band b = Bands.byId(level, GuardOwnership.getOwner(g));
            if (b == null || b.kind == Bands.Kind.MILITIA) return;
            int n = worth(b);
            reward(level, killer, n);
            Kit.tell(level.getServer(), killer, Kit.text("bounty.head", g.getName(), b.name, n).withStyle(ChatFormatting.GOLD));
        } else if (event.getEntity() instanceof ServerPlayer p && WarRegistry.atWar(level, killer, p.getUUID())) {
            Book book = Book.get(level);
            int n = 0;
            for (Price x : List.copyOf(book.prices)) if (x.on.equals(p.getUUID()) && !x.by.equals(killer)) {
                n += x.n;
                book.prices.remove(x);
            }
            if (n == 0) return;
            book.setDirty();
            reward(level, killer, n);
            String who = Chronicle.playerName(level.getServer(), killer);
            level.getServer().getPlayerList().broadcastSystemMessage(Kit.text("bounty.paid", who, p.getDisplayName(), n).withStyle(ChatFormatting.GOLD), false);
            Chronicle.add(level, "bounty", who, p.getGameProfile().getName(), String.valueOf(n));
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Book book = Book.get(p.serverLevel());
        Integer n = book.owed.remove(p.getUUID());
        if (n == null) return;
        book.setDirty();
        Kit.give(p, new ItemStack(ModItems.TRIBUTE.get()), n);
        p.sendSystemMessage(Kit.text("bounty.owed", n).withStyle(ChatFormatting.GOLD));
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("recompensa")
                .then(Commands.literal("rastro").then(Commands.argument("numero", IntegerArgumentType.integer(1, SHOWN)).executes(c -> trail(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "numero")))))
                .then(Commands.literal("poner").then(Commands.argument("jugador", EntityArgument.player()).then(Commands.argument("tributo", IntegerArgumentType.integer(LEAST, MOST))
                        .executes(c -> put(c.getSource().getPlayerOrException(), EntityArgument.getPlayer(c, "jugador"), IntegerArgumentType.getInteger(c, "tributo")))))));
    }

    /** Which way: from here on it is a band one knows of, with its place in the panel. */
    private static int trail(ServerPlayer p, int n) {
        Markets.Market m = Markets.near(p, Markets.REACH);
        if (m == null) return Kit.fail(p, "market.none", (int) Markets.REACH);
        List<Bands.Band> all = wanted(p.serverLevel(), m.at());
        if (n > all.size()) return Kit.fail(p, "bounty.none");
        Bands.Band b = all.get(n - 1);
        if (b.known.add(p.getUUID())) Bands.Book.get(p.serverLevel()).setDirty();
        Vec3 at = Vec3.atCenterOf(b.pos);
        return Kit.ok(p, "bounty.trail", b.name, Math.round(Kit.flat(p.position(), at)), Kit.heading(p.position(), at), b.pos.getX(), b.pos.getZ(), worth(b));
    }

    private static int put(ServerPlayer p, ServerPlayer on, int n) {
        if (on == p) return Kit.fail(p, "bounty.self");
        if (!p.hasInfiniteMaterials() && !Kit.pay(p, n)) return Kit.fail(p, "prison.poor", n);
        Book book = Book.get(p.serverLevel());
        book.prices.add(new Price(on.getUUID(), p.getUUID(), n));
        book.setDirty();
        p.server.getPlayerList().broadcastSystemMessage(Kit.text("bounty.put", p.getDisplayName(), on.getDisplayName(), n, on(p.serverLevel(), on.getUUID())).withStyle(ChatFormatting.RED), false);
        return 1;
    }

    static int on(ServerLevel level, UUID who) {
        return Book.get(level).prices.stream().filter(x -> x.on.equals(who)).mapToInt(Price::n).sum();
    }

    /** Everyone with a price on them, and how much. */
    static Map<UUID, Integer> players(ServerLevel level) {
        Map<UUID, Integer> out = new HashMap<>();
        for (Price x : Book.get(level).prices) out.merge(x.on, x.n, Integer::sum);
        return out;
    }

    static final class Book extends SavedData {
        final List<Price> prices = new ArrayList<>();
        final Map<UUID, Integer> owed = new HashMap<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_bounties");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Prices", Tag.TAG_COMPOUND)) b.prices.add(new Price(((CompoundTag) x).getUUID("On"), ((CompoundTag) x).getUUID("By"), ((CompoundTag) x).getInt("N")));
            for (Tag x : tag.getList("Owed", Tag.TAG_COMPOUND)) b.owed.put(((CompoundTag) x).getUUID("P"), ((CompoundTag) x).getInt("N"));
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag(), o = new ListTag();
            for (Price x : prices) {
                CompoundTag t = new CompoundTag();
                t.putUUID("On", x.on);
                t.putUUID("By", x.by);
                t.putInt("N", x.n);
                l.add(t);
            }
            owed.forEach((id, n) -> {
                CompoundTag t = new CompoundTag();
                t.putUUID("P", id);
                t.putInt("N", n);
                o.add(t);
            });
            tag.put("Prices", l);
            tag.put("Owed", o);
            return tag;
        }
    }
}
