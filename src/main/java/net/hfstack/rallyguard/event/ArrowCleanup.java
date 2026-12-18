package net.hfstack.rallyguard.event;

import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * F504 (O9): the game-side version of the sim tag {@code arrows:ttl:N} ({@code debug/sim/SimArrows}).
 *
 * <p>Config {@code [scale] arrowTtlTicks} (0 = off; 100 by default since F564). Once a second per {@link ServerLevel} every living
 * {@link AbstractArrow} of the level (tridents excluded) is checked; one that has not moved between two passes is
 * "still" (same rule as SimArrows: {@code AbstractArrow#inGround} is protected in 1.21.1), and once it has been still for
 * at least N ticks it is discarded. Arrows owned by a player are never touched (the player picks them up). The
 * per-arrow memory keeps only the arrows seen in the last pass, so it never grows.
 *
 * <p>The sim forces it with tag {@code arrows:game} ({@link #simTtl}); the run's end puts it back to 0.
 */
public final class ArrowCleanup {
    /** Arrows discarded by this loop since the server started (the sim reads the difference over a run). */
    public static long culled;
    /** Sim override in ticks (tag {@code arrows:game}); 0 = read the config. Reset at the end of every sim run. */
    public static int simTtl;
    /** F564: sim override - the game loop off for this run (tag {@code off:arrowTtl}, or the sim's own {@code arrows:ttl:N}
     *  cull, so that measure stays as it was). Reset at the end of every sim run. */
    public static boolean simOff;

    private static final class State {
        final Map<Integer, Vec3> lastPos = new HashMap<>();
        final Map<Integer, Long> stillSince = new HashMap<>(); // id -> game time first seen still
    }

    private static final Map<ResourceKey<Level>, State> STATES = new HashMap<>();

    /** The ticks in force: the sim's override, else the config; 0 = off. */
    public static int ttl() {
        if (simTtl > 0) return simTtl;
        return simOff ? 0 : RallyConfig.i(RallyConfig.ARROW_TTL_TICKS, 100);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        int ttl = ttl();
        if (ttl <= 0) {
            if (!STATES.isEmpty()) STATES.clear();
            return;
        }
        long now = level.getGameTime();
        if (now % 20L != 0L) return;
        State st = STATES.computeIfAbsent(level.dimension(), k -> new State());
        List<? extends AbstractArrow> arrows = level.getEntities(EntityTypeTest.forClass(AbstractArrow.class),
                e -> e.isAlive() && !(e instanceof ThrownTrident));
        Map<Integer, Vec3> seen = new HashMap<>(arrows.size() * 2);
        for (AbstractArrow a : arrows) {
            SafeTick.run(a, () -> step(st, a, now, ttl, seen));
        }
        st.lastPos.clear();
        st.lastPos.putAll(seen);
        st.stillSince.keySet().retainAll(seen.keySet());
    }

    private static void step(State st, AbstractArrow a, long now, int ttl, Map<Integer, Vec3> seen) {
        if (a.getOwner() instanceof Player) return; // the player picks these up; not remembered either
        int id = a.getId();
        Vec3 pos = a.position();
        Vec3 prev = st.lastPos.get(id);
        boolean still = prev != null && prev.distanceToSqr(pos) < 1.0E-6D;
        if (still) {
            Long since = st.stillSince.get(id);
            if (since == null) { // still between the last two passes: it stopped about one pass ago
                since = now - 20L;
                st.stillSince.put(id, since);
            }
            if (now - since >= ttl) {
                a.discard();
                culled++;
                st.stillSince.remove(id);
                return;
            }
        } else {
            st.stillSince.remove(id);
        }
        seen.put(id, pos);
    }
}
