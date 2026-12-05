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
 *     <li>the rest, greedy: enemies by health ascending (tie: id), each gets the nearest unassigned guards within 6
 *     blocks until it has 2 (1 if only one is left). {@code setTarget} goes through the combat gate, after
 *     {@link Engagement#tryEngage}.</li>
 * </ol>
 * Pair discipline: while its pair target lives and is within 8 blocks, the gate
 * ({@code GuardStanceHandler#gate}) refuses any other non-null target, the attacker at its back included (null always
 * passes; explicit commander orders pass). Counters: {@code pair:assign}, {@code pair:refused}; in every run (tag or
 * not) {@code pairShareBlue} / {@code pairShareRed} = melee guards whose target has at least 2 of their side on it,
 * over melee guards with a target, sampled once a second. Nothing of this exists outside a simulation run.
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

    /** Per run (SimExtras.begin) and at batch end (SimRunner.finishBatch, with false). */
    public static void begin(boolean tag) {
        on = tag;
        assigning = false;
        PAIR.clear();
        java.util.Arrays.fill(SHARE, 0L);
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
        // 3. greedy: weakest first, the nearest free guards within 6 blocks, up to 2 per enemy
        cands.sort(Comparator.comparingDouble(LivingEntity::getHealth).thenComparingInt(LivingEntity::getId));
        for (LivingEntity e : cands) {
            int need = 2 - held.getOrDefault(e, 0);
            while (need > 0) {
                Guard best = null;
                double bestD = SEEK;
                for (Guard g : guards) {
                    if (assigned.contains(g.getUUID())) continue;
                    double d = g.distanceTo(e);
                    if (d <= bestD) {
                        best = g;
                        bestD = d;
                    }
                }
                if (best == null) break;
                assigned.add(best.getUUID()); // tried once this second, taken or not
                if (assign(best, e, true)) {
                    held.merge(e, 1, Integer::sum);
                    need--;
                }
            }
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
        for (Guard g : guards) {
            LivingEntity t = g.getTarget();
            if (t == null || !t.isAlive()) continue;
            den++;
            if (onIt.getOrDefault(t, 0) >= 2) num++;
        }
        SHARE[side * 2] += num;
        SHARE[side * 2 + 1] += den;
        if (SHARE[side * 2 + 1] > 0) SimExtras.put(side == 0 ? "pairShareBlue" : "pairShareRed",
                (double) SHARE[side * 2] / SHARE[side * 2 + 1]);
    }
}
