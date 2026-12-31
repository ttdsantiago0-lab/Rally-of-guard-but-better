package net.hfstack.rallyguard.force;

import net.hfstack.rallyguard.combat.FireMode;
import net.hfstack.rallyguard.command.SlotQueue;
import net.hfstack.rallyguard.command.SquadDirectives;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.DirectiveRegistry;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.formation.Formation;
import net.hfstack.rallyguard.formation.FormationLayout;
import net.hfstack.rallyguard.formation.FormationShape;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.Engagement;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.order.GuardPosts;
import net.hfstack.rallyguard.order.RetreatPlanner;
import net.hfstack.rallyguard.veterancy.VeterancyEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * E3A A2 - VERSIONED unit directives: one record per unit ("owner#Squad/Unit"), never one
 * message per guard. A force rule, an operation or a plan phase {@link #issue}s a new
 * {@link UnitOrder} (version + 1); each guard compares its unit's version with the one it
 * applied, in its own staggered once-a-second turn ({@link #applyIfNewer}), and carries the
 * order out locally (its slot in the unit's formation, its fire style...). That is what lets
 * an order reach hundreds of guards without a per-tick cost.
 * <p>
 * Precedence ({@code docs/ORDENES_JERARQUIA.md}): a player's explicit order to a guard wins
 * for {@code force.playerOverrideSeconds} (default 60) over every automatic directive
 * (FORCE, PLAN, CAPTAIN); after that the newest directive of its unit applies again. Among
 * automatic directives the unit keeps one record, so the newest version always wins.
 */
public final class UnitOrders {
    private UnitOrders() {
    }

    public enum Source { PLAYER, PLAN, FORCE, CAPTAIN }

    /** What a unit is told to do. Positions are the unit's anchor; each guard finds its own slot. */
    public enum Kind { HOLD, MOVE, RETREAT_HQ, FALLBACK, ATTACK_AREA, FIRE_STYLE, FOLLOW, RELAX, FREE }

    /**
     * @param style    fire style for FIRE_STYLE / HOLD (null = unchanged)
     * @param radius   ATTACK_AREA radius
     */
    /**
     * @param layout E3B G1: formation geometry (null = the unit's stored layout)
     * @param tempo  E3B P1 TEMPO: multiplier of the navigation speed REQUESTED for this order
     *               (never the entity's own speed or attributes); 1 = normal
     */
    public record UnitOrder(long version, Kind kind, Source source, @Nullable Vec3 anchor, float facingYaw,
                            FormationShape shape, @Nullable FireMode style, double radius, long issuedTick, String why,
                            @Nullable FormationLayout layout, double tempo) {
    }

    private static final Map<String, UnitOrder> ORDERS = new HashMap<>();
    /** E3B R4 (A10): what each guard last carried out - the unit AND its version (versions are per unit). */
    private record Applied(String key, long version) {
    }

    private static final Map<UUID, Applied> APPLIED = new HashMap<>();
    /** A guard new to a unit ignores that unit's directive if it is older than this (a stale RETREAT_HQ...). */
    static final long STALE_FOR_NEWCOMER_TICKS = 20L * 60L;
    private static final Map<UUID, Long> PLAYER_ORDER = new HashMap<>();
    /** E3B P1 TEMPO: unit key -> multiplier of the navigation speed requested for its orders (plan phases). */
    private static final Map<String, Double> TEMPO = new HashMap<>();

    public static void setTempo(String unitKey, double factor) {
        if (Math.abs(factor - 1.0D) < 1.0E-6) TEMPO.remove(unitKey);
        else TEMPO.put(unitKey, Math.max(0.5D, Math.min(1.6D, factor)));
    }

    public static double tempoOf(String unitKey) {
        return TEMPO.getOrDefault(unitKey, 1.0D);
    }

    /** E3B G3: ad-hoc groups (guards in no squad given one instruction): guard -> key, key -> members. */
    private static final Map<UUID, String> ADHOC = new HashMap<>();
    private static final Map<String, java.util.Set<UUID>> ADHOC_MEMBERS = new HashMap<>();
    /** One shared SquadDirectives object per (unit, version): the ladder sees one group. */
    private static final Map<String, SquadDirectives.Directive> DIRECTIVE = new HashMap<>();

    public static String unitKey(UUID owner, String unitPath) {
        return owner + "#" + unitPath.toLowerCase(Locale.ROOT);
    }

    @Nullable
    public static String unitKeyOf(ServerLevel level, Guard guard) {
        String adhoc = ADHOC.get(guard.getUUID());
        if (adhoc != null) return adhoc;
        UUID owner = GuardOwnership.getOwner(guard);
        if (owner == null) return null;
        Optional<String> path = SquadRegistry.get(level).pathOf(guard.getUUID());
        return path.map(p -> unitKey(owner, p)).orElse(null);
    }

    @Nullable
    public static UnitOrder current(String unitKey) {
        return ORDERS.get(unitKey);
    }

    /** Issues a new version for a unit; returns it. */
    public static UnitOrder issue(ServerLevel level, String unitKey, Kind kind, Source source, @Nullable Vec3 anchor,
                                  float yaw, FormationShape shape, @Nullable FireMode style, double radius, String why) {
        return issue(level, unitKey, kind, source, anchor, yaw, shape, style, radius, why, null, 1.0D);
    }

    /** E3B: the same, with a formation layout (null = the unit's) and a tempo (navigation speed multiplier). */
    public static UnitOrder issue(ServerLevel level, String unitKey, Kind kind, Source source, @Nullable Vec3 anchor,
                                  float yaw, FormationShape shape, @Nullable FireMode style, double radius, String why,
                                  @Nullable FormationLayout layout, double tempo) {
        UnitOrder previous = ORDERS.get(unitKey);
        long version = previous == null ? 1 : previous.version() + 1;
        UnitOrder order = new UnitOrder(version, kind, source, anchor, yaw, shape, style, radius, level.getGameTime(), why,
                layout, Math.max(0.5D, Math.min(1.6D, tempo)));
        ORDERS.put(unitKey, order);
        DIRECTIVE.remove(unitKey);
        return order;
    }

    /** The player gave these guards an explicit order now (they ignore automatic directives for a while). */
    public static void notePlayerOrder(Collection<Guard> guards) {
        for (Guard g : guards) PLAYER_ORDER.put(g.getUUID(), g.level().getGameTime());
        net.hfstack.rallyguard.command.InstructionRunner.release(guards); // E3B G3: a new order ends an instruction
    }

    /** E3-COORD (simulation): these guards no longer count as under a fresh player order. */
    public static void forgetPlayerOrder(Collection<Guard> guards) {
        for (Guard g : guards) PLAYER_ORDER.remove(g.getUUID());
    }

/** The commander has just put a plan in motion: what they told this guard by hand before no longer holds it back. */
    static void obey(Guard guard) {
        PLAYER_ORDER.remove(guard.getUUID());
    }

    public static boolean underPlayerOrder(Guard guard) {
        Long t = PLAYER_ORDER.get(guard.getUUID());
        return t != null && guard.level().getGameTime() - t < 20L * RallyConfig.i(RallyConfig.PLAYER_OVERRIDE_SECONDS, 60);
    }

    /**
     * In the guard's own turn: if its unit has a newer directive than the one it carried out,
     * carry it out now (unless a player's order is still fresh for it). Cheap when nothing changed.
     */
    public static void applyIfNewer(ServerLevel level, Guard guard) {
        if (ORDERS.isEmpty()) return;
        String key = unitKeyOf(level, guard);
        if (key == null) return;
        UnitOrder order = ORDERS.get(key);
        if (order == null) return;
        Applied applied = APPLIED.get(guard.getUUID());
        boolean sameUnit = applied != null && applied.key().equals(key);
        if (sameUnit && applied.version() >= order.version()) return;
        if (order.source() != Source.PLAYER && underPlayerOrder(guard)) return; // the player's last word wins for now
        APPLIED.put(guard.getUUID(), new Applied(key, order.version()));
        // E3B R4 (A10): a guard that just joined this unit doesn't run a directive issued long before it came.
        if (!sameUnit && level.getGameTime() - order.issuedTick() > STALE_FOR_NEWCOMER_TICKS) return;
        // F265/F469/F571: mark the apply of an InstructionRunner directive ("instr ..." why) for SlotQueue, which picks
        // its first-step wait (sim tags ord:nodelay / ord:delaycap / ord:stagger, else the key [orders] leaderWait)
        boolean instr = order.source() == Source.PLAYER
                && order.why() != null && order.why().startsWith("instr ");
        if (instr) net.hfstack.rallyguard.command.SlotQueue.instrApply = true;
        try {
            apply(level, guard, key, order);
        } finally {
            if (instr) net.hfstack.rallyguard.command.SlotQueue.instrApply = false;
        }
        net.hfstack.rallyguard.debug.SimProbe.unitOrderApplied(guard, order.source().name());
        // F167 (O9): who posts the guards - a no-op outside a simulation (count() only sees sim entities)
        if (net.hfstack.rallyguard.debug.SimProbe.isActive()) {
            net.hfstack.rallyguard.debug.SimProbe.count(guard, "uo:" + order.source().name() + ":" + order.kind().name());
            // F172 (O9): which FORCE rule issued it (ForceBrain.compile passes rule.id() as the order's why)
            if (order.source() == Source.FORCE)
                net.hfstack.rallyguard.debug.SimProbe.count(guard, "uoRule:" + order.why());
        }
    }

    /** E3B R8 (B12): the member list of a unit, computed once per (key, version) and second, shared by its guards. */
    private record Members(long version, long tick, List<Guard> list) {
    }

    private static final Map<String, Members> MEMBERS = new HashMap<>();

    private static List<Guard> membersFor(ServerLevel level, String key, UnitOrder order) {
        Members m = MEMBERS.get(key);
        long now = level.getGameTime();
        if (m != null && m.version() == order.version() && now - m.tick() < 20) return new ArrayList<>(m.list());
        List<Guard> list = members(level, key);
        if (MEMBERS.size() > 4096) MEMBERS.clear();
        MEMBERS.put(key, new Members(order.version(), now, list));
        return new ArrayList<>(list);
    }

    private static void apply(ServerLevel level, Guard guard, String key, UnitOrder order) {
        boolean slotKind = order.kind() == Kind.HOLD || order.kind() == Kind.MOVE || order.kind() == Kind.FALLBACK;
        SlotPlan plan = slotPlanOn() && slotKind && order.anchor() != null ? PLAN.get(key) : null;
        if (plan != null && plan.version() != order.version()) plan = null;
        Vec3 planned = plan == null ? null : plan.spot().get(guard.getUUID());
        if (planned != null) { // F546 (slots:plan; game default since F564): the plan of this (key, version) already gives this guard its slot
            net.hfstack.rallyguard.debug.sim.SimExtras.count("act:slotPlanHit");
            double tempo = (order.tempo() <= 0 ? 1.0D : order.tempo()) * tempoOf(key);
            SquadDirectives.Directive d = DIRECTIVE.get(key);
            if (d == null) {
                List<Guard> unit = membersFor(level, key, order);
                if (!unit.contains(guard)) unit.add(guard);
                d = DIRECTIVE.computeIfAbsent(key, k -> new SquadDirectives.Directive(kindFor(order.kind()),
                        order.anchor(), order.facingYaw(), captainOf(unit), order.issuedTick(), 0, 1));
            }
            SquadDirectives.push(List.of(guard), d);
            SlotQueue.enqueue(guard, planned, (order.kind() == Kind.FALLBACK ? 1.1D : 1.0D) * tempo);
            if (order.style() != null) DirectiveRegistry.get(level).setFireMode(guard.getUUID(), order.style().name());
            return;
        }
        List<Guard> unit = membersFor(level, key, order);
        if (!unit.contains(guard)) unit.add(guard);
        FormationLayout layout = layoutOf(level, key, order);
        if (layout.isDefault()) {
            unit.sort((a, b) -> a.getUUID().compareTo(b.getUUID()));
        } else { // E3B G1: the toughest take the exposed slots (same order computed by every member)
            unit.sort(java.util.Comparator.comparingDouble((Guard m) -> -net.hfstack.rallyguard.command.GroupProfile.toughness(m))
                    .thenComparing(Guard::getUUID));
        }
        int rankInUnit = Math.max(0, unit.indexOf(guard));
        double tempo = (order.tempo() <= 0 ? 1.0D : order.tempo()) * tempoOf(key); // E3B P1: the plan's tempo too
        SquadDirectives.Directive d = DIRECTIVE.computeIfAbsent(key, k -> new SquadDirectives.Directive(kindFor(order.kind()),
                order.anchor(), order.facingYaw(), captainOf(unit), order.issuedTick(), 0, 1));
        SquadDirectives.push(List.of(guard), d);
        switch (order.kind()) {
            case HOLD, MOVE, FALLBACK -> {
                if (order.anchor() == null) return;
                Formation formation = new Formation(order.shape(), Formation.DEFAULT_SPACING, layout);
                List<Vec3> slots = formation.positions(order.anchor(), order.facingYaw(), Math.max(1, unit.size()));
                List<Integer> exposure = formation.exposureOrder(Math.max(1, unit.size()));
                int slot = exposure.get(Math.min(rankInUnit, exposure.size() - 1));
                Vec3 spot = slots.get(Math.min(slot, slots.size() - 1));
                if (slotPlanOn() && plan == null) { // F546: first apply of this (key, version) makes the plan; a newcomer (plan without it) keeps today's path
                    SlotPlan made = makePlan(formation, order, unit, slots, exposure);
                    if (PLAN.size() > 4096) PLAN.clear();
                    PLAN.put(key, made);
                    net.hfstack.rallyguard.debug.sim.SimExtras.count("act:slotPlan");
                    Vec3 mine = made.spot().get(guard.getUUID());
                    if (mine != null) spot = mine;
                }
                SlotQueue.enqueue(guard, spot, (order.kind() == Kind.FALLBACK ? 1.1D : 1.0D) * tempo);
                if (order.style() != null) DirectiveRegistry.get(level).setFireMode(guard.getUUID(), order.style().name());
            }
            case FIRE_STYLE -> {
                if (order.style() != null) DirectiveRegistry.get(level).setFireMode(guard.getUUID(), order.style().name());
            }
            case RETREAT_HQ -> {
                CommandTargeting.disengage(guard);
                BlockPos home = hqOf(level, guard);
                if (home == null) {
                    GuardModes.follow(guard);
                    return;
                }
                double a = rankInUnit * 2.399963D; // golden angle: spread the unit around the HQ
                double r = 1.5D + Math.sqrt(rankInUnit) * 1.2D;
                Vec3 spot = Vec3.atBottomCenterOf(home).add(Math.cos(a) * r, 0, Math.sin(a) * r);
                GuardModes.postAndMove(guard, spot, 1.15D * tempo);
            }
            case ATTACK_AREA -> {
                if (order.anchor() == null) return;
                LivingEntity enemy = nearestEnemy(level, guard, order.anchor(), order.radius());
                if (enemy != null && (Engagement.isRanged(guard) || Engagement.tryEngage(guard, enemy))) {
                    CommandTargeting.issue(guard, enemy);
                } else {
                    GuardModes.postAndMove(guard, order.anchor(), 1.1D * tempo);
                }
            }
            case FOLLOW -> GuardModes.follow(guard);
            case RELAX, FREE -> GuardModes.free(guard);
        }
    }

    /**
     * F546 (tags {@code slots:plan} / {@code slots:near}; since F564 the plan is also the game's default, key
     * {@code [orders] slotPlan}; {@code slots:near} stays sim only). {@code simSlotPlan}:
     * the guard -> slot map of a HOLD / MOVE / FALLBACK directive is computed once per (key, version), with today's
     * order and assignment, and read by every other guard of it. {@code simSlotNear} (implies the plan, LINE only):
     * each row (same forward offset) gets the same guards as today's assignment, but inside the row guards sorted by
     * their lateral coordinate (read once, now) take the row's slots sorted by their lateral offset.
     */
    public static boolean simSlotPlan = false;
    public static boolean simSlotNear = false;
    /** F564: sim tag {@code off:slotPlan} - the config key is ignored in this run (slots:plan / slots:near still force it). */
    public static boolean simSlotPlanOff = false;

    /** F564: the slot plan acts if a sim tag forces it, or config {@code [orders] slotPlan} (on by default) unless off:slotPlan. */
    public static boolean slotPlanOn() {
        return simSlotPlan || (!simSlotPlanOff && net.hfstack.rallyguard.config.RallyConfig.get(
                net.hfstack.rallyguard.config.RallyConfig.SLOT_PLAN::get, Boolean.TRUE));
    }

    private record SlotPlan(long version, Map<UUID, Vec3> spot) {
    }

    private static final Map<String, SlotPlan> PLAN = new HashMap<>();

    private static SlotPlan makePlan(Formation formation, UnitOrder order, List<Guard> unit, List<Vec3> slots, List<Integer> exposure) {
        Map<UUID, Integer> slotOf = new HashMap<>();
        for (int k = 0; k < unit.size(); k++) {
            int s = exposure.get(Math.min(k, exposure.size() - 1));
            slotOf.put(unit.get(k).getUUID(), Math.min(s, slots.size() - 1));
        }
        if (simSlotNear && order.shape() == FormationShape.LINE) {
            List<double[]> local = formation.localOffsets(Math.max(1, unit.size()));
            if (local.size() == slots.size()) {
                double yawRad = Math.toRadians(order.facingYaw());
                double rightX = -Math.cos(yawRad), rightZ = -Math.sin(yawRad); // as Formation.positions: right = (-forwardZ, forwardX)
                Vec3 anchor = order.anchor();
                Map<Long, List<Guard>> rows = new java.util.LinkedHashMap<>();
                for (Guard g : unit) {
                    Integer s = slotOf.get(g.getUUID());
                    if (s == null) continue;
                    rows.computeIfAbsent(Math.round(local.get(s)[1] * 4.0D), r -> new ArrayList<>()).add(g);
                }
                Map<UUID, Integer> near = new HashMap<>(slotOf);
                for (List<Guard> row : rows.values()) {
                    List<Integer> rowSlots = new ArrayList<>();
                    for (Guard g : row) rowSlots.add(slotOf.get(g.getUUID()));
                    if (new java.util.HashSet<>(rowSlots).size() != rowSlots.size()) continue; // shared slot: leave the row as today
                    rowSlots.sort(java.util.Comparator.comparingDouble((Integer s) -> local.get(s)[0]));
                    Map<UUID, Double> lat = new HashMap<>();
                    for (Guard g : row) lat.put(g.getUUID(), (g.getX() - anchor.x) * rightX + (g.getZ() - anchor.z) * rightZ);
                    List<Guard> byLat = new ArrayList<>(row);
                    byLat.sort(java.util.Comparator.comparingDouble((Guard g) -> lat.get(g.getUUID())).thenComparing(Guard::getUUID));
                    for (int i = 0; i < byLat.size(); i++) near.put(byLat.get(i).getUUID(), rowSlots.get(i));
                }
                slotOf = near;
                net.hfstack.rallyguard.debug.sim.SimExtras.count("act:slotNear");
            }
        }
        Map<UUID, Vec3> spot = new HashMap<>();
        for (Map.Entry<UUID, Integer> e : slotOf.entrySet()) spot.put(e.getKey(), slots.get(e.getValue()));
        return new SlotPlan(order.version(), spot);
    }

    /** E3B G1: the order's layout, else the one stored for the unit, else DEFAULT (always DEFAULT when disabled). */
    static FormationLayout layoutOf(ServerLevel level, String key, UnitOrder order) {
        if (!RallyConfig.on(RallyConfig.LAYOUT_ENABLED)) return FormationLayout.DEFAULT;
        if (order.layout() != null) return order.layout();
        int hash = key.indexOf('#');
        if (hash <= 0) return FormationLayout.DEFAULT;
        try {
            UUID owner = UUID.fromString(key.substring(0, hash));
            return net.hfstack.rallyguard.contract.FormationRegistry.get(level).unitLayout(owner, key.substring(hash + 1));
        } catch (IllegalArgumentException e) {
            return FormationLayout.DEFAULT;
        }
    }

    private static SquadDirectives.Kind kindFor(Kind k) {
        return switch (k) {
            case HOLD, MOVE -> SquadDirectives.Kind.HOLD;
            case RETREAT_HQ, FALLBACK -> SquadDirectives.Kind.RETREAT;
            case ATTACK_AREA -> SquadDirectives.Kind.ATTACK;
            case FOLLOW -> SquadDirectives.Kind.FOLLOW;
            default -> SquadDirectives.Kind.FREE;
        };
    }

    @Nullable
    private static UUID captainOf(List<Guard> unit) {
        Guard c = net.hfstack.rallyguard.command.CommandStructure.captainOf(unit);
        return c == null ? null : c.getUUID();
    }

    /**
     * E3B G3: binds guards that belong to no squad into an ad-hoc unit {@code key} (an instruction
     * given to a loose selection), so it gets versioned directives like any unit.
     */
    public static void bindAdhoc(String key, Collection<Guard> guards) {
        java.util.Set<UUID> set = ADHOC_MEMBERS.computeIfAbsent(key, k -> new java.util.HashSet<>());
        for (Guard g : guards) {
            String old = ADHOC.put(g.getUUID(), key);
            if (old != null && !old.equals(key)) {
                java.util.Set<UUID> was = ADHOC_MEMBERS.get(old);
                if (was != null) was.remove(g.getUUID());
            }
            set.add(g.getUUID());
        }
    }

    /** F16e (sim telemetry): size of the ad-hoc set of {@code key} (0 = none: a squad unit). */
    public static int adhocSize(String key) {
        java.util.Set<UUID> set = ADHOC_MEMBERS.get(key);
        return set == null ? 0 : set.size();
    }

    /**
     * F510 (tag {@code ord:fresh}; the game's default since F564, key {@code [orders] freshAdhocOrders}): unbinding an ad-hoc unit also forgets which
     * version of that key each of its guards applied, and the cached member list of the key. The next ad-hoc unit
     * often gets the SAME key (same first guard) and restarts at version 1, which the old APPLIED entry would discard.
     */
    public static boolean simFreshAdhoc = false;
    /** F564: sim tag {@code off:freshAdhocOrders} - the config key is ignored in this run (ord:fresh still forces it). */
    public static boolean simFreshAdhocOff = false;

    /** F564: fresh ad-hoc units act if ord:fresh forces it, or config {@code [orders] freshAdhocOrders} (on by default). */
    public static boolean freshAdhocOn() {
        return simFreshAdhoc || (!simFreshAdhocOff && net.hfstack.rallyguard.config.RallyConfig.get(
                net.hfstack.rallyguard.config.RallyConfig.FRESH_ADHOC_ORDERS::get, Boolean.TRUE));
    }

    public static void unbindAdhoc(String key) {
        java.util.Set<UUID> set = ADHOC_MEMBERS.remove(key);
        boolean fresh = freshAdhocOn();
        if (set != null) for (UUID id : set) {
            ADHOC.remove(id, key);
            if (fresh) {
                Applied a = APPLIED.get(id);
                if (a != null && a.key().equals(key)) {
                    APPLIED.remove(id);
                    net.hfstack.rallyguard.debug.sim.SimExtras.count("act:adhocFresh");
                }
            }
        }
        if (fresh) MEMBERS.remove(key);
        PLAN.remove(key); // F546
        ORDERS.remove(key);
        DIRECTIVE.remove(key);
    }

    /** Loaded, living guards of a unit key. */
    public static List<Guard> members(ServerLevel level, String key) {
        List<Guard> out = new ArrayList<>();
        java.util.Set<UUID> adhoc = ADHOC_MEMBERS.get(key);
        if (adhoc != null) {
            for (UUID id : adhoc) {
                if (level.getEntity(id) instanceof Guard g && g.isAlive()) out.add(g);
            }
            return out;
        }
        if (simUnitIndex) { // F62
            List<Guard> indexed = unitIndex(level).get(key);
            if (indexed != null) for (Guard g : indexed) if (g.isAlive()) out.add(g);
            return out;
        }
        SquadRegistry squads = SquadRegistry.get(level);
        for (Guard g : net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension())) {
            if (!g.isAlive()) continue;
            UUID owner = GuardOwnership.getOwner(g);
            if (owner == null) continue;
            Optional<String> path = squads.pathOf(g.getUUID());
            if (path.isPresent() && key.equals(unitKey(owner, path.get()))) out.add(g);
        }
        return out;
    }

    /**
     * F62 (sim only, tag {@code perf:unitIndex}, false by default): {@link #members} reads a unit key -> members index
     * built with ONE walk of the loaded guards per tick and dimension (same filter as the walk it replaces), instead of
     * one walk per call. Callers get a new list of the still-alive members, in walk order.
     */
    public static boolean simUnitIndex = true; // F74: default ON (David 2026-11-21); tag off:unitIndex switches it off in the sim

    private record UnitIndex(long tick, Map<String, List<Guard>> byKey) {
    }

    private static final Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, UnitIndex> UNIT_INDEX = new HashMap<>();

    private static Map<String, List<Guard>> unitIndex(ServerLevel level) {
        long now = level.getGameTime();
        UnitIndex idx = UNIT_INDEX.get(level.dimension());
        if (idx != null && idx.tick() == now) return idx.byKey();
        long t0 = net.hfstack.rallyguard.debug.Perf.t0();
        Map<String, List<Guard>> byKey = new HashMap<>();
        SquadRegistry squads = SquadRegistry.get(level);
        for (Guard g : net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension())) {
            if (!g.isAlive()) continue;
            UUID owner = GuardOwnership.getOwner(g);
            if (owner == null) continue;
            Optional<String> path = squads.pathOf(g.getUUID());
            if (path.isPresent()) byKey.computeIfAbsent(unitKey(owner, path.get()), k -> new ArrayList<>()).add(g);
        }
        UNIT_INDEX.put(level.dimension(), new UnitIndex(now, byKey));
        net.hfstack.rallyguard.debug.Perf.add(net.hfstack.rallyguard.debug.Perf.Sys.UNIT_INDEX, t0);
        return byKey;
    }

    @Nullable
    public static BlockPos hqOf(ServerLevel level, Guard guard) { // public since F566 (HUIR's refuge)
        SquadRegistry squads = SquadRegistry.get(level);
        return squads.squadOf(guard.getUUID())
                .map(s -> RetreatPlanner.hqOf(squads, HqRegistry.get(level), s))
                .filter(h -> h.dimension.equals(level.dimension().location().toString()))
                .map(h -> h.pos).orElse(null);
    }

    @Nullable
    private static LivingEntity nearestEnemy(ServerLevel level, Guard guard, Vec3 at, double radius) {
        LivingEntity best = null;
        double bestD = radius * radius;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(at, at).inflate(radius), LivingEntity::isAlive)) {
            if (!VeterancyEvents.realEnemy(guard, e) || !CommandTargeting.wouldAccept(guard, e)) continue;
            double d = e.position().distanceToSqr(at);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    /** The version of its unit's directive this guard carried out (0 = none). */
    public static long appliedVersion(UUID guardId) {
        Applied a = APPLIED.get(guardId);
        return a == null ? 0L : a.version();
    }

    /** E3B R4: the newest explicit player order among these guards (tick, -1 = none). */
    public static long lastPlayerOrder(Collection<Guard> guards) {
        long best = -1;
        for (Guard g : guards) best = Math.max(best, PLAYER_ORDER.getOrDefault(g.getUUID(), -1L));
        return best;
    }

    /** E3B R4: drops the directives of a squad and its units ("owner#squad" and "owner#squad/..."). */
    public static void forgetPrefix(String prefix) {
        ORDERS.keySet().removeIf(k -> k.equals(prefix) || k.startsWith(prefix + "/"));
        DIRECTIVE.keySet().removeIf(k -> k.equals(prefix) || k.startsWith(prefix + "/"));
        TEMPO.keySet().removeIf(k -> k.equals(prefix) || k.startsWith(prefix + "/"));
        PLAN.keySet().removeIf(k -> k.equals(prefix) || k.startsWith(prefix + "/")); // F546
    }

    public static void forget(UUID guardId) {
        APPLIED.remove(guardId);
        PLAYER_ORDER.remove(guardId);
        String adhoc = ADHOC.remove(guardId);
        if (adhoc != null) {
            java.util.Set<UUID> set = ADHOC_MEMBERS.get(adhoc);
            if (set != null) set.remove(guardId);
        }
    }

    public static void clearAll() {
        ORDERS.clear();
        APPLIED.clear();
        PLAYER_ORDER.clear();
        DIRECTIVE.clear();
        ADHOC.clear();
        ADHOC_MEMBERS.clear();
        MEMBERS.clear();
        TEMPO.clear();
        PLAN.clear(); // F546
        UNIT_INDEX.clear(); // F62
    }

    /** Spot used by unit maneuvers: {@code standableNear} of a point. */
    static Vec3 ground(ServerLevel level, Vec3 p) {
        return Vec3.atBottomCenterOf(GuardPosts.standableNear(level, p));
    }
}
