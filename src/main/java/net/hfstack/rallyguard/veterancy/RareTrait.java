package net.hfstack.rallyguard.veterancy;

import java.util.Locale;

/**
 * F665 (D-0037 "Rasgos raros", David 2026-12-23): rare traits are EARNED BY USE and never lost. They are separate
 * from the rank {@link Trait}s (one per rank). The table has 14; step 1 gives an effect to two whose base is a
 * decision only (no health, damage or speed - the E2A veterancy rule):
 * <ul>
 *     <li>{@link #ELITE_MARKSMAN}: {@link #MARKSMAN_HITS} arrow hits on a real enemy from more than
 *     {@link #MARKSMAN_DISTANCE} blocks; keeps a longer preferred range (like {@link Trait#MARKSMAN}) and one rank
 *     step less spread;</li>
 *     <li>{@link #SURVIVOR}: {@link #SURVIVOR_FIGHTS} fights ended alive after dropping to ≤ 20 % health; retreats
 *     a little sooner (retreat line × 1.2, the reverse of {@link Trait#TANK}).</li>
 * </ul>
 * The rest are declared (saved names, Ledger text) with no effect yet. N and K are PROVISIONAL (D-0037: numbers
 * are set when the engine is finished). Switch: {@code [veterancy] rareTraits}.
 */
public enum RareTrait {
    DRAGONSLAYER, IRON_HEART, WEAPON_MASTER, INSTRUCTOR, GIANT_HUNTER, ELITE_MARKSMAN, GUNSLINGER_HUNTER,
    BREACHER, BAIT, SEA_WOLF, WALL, BORN_RIDER, SURVIVOR, ESCORT;

    /** Provisional N (F665): long arrow hits to earn {@link #ELITE_MARKSMAN}. */
    public static final int MARKSMAN_HITS = 40;
    /** Blocks between archer and victim for a hit to count as long. */
    public static final double MARKSMAN_DISTANCE = 30.0D;
    /** Provisional K (F665): fights survived at ≤ 20 % health to earn {@link #SURVIVOR}. */
    public static final int SURVIVOR_FIGHTS = 3;
    /** Health share at or under which a fight counts for {@link #SURVIVOR}. */
    public static final double SURVIVOR_HEALTH = 0.20D;
    /** Proposal (D-0037: "tope de 2-3 por guardia"): at most this many rare traits per guard. */
    public static final int MAX_PER_GUARD = 3;

    /** Bit offset inside {@code Situation#traits} (rank traits use the low bits). */
    public static final int BIT_OFFSET = 16;

    /** Lower-case id used in commands, the Ledger and lang keys ({@code gui.rallyguard.rare.<id>}). */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static RareTrait byId(String id) {
        try {
            return valueOf(id.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
