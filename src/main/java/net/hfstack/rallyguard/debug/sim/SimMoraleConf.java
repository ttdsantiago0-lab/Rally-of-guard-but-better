package net.hfstack.rallyguard.debug.sim;

import net.hfstack.rallyguard.morale.Confidence;
import net.hfstack.rallyguard.morale.Morale;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * F601 (O7, SIMULATION ONLY, tag {@code morale:conf:<w>}, e.g. {@code morale:conf:0.75}; nothing without it): the
 * engine's confidence ACTS. Once a second and per side, the "loss" estimator of {@code tools/confianza.py} (proof of
 * concept {@code tools/torneo-data/t601/prototipo_fable.py}), which - unlike F582's {@code cum} - is not blinded by
 * reinforcements:
 * <ul>
 *   <li>{@code C} = committed health (the first sample's, plus the health that arrives whenever the living count
 *       rises), {@code K} = committed heads (same rule), {@code L} = sum of health drops between samples (a sample
 *       with arrivals adds no loss);</li>
 *   <li>{@code fA = min(1, L/C)} (ours), {@code fE} (theirs), {@code fN = 1 - n/K};
 *       {@code m = (1-fA)·fE / ((1-fA)·fE + (1-fE)·fA)} (0.5 when the denominator is 0),
 *       {@code c = (1-k)·p + k·m} with p and k of {@link Confidence} (k over L and C of both sides);
 *       {@code q = c - w·fN};</li>
 *   <li>break rule R2 from the first damage on: 2 samples in a row with {@code q < 0.30} and {@code fA >= 0.20}.</li>
 * </ul>
 * On the break, ONCE per side and only for a side with guards, {@link Morale#breakUnit} over its living guards (the
 * fearless ones stay out by themselves); the flight is today's ({@code DecisionLadder} -> ROUTED_FLEE).
 * {@code SimRunner.drive} no longer hands a target to a guard this broke while it stays broken ({@link #skipDrive}).
 *
 * <p>Telemetry ({@code extra.mconf:*}; blue plain, red with the suffix {@code Red}): {@code breakS} = seconds from
 * the first damage to the break (-1 never), {@code aliveAtBreak} / {@code aliveAtBreakEnemy} = living members of the
 * breaking side / of the other side at that second, {@code brokenN} = guards left broken by the call,
 * {@code gap5} = distance between the two sides' centres 5 s after the break minus at the break (only when both
 * sides still stand), {@code qMin}; also {@code mconf:w} and {@code mconf:msPerTick}.
 */
public final class SimMoraleConf {
    private SimMoraleConf() {
    }

    private static final double BREAK = 0.30D;
    private static final double NEED_FA = 0.20D;
    private static final int BREAK_RUN = 2;
    private static final int GAP_AFTER = 5;

    private static boolean on, bad;
    private static double w;
    private static int idx, dmg;
    private static double start;
    private static long ns;
    private static final Set<UUID> BROKE = new HashSet<>();
    private static final Side BLUE = new Side(""), RED = new Side("Red");

    private static final class Side {
        final String suffix;
        double prevH, committed, lost;
        int prevN, heads;
        int run, breakIdx = -1;
        double qMin = 1.0D;
        double aliveAt = -1, enemyAt = -1, gapAt = -1, gap5 = Double.NaN;
        int brokenN = -1;

        Side(String suffix) {
            this.suffix = suffix;
        }

        void reset() {
            prevH = committed = lost = 0.0D;
            prevN = heads = 0;
            run = 0;
            breakIdx = -1;
            qMin = 1.0D;
            aliveAt = enemyAt = gapAt = -1;
            gap5 = Double.NaN;
            brokenN = -1;
        }

        /** Accumulates one sample of this side (h = summed health of the living, n = living count). */
        void add(double h, int n, boolean first) {
            if (first) {
                committed = h;
                heads = n;
            } else if (n > prevN) { // arrivals: the health that came in is committed, no loss counted this sample
                committed += Math.max(0.0D, h - prevH);
                heads += n - prevN;
            } else {
                lost += Math.max(0.0D, prevH - h);
            }
            prevH = h;
            prevN = n;
        }

        double fA() {
            return committed > 0.0D ? Math.min(1.0D, lost / committed) : 1.0D;
        }

        void write() {
            SimExtras.put("mconf:breakS" + suffix, breakIdx < 0 ? -1.0D : (double) (breakIdx - Math.max(0, dmg)));
            SimExtras.put("mconf:qMin" + suffix, qMin);
            if (breakIdx < 0) return;
            SimExtras.put("mconf:aliveAtBreak" + suffix, aliveAt);
            SimExtras.put("mconf:aliveAtBreakEnemy" + suffix, enemyAt);
            SimExtras.put("mconf:brokenN" + suffix, (double) brokenN);
            if (gap5 == gap5) SimExtras.put("mconf:gap5" + suffix, gap5);
        }
    }

    /** Start of a run (from SimExtras.begin). */
    public static void begin(SimScenario s) {
        reset();
        if (s == null) return;
        for (String t : s.tags()) {
            if (!t.startsWith("morale:conf:")) continue;
            try {
                w = Math.max(0.0D, Double.parseDouble(t.substring("morale:conf:".length()).trim()));
                on = true;
            } catch (NumberFormatException e) {
                bad = true; // written by finish (the run's extras may be cleared after begin)
            }
        }
    }

    private static void reset() {
        on = false;
        bad = false;
        w = 0.0D;
        idx = 0;
        dmg = -1;
        start = 0.0D;
        ns = 0L;
        BROKE.clear();
        BLUE.reset();
        RED.reset();
    }

    /** True for a guard this class broke while it is still broken: SimRunner.drive gives it no target (F87). */
    public static boolean skipDrive(LivingEntity e) {
        return on && e instanceof Guard g && BROKE.contains(g.getUUID()) && Morale.state(g).broken();
    }

    /** Once a second (from SimExtras.sample, same lists as SimConfidence). */
    public static void sample(List<LivingEntity> blue, List<LivingEntity> red) {
        if (!on) return;
        long t0 = System.nanoTime();
        List<LivingEntity> lb = alive(blue), lr = alive(red);
        double hb = health(lb), hr = health(lr);
        int nb = lb.size(), nr = lr.size();
        boolean first = idx == 0;
        if (first) {
            if (nb == 0 || nr == 0) { // the first sample with both sides present is the start
                ns += System.nanoTime() - t0;
                return;
            }
            start = hb + hr;
        }
        BLUE.add(hb, nb, first);
        RED.add(hr, nr, first);
        if (dmg < 0 && start - (hb + hr) > 0.0D) dmg = idx; // as tools/confianza.first_damage
        double k = Confidence.weight(BLUE.lost + RED.lost, BLUE.committed + RED.committed);
        step(BLUE, RED, hb, nb, hr, nr, k, lb, lr);
        step(RED, BLUE, hr, nr, hb, nb, k, lr, lb);
        for (Side s : new Side[]{BLUE, RED}) { // gap 5 s after the break
            if (s.breakIdx >= 0 && idx == s.breakIdx + GAP_AFTER && s.gapAt >= 0 && !lb.isEmpty() && !lr.isEmpty()) {
                s.gap5 = centre(lb).distanceTo(centre(lr)) - s.gapAt;
            }
        }
        idx++;
        ns += System.nanoTime() - t0;
    }

    private static void step(Side a, Side e, double hA, int nA, double hE, int nE, double k,
                             List<LivingEntity> mine, List<LivingEntity> theirs) {
        double fA = a.fA(), fE = e.fA();
        double num = (1.0D - fA) * fE, den = num + (1.0D - fE) * fA;
        double m = den <= 0.0D ? 0.5D : num / den;
        double c = (1.0D - k) * Confidence.prior(hA, nA, hE, nE) + k * m;
        double fN = a.heads > 0 ? 1.0D - (double) nA / a.heads : 1.0D;
        double q = c - w * fN;
        if (dmg < 0 || a.breakIdx >= 0) return;
        a.qMin = Math.min(a.qMin, q);
        a.run = q < BREAK && fA >= NEED_FA ? a.run + 1 : 0;
        if (a.run < BREAK_RUN) return;
        a.breakIdx = idx;
        a.aliveAt = nA;
        a.enemyAt = nE;
        if (!mine.isEmpty() && !theirs.isEmpty()) a.gapAt = centre(mine).distanceTo(centre(theirs));
        List<Guard> guards = new ArrayList<>();
        for (LivingEntity x : mine) if (x instanceof Guard g) guards.add(g);
        if (guards.isEmpty()) { // a side of mobs: measured, never acted on
            a.brokenN = 0;
            return;
        }
        Morale.breakUnit(guards);
        int n = 0;
        for (Guard g : guards) {
            if (Morale.state(g).broken()) {
                BROKE.add(g.getUUID());
                n++;
            }
        }
        a.brokenN = n;
    }

    private static List<LivingEntity> alive(List<LivingEntity> side) {
        List<LivingEntity> out = new ArrayList<>();
        if (side != null) for (LivingEntity e : side) if (e != null && e.isAlive()) out.add(e);
        return out;
    }

    private static double health(List<LivingEntity> side) {
        double h = 0.0D;
        for (LivingEntity e : side) h += e.getHealth();
        return h;
    }

    private static Vec3 centre(List<LivingEntity> side) {
        double x = 0, y = 0, z = 0;
        for (LivingEntity e : side) {
            x += e.getX();
            y += e.getY();
            z += e.getZ();
        }
        int n = Math.max(1, side.size());
        return new Vec3(x / n, y / n, z / n);
    }

    /** End of a run (from SimExtras.finish): writes the mconf:* keys, then clears everything. */
    public static void finish() {
        if (bad) SimExtras.put("mconf:bad", 1.0D);
        if (!on) {
            reset();
            return;
        }
        BLUE.write();
        RED.write();
        SimExtras.put("mconf:w", w);
        SimExtras.put("mconf:n", (double) idx);
        SimExtras.put("mconf:msPerTick", idx == 0 ? 0.0D : ns / 1.0E6D / (idx * 20.0D));
        reset();
    }
}
