package net.hfstack.rallyguard.combat;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * F613 (O11): a short, per-level memory of "this enemy guard was hostile to this commander's guards". A guard whose
 * morale breaks drops its target, so {@code CommandTargeting.isHostileGuard} no longer sees it; with {@code [combat]
 * routTarget} (or sim tag {@code rout:game}) a broken guard stays a target only if it WAS hostile to us in the last
 * {@link #WINDOW_TICKS} ticks - so another player's guard that panics without ever attacking us never starts a war.
 * Not persisted, not synced: lost on restart, which only means a broken enemy is left alone (the old behaviour).
 * Only written while the key or the tag is on.
 */
public final class HostileMemory {
    /** 60 s. */
    public static final long WINDOW_TICKS = 1200L;
    /** At most this many enemies remembered per level (the oldest go first). */
    public static final int CAP = 512;

    private record Mark(UUID owner, long time) {}

    private static final Map<ResourceKey<Level>, LinkedHashMap<UUID, Mark>> BY_LEVEL = new HashMap<>();
    private static final Map<ResourceKey<Level>, Long> LAST_PRUNE = new HashMap<>();

    private HostileMemory() {}

    /** {@code enemy} was hostile to {@code owner}'s side at {@code now}. */
    public static void remember(ResourceKey<Level> level, UUID enemy, UUID owner, long now) {
        if (enemy == null || owner == null) return;
        LinkedHashMap<UUID, Mark> map = BY_LEVEL.computeIfAbsent(level, k -> new LinkedHashMap<>());
        prune(level, map, now, false);
        map.remove(enemy); // re-insert: the freshest mark goes to the end (the eldest is the first to drop)
        map.put(enemy, new Mark(owner, now));
        if (map.size() > CAP) prune(level, map, now, true);
        while (map.size() > CAP) {
            Iterator<UUID> it = map.keySet().iterator();
            it.next();
            it.remove();
        }
    }

    /** True if {@code enemy} was hostile to {@code owner}'s side at most {@link #WINDOW_TICKS} ago. */
    public static boolean wasHostile(ResourceKey<Level> level, UUID enemy, UUID owner, long now) {
        if (enemy == null || owner == null) return false;
        LinkedHashMap<UUID, Mark> map = BY_LEVEL.get(level);
        if (map == null) return false;
        Mark m = map.get(enemy);
        return m != null && owner.equals(m.owner()) && now - m.time() <= WINDOW_TICKS;
    }

    /** Drops marks older than the window; at most once a second unless {@code force}. */
    private static void prune(ResourceKey<Level> level, LinkedHashMap<UUID, Mark> map, long now, boolean force) {
        Long last = LAST_PRUNE.get(level);
        if (!force && last != null && now - last < 20L && now >= last) return;
        LAST_PRUNE.put(level, now);
        map.values().removeIf(m -> now - m.time() > WINDOW_TICKS || now < m.time());
    }

    public static void clearAll() {
        BY_LEVEL.clear();
        LAST_PRUNE.clear();
    }
}
