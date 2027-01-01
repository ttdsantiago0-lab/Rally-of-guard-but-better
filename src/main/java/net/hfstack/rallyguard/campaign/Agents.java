package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.ForceRegistry;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.GuardRoster;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 2027-01-01 (David, D-0026 and D-0028; his list of 2026-10-04): people who work away from the army.
 * <ul>
 *     <li><b>Spy</b> ({@code /espia ver <whom>}): goes among another player's people, or a band's, and comes back with their
 *     numbers, ranks, Tribute and the plan under way. Every guard over there is a pair of eyes; rank helps. Caught by a
 *     player, they are a prisoner; by a band, they don't come back.</li>
 *     <li><b>Bribe</b> ({@code /espia sobornar <whom>}): 10 Tribute for the one who is least happy there
 *     ({@link Loyalty}). Only with the other player online, and with a war on.</li>
 *     <li><b>Messenger</b> ({@code /mensajero <squad>}): rides to a squad that is far away, loaded or not, and it marches to
 *     where you were. Bands may stop the messenger on the way; then nobody comes, and you aren't told until later.</li>
 * </ul>
 * All of them travel off the map, as scouts do ({@link Missions}).
 */
public final class Agents {
    private static final int BRIBE = 10;
    private static final double SPEED = 5.0D;

    enum Kind {SPY, BRIBE, MESSAGE, MARCH}

    static final class Job {
        Kind kind;
        UUID owner, foe;
        String name = "", dimension = "", word = "";
        int rank, ticks;
        boolean back, caught;
        BlockPos from = BlockPos.ZERO, to = BlockPos.ZERO;
        CompoundTag guard = new CompoundTag();
        /** What they will tell when they are home; and, on a march, who comes. */
        final List<MutableComponent> news = new ArrayList<>();
        final List<CompoundTag> men = new ArrayList<>();
    }

    // ==== Commands ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("espia")
                .then(Commands.literal("ver").then(whom(Kind.SPY))).then(Commands.literal("sobornar").then(whom(Kind.BRIBE))));
        event.getDispatcher().register(Commands.literal("mensajero").then(Commands.argument("escuadra", StringArgumentType.greedyString())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(c.getSource().getPlayer() == null ? List.of() : SquadRegistry.get(c.getSource().getLevel()).squadsOwnedBy(c.getSource().getPlayer().getUUID()).stream().map(s -> s.name).toList(), b)).executes(Agents::message)));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> whom(Kind k) {
        return Commands.argument("quien", StringArgumentType.greedyString()).suggests((c, b) -> {
            List<String> all = new ArrayList<>(Bands.names(c));
            ServerPlayer me = c.getSource().getPlayer();
            if (me != null) for (ServerPlayer p : me.server.getPlayerList().getPlayers()) if (p != me) all.add(p.getGameProfile().getName());
            return SharedSuggestionProvider.suggest(all, b);
        }).executes(c -> spy(c, k));
    }

    private static int spy(CommandContext<CommandSourceStack> c, Kind k) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.SPIES)) return Kit.fail(p, "off");
        String whom = StringArgumentType.getString(c, "quien").strip();
        ServerPlayer foe = level.getServer().getPlayerList().getPlayerByName(whom);
        Bands.Band b = foe == null ? Bands.named(level, whom) : null;
        UUID id = foe != null ? foe.getUUID() : b != null && b.known.contains(p.getUUID()) ? b.id : null;
        if (id == null || id.equals(p.getUUID())) return Kit.fail(p, "spy.who");
        BlockPos to = b != null ? b.pos : HqRegistry.get(level).ownedBy(id).stream().filter(h -> h.dimension.equals(Kit.dimension(level))).findFirst().map(h -> h.pos).orElse(foe == null ? null : foe.blockPosition());
        if (to == null) return Kit.fail(p, "spy.who");
        if (k == Kind.BRIBE && foe != null && !WarRegistry.atWar(level, p.getUUID(), id)) return Kit.fail(p, "spy.war");
        Guard g = Kit.chosen(p, 32.0D, 40).stream().filter(x -> !Travel.busy(x) && !net.hfstack.rallyguard.power.Necromancer.risen(x)).max(Comparator.comparingInt(x -> (Veterancy.has(x, net.hfstack.rallyguard.veterancy.Trait.SCOUT) ? 2 : 0) + Veterancy.rank(x))).orElse(null);
        if (g == null) return Kit.fail(p, "no_guards");
        if (k == Kind.BRIBE && !p.hasInfiniteMaterials() && !Kit.pay(p, BRIBE)) return Kit.fail(p, "spy.poor", BRIBE);
        Job j = leave(level, p.getUUID(), g, k, to);
        if (j == null) return Kit.fail(p, "no_guards");
        j.foe = id;
        j.word = whom;
        return Kit.ok(p, "spy.go." + k.name().toLowerCase(java.util.Locale.ROOT), j.name, whom, minutes(j.ticks * 2));
    }

    private static long minutes(int ticks) {
        return Math.max(1, Math.round(ticks / 1200.0D));
    }

    @Nullable
    static Job leave(ServerLevel level, UUID owner, Guard g, Kind k, BlockPos to) {
        Job j = new Job();
        j.kind = k;
        j.owner = owner;
        j.name = g.getDisplayName().getString();
        j.rank = Veterancy.rank(g) + (Veterancy.has(g, net.hfstack.rallyguard.veterancy.Trait.SCOUT) ? 1 : 0);
        j.dimension = Kit.dimension(level);
        j.from = g.blockPosition();
        j.to = to;
        j.ticks = (int) (300 + Kit.flat(g.position(), Vec3.atCenterOf(to)) / SPEED * 20.0D);
        level.sendParticles(ParticleTypes.SMOKE, g.getX(), g.getY(1.0D), g.getZ(), 16, 0.3D, 0.6D, 0.3D, 0.01D);
        Travel.setBusy(g, "agent");
        CompoundTag t = Travel.pack(g);
        if (t == null) return null;
        j.guard = t;
        Book b = Book.get(level);
        b.jobs.add(j);
        b.setDirty();
        return j;
    }

    private static int message(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.SPIES)) return Kit.fail(p, "off");
        String name = StringArgumentType.getString(c, "escuadra").strip();
        Set<UUID> men = SquadRegistry.get(level).membersOf(p.getUUID(), name);
        Map<UUID, GuardRoster.Entry> seen = GuardRoster.get(level).entriesOwnedBy(p.getUUID());
        BlockPos at = men.stream().map(seen::get).filter(e -> e != null && e.pos != null && e.dimension.equals(Kit.dimension(level))).map(e -> e.pos).findFirst().orElse(null);
        if (men.isEmpty() || at == null) return Kit.fail(p, "message.no_squad", name);
        Guard g = Kit.chosen(p, 32.0D, 40).stream().filter(x -> !Travel.busy(x) && !men.contains(x.getUUID())).max(Comparator.comparingInt((Guard x) -> x.getVehicle() != null ? 1 : 0)).orElse(null);
        if (g == null) return Kit.fail(p, "no_guards");
        boolean rides = g.getVehicle() != null;
        Job j = leave(level, p.getUUID(), g, Kind.MESSAGE, at);
        if (j == null) return Kit.fail(p, "no_guards");
        if (rides) j.ticks /= 2;
        j.word = name;
        j.from = p.blockPosition();
        return Kit.ok(p, "message.go", j.name, name, minutes(j.ticks), Math.round(Kit.flat(p.position(), Vec3.atCenterOf(at))));
    }

    // ==== On the way ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 11) return;
        Book b = Book.get(server.overworld());
        if (b.jobs.isEmpty()) return;
        b.setDirty();
        for (Job j : List.copyOf(b.jobs)) {
            j.ticks -= 20;
            if (j.ticks > 0) continue;
            ServerLevel level = Kit.level(server, j.dimension);
            if (level == null) level = server.overworld();
            if (j.back || j.kind == Kind.MARCH) {
                b.jobs.remove(j);
                home(level, j);
            } else there(level, b, j);
        }
    }

    private static void home(ServerLevel level, Job j) {
        for (MutableComponent line : j.news) Kit.tell(level.getServer(), j.owner, line);
        if (!j.guard.isEmpty()) Travel.arrive(level, j.from, j.guard);
        for (CompoundTag t : j.men) Travel.arrive(level, j.from, t);
        if (j.kind == Kind.MARCH) Kit.tell(level.getServer(), j.owner, Kit.text("message.here", j.word, j.men.size()).withStyle(ChatFormatting.GREEN));
    }

    static void there(ServerLevel level, Book book, Job j) {
        j.back = true;
        j.ticks = (int) (200 + Kit.flat(Vec3.atCenterOf(j.from), Vec3.atCenterOf(j.to)) / SPEED * 20.0D);
        if (j.kind == Kind.MESSAGE) {
            deliver(level, book, j);
            return;
        }
        Bands.Band b = Bands.byId(level, j.foe);
        int eyes = b != null ? b.placed ? b.members.size() : b.power : (int) level.getEntitiesOfClass(Guard.class, new AABB(j.to).inflate(64.0D), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, j.foe)).size();
        float risk = Math.clamp(0.12F + 0.015F * eyes - 0.06F * j.rank + (j.kind == Kind.BRIBE ? 0.1F : 0.0F), 0.03F, 0.6F);
        if (level.random.nextFloat() < risk) {
            caught(level, book, j, b);
            return;
        }
        if (j.kind == Kind.SPY) look(level, j, b, eyes);
        else bribe(level, j, b);
    }

    private static void caught(ServerLevel level, Book book, Job j, @Nullable Bands.Band b) {
        if (b == null && level.isPositionEntityTicking(j.to)) {
            BlockPos q = Kit.ground(level, j.to.getX() + 3, j.to.getZ() + 3);
            Guard g = Travel.unpack(level, j.guard, Vec3.atBottomCenterOf(q == null ? j.to.above() : q));
            if (g != null && Prisoners.take(level, Prisoners.Book.get(level), g, j.foe, j.owner, null) != null) {
                Kit.tell(level.getServer(), j.foe, Kit.text("spy.found", j.name, Chronicle.playerName(level.getServer(), j.owner)).withStyle(ChatFormatting.GOLD));
                Kit.tell(level.getServer(), j.owner, Kit.text("spy.prisoner", j.name, j.word).withStyle(ChatFormatting.RED));
                book.jobs.remove(j);
                return;
            }
        }
        if (b != null && level.random.nextFloat() < 0.5F) { // no news, for a long while: then one knows
            Diplomacy.change(level, j.owner, b.culture, -6);
            UUID gone = j.guard.hasUUID("UUID") ? j.guard.getUUID("UUID") : null;
            if (gone != null) net.hfstack.rallyguard.event.GuardRosterCleanupHandler.forget(level, gone);
            j.guard = new CompoundTag();
            j.news.add(Kit.text("spy.lost", j.name, j.word).withStyle(ChatFormatting.DARK_RED));
            return;
        }
        j.news.add(Kit.text("spy.fled", j.name, j.word).withStyle(ChatFormatting.YELLOW)); // had to run
    }

    /** Numbers, ranks, what they live on, and what they are up to. */
    private static void look(ServerLevel level, Job j, @Nullable Bands.Band b, int eyes) {
        j.news.add(Kit.text("spy.title", j.name, j.word).withStyle(ChatFormatting.GOLD));
        if (b != null) {
            j.news.add(Kit.text("spy.band", b.placed ? b.members.size() : b.power, b.treasury, b.pos.getX(), b.pos.getZ()).withStyle(ChatFormatting.WHITE));
            long now = level.getServer().overworld().getGameTime();
            if (!b.captives.isEmpty()) j.news.add(Kit.text("spy.captives", b.captives.size()).withStyle(ChatFormatting.WHITE));
            j.news.add(Kit.text(!Bands.hostileTo(Bands.Book.get(level), b, j.owner, now) ? "spy.calm" : Diplomacy.dares(level, b, j.owner) ? "spy.coming" : "spy.afraid").withStyle(ChatFormatting.GRAY));
            return;
        }
        Map<UUID, GuardRoster.Entry> all = GuardRoster.get(level).entriesOwnedBy(j.foe);
        int[] ranks = new int[6];
        VeterancyRegistry v = VeterancyRegistry.get(level);
        for (UUID id : all.keySet()) {
            var r = v.find(id);
            ranks[Math.clamp(r == null ? 0 : r.rank, 0, 5)]++;
        }
        j.news.add(Kit.text("spy.army", all.size(), ranks[0] + ranks[1], ranks[2] + ranks[3], ranks[4] + ranks[5], eyes).withStyle(ChatFormatting.WHITE));
        int tribute = 0;
        for (Markets.Market m : Markets.Book.get(level).all()) tribute += m.reserve(j.foe);
        if (level.isPositionEntityTicking(j.to)) for (BlockPos q : BlockPos.betweenClosed(j.to.offset(-6, -3, -6), j.to.offset(6, 4, 6))) if (level.getBlockEntity(q) instanceof Container c) tribute += c.countItem(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get());
        j.news.add(Kit.text("spy.tribute", tribute).withStyle(ChatFormatting.WHITE));
        for (ForceRegistry.Force f : ForceRegistry.get(level).ownedBy(j.foe)) {
            Vec3[] plan = net.hfstack.rallyguard.force.EasyPlans.under(f);
            if (plan != null) j.news.add(Kit.text("spy.plan", (int) plan[1].x, (int) plan[1].z).withStyle(ChatFormatting.RED));
        }
        Guard sad = Loyalty.weakest(level, j.foe);
        if (sad != null) j.news.add(Kit.text("spy.sad", sad.getDisplayName()).withStyle(ChatFormatting.AQUA).append(" ").append(Kit.button(Kit.text("spy.b.bribe", BRIBE), "/espia sobornar " + j.word, false)));
    }

    private static void bribe(ServerLevel level, Job j, @Nullable Bands.Band b) {
        ServerPlayer owner = Kit.player(level.getServer(), j.owner);
        if (owner != null && Kit.full(owner, 1)) {
            j.news.add(Kit.text("spy.no_room", j.name).withStyle(ChatFormatting.YELLOW));
            return;
        }
        Guard g = null;
        if (b == null) g = Loyalty.weakest(level, j.foe);
        else if (b.placed) for (UUID id : b.members) if (level.getEntity(id) instanceof Guard x && !Chiefs.is(x) && !x.isPassenger()) g = x;
        if (g != null) {
            String who = g.getDisplayName().getString();
            if (b == null) Kit.tell(level.getServer(), j.foe, Kit.text("loyal.sold", g.getDisplayName(), Chronicle.playerName(level.getServer(), j.owner)).withStyle(ChatFormatting.DARK_RED));
            else Bands.fallen(level, g, null, null);
            Loyalty.turn(level, g, j.owner);
            Travel.setBusy(g, "agent");
            CompoundTag t = Travel.pack(g);
            if (t != null) j.men.add(t);
            j.news.add(Kit.text("spy.bribed", who, j.word).withStyle(ChatFormatting.GREEN));
            return;
        }
        if (b != null && !b.placed && b.power > 4) {
            b.power--;
            Bands.dirty(level);
            Guard n = Markets.recruit(level, j.from, j.owner, b.name, 1, "");
            if (n != null) {
                Kit.later(level.getServer(), 12, () -> Kin.dress(n, b, 2, false));
                j.news.add(Kit.text("spy.bribed", b.name, j.word).withStyle(ChatFormatting.GREEN));
                return;
            }
        }
        j.news.add(Kit.text("spy.nobody", j.name, j.word, BRIBE).withStyle(ChatFormatting.YELLOW));
        if (owner != null) Kit.give(owner, new net.minecraft.world.item.ItemStack(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get()), BRIBE);
    }

    // ==== The message ====

    private static void deliver(ServerLevel level, Book book, Job j) {
        Bands.Threat t = Bands.threat(level, Vec3.atCenterOf(j.from).lerp(Vec3.atCenterOf(j.to), 0.5D), j.owner);
        if (t != null && t.band() != null && level.random.nextFloat() < t.chance() * (1.0F - 0.15F * j.rank)) { // stopped on the road
            j.news.add(Kit.text("message.stopped", j.name, t.name(), j.word).withStyle(ChatFormatting.RED));
            return;
        }
        Set<UUID> men = SquadRegistry.get(level).membersOf(j.owner, j.word);
        Map<UUID, GuardRoster.Entry> seen = GuardRoster.get(level).entriesOwnedBy(j.owner);
        Set<ChunkPos> chunks = new HashSet<>();
        for (UUID id : men) {
            GuardRoster.Entry e = seen.get(id);
            if (e != null && e.pos != null && e.dimension.equals(j.dimension) && !(level.getEntity(id) instanceof Guard)) chunks.add(new ChunkPos(e.pos));
        }
        List<ChunkPos> forced = new ArrayList<>();
        for (ChunkPos c : chunks) if (forced.size() < 24 && level.setChunkForced(c.x, c.z, true)) forced.add(c);
        Kit.later(level.getServer(), forced.isEmpty() ? 1 : 100, () -> {
            Job m = new Job();
            m.kind = Kind.MARCH;
            m.owner = j.owner;
            m.word = j.word;
            m.dimension = j.dimension;
            m.from = j.from;
            m.to = j.to;
            for (UUID id : men) if (level.getEntity(id) instanceof Guard g && g.isAlive() && !Travel.busy(g) && g.getTarget() == null && Kit.flat(g.position(), Vec3.atCenterOf(j.from)) > 48.0D) {
                Travel.setBusy(g, "agent");
                CompoundTag tag = Travel.pack(g);
                if (tag != null) m.men.add(tag);
            }
            for (ChunkPos c : forced) level.setChunkForced(c.x, c.z, false);
            m.ticks = (int) (Kit.flat(Vec3.atCenterOf(j.from), Vec3.atCenterOf(j.to)) / 4.0D * 20.0D);
            if (m.men.isEmpty()) {
                j.news.add(Kit.text("message.nobody", j.name, j.word).withStyle(ChatFormatting.YELLOW));
                return;
            }
            book.jobs.add(m);
            book.setDirty();
            Kit.tell(level.getServer(), j.owner, Kit.text("message.given", j.word, m.men.size(), minutes(m.ticks)).withStyle(ChatFormatting.AQUA));
        });
    }

    // ==== Saved ====

    static final class Book extends SavedData {
        final List<Job> jobs = new ArrayList<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_agents");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Jobs", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Job j = new Job();
                j.kind = Kind.valueOf(t.getString("Kind"));
                j.owner = t.getUUID("Owner");
                if (t.hasUUID("Foe")) j.foe = t.getUUID("Foe");
                j.name = t.getString("Name");
                j.dimension = t.getString("Dimension");
                j.word = t.getString("Word");
                j.rank = t.getInt("Rank");
                j.ticks = t.getInt("Ticks");
                j.back = t.getBoolean("Back");
                j.from = BlockPos.of(t.getLong("From"));
                j.to = BlockPos.of(t.getLong("To"));
                j.guard = t.getCompound("Guard");
                for (Tag y : t.getList("Men", Tag.TAG_COMPOUND)) j.men.add((CompoundTag) y);
                for (Tag y : t.getList("News", Tag.TAG_STRING)) {
                    MutableComponent line = net.minecraft.network.chat.Component.Serializer.fromJson(y.getAsString(), registries);
                    if (line != null) j.news.add(line);
                }
                b.jobs.add(j);
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Job j : jobs) {
                CompoundTag t = new CompoundTag();
                t.putString("Kind", j.kind.name());
                t.putUUID("Owner", j.owner);
                if (j.foe != null) t.putUUID("Foe", j.foe);
                t.putString("Name", j.name);
                t.putString("Dimension", j.dimension);
                t.putString("Word", j.word);
                t.putInt("Rank", j.rank);
                t.putInt("Ticks", j.ticks);
                t.putBoolean("Back", j.back);
                t.putLong("From", j.from.asLong());
                t.putLong("To", j.to.asLong());
                t.put("Guard", j.guard);
                ListTag men = new ListTag(), news = new ListTag();
                men.addAll(j.men);
                for (MutableComponent m : j.news) news.add(net.minecraft.nbt.StringTag.valueOf(net.minecraft.network.chat.Component.Serializer.toJson(m, registries)));
                t.put("Men", men);
                t.put("News", news);
                l.add(t);
            }
            tag.put("Jobs", l);
            return tag;
        }
    }
}
