package net.hfstack.rallyguard.morale;

/**
 * F565 (O7, D-0031 "morale is the engine's confidence"): how sure a side can be that it is winning, from what it can
 * measure - pure, no Minecraft types. MEASURE ONLY: nothing reads it to decide anything yet (the sim samples it under
 * tag {@code conf:probe}, {@code debug/sim/SimConfidence}).
 *
 * <ul>
 *   <li>{@code HA}, {@code HE}: summed health of our / their living members; {@code nA}, {@code nE}: living counts.</li>
 *   <li>{@code a}, {@code e}: health lost per second by us / by them over a short window (deaths count: the sum drops).</li>
 *   <li>Measured {@code m = HA·e / (HA·e + HE·a)} (= time-to-lose / (time-to-lose + time-to-win)); prior
 *       {@code p = HA·nA / (HA·nA + HE·nE)}; weight {@code k = min(1, health lost by both / (0.10 · both at the start))};
 *       confidence {@code c = (1 − k)·p + k·m}. With no damage yet {@code c = p}.</li>
 *   <li>Comparison (what the game has today, {@code Tactics.odds}): heads {@code h = nA / (nA + nE)}.</li>
 * </ul>
 * Swapping the two sides gives {@code 1 − c} (and {@code 1 − h}), so the two sides' confidences always add up to 1.
 */
public final class Confidence {
    private Confidence() {
    }

    /** Share of the start health that must be lost (both sides together) before the measured rate fully counts. */
    public static final double FULL_WEIGHT_LOSS = 0.10D;

    /** Prior from health × heads; 0.5 if neither side has anyone. */
    public static double prior(double hA, int nA, double hE, int nE) {
        double us = Math.max(0.0D, hA) * Math.max(0, nA), them = Math.max(0.0D, hE) * Math.max(0, nE);
        return us + them <= 0.0D ? 0.5D : us / (us + them);
    }

    /** Measured share from the loss rates; {@code fallback} when nothing was lost in the window (no information). */
    public static double measured(double hA, double a, double hE, double e, double fallback) {
        double tl = Math.max(0.0D, hA) * Math.max(0.0D, e), tw = Math.max(0.0D, hE) * Math.max(0.0D, a);
        return tl + tw <= 0.0D ? fallback : tl / (tl + tw);
    }

    /** Weight of the measurement: 0 with no damage, 1 once both sides together lost 10 % of their start health. */
    public static double weight(double lostBoth, double startBoth) {
        if (startBoth <= 0.0D) return 1.0D;
        return Math.max(0.0D, Math.min(1.0D, Math.max(0.0D, lostBoth) / (FULL_WEIGHT_LOSS * startBoth)));
    }

    /** The confidence of side A, 0..1. */
    public static double confidence(double hA, int nA, double a, double hE, int nE, double e, double lostBoth, double startBoth) {
        double p = prior(hA, nA, hE, nE);
        double k = weight(lostBoth, startBoth);
        double m = measured(hA, a, hE, e, p);
        return Math.max(0.0D, Math.min(1.0D, (1.0D - k) * p + k * m));
    }

    /** Heads only: {@code nA / (nA + nE)}; 0.5 if neither side has anyone. */
    public static double heads(int nA, int nE) {
        int t = Math.max(0, nA) + Math.max(0, nE);
        return t == 0 ? 0.5D : (double) Math.max(0, nA) / t;
    }
}
