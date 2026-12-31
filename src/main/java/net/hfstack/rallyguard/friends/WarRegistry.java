package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-30 (David, D-0023): what two players are to each other - NEUTRAL (nothing declared: guards only answer an
 * attack, as always), WAR (both armies are enemies on sight) or ALLY (their guards never fight each other, whatever
 * happens). One record per unordered pair, saved with the world. War is one-sided to declare; alliance and peace need
 * both ({@link WarCommands}).
 */
public final class WarRegistry extends SavedData {
    private static final String DATA_ID = "rallyguard_wars";

    public enum Relation { NEUTRAL, WAR, ALLY }

    /** Unordered pair of players. */
    public record Pair(UUID a, UUID b) {
        public static Pair of(UUID x, UUID y) {
            return x.compareTo(y) <= 0 ? new Pair(x, y) : new Pair(y, x);
        }
    }

    private final Map<Pair, Relation> relations = new HashMap<>();
    /** Simulation and self-test only: owners that count as online without a player behind them. */
    public static final java.util.Set<UUID> TEST_ONLINE = new java.util.HashSet<>();

    public static WarRegistry get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(WarRegistry::new, WarRegistry::load, null), DATA_ID);
    }

    static WarRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        WarRegistry r = new WarRegistry();
        ListTag list = tag.getList("Relations", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            try {
                r.relations.put(Pair.of(t.getUUID("A"), t.getUUID("B")), Relation.valueOf(t.getString("R")));
            } catch (IllegalArgumentException ignored) {
                // a relation written by a newer version: neutral
            }
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        relations.forEach((p, r) -> {
            CompoundTag t = new CompoundTag();
            t.putUUID("A", p.a());
            t.putUUID("B", p.b());
            t.putString("R", r.name());
            list.add(t);
        });
        tag.put("Relations", list);
        return tag;
    }

    public Relation relation(UUID x, UUID y) {
        return relations.getOrDefault(Pair.of(x, y), Relation.NEUTRAL);
    }

    public void set(UUID x, UUID y, Relation r) {
        if (x.equals(y)) return;
        if (r == Relation.NEUTRAL) relations.remove(Pair.of(x, y)); else relations.put(Pair.of(x, y), r);
        setDirty();
    }

    public Map<Pair, Relation> all() {
        return java.util.Collections.unmodifiableMap(relations);
    }

    /** The declared relation of two owners in this level's server; NEUTRAL on the client or with {@code [friends] war} off. */
    public static Relation between(Level level, @Nullable UUID x, @Nullable UUID y) {
        if (x == null || y == null || x.equals(y) || !(level instanceof ServerLevel sl) || !RallyConfig.on(RallyConfig.WAR)) {
            return Relation.NEUTRAL;
        }
        return get(sl.getServer()).relation(x, y);
    }

    /** True when both armies fight on sight right now: declared war and, with {@code warOnlineOnly}, both owners online. */
    public static boolean atWar(Level level, @Nullable UUID x, @Nullable UUID y) {
        if (x != null && y != null && level instanceof ServerLevel sl) { // 2026-12-30: an armed band is on one of the sides
            Boolean band = net.hfstack.rallyguard.campaign.Bands.hostile(sl, x, y);
            if (band != null) return band;
        }
        if (between(level, x, y) != Relation.WAR) return false;
        return !RallyConfig.on(RallyConfig.WAR_ONLINE_ONLY) || (online(level, x) && online(level, y));
    }

    public static boolean allied(Level level, @Nullable UUID x, @Nullable UUID y) {
        return between(level, x, y) == Relation.ALLY;
    }

    private static boolean online(Level level, UUID id) {
        return TEST_ONLINE.contains(id) || (level.getServer() != null && level.getServer().getPlayerList().getPlayer(id) != null);
    }
}
