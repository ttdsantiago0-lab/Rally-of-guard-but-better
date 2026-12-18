package net.hfstack.rallyguard.debug.sim;

import net.hfstack.rallyguard.event.ArrowCleanup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * F406 (O9, sim only): living arrows on the arena during a fight.
 *
 * <ul>
 *   <li>Every run: once a second {@link #sample} counts the living {@link AbstractArrow} inside the arena box and how
 *       many of them did not move since the previous sample (same entity id, same position = "stuck"); {@link #finish}
 *       writes {@code arrowsMean}, {@code arrowsMax}, {@code arrowsEnd}, {@code arrowsStuckMean},
 *       {@code arrowsStuckMax} (with {@code arrowsN} samples).</li>
 *   <li>Tag {@code arrows:ttl:N} (N in ticks): in that same pass an arrow that has been still for at least N ticks is
 *       discarded; {@code arrowsCulled} counts them. Only {@link AbstractArrow} (tridents are a subclass: skipped).
 *       Off without the tag; nothing of this runs outside the sim.</li>
 *   <li>F504: tag {@code arrows:game} forces the game loop ({@link ArrowCleanup}, config {@code [scale] arrowTtlTicks})
 *       on at {@link #GAME_TTL} ticks for the run, with this class's own cull off; {@code arrowsTtl} and
 *       {@code arrowsCulled} then come from the game loop. The loop goes back off at the end of the run.</li>
 * </ul>
 * "Still" uses only public API (position between samples): {@code AbstractArrow#inGround} is protected in 1.21.1.
 */
public final class SimArrows {
    private SimArrows() {
    }

    private static long n, sum, stuckSum, culled;
    private static int max, last, stuckMax;
    private static int ttl = -1; // ticks; -1 = no culling
    /** F504: ticks the game loop runs at under tag {@code arrows:game} (David's value in #5). */
    public static final int GAME_TTL = 100;
    private static boolean game; // F504: tag arrows:game this run
    private static long gameCulledAtStart;
    private static final Map<Integer, Vec3> LAST_POS = new HashMap<>();
    private static final Map<Integer, Long> STILL_SINCE = new HashMap<>(); // id -> game time first seen still

    /** Start of a run (after SimExtras.begin): counters to zero; reads {@code arrows:ttl:N}. */
    public static void begin(SimScenario s) {
        restore();
        n = sum = stuckSum = culled = 0;
        max = last = stuckMax = 0;
        if (s == null) return;
        if (s.tags().contains("arrows:game")) { // F504: the game loop instead of this class's cull
            game = true;
            gameCulledAtStart = ArrowCleanup.culled;
            ArrowCleanup.simTtl = GAME_TTL;
            SimExtras.put("arrowTtlCfg", net.hfstack.rallyguard.config.RallyConfig.i(
                    net.hfstack.rallyguard.config.RallyConfig.ARROW_TTL_TICKS, 100)); // proof: the key itself (100 by default since F564)
            return;
        }
        gameCulledAtStart = ArrowCleanup.culled; // F564: the game loop runs by default; its culls this run are reported
        if (s.tags().contains("off:arrowTtl")) ArrowCleanup.simOff = true; // F564: the game loop off for this run
        for (String t : s.tags()) {
            if (!t.startsWith("arrows:ttl:")) continue;
            try {
                ttl = Math.max(1, Integer.parseInt(t.substring("arrows:ttl:".length())));
            } catch (NumberFormatException ignored) {
                ttl = -1;
            }
        }
        if (ttl > 0) {
            SimExtras.put("arrowsTtl", ttl); // proof in the telemetry
            ArrowCleanup.simOff = true; // F564: the sim's own cull alone, as it was measured (the game loop would double it)
        }
    }

    /** Once a second during the fight (same pass as SimGround): count, stuck count, and the ttl cull. */
    public static void sample(ServerLevel level, AABB box) {
        if (level == null || box == null) return;
        long now = level.getGameTime();
        List<AbstractArrow> arrows = level.getEntitiesOfClass(AbstractArrow.class, box,
                e -> e.isAlive() && !(e instanceof net.minecraft.world.entity.projectile.ThrownTrident));
        Map<Integer, Vec3> seen = new HashMap<>(arrows.size() * 2);
        int c = 0, stuck = 0;
        for (AbstractArrow a : arrows) {
            int id = a.getId();
            Vec3 pos = a.position();
            Vec3 prev = LAST_POS.get(id);
            boolean still = prev != null && prev.distanceToSqr(pos) < 1.0E-6D;
            if (still) {
                Long since = STILL_SINCE.get(id);
                if (since == null) { // still between the last two samples: it stopped about one sample ago
                    since = now - 20L;
                    STILL_SINCE.put(id, since);
                }
                if (ttl > 0 && now - since >= ttl) {
                    a.discard();
                    culled++;
                    STILL_SINCE.remove(id);
                    continue;
                }
                stuck++;
            } else {
                STILL_SINCE.remove(id);
            }
            seen.put(id, pos);
            c++;
        }
        LAST_POS.clear();
        LAST_POS.putAll(seen);
        STILL_SINCE.keySet().retainAll(seen.keySet());
        n++;
        sum += c;
        stuckSum += stuck;
        if (c > max) max = c;
        if (stuck > stuckMax) stuckMax = stuck;
        last = c;
    }

    /** End of a run, before SimExtras.finish: the arrows* keys; then the state cleared. */
    public static void finish() {
        if (n > 0) {
            SimExtras.put("arrowsMean", (double) sum / n);
            SimExtras.put("arrowsMax", max);
            SimExtras.put("arrowsEnd", last);
            SimExtras.put("arrowsStuckMean", (double) stuckSum / n);
            SimExtras.put("arrowsStuckMax", stuckMax);
            SimExtras.put("arrowsN", n);
        }
        if (game) { // F504: what the game loop did over this run
            SimExtras.put("arrowsTtl", ArrowCleanup.ttl());
            SimExtras.put("arrowsCulled", ArrowCleanup.culled - gameCulledAtStart);
        } else if (ttl > 0) {
            SimExtras.put("arrowsCulled", culled);
        } else { // F564: no sim cull - what the game loop (config default 100, 0 under off:arrowTtl) did this run
            SimExtras.put("arrowsTtl", ArrowCleanup.ttl());
            SimExtras.put("arrowsCulled", ArrowCleanup.culled - gameCulledAtStart);
        }
        restore();
    }

    /** Culling off and the per-arrow memory cleared (end of run, end of batch, error). */
    public static void restore() {
        ttl = -1;
        game = false;
        ArrowCleanup.simTtl = 0; // F504: the game loop never stays forced on after a run
        ArrowCleanup.simOff = false; // F564: nor forced off
        LAST_POS.clear();
        STILL_SINCE.clear();
    }
}
