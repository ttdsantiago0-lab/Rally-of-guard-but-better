package net.hfstack.rallyguard.force;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * F618 (D-0034, approved by David 2026-11-29) - fog on the planning table. Only what the table SEES changes:
 * orders and plans still arrive at once, and nothing here touches ForceBrain, Plans, SituationReports or the sim.
 * <p>
 * Per player and tracked thing (a unit, or a force's list of known enemies): a unit within {@code fogLiveRadius}
 * of the player is seen live. Farther away the table shows the last delivered "photo"; a courier leaves with a
 * fresh photo and delivers it {@code max(5 s, distance / fogCourierSpeed)} later; when it arrives the next one
 * leaves (evaluated lazily, every time the state is sent). The first time a thing is seen there is no older
 * report, so today's picture is the baseline. Everything is forgotten when the player logs out.
 * <p>
 * F650 (D-0034 "if they intercept it, you never learn"): when a courier leaves, it is decided at once (no
 * randomness) whether it gets caught on the way: yes if any enemy known to the player's forces stands within
 * {@code fogInterceptRadius} of the straight way origin -> player and at least {@code fogInterceptClear} from the
 * origin (caught on the road, not at the gate). An intercepted courier never delivers: the shown photo stays, the
 * thing's {@code lost} count goes up (reset by the next delivered report) and the next courier leaves as usual.
 */
public final class PlannerFog {
    private PlannerFog() {
    }

    /** Fields of a unit's token that the fog freezes (identity, role, captain... stay live). */
    private static final String[] FROZEN = {"x", "z", "yaw", "shape", "count", "health", "morale", "cohesion", "routed"};

    private record Photo(JsonElement data, long tick) {
    }

    private static final class Track {
        Photo shown;
        Photo transit;
        long arrival;
        boolean intercepted; // F650: the courier in transit will never arrive
        int lost;            // F650: reports lost in a row since the last delivered one
    }

    private static final Map<UUID, Map<String, Track>> MEMORY = new HashMap<>();

    public static boolean on() {
        return RallyConfig.on(RallyConfig.PLANNER_FOG);
    }

    /** One send to a player: tracks touched in it survive, the rest (gone units, old forces) are dropped at {@link #end}. */
    public static final class Pass {
        private final Map<String, Track> tracks;
        private final Set<String> touched = new HashSet<>();
        private final double px, pz, liveR2;
        private final long now;
        private final List<double[]> threats = new ArrayList<>();

        Pass(UUID player, double px, double pz, long now) {
            this.tracks = MEMORY.computeIfAbsent(player, k -> new HashMap<>());
            this.px = px;
            this.pz = pz;
            double r = RallyConfig.i(RallyConfig.FOG_LIVE_RADIUS, 96);
            this.liveR2 = r * r;
            this.now = now;
        }

        /** F650: the live (x, z) of every enemy the player's forces know about (what can catch a courier). */
        void threats(List<double[]> points) {
            threats.clear();
            threats.addAll(points);
        }

        /** F650: does a courier leaving from (ox, oz) towards the player get caught on the way? */
        private boolean caught(double ox, double oz) {
            if (threats.isEmpty() || !RallyConfig.on(RallyConfig.FOG_INTERCEPT)) return false;
            double r = RallyConfig.i(RallyConfig.FOG_INTERCEPT_RADIUS, 12);
            double clear = RallyConfig.i(RallyConfig.FOG_INTERCEPT_CLEAR, 24);
            double sx = px - ox, sz = pz - oz, len2 = sx * sx + sz * sz;
            for (double[] t : threats) {
                double tx = t[0] - ox, tz = t[1] - oz;
                if (tx * tx + tz * tz < clear * clear) continue; // still at the gate: the fight, not the road
                double k = len2 <= 1.0E-9D ? 0.0D : Math.max(0.0D, Math.min(1.0D, (tx * sx + tz * sz) / len2));
                double dx = tx - k * sx, dz = tz - k * sz;
                if (dx * dx + dz * dz <= r * r) return true;
            }
            return false;
        }

        boolean live(double x, double z) {
            double dx = x - px, dz = z - pz;
            return dx * dx + dz * dz <= liveR2;
        }

        double distance(double x, double z) {
            double dx = x - px, dz = z - pz;
            return Math.sqrt(dx * dx + dz * dz);
        }

        /**
         * The photo to show for {@code key} (the live one if {@code live}); a courier leaves from (ox, oz).
         * Returns the shown data, its age in seconds (0 = live) in {@code age[0]} and the reports lost in a row
         * (F650) in {@code age[1]}.
         */
        private JsonElement view(String key, JsonElement livePhoto, boolean live, double ox, double oz, long[] age) {
            touched.add(key);
            Track t = tracks.computeIfAbsent(key, k -> new Track());
            if (live) {
                t.shown = new Photo(livePhoto, now);
                t.transit = null;
                t.lost = 0;
                age[0] = 0;
                age[1] = 0;
                return livePhoto;
            }
            if (t.shown == null) t.shown = new Photo(livePhoto, now); // first sight: no older report exists
            if (t.transit != null && now >= t.arrival) {
                if (t.intercepted) {
                    t.lost++; // F650: never arrived - nobody tells you
                } else {
                    t.shown = t.transit; // the courier arrived with the picture from when it left
                    t.lost = 0;
                }
                t.transit = null;
            }
            if (t.transit == null) {
                double speed = RallyConfig.d(RallyConfig.FOG_COURIER_SPEED, 8.0D);
                double seconds = Math.max(5.0D, distance(ox, oz) / Math.max(0.1D, speed));
                t.transit = new Photo(livePhoto, now);
                t.arrival = now + Math.round(seconds * 20.0D);
                t.intercepted = caught(ox, oz);
            }
            age[0] = Math.max(0L, (now - t.shown.tick()) / 20L);
            age[1] = t.lost;
            return t.shown.data();
        }

        /** A unit token, edited in place: far away, its frozen fields come from the last delivered photo. */
        void unit(String key, JsonObject o) {
            if (!o.has("x")) return;
            double x = o.get("x").getAsDouble(), z = o.get("z").getAsDouble();
            JsonObject photo = new JsonObject();
            for (String f : FROZEN) if (o.has(f)) photo.add(f, o.get(f).deepCopy());
            long[] age = new long[2];
            JsonObject shown = view("u:" + key, photo, live(x, z), x, z, age).getAsJsonObject();
            if (age[0] > 0) {
                for (String f : FROZEN) {
                    o.remove(f);
                    if (shown.has(f)) o.add(f, shown.get(f).deepCopy());
                }
            }
            o.addProperty("age", age[0]);
            if (age[1] > 0) o.addProperty("lost", age[1]); // F650: only sent when something was lost
        }

        /**
         * A force's known enemies, as one report: live when their centre is within the live radius; else the
         * courier comes from the force's unit nearest to that centre (the one that sees them).
         */
        JsonArray enemies(String forceKey, JsonArray liveEnemies, JsonArray units) {
            if (liveEnemies.isEmpty() && !tracks.containsKey("e:" + forceKey)) return liveEnemies;
            double cx = 0, cz = 0;
            for (JsonElement e : liveEnemies) {
                cx += e.getAsJsonObject().get("x").getAsDouble();
                cz += e.getAsJsonObject().get("z").getAsDouble();
            }
            int n = liveEnemies.size();
            if (n == 0) { // nothing seen any more: the "none" report comes from the force's units, like any other
                for (JsonElement e : units) {
                    JsonObject u = e.getAsJsonObject();
                    if (!u.has("x")) continue;
                    cx += u.get("x").getAsDouble();
                    cz += u.get("z").getAsDouble();
                    n++;
                }
                if (n == 0) {
                    tracks.remove("e:" + forceKey);
                    return liveEnemies;
                }
                cx /= n;
                cz /= n;
                return report(forceKey, liveEnemies, live(cx, cz), cx, cz);
            }
            cx /= n;
            cz /= n;
            double best = Double.MAX_VALUE;
            double ux = cx, uz = cz;
            for (JsonElement e : units) {
                JsonObject u = e.getAsJsonObject();
                if (!u.has("x")) continue;
                double dx = u.get("x").getAsDouble() - cx, dz = u.get("z").getAsDouble() - cz;
                if (dx * dx + dz * dz < best) {
                    best = dx * dx + dz * dz;
                    ux = u.get("x").getAsDouble();
                    uz = u.get("z").getAsDouble();
                }
            }
            return report(forceKey, liveEnemies, live(cx, cz), ux, uz);
        }

        private JsonArray report(String forceKey, JsonArray liveEnemies, boolean live, double ox, double oz) {
            long[] age = new long[2];
            JsonArray shown = view("e:" + forceKey, liveEnemies.deepCopy(), live, ox, oz, age).getAsJsonArray().deepCopy();
            for (JsonElement e : shown) {
                e.getAsJsonObject().addProperty("age", age[0]);
                if (age[1] > 0) e.getAsJsonObject().addProperty("lost", age[1]); // F650
            }
            return shown;
        }

        void end() {
            tracks.keySet().retainAll(touched);
        }
    }

    static Pass begin(UUID player, double px, double pz, long now) {
        return new Pass(player, px, pz, now);
    }

    public static void forget(UUID player) {
        MEMORY.remove(player);
    }

    /** Registered on the game bus: the per-player memory (and the planner's active force) goes on logout. */
    public static final class Events {
        @SubscribeEvent
        public void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
            Player p = event.getEntity();
            forget(p.getUUID());
            PlannerService.forget(p.getUUID());
        }
    }
}
