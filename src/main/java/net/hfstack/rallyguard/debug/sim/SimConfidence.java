package net.hfstack.rallyguard.debug.sim;

import net.hfstack.rallyguard.morale.Confidence;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * F565 (O7, sim only, MEASURE ONLY, tag {@code conf:probe}; nothing without it): once a second and per side (side =
 * every living member of it, never per guard) the engine's confidence {@link Confidence} and the head count, so the
 * analyst can tell whether the estimator knows who is winning a few seconds after contact.
 *
 * <p>Telemetry ({@code extra.conf:*}; blue plain, red with the suffix {@code Red}), seconds counted from the first
 * second in which either side lost health ({@code conf:firstDmgS} = that second from the first sample):
 * {@code conf:c<S>} / {@code conf:h<S>} at S = 0, 2, 4, 6, 8, 10, 15, 20; {@code conf:cMin}; {@code conf:confBreakS} =
 * second of the first "break" (3 samples in a row with c &lt; 0.30, the second of the third; -1 never) and
 * {@code conf:confBreakAlive} = living / starting members at that second; the same with heads ({@code headBreakS},
 * {@code headBreakAlive}). Breaks are only looked for from the first damage on (before it c is the prior alone).
 * {@code conf:sumErrMax} = largest |c blue + c red − 1| over the run (life proof), {@code conf:n} samples,
 * {@code conf:msPerTick} = sampling cost per server tick of the fight.
 * F582: also the raw series {@code conf:raw:hb@i}, {@code hr@i} (summed health of living blue / red) and
 * {@code nb@i}, {@code nr@i} (living counts), i = sample index from the first sample with both sides (0..180).
 */
public final class SimConfidence {
    private SimConfidence() {
    }

    /** Seconds after the first damage at which c and h are written. */
    private static final int[] AT = {0, 2, 4, 6, 8, 10, 15, 20};
    /** Rate window in samples (seconds): the fights last ~11 s, F6's 10 s do not fit. */
    private static final int WINDOW = 5;
    private static final double BREAK = 0.30D;
    private static final int BREAK_RUN = 3;

    private static boolean on;
    private static final List<double[]> SUMS = new ArrayList<>(); // per sample {HA, HE, nA, nE}
    /** F582: last sample index written as the raw series (0 = first sample with both sides). */
    private static final int RAW_MAX = 180;
    private static final Map<String, Double> OUT = new LinkedHashMap<>();
    private static double start;
    private static int nB0, nR0, dmg;
    private static long ns;
    private static double sumErr;
    private static final Side BLUE = new Side(""), RED = new Side("Red");

    private static final class Side {
        final String suffix;
        double cMin;
        int runC, runH, breakC, breakH;
        double aliveC, aliveH;

        Side(String suffix) {
            this.suffix = suffix;
        }

        void reset() {
            cMin = 1.0D;
            runC = runH = 0;
            breakC = breakH = -1;
            aliveC = aliveH = -1.0D;
        }

        void step(int s, double c, double h, double alive) {
            cMin = Math.min(cMin, c);
            runC = c < BREAK ? runC + 1 : 0;
            runH = h < BREAK ? runH + 1 : 0;
            if (breakC < 0 && runC >= BREAK_RUN) {
                breakC = s;
                aliveC = alive;
            }
            if (breakH < 0 && runH >= BREAK_RUN) {
                breakH = s;
                aliveH = alive;
            }
        }

        void write() {
            OUT.put("conf:cMin" + suffix, cMin);
            OUT.put("conf:confBreakS" + suffix, (double) breakC);
            OUT.put("conf:confBreakAlive" + suffix, aliveC);
            OUT.put("conf:headBreakS" + suffix, (double) breakH);
            OUT.put("conf:headBreakAlive" + suffix, aliveH);
        }
    }

    /** Start of a run (from SimExtras.begin). */
    public static void begin(SimScenario s) {
        reset();
        on = s != null && s.tags().contains("conf:probe");
    }

    private static void reset() {
        on = false;
        SUMS.clear();
        OUT.clear();
        start = 0.0D;
        nB0 = nR0 = 0;
        dmg = -1;
        ns = 0L;
        sumErr = 0.0D;
        BLUE.reset();
        RED.reset();
    }

    /** Once a second (from SimExtras.sample): both sides' health sums, the two confidences and head shares. */
    public static void sample(List<LivingEntity> blue, List<LivingEntity> red) {
        if (!on) return;
        long t0 = System.nanoTime();
        double hb = 0.0D, hr = 0.0D;
        int nb = 0, nr = 0;
        for (LivingEntity e : blue) {
            if (e != null && e.isAlive()) {
                hb += e.getHealth();
                nb++;
            }
        }
        for (LivingEntity e : red) {
            if (e != null && e.isAlive()) {
                hr += e.getHealth();
                nr++;
            }
        }
        if (SUMS.isEmpty()) { // the first sample with both sides present is the start
            if (nb == 0 || nr == 0) {
                ns += System.nanoTime() - t0;
                return;
            }
            start = hb + hr;
            nB0 = nb;
            nR0 = nr;
        }
        SUMS.add(new double[]{hb, hr, nb, nr});
        int idx = SUMS.size() - 1;
        double lost = Math.max(0.0D, start - (hb + hr));
        if (dmg < 0 && lost > 0.0D) dmg = idx;
        int w = Math.min(WINDOW, idx);
        double a = 0.0D, e = 0.0D; // health lost per second by blue / by red over the window
        if (w > 0) {
            double[] old = SUMS.get(idx - w);
            a = Math.max(0.0D, old[0] - hb) / w;
            e = Math.max(0.0D, old[1] - hr) / w;
        }
        double cb = Confidence.confidence(hb, nb, a, hr, nr, e, lost, start);
        double cr = Confidence.confidence(hr, nr, e, hb, nb, a, lost, start);
        double hB = Confidence.heads(nb, nr), hR = Confidence.heads(nr, nb);
        sumErr = Math.max(sumErr, Math.abs(cb + cr - 1.0D));
        if (dmg >= 0) {
            int s = idx - dmg;
            for (int at : AT) {
                if (at != s) continue;
                OUT.put("conf:c" + at, cb);
                OUT.put("conf:h" + at, hB);
                OUT.put("conf:c" + at + "Red", cr);
                OUT.put("conf:h" + at + "Red", hR);
            }
            BLUE.step(s, cb, hB, nB0 == 0 ? 0.0D : (double) nb / nB0);
            RED.step(s, cr, hR, nR0 == 0 ? 0.0D : (double) nr / nR0);
        }
        ns += System.nanoTime() - t0;
    }

    /** End of a run (from SimExtras.finish): writes the conf:* keys, then clears everything. */
    public static void finish() {
        if (!on) {
            reset();
            return;
        }
        BLUE.write();
        RED.write();
        // F582: the raw series, so estimators can be compared offline (tools/confianza.py) without a batch per variant.
        for (int i = 0; i < SUMS.size() && i <= RAW_MAX; i++) {
            double[] v = SUMS.get(i);
            OUT.put("conf:raw:hb@" + i, v[0]);
            OUT.put("conf:raw:hr@" + i, v[1]);
            OUT.put("conf:raw:nb@" + i, v[2]);
            OUT.put("conf:raw:nr@" + i, v[3]);
        }
        OUT.put("conf:firstDmgS", (double) dmg);
        OUT.put("conf:n", (double) SUMS.size());
        OUT.put("conf:sumErrMax", sumErr);
        OUT.put("conf:msPerTick", SUMS.isEmpty() ? 0.0D : ns / 1.0E6D / (SUMS.size() * 20.0D));
        for (Map.Entry<String, Double> en : OUT.entrySet()) SimExtras.put(en.getKey(), en.getValue());
        reset();
    }
}
