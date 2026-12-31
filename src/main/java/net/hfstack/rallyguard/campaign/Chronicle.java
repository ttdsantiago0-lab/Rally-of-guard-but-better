package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-30 (D-0034, stage 8): what happened, kept by the world and written only when it happens. {@code /cronica} reads
 * the last entries. In the morning a villager near a player may tell a rumour: a band's whereabouts (then it is known to
 * that player) or something from the chronicle. Three deeds of a kind give a guard a title with its name.
 */
public final class Chronicle {
    private static final int KEEP = 200, SHOW = 10, FOR_TITLE = 3;

    record Entry(long day, String key, List<String> args) {
        Component line() {
            return Kit.text("chronicle." + key, args.toArray());
        }
    }

    public static void add(ServerLevel level, String key, String... args) {
        if (!RallyConfig.on(RallyConfig.WORLD_CHRONICLE)) return;
        Book b = Book.get(level);
        b.entries.add(new Entry(level.getServer().overworld().getDayTime() / 24000L, key, List.of(args)));
        while (b.entries.size() > KEEP) b.entries.removeFirst();
        b.setDirty();
    }

    /** For other packages. */
    public static void record(ServerLevel level, String key, String... args) {
        add(level, key, args);
    }

    public static String playerName(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) return p.getGameProfile().getName();
        return server.getProfileCache() == null ? "?" : server.getProfileCache().get(id).map(com.mojang.authlib.GameProfile::getName).orElse("?");
    }

    /** Counts a deed (arena, road, camp); the third one of a kind gives the title, once. */
    public static void deed(ServerLevel level, Guard g, String deed) {
        if (!g.isAlive() || !RallyConfig.on(RallyConfig.WORLD_CHRONICLE)) return;
        var r = Veterancy.edit(level, g.getUUID());
        if (r.rareCounts.merge("deed:" + deed, 1, Integer::sum) != FOR_TITLE || r.rareCounts.containsKey("titled")) return;
        r.rareCounts.put("titled", 1);
        String name = g.getName().getString();
        g.setCustomName(Kit.text("title." + deed, name));
        UUID owner = GuardOwnership.getOwner(g);
        Kit.tell(level.getServer(), owner, Kit.text("title.earned", g.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        add(level, "title_" + deed, name, owner == null ? "?" : playerName(level.getServer(), owner));
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("cronica").executes(Chronicle::read));
    }

    private static int read(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        List<Entry> all = Book.get(p.serverLevel()).entries;
        if (all.isEmpty()) return Kit.fail(p, "chronicle.empty");
        last(p.serverLevel(), SHOW).reversed().forEach(p::sendSystemMessage);
        return 1;
    }

    /** The last {@code n} entries, newest first. */
    static List<Component> last(ServerLevel level, int n) {
        List<Entry> all = Book.get(level).entries;
        List<Component> out = new java.util.ArrayList<>();
        for (int i = all.size() - 1; i >= Math.max(0, all.size() - n); i--) {
            Entry e = all.get(i);
            out.add(Kit.text("chronicle.day", e.day + 1).withStyle(ChatFormatting.DARK_AQUA).append(" ").append(e.line().copy().withStyle(ChatFormatting.WHITE)));
        }
        return out;
    }

    // ==== Rumours ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        long t = server.overworld().getDayTime() % 24000L;
        if (t < 2000L || t >= 2020L || server.getTickCount() % 20 != 3 || !RallyConfig.on(RallyConfig.WORLD_CHRONICLE)) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) if (p.getRandom().nextFloat() < 0.4F) rumour(p);
    }

    static boolean rumour(ServerPlayer p) {
        List<Villager> near = p.serverLevel().getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(16.0D), v -> v.isAlive() && !v.isBaby());
        if (near.isEmpty()) return false;
        Villager who = near.get(p.getRandom().nextInt(near.size()));
        Component what = Bands.rumour(p);
        if (what == null) {
            List<Entry> all = Book.get(p.serverLevel()).entries;
            if (all.isEmpty()) return false;
            what = Kit.text("rumour.heard", all.get(all.size() - 1 - p.getRandom().nextInt(Math.min(5, all.size()))).line());
        }
        p.sendSystemMessage(Component.literal("<").append(who.getDisplayName()).append("> ").append(what).withStyle(ChatFormatting.ITALIC));
        return true;
    }

    static final class Book extends SavedData {
        final List<Entry> entries = new ArrayList<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_chronicle");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Entries", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                List<String> args = new ArrayList<>();
                for (Tag a : t.getList("Args", Tag.TAG_STRING)) args.add(a.getAsString());
                b.entries.add(new Entry(t.getLong("Day"), t.getString("Key"), args));
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Entry e : entries) {
                CompoundTag t = new CompoundTag();
                t.putLong("Day", e.day);
                t.putString("Key", e.key);
                ListTag a = new ListTag();
                for (String s : e.args) a.add(StringTag.valueOf(s));
                t.put("Args", a);
                l.add(t);
            }
            tag.put("Entries", l);
            return tag;
        }
    }
}
