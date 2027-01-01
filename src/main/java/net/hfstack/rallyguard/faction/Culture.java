package net.hfstack.rallyguard.faction;

/** The land a faction comes from: what it wears, rides, fights with and calls for help. */
public enum Culture {FOREST, DESERT, SNOW, PLAINS, WILD, SEA,
    /** 2027-01-01: of the Nether and of the End; never in the overworld on their own. */
    ASH, VOID;

    public static final Culture[] LAND = {FOREST, DESERT, SNOW, PLAINS, WILD, SEA};
}
