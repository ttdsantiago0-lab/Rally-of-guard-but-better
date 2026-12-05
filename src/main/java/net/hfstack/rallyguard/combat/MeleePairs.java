package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.debug.sim.SimExtras;
import net.hfstack.rallyguard.event.SafeTick;
import net.hfstack.rallyguard.order.Engagement;
import net.minecraft.world.entity.LivingEntity;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * F380 (O7, SIMULATION ONLY, tag {@code melee:pair}): melee pairs. A target takes one blow every 10 ticks and a sword
 * strikes every 20, so two guards alternating (what {@link MeleeWindows} already does) saturate one enemy and a third
 * adds nothing: the best concentration is the pair. Once a second, per side with the group layer on (the same switch
 * as {@link FireWindows}: {@code simOffBlue} / {@code simOffRed}):
 * <ol>
 *     <li>melee guards alive (owned, {@code !Engagement.isRanged}) and live enemies that one of them targets or that
 *     stand within 6 blocks of one of them;</li>
 *     <li>pairs still valid are kept (target alive and the guard within 8 blocks of it; a member that fails leaves,
 *     the other stays and the slot is refilled);</li>
 *     <li>F405 (v2, by proximity): repeat - among the candidate enemies that can be COMPLETED (1 held and a free guard
 *     within 6 blocks, or 0 held and two free guards within 6), take the one whose farthest needed guard is nearest
 *     (tie: health, then id) and give it those guards; until none can be completed. A guard left without a partner is
 *     not assigned (no discipline, its own target): a lone pair member is released at the end of the step.
 *     {@code setTarget} goes through the combat gate, after {@link Engagement#tryEngage}.</li>
 * </ol>
 * Pair discipline: while its pair target lives and is within 8 blocks, the gate
 * ({@code GuardStanceHandler#gate}) refuses any other non-null target, the attacker at its back included (null always
 * passes; explicit commander orders pass). Counters: {@code pair:assign}, {@code pair:refused}; in every run (tag or
 * not) {@code pairShareBlue} / {@code pairShareRed} = melee guards whose target has at least 2 of their side on it,
 * over melee guards with a target, sampled once a second; F405: {@code pairShareContactBlue} / {@code pairShareContactRed}
 * = the same, only in samples with at least 4 melee guards of the side on a target and one of them within 6 blocks of
 * it; {@code pairAssignDist} = mean guard -> target distance at a fresh assignment. Nothing of this exists outside a
 * simulation run.
 */
public final class MeleePairs {
    private MeleePairs() {
    }

    private static final double SEEK = 6.0D, KEEP = 8.0D;
    private static boolean on = false;
    /** True while this class sets a target itself (the discipline must not refuse its own assignment). */
    private static boolean assigning = false;
    private static final Map<UUID, LivingEntity> PAIR = new HashMap<>();
    /** pairShare sums: [blue num, blue den, red num, red den]. */
    private static final long[] SHARE = new long[4];
    /** F405: contact-only pairShare sums, same layout. */
    private static final long[] CONTACT = new long[4];
    /** F405: {sum of distances, fresh assignments}. */
    private static final double[] ASSIGN_D = new double[2];

    /** Per run (SimExtras.begin) and at batch end (SimRunner.finishBatch, with false). */
    public static void begin(boolean tag) {
        on = tag;
        assigning = false;
        PAIR.clear();
        java.util.Arrays.fill(SHARE, 0L);
        java.util.Arrays.fill(CONTACT, 0L);
        java.util.Arrays.fill(ASSIGN_D, 0.0D);
    }

    /** Sim fight tick: once a second, pairs (only with the tag) and the pairShare sample (always). */
    public static void tick(int tick, List<LivingEntity> blue, List<LivingEntity> red) {
        if (tick % 20 != 0 || !SimExtras.running()) return;
        if (on) {
            if (!FireWindows.simOffBlue) step(blue, red);
            if (!FireWindows.simOffRed) step(red, blue);
        }
        sample(0, blue);
        sample(1, red);
    }

    /** The gate's pair discipline: true = refuse this new (non-null) target. */
    public static boolean refuses(Guard guard, LivingEntity newTarget) {
        if (!on || assigning || newTarget == null || !SimExtras.running()) return false;
        LivingEntity t = PAIR.get(guard.getUUID());
        if (t == null || t == newTarget) return false;
        if (!t.isAlive() || t.isRemoved() || guard.distanceTo(t) > KEEP) {
            PAIR.remove(guard.getUUID());
            return false;
        }
        SimExtras.count("pair:refused");
        return true;
    }

    private static List<Guard> melee(List<LivingEntity> units) {
        List<Guard> out = new ArrayList<>();
        for (LivingEntity e : units) {
            if (e instanceof Guard g && g.isAlive() && !g.isRemoved() && GuardOwnership.getOwner(g) != null
                    && !Engagement.isRanged(g)) out.add(g);
        }
        return out;
    }

    private static void step(List<LivingEntity> mine, List<LivingEntity> enemies) {
        List<Guard> guards = melee(mine);
        if (guards.isEmpty()) return;
        // 2. keep the valid pairs
        Map<LivingEntity, Integer> held = new IdentityHashMap<>();
        Set<UUID> assigned = new HashSet<>();
        for (Guard g : guards) {
            LivingEntity t = PAIR.get(g.getUUID());
            if (t == null) continue;
            if (!t.isAlive() || t.isRemoved() || g.distanceTo(t) > KEEP) {
                PAIR.remove(g.getUUID());
                continue;
            }
            if (g.getTarget() != t && !assign(g, t, false)) continue; // lost it (a null in between): put it back
            held.merge(t, 1, Integer::sum);
            assigned.add(g.getUUID());
        }
        // 1. candidate enemies
        List<LivingEntity> cands = new ArrayList<>();
        for (LivingEntity e : enemies) {
            if (e == null || !e.isAlive() || e.isRemoved()) continue;
            boolean near = held.containsKey(e);
            for (int i = 0; i < guards.size() && !near; i++) {
                Guard g = guards.get(i);
                near = g.getTarget() == e || g.distanceTo(e) <= SEEK;
            }
            if (near) cands.add(e);
        }
        // 3. F405: by proximity - complete the cheapest completable enemy, repeat until none can be completed
        while (true) {
            LivingEntity bestE = null;
            List<Guard> bestPick = null;
            double bestCost = Double.MAX_VALUE;
            for (LivingEntity e : cands) {
                int need = 2 - held.getOrDefault(e, 0);
                if (need <= 0) continue;
                List<Guard> free = new ArrayList<>();
                for (Guard g : guards) {
                    if (!assigned.contains(g.getUUID()) && g.distanceTo(e) <= SEEK) free.add(g);
                }
                if (free.size() < need) continue;
                free.sort(Comparator.comparingDouble((Guard g) -> g.distanceTo(e)));
                List<Guard> pick = new ArrayList<>(free.subList(0, need));
                double cost = pick.get(need - 1).distanceTo(e);
                if (bestE == null || cost < bestCost
                        || (cost == bestCost && (e.getHealth() < bestE.getHealth()
                        || (e.getHealth() == bestE.getHealth() && e.getId() < bestE.getId())))) {
                    bestE = e;
                    bestPick = pick;
                    bestCost = cost;
                }
            }
            if (bestE == null) break;
            for (Guard g : bestPick) {
                assigned.add(g.getUUID()); // tried once this second, taken or not
                double d = g.distanceTo(bestE);
                if (assign(g, bestE, true)) {
                    held.merge(bestE, 1, Integer::sum);
                    ASSIGN_D[0] += d;
                    ASSIGN_D[1] += 1.0D;
                }
            }
        }
        if (ASSIGN_D[1] > 0) SimExtras.put("pairAssignDist", ASSIGN_D[0] / ASSIGN_D[1]);
        // a guard left without a partner keeps its target but has no pair discipline
        for (Guard g : guards) {
            LivingEntity t = PAIR.get(g.getUUID());
            if (t != null && held.getOrDefault(t, 0) < 2) PAIR.remove(g.getUUID());
        }
    }

    /** Sets the pair target through the gate (Engagement first); true if the guard now has it. */
    private static boolean assign(Guard g, LivingEntity e, boolean fresh) {
        boolean[] ok = {false};
        SafeTick.run(g, () -> {
            if (g.getTarget() != e) {
                if (!Engagement.tryEngage(g, e)) return;
                assigning = true;
                try {
                    g.setTarget(e);
                } finally {
                    assigning = false;
                }
            }
            ok[0] = g.getTarget() == e;
        });
        if (ok[0]) {
            PAIR.put(g.getUUID(), e);
            if (fresh) SimExtras.count("pair:assign");
        } else {
            PAIR.remove(g.getUUID());
        }
        return ok[0];
    }

    private static void sample(int side, List<LivingEntity> units) {
        List<Guard> guards = melee(units);
        Map<LivingEntity, Integer> onIt = new IdentityHashMap<>();
        for (Guard g : guards) {
            LivingEntity t = g.getTarget();
            if (t != null && t.isAlive()) onIt.merge(t, 1, Integer::sum);
        }
        long num = 0, den = 0;
        boolean contact = false;
        for (Guard g : guards) {
            LivingEntity t = g.getTarget();
            if (t == null || !t.isAlive()) continue;
            den++;
            if (onIt.getOrDefault(t, 0) >= 2) num++;
            if (!contact && g.distanceTo(t) <= SEEK) contact = true;
        }
        SHARE[side * 2] += num;
        SHARE[side * 2 + 1] += den;
        if (SHARE[side * 2 + 1] > 0) SimExtras.put(side == 0 ? "pairShareBlue" : "pairShareRed",
                (double) SHARE[side * 2] / SHARE[side * 2 + 1]);
        if (contact && den >= 4) { // F405: only samples in contact
            CONTACT[side * 2] += num;
            CONTACT[side * 2 + 1] += den;
            SimExtras.put(side == 0 ? "pairShareContactBlue" : "pairShareContactRed",
                    (double) CONTACT[side * 2] / CONTACT[side * 2 + 1]);
        }
    }
}
