package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.faction.Look;
import net.hfstack.rallyguard.friends.Arena;
import net.hfstack.rallyguard.friends.Duels;
import net.hfstack.rallyguard.friends.GiftGuard;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.power.Necromancer;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-31 (David): prisoners. Between people at war, some of those who would fall are taken instead. What to do with them is the
 * captor's business: ransom at a market, a place in the ranks, the arena - where they fight for their freedom - or the road. A
 * player's own guard taken by another player isn't lost: it can be paid for at any time, and never sold to a third.
 */
public final class Prisoners {
    static final int MOST = 8;
    static final float TAKEN = 0.3F;
    /** Self-test: always. */
    static boolean always;

    static final class Held {
        UUID captor, from;
        String name = "", side = "";
        int rank, price;
        /** Whether they were a player's. */
        boolean ours;
        CompoundTag guard = new CompoundTag();
    }

    // ==== Taken ====

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Guard g) || !(g.level() instanceof ServerLevel level) || !RallyConfig.on(RallyConfig.MISSIONS)) return;
        Entity by = event.getSource().getEntity();
        UUID captor = by instanceof Player p ? p.getUUID() : by instanceof Guard k ? GuardOwnership.getOwner(k) : null, from = GuardOwnership.getOwner(g);
        if (captor == null || from == null || captor.equals(from) || Bands.isBand(level, captor) || Chiefs.is(g) || Necromancer.risen(g) || Duels.inDuel(g) || Arena.fighting(g) || Travel.busy(g)
                || !WarRegistry.atWar(level, captor, from) || !always && level.random.nextFloat() >= TAKEN) return;
        Book book = Book.get(level);
        if (book.of(captor).size() >= MOST) return;
        event.setCanceled(true);
        take(level, book, g, captor, from, by);
    }

    @Nullable
    static Held take(ServerLevel level, Book book, Guard g, UUID captor, UUID from, @Nullable Entity by) {
        g.setHealth(Math.max(4.0F, g.getMaxHealth() * 0.4F));
        g.removeAllEffects();
        g.clearFire();
        g.getPersistentData().remove(Pirates.TAG);
        Bands.Band b = Bands.byId(level, from);
        Held h = new Held();
        h.captor = captor;
        h.from = from;
        h.name = g.getName().getString();
        h.rank = Veterancy.rank(g);
        h.price = Math.max(2, Markets.worth(g));
        h.ours = b == null;
        h.side = b != null ? b.name : Chronicle.playerName(level.getServer(), from);
        var at = g.position();
        CompoundTag tag = Travel.pack(g);
        if (tag == null) return null;
        h.guard = tag;
        book.all.add(h);
        book.setDirty();
        level.sendParticles(ParticleTypes.POOF, at.x, at.y + 1.0D, at.z, 16, 0.3D, 0.5D, 0.3D, 0.02D);
        if (b != null) Bands.fallen(level, g, captor, by);
        Kit.tell(level.getServer(), captor, Kit.text("prison.taken", h.name, h.side).withStyle(ChatFormatting.GOLD));
        if (h.ours) Kit.tell(level.getServer(), from, Kit.text("prison.lost", h.name, Chronicle.playerName(level.getServer(), captor), h.price).withStyle(ChatFormatting.RED));
        return h;
    }

    // ==== What to do with them ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("prisionero")
                .then(one("rescate", Prisoners::ransom)).then(one("alistar", Prisoners::enlist)).then(one("soltar", Prisoners::free)).then(one("pagar", Prisoners::pay))
                .then(Commands.literal("arena").executes(c -> trial(c.getSource().getPlayerOrException()))));
    }

    private interface Act {
        int run(ServerPlayer p, Held h);
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> one(String word, Act act) {
        return Commands.literal(word).then(Commands.argument("numero", IntegerArgumentType.integer(1, 99)).executes((CommandContext<CommandSourceStack> c) -> number(c, word, act)));
    }

    private static int number(CommandContext<CommandSourceStack> c, String word, Act act) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Book b = Book.get(p.serverLevel());
        List<Held> list = word.equals("pagar") ? b.lost(p.getUUID()) : b.of(p.getUUID());
        int n = IntegerArgumentType.getInteger(c, "numero");
        return n > list.size() ? Kit.fail(p, "prison.nobody") : act.run(p, list.get(n - 1));
    }

    private static void gone(ServerLevel level, Held h) {
        Book.get(level).all.remove(h);
        Book.get(level).setDirty();
    }

    private static int ransom(ServerPlayer p, Held h) {
        if (h.ours) return Kit.fail(p, "prison.theirs", h.side);
        Markets.Market m = Markets.near(p, Markets.REACH);
        if (m == null) return Kit.fail(p, "market.none", (int) Markets.REACH);
        gone(p.serverLevel(), h);
        Markets.credit(p.serverLevel(), m, p.getUUID(), h.price);
        return Kit.ok(p, "prison.ransomed", h.name, h.side, h.price);
    }

    private static int enlist(ServerPlayer p, Held h) {
        if (h.ours) return Kit.fail(p, "prison.theirs", h.side);
        if (Kit.full(p, 1)) return Kit.fail(p, "full");
        if (!p.hasInfiniteMaterials() && !Kit.pay(p, h.price)) return Kit.fail(p, "prison.poor", h.price);
        Guard g = join(p.serverLevel(), h, p.getUUID(), p.position());
        if (g == null) return Kit.fail(p, "market.no_room");
        gone(p.serverLevel(), h);
        return Kit.ok(p, "prison.enlisted", h.name);
    }

    @Nullable
    private static Guard join(ServerLevel level, Held h, UUID to, net.minecraft.world.phys.Vec3 at) {
        Guard g = Travel.unpack(level, h.guard, at);
        if (g == null) return null;
        Look.Worn w = Look.of(g);
        if (w != null) Look.wear(g, w.culture(), w.tier(), Look.Mark.NONE); // the ribbon of the other side comes off
        g.getPersistentData().remove("rallyguard:raider");
        GiftGuard.transfer(level, g, to);
        net.hfstack.rallyguard.contract.StanceRegistry.get(level).setStance(g.getUUID(), net.hfstack.rallyguard.contract.Stance.DEFENSIVE);
        net.hfstack.rallyguard.order.GuardModes.postHere(g);
        return g;
    }

    /** Sent home. A band remembers it: two days' truce. */
    private static int free(ServerPlayer p, Held h) {
        ServerLevel level = p.serverLevel();
        gone(level, h);
        if (h.ours) {
            home(level, h);
            Kit.tell(level.getServer(), h.from, Kit.text("prison.back", h.name, p.getDisplayName()).withStyle(ChatFormatting.GOLD));
            return Kit.ok(p, "prison.freed", h.name);
        }
        Bands.Band b = Bands.byId(level, h.from);
        if (b == null) return Kit.ok(p, "prison.freed", h.name);
        Bands.thank(level, b, p.getUUID());
        return Kit.ok(p, "prison.thanks", h.name, b.name);
    }

    private static void home(ServerLevel level, Held h) {
        ServerPlayer owner = Kit.player(level.getServer(), h.from);
        BlockPos at = HqRegistry.get(level).ownedBy(h.from).stream().findFirst().map(x -> x.pos).orElse(owner != null ? owner.blockPosition() : level.getSharedSpawnPos());
        ServerLevel where = HqRegistry.get(level).ownedBy(h.from).stream().findFirst().map(x -> Kit.level(level.getServer(), x.dimension)).orElse(owner != null ? owner.serverLevel() : level);
        Travel.arrive(where == null ? level : where, at, h.guard);
    }

    /** One's own guard, back from somebody's cells: the captor is paid at once, or when they next come. */
    private static int pay(ServerPlayer p, Held h) {
        if (!p.hasInfiniteMaterials() && !Kit.pay(p, h.price)) return Kit.fail(p, "prison.poor", h.price);
        ServerLevel level = p.serverLevel();
        gone(level, h);
        home(level, h);
        Book b = Book.get(level);
        b.owed.merge(h.captor, h.price, Integer::sum);
        ServerPlayer captor = Kit.player(level.getServer(), h.captor);
        if (captor != null) collect(captor);
        return Kit.ok(p, "prison.paid", h.name, h.price);
    }

    private static void collect(ServerPlayer p) {
        Book b = Book.get(p.serverLevel());
        Integer n = b.owed.remove(p.getUUID());
        if (n == null) return;
        b.setDirty();
        Kit.give(p, new net.minecraft.world.item.ItemStack(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get()), n);
        p.sendSystemMessage(Kit.text("prison.ransom_in", n).withStyle(ChatFormatting.GOLD));
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) collect(p);
    }

    /** All of a band's people one holds, against one's own chosen guards, on one's own sand. If they win they are free, and stay. */
    private static int trial(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        List<Held> men = Book.get(level).of(p.getUUID()).stream().filter(h -> !h.ours).limit(6).toList();
        if (men.isEmpty()) return Kit.fail(p, "prison.nobody");
        List<Guard> mine = Kit.chosen(p, 40.0D, 10);
        if (mine.isEmpty()) return Kit.fail(p, "no_guards");
        String why = Arena.trial(level, p, mine, men.stream().map(h -> h.guard).toList(), (won, guards) -> {
            Map<UUID, Guard> by = new HashMap<>();
            for (Guard g : guards) by.put(g.getUUID(), g);
            int n = 0;
            for (Held h : men) {
                Guard g = by.get(h.guard.getUUID("UUID"));
                CompoundTag tag = g == null ? null : Travel.pack(g);
                if (tag != null) h.guard = tag;
                if (!won) {
                    Book.get(level).all.add(h); // back to the cells
                    continue;
                }
                if (join(level, h, p.getUUID(), g == null ? p.position() : g.position()) != null) n++;
            }
            Book.get(level).setDirty();
            Kit.tell(level.getServer(), p.getUUID(), won ? Kit.text("prison.champions", n).withStyle(ChatFormatting.GOLD) : Kit.text("prison.back_cells").withStyle(ChatFormatting.GRAY));
        });
        if (why != null) return Kit.fail(p, why);
        Book.get(level).all.removeAll(men);
        Book.get(level).setDirty();
        return Kit.ok(p, "prison.trial", men.size(), mine.size());
    }

    // ==== Saved ====

    static final class Book extends SavedData {
        final List<Held> all = new ArrayList<>();
        final Map<UUID, Integer> owed = new HashMap<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_prisoners");
        }

        List<Held> of(UUID captor) {
            return all.stream().filter(h -> h.captor.equals(captor)).toList();
        }

        List<Held> lost(UUID owner) {
            return all.stream().filter(h -> h.ours && h.from.equals(owner)).toList();
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("All", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Held h = new Held();
                h.captor = t.getUUID("Captor");
                h.from = t.getUUID("From");
                h.name = t.getString("Name");
                h.side = t.getString("Side");
                h.rank = t.getInt("Rank");
                h.price = t.getInt("Price");
                h.ours = t.getBoolean("Ours");
                h.guard = t.getCompound("Guard");
                b.all.add(h);
            }
            for (Tag x : tag.getList("Owed", Tag.TAG_COMPOUND)) b.owed.put(((CompoundTag) x).getUUID("P"), ((CompoundTag) x).getInt("N"));
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag(), o = new ListTag();
            for (Held h : all) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Captor", h.captor);
                t.putUUID("From", h.from);
                t.putString("Name", h.name);
                t.putString("Side", h.side);
                t.putInt("Rank", h.rank);
                t.putInt("Price", h.price);
                t.putBoolean("Ours", h.ours);
                t.put("Guard", h.guard);
                l.add(t);
            }
            owed.forEach((id, n) -> {
                CompoundTag t = new CompoundTag();
                t.putUUID("P", id);
                t.putInt("N", n);
                o.add(t);
            });
            tag.put("All", l);
            tag.put("Owed", o);
            return tag;
        }
    }
}
