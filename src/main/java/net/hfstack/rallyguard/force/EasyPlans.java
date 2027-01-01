package net.hfstack.rallyguard.force;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.contract.ForceRegistry;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.formation.FormationShape;
import net.hfstack.rallyguard.order.CommanderSelection;
import net.hfstack.rallyguard.power.Necromancer;
import net.hfstack.rallyguard.power.Powers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-31 (David: how usable is the planner today?): the short way. {@link #organize} turns the guards around into a force with a unit
 * per trade, and six plans need nothing but a point on the map. Underneath are the operations and phases the long way uses.
 */
public final class EasyPlans {
    public enum Easy {DEFEND, ADVANCE, FLANK, BAIT, RING, RETREAT}

    public static final String ARMY = "Ejercito";

    private EasyPlans() {
    }

    private static String unit(Guard g) {
        return switch (Powers.role(g)) {
            case RIDER -> "Caballeria";
            case ARCHER -> "Arqueros";
            case MAGE, NECROMANCER -> "Magos";
            case MEDIC, ENGINEER, GUNNER, BOMBER -> "Apoyo";
            case SHIELD, SWORD -> "Infanteria";
        };
    }

    /** The selected guards, or all of the player's within 64 blocks; how many. Whoever was in a unit of this army is placed again. */
    public static int organize(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        java.util.Set<UUID> chosen = CommanderSelection.of(p.getUUID());
        List<Guard> men = level.getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(64.0D), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, p.getUUID()) && !Necromancer.risen(g) && (chosen.size() < 3 || chosen.contains(g.getUUID())));
        return men.isEmpty() ? 0 : organize(level, p.getUUID(), men);
    }

    public static int organize(ServerLevel level, UUID owner, List<Guard> men) {
        Map<String, List<Guard>> units = new LinkedHashMap<>();
        for (Guard g : men) units.computeIfAbsent(unit(g), k -> new ArrayList<>()).add(g);
        List<Guard> foot = units.get("Infanteria");
        if (foot != null && foot.size() >= 8) { // enough to keep some back
            int half = foot.size() * 2 / 3;
            units.put("Reserva", new ArrayList<>(foot.subList(half, foot.size())));
            units.put("Infanteria", new ArrayList<>(foot.subList(0, half)));
        }
        SquadRegistry squads = SquadRegistry.get(level);
        ForceRegistry forces = ForceRegistry.get(level);
        ForceRegistry.Force f = forces.create(owner, ARMY);
        f.units.clear();
        units.forEach((name, list) -> {
            for (Guard g : list) squads.assign(g.getUUID(), owner, ARMY + "/" + name);
            f.units.put(name, switch (name) {
                case "Infanteria" -> "ANVIL";
                case "Reserva" -> "RESERVE";
                case "Caballeria" -> "HAMMER";
                default -> "SUPPORT";
            });
        });
        forces.changed();
        return men.size();
    }

    private static Vec3 centre(List<Forces.UnitView> units, Vec3 fallback) {
        double x = 0, y = 0, z = 0;
        int n = 0;
        for (Forces.UnitView u : units) for (Guard g : u.members()) {
            x += g.getX();
            y += g.getY();
            z += g.getZ();
            n++;
        }
        return n == 0 ? fallback : new Vec3(x / n, y / n, z / n);
    }

    /** One plan under way: what it is, where, and how far along. The latest order for a force is the only one that lives. */
    private static final class Run {
        final Easy what;
        final Vec3 at, from, fwd, side;
        int phase, ticks;
        double front, back;

        Run(Easy what, Vec3 at, Vec3 from, float yaw) {
            this.what = what;
            this.at = at;
            this.from = from;
            this.fwd = Operations.forward(yaw);
            this.side = new Vec3(-fwd.z, 0.0D, fwd.x);
        }
    }

    private static final Map<String, Run> RUNS = new java.util.HashMap<>();

    /** Called for any other order to the force: planner, stop, another plan. */
    public static void stop(ForceRegistry.Force f) {
        RUNS.remove(ForceBrain.forceKey(f));
    }

    /** For the war map: from where to where, while a plan is under way. */
    public static Vec3[] under(ForceRegistry.Force f) {
        Run r = RUNS.get(ForceBrain.forceKey(f));
        return r == null ? null : new Vec3[]{r.from, r.at};
    }

    /** 0 foot, 1 bows, 2 riders, 3 mages. */
    public static int trade(Forces.UnitView u) {
        int[] n = new int[4];
        for (Guard g : u.members()) n[switch (Powers.role(g)) {
            case ARCHER -> 1;
            case RIDER -> 2;
            case MAGE, NECROMANCER -> 3;
            default -> 0;
        }]++;
        int best = 0;
        for (int i = 1; i < 4; i++) if (n[i] > n[best]) best = i;
        return best;
    }

    public static void clearAll() {
        RUNS.clear();
    }

    /** {@code look}: where the commander faces, for when the point is where they already stand. */
    public static void start(ServerLevel level, ForceRegistry.Force f, Easy what, Vec3 at, float look) {
        List<Forces.UnitView> units = live(level, f);
        Vec3 from = centre(units, at);
        float yaw = Kit.flat(from, at) < 6.0D ? look : Operations.facing(from, at);
        for (Forces.UnitView u : units) for (Guard g : u.members()) UnitOrders.obey(g); // whatever each was told by hand before gives way to the plan
        Plans.cancel(f);
        Operations.stop(f);
        stop(f);
        List<Guard> men = new java.util.ArrayList<>();
        for (Forces.UnitView u : units) men.addAll(u.members());
        Lessons.begin(level, f.owner, what, at, men);
        if (what == Easy.DEFEND) {
            Operations.start(level, f, Operations.Type.HOLD_LINE, at, yaw);
            return;
        }
        if (what == Easy.RETREAT) {
            boolean home = net.hfstack.rallyguard.contract.HqRegistry.get(level).ownedBy(f.owner).stream().anyMatch(h -> level.dimension().location().toString().equals(h.dimension));
            if (home) Operations.start(level, f, Operations.Type.ORDERLY_RETREAT, from, yaw);
            else for (Forces.UnitView u : units) order(level, f, u, UnitOrders.Kind.FOLLOW, null, 0.0F, FormationShape.COLUMN, 0.0D); // nowhere to go: back to who leads them
            return;
        }
        Run r = new Run(what, at, from, yaw);
        RUNS.put(ForceBrain.forceKey(f), r);
        step(level, f, r);
    }

    private static List<Forces.UnitView> live(ServerLevel level, ForceRegistry.Force f) {
        return Forces.units(level, f).stream().filter(u -> !u.members().isEmpty()).sorted(java.util.Comparator.comparing(Forces.UnitView::path)).toList();
    }

    private static void order(ServerLevel level, ForceRegistry.Force f, Forces.UnitView u, UnitOrders.Kind kind, @org.jetbrains.annotations.Nullable Vec3 at, float yaw, FormationShape shape, double radius) {
        UnitOrders.issue(level, UnitOrders.unitKey(f.owner, u.path()), kind, UnitOrders.Source.PLAN, at == null ? null : UnitOrders.ground(level, at), yaw, shape, null, radius, "easy plan", null, kind == UnitOrders.Kind.MOVE ? Plans.Tempo.RAPIDO.factor : 1.0D);
    }

    private static void charge(ServerLevel level, ForceRegistry.Force f, List<Forces.UnitView> units, Vec3 at) {
        for (Forces.UnitView u : units) order(level, f, u, UnitOrders.Kind.ATTACK_AREA, at, 0.0F, FormationShape.V, 20.0D);
    }

    private static boolean shoots(Forces.UnitView u) {
        return u.members().stream().filter(g -> Powers.role(g) == Powers.Role.ARCHER || Powers.role(g) == Powers.Role.MAGE).count() * 2 > u.members().size();
    }

    /** The unit that goes on its own: the riders; without them the reserve; without one, the last that doesn't shoot. */
    private static Forces.UnitView loose(List<Forces.UnitView> units) {
        for (String want : new String[]{"caballeria", "reserva"}) for (Forces.UnitView u : units) if (u.path().toLowerCase(java.util.Locale.ROOT).endsWith("/" + want)) return u;
        for (int i = units.size() - 1; i >= 0; i--) if (!shoots(units.get(i))) return units.get(i);
        return units.get(units.size() - 1);
    }

    private static boolean there(Forces.UnitView u, Vec3 spot, double within) {
        return Kit.flat(centre(List.of(u), spot), spot) < within;
    }

    /** Whoever these men fight, or is after them, within {@code reach} of a place; null if nobody. */
    @org.jetbrains.annotations.Nullable
    private static Vec3 foe(ServerLevel level, List<Forces.UnitView> units, Vec3 around, double reach) {
        for (Forces.UnitView u : units) for (Guard g : u.members()) {
            net.minecraft.world.entity.LivingEntity t = g.getTarget();
            if (t != null && t.isAlive() && Kit.flat(t.position(), around) < reach) return t.position();
        }
        for (net.minecraft.world.entity.Mob m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(around, around).inflate(reach, 12.0D, reach), m -> m.isAlive() && m.getTarget() instanceof Guard)) {
            if (units.stream().anyMatch(u -> u.members().contains(m.getTarget()))) return m.position();
        }
        return null;
    }

    /** Once a second, while it is the force's plan. */
    private static void step(ServerLevel level, ForceRegistry.Force f, Run r) {
        if (RUNS.get(ForceBrain.forceKey(f)) != r) return;
        List<Forces.UnitView> units = live(level, f);
        if (units.isEmpty() || !switch (r.what) {
            case ADVANCE -> advance(level, f, r, units);
            case FLANK -> flank(level, f, r, units);
            case BAIT -> bait(level, f, r, units);
            case RING -> ring(level, f, r, units);
            default -> false;
        }) {
            stop(f);
            return;
        }
        r.ticks++;
        Kit.later(level.getServer(), 20, () -> step(level, f, r));
    }

    /** Eight blocks at a time, those with swords and those with bows in turns; whoever stands covers. In contact, everyone goes in; then on again. */
    private static boolean advance(ServerLevel level, ForceRegistry.Force f, Run r, List<Forces.UnitView> units) {
        double all = Kit.flat(r.from, r.at);
        float yaw = Operations.facing(r.from, r.at);
        Vec3 now = centre(units, r.from), foe = foe(level, units, now, 13.0D);
        if (r.phase == 9) { // fighting
            if (foe != null) return r.ticks < 600;
            r.phase = 0;
            r.front = r.back = Math.max(0.0D, now.subtract(r.from).dot(r.fwd));
        } else if (foe != null) {
            charge(level, f, units, foe);
            r.phase = 9;
            return true;
        }
        if (r.front >= all && r.back >= all - 6.0D) {
            Operations.start(level, f, Operations.Type.HOLD_LINE, r.at, yaw);
            return false;
        }
        boolean swords = r.phase % 2 == 0;
        List<Forces.UnitView> move = units.stream().filter(u -> shoots(u) != swords).toList();
        double goal = swords ? r.front : r.back;
        Vec3 line = r.from.add(r.fwd.scale(goal - (swords ? 0.0D : 5.0D)));
        boolean done = r.ticks == 0 || move.isEmpty() || move.stream().allMatch(u -> there(u, line.add(r.side.scale(slot(units, u, !swords))), 3.5D)) || r.ticks % 8 == 7;
        if (!done) return r.ticks < 600;
        if (r.ticks > 0) r.phase++;
        boolean turn = r.phase % 2 == 0;
        double next = Math.min(all, Math.max(r.front, r.back) + 8.0D);
        if (turn) r.front = next;
        else r.back = next;
        for (Forces.UnitView u : units) if (shoots(u) != turn) {
            order(level, f, u, UnitOrders.Kind.HOLD, r.from.add(r.fwd.scale(next - (turn ? 0.0D : 5.0D))).add(r.side.scale(slot(units, u, !turn))), yaw, FormationShape.LINE, 0.0D);
        }
        return true;
    }

    /** Side by side with the others of its kind. */
    private static double slot(List<Forces.UnitView> units, Forces.UnitView u, boolean shooters) {
        List<Forces.UnitView> kin = units.stream().filter(k -> shoots(k) == shooters).toList();
        return (kin.indexOf(u) - (kin.size() - 1) / 2.0D) * 9.0D;
    }

    /** The anvil goes up to them and holds their eyes; the loose unit rides round, and both strike together. */
    private static boolean flank(ServerLevel level, ForceRegistry.Force f, Run r, List<Forces.UnitView> units) {
        Forces.UnitView hammer = loose(units);
        Vec3 near = r.at.subtract(r.fwd.scale(Math.min(11.0D, Kit.flat(r.from, r.at) * 0.5D))), wide = r.at.add(r.side.scale(19.0D)).subtract(r.fwd.scale(6.0D)), beside = r.at.add(r.side.scale(13.0D)).add(r.fwd.scale(4.0D));
        float yaw = Operations.facing(r.from, r.at);
        if (r.phase == 0) {
            for (Forces.UnitView u : units) {
                if (u == hammer) order(level, f, u, UnitOrders.Kind.MOVE, wide, yaw, FormationShape.COLUMN, 0.0D);
                else order(level, f, u, UnitOrders.Kind.HOLD, near.subtract(r.fwd.scale(shoots(u) ? 5.0D : 0.0D)).add(r.side.scale(slot(units, u, shoots(u)))), yaw, FormationShape.LINE, 0.0D);
            }
            r.phase = 1;
        } else if (r.phase == 1 && (there(hammer, wide, 5.0D) || r.ticks > 25)) {
            order(level, f, hammer, UnitOrders.Kind.MOVE, beside, Operations.facing(beside, r.at), FormationShape.V, 0.0D);
            r.phase = 2;
        } else if (r.phase == 2 && (there(hammer, beside, 5.0D) || r.ticks > 35)) {
            Vec3 foe = foe(level, units, r.at, 24.0D);
            charge(level, f, units, foe == null ? r.at : foe);
            return false;
        }
        return true;
    }

    /** The loose unit shows itself and runs for home; the rest wait where they stand now, and close on whoever follows. */
    private static boolean bait(ServerLevel level, ForceRegistry.Force f, Run r, List<Forces.UnitView> units) {
        Forces.UnitView lure = loose(units);
        List<Forces.UnitView> rest = units.stream().filter(u -> u != lure).toList();
        float yaw = Operations.facing(r.from, r.at);
        if (r.phase == 0) {
            for (Forces.UnitView u : rest) order(level, f, u, UnitOrders.Kind.HOLD, r.from.subtract(r.fwd.scale(shoots(u) ? 5.0D : 0.0D)).add(r.side.scale(slot(rest, u, shoots(u)))), yaw, FormationShape.LINE, 0.0D);
            order(level, f, lure, UnitOrders.Kind.MOVE, r.at, yaw, FormationShape.COLUMN, 0.0D);
            r.phase = 1;
        } else if (r.phase == 1 && (there(lure, r.at, 5.0D) || foe(level, List.of(lure), centre(List.of(lure), r.at), 9.0D) != null || r.ticks > 40)) {
            for (net.minecraft.world.entity.Mob m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(r.at, r.at).inflate(20.0D, 8.0D, 20.0D), m -> m.isAlive() && m.getTarget() == null && !lure.members().isEmpty() && net.hfstack.rallyguard.power.Sides.foe(level, f.owner, m))) {
                m.setTarget(lure.members().get(m.getId() % lure.members().size())); // seen: here they come
            }
            order(level, f, lure, UnitOrders.Kind.MOVE, r.from.subtract(r.fwd.scale(9.0D)), Operations.facing(r.at, r.from), FormationShape.COLUMN, 0.0D);
            r.phase = 2;
            r.back = r.ticks;
        } else if (r.phase == 2) {
            Vec3 foe = foe(level, units, r.from.add(r.fwd.scale(4.0D)), 11.0D);
            if (foe != null) {
                charge(level, f, units, foe);
                return false;
            }
            if (r.ticks - r.back > 45) { // nobody came
                Operations.start(level, f, Operations.Type.HOLD_LINE, r.from, yaw);
                return false;
            }
        }
        return true;
    }

    /** Round it first, each unit from its own side, and then all in at once. */
    private static boolean ring(ServerLevel level, ForceRegistry.Force f, Run r, List<Forces.UnitView> units) {
        int n = Math.max(1, units.size());
        double start = Math.atan2(r.from.z - r.at.z, r.from.x - r.at.x);
        boolean all = true;
        for (int i = 0; i < units.size(); i++) {
            Forces.UnitView u = units.get(i);
            double a = start + Math.PI * 2.0D * i / n, d = shoots(u) ? 18.0D : 13.0D;
            Vec3 spot = r.at.add(Math.cos(a) * d, 0.0D, Math.sin(a) * d);
            if (r.phase == 0) order(level, f, u, UnitOrders.Kind.MOVE, spot, Operations.facing(spot, r.at), FormationShape.LINE, 0.0D);
            all &= there(u, spot, 6.0D);
        }
        boolean met = foe(level, units, centre(units, r.from), 8.0D) != null; // they came out: no more walking round
        if (r.phase++ == 0 || !all && !met && r.ticks < 25) return true;
        Vec3 foe = foe(level, units, r.at, 24.0D);
        charge(level, f, units, foe == null ? r.at : foe);
        return false;
    }
}
