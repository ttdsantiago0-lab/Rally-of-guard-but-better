package net.hfstack.rallyguard.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.function.Supplier;

/**
 * E1: Rally's own settings (config/rallyguard-common.toml). Every value is read through
 * {@link #get}, which falls back to the default if the file isn't loaded yet - a
 * config read can never crash a tick. Uses NeoForge's {@code ModConfigSpec}, the same
 * mechanism Guard Villagers' {@code GuardConfig} uses.
 */
public final class RallyConfig {
    private RallyConfig() {
    }

    public static final ModConfigSpec SPEC;

    // Ranged fire (E1-G)
    public static final ModConfigSpec.BooleanValue FINITE_ARROWS;
    /** F232 (O7): staggered melee blows (combat/MeleeWindows + mixin/sim/GuardMeleeSyncMixin). */
    public static final ModConfigSpec.BooleanValue MELEE_SYNC;
    /** F613 (O11): a broken enemy guard that was hostile to us in the last 60 s stays a target (combat/HostileMemory). */
    public static final ModConfigSpec.BooleanValue ROUT_TARGET;
    /** F382 (O7): an archer that switches target on an i-frame conflict shoots after 2 ticks, not 10 (combat/FireWindows). */
    public static final ModConfigSpec.BooleanValue QUICK_RETARGET;
    /** F275 (O7): an archer with a fresh post far away keeps walking instead of repositioning to shoot. */
    public static final ModConfigSpec.BooleanValue BOW_WALK;
    /** F567 (O11): an owned guard's melee blow also runs its weapon's own on-hit effect, Item#hurtEnemy (combat/WeaponOnHit). */
    public static final ModConfigSpec.BooleanValue WEAPON_ON_HIT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> WEAPON_ON_HIT_EXCLUDE;
    /** F569: an owned guard holding a Scorched Guns gun strikes with the butt when its target is in reach (compat/ScorchedGunsCompat). */
    public static final ModConfigSpec.BooleanValue GUN_BUTT;
    /** F503 (O2): the gun stand-off lets go when the siege has stalled (combat/FieldManual; sim tag standoff:stale). ON since F564. */
    public static final ModConfigSpec.BooleanValue STANDOFF_STALE;
    public static final ModConfigSpec.IntValue STANDOFF_STALE_TICKS;
    public static final ModConfigSpec.BooleanValue SLOT_KEEP_TURN, RETREAT_REPATH;
    /** F506 (O7): F310 hold:firm and F266 retreat:deaf (player retreats only) as game keys. ON since F564. */
    public static final ModConfigSpec.BooleanValue HOLD_FIRM, RETREAT_DEAF;
    public static final ModConfigSpec.IntValue BOW_MAX, BOW_OPTIMAL, BOW_MIN;
    public static final ModConfigSpec.IntValue CROSSBOW_MAX, CROSSBOW_OPTIMAL, CROSSBOW_MIN;
    public static final ModConfigSpec.IntValue GUN_MAX, GUN_OPTIMAL, GUN_MIN;
    public static final ModConfigSpec.IntValue VOLLEY_MAX_RANGE;
    public static final ModConfigSpec.IntValue VOLLEY_ARROWS_PER_SQUAD_PER_SECOND;
    public static final ModConfigSpec.IntValue RANGED_COOLDOWN_TICKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LEGACY_POWER_WEAPONS;
    public static final ModConfigSpec.DoubleValue RANGE_PER_RANK;
    public static final ModConfigSpec.DoubleValue SIM_LAB_CHANCE;
    public static final ModConfigSpec.DoubleValue VOLLEY_SPREAD_PER_RANK;
    /** E3B R7 (C1): caps of the reach / aim gained by rank (defaults = E3A behaviour). */
    public static final ModConfigSpec.DoubleValue RANGE_RANK_CAP, SPREAD_RANK_FLOOR;

    // Command (E2A block 1)
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> COMMAND_CAPACITY;
    public static final ModConfigSpec.IntValue MIN_SUBUNIT, MAX_SUBUNIT;
    public static final ModConfigSpec.IntValue SLOTS_PER_TICK;
    public static final ModConfigSpec.IntValue MAX_RELIEFS, MAX_RELIEFS_LARGE, LARGE_ARMY;
    public static final ModConfigSpec.DoubleValue ROUT_FLEE_SHARE;

    // Leadership (E3A A1)
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> LEADERSHIP_WEIGHTS;
    public static final ModConfigSpec.IntValue MAX_DIRECT_SUBORDINATES, MAX_RESPONSE_DELAY, MAX_RELIEF_DELAY;
    public static final ModConfigSpec.DoubleValue PURSUIT_BEST, PURSUIT_WORST, TOLERANCE_BEST, TOLERANCE_WORST;
    public static final ModConfigSpec.IntValue PLAYER_OVERRIDE_SECONDS;

    // HQ zone (E3A A4/A6)
    public static final ModConfigSpec.IntValue HQ_RADIUS;
    public static final ModConfigSpec.BooleanValue HQ_RELAX;

    // Veterancy (E2A block 2)
    public static final ModConfigSpec.ConfigValue<List<? extends String>> RANK_NAMES;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> RANK_XP;
    public static final ModConfigSpec.DoubleValue XP_PER_THREAT, XP_MAX_VICTIM_SHARE, XP_INFERIORITY_MAX, XP_COVER_BONUS;
    public static final ModConfigSpec.IntValue XP_PER_MINUTE_CAP, XP_NEAR_DEATH_SURVIVED, XP_IMMOBILE_SECONDS, XP_REPEAT_VICTIM_SECONDS;
    public static final ModConfigSpec.IntValue CMD_XP_SURVIVAL, CMD_XP_WIN, CMD_XP_FORMATION, LEGEND_CAPACITY_STEPS;
    public static final ModConfigSpec.DoubleValue PATH_CAP, PATH_SCALE, ADVANCED_BUDGET_MS;
    public static final ModConfigSpec.IntValue COMBAT_MINUTES_PER_DAY;
    // E3B V: path effects (mount bond, survival threat memory, unit bond) - preferences only
    public static final ModConfigSpec.BooleanValue PATH_EFFECTS, THREAT_MEMORY;
    // F665 (D-0037): rare traits earned by use (veterancy/RareTrait); off = nothing counted or applied
    public static final ModConfigSpec.BooleanValue RARE_TRAITS;
    // F531: rank-5 OUTNUMBERED retreat also requires being hurt (off = today's rule)
    public static final ModConfigSpec.BooleanValue OUTNUMBERED_NEEDS_HURT;
    public static final ModConfigSpec.IntValue MOUNT_BOND_SECONDS, THREAT_MEMORY_HALF_LIFE_DAYS;
    public static final ModConfigSpec.DoubleValue MOUNT_BOND_HEALTH;
    public static final ModConfigSpec.BooleanValue DECISION_TRACE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MCA_ACCESSORS;
    public static final ModConfigSpec.IntValue XP_LONG_FIGHT_SECONDS, XP_LONG_FIGHT;
    public static final ModConfigSpec.IntValue XP_NEW_ENEMY_TYPE, XP_KILL;
    public static final ModConfigSpec.DoubleValue XP_REPEAT_DECAY;
    public static final ModConfigSpec.IntValue TOTEM_DELAY_TICKS, TOTEM_DELAY_TANK_TICKS;
    public static final ModConfigSpec.IntValue KAMIKAZE_REVIVES, KAMIKAZE_WINDOW_SECONDS;
    public static final ModConfigSpec.DoubleValue KAMIKAZE_CHANCE;

    // Simulation v2 (E2A block 3)
    public static final ModConfigSpec.IntValue SIM_ARENA_SIZE, SIM_ARENA_DISTANCE, SIM_MAX_PER_SIDE, SIM_STUCK_SECONDS;
    public static final ModConfigSpec.ConfigValue<String> SIM_FLOOR_BLOCK, SIM_TICKRATE, SIM_GUN_ITEM;

    // E3B G - groups, layout, profile, instructions
    public static final ModConfigSpec.BooleanValue LAYOUT_ENABLED, PROFILE_ENABLED, INSTRUCTIONS_ENABLED;
    /** F639 (O7): a stalled ADVANCE unit charges the enemy centre (command/InstructionRunner; F633/F637/F638). */
    public static final ModConfigSpec.BooleanValue ADVANCE_CHARGE;
    public static final ModConfigSpec.IntValue LAYOUT_TRANSITION_SECONDS, PROFILE_MIN_IDENTITY, PROFILE_HIGH_ARMOR;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> PROFILE_WEIGHTS;
    public static final ModConfigSpec.DoubleValue PROFILE_QUALITY_CAP;

    // E3B M - morale and cohesion
    public static final ModConfigSpec.BooleanValue MORALE_ENABLED;
    public static final ModConfigSpec.DoubleValue MORALE_STRENGTH;
    public static final ModConfigSpec.BooleanValue MORALE_SHOW_ICONS;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> MORALE_WEIGHTS, MORALE_SENSITIVITY, MORALE_THRESHOLDS;
    public static final ModConfigSpec.BooleanValue MORALE_OPEN_FIELD;
    public static final ModConfigSpec.DoubleValue MORALE_WAR_FEAR;
    public static final ModConfigSpec.IntValue MORALE_RALLY_RADIUS, MORALE_SHATTERED_REST, MORALE_MIN_STATE_SECONDS;
    public static final ModConfigSpec.IntValue MORALE_FEARLESS_RANK;
    public static final ModConfigSpec.BooleanValue MORALE_SURRENDER;

    // E3B C - classes (sacrificable, behind a switch)
    public static final ModConfigSpec.BooleanValue CLASSES_ENABLED;
    public static final ModConfigSpec.IntValue RECON_RADIUS;
    // E3B P - Battle Planner v2
    public static final ModConfigSpec.BooleanValue PLANNER_V2_LINKS, SCENARIOS_ENABLED, FILL_POLICY;
    public static final ModConfigSpec.IntValue SCENARIO_AMBUSH_RANGE, SCENARIO_WAVE_SIZE, SCENARIO_STRUCTURE_RADIUS;
    /** F618 (D-0034): fog on the planning table - far units show their last report, renewed by a courier. */
    public static final ModConfigSpec.BooleanValue PLANNER_FOG;
    public static final ModConfigSpec.IntValue FOG_LIVE_RADIUS;
    public static final ModConfigSpec.DoubleValue FOG_COURIER_SPEED;
    public static final ModConfigSpec.BooleanValue FOG_INTERCEPT;
    public static final ModConfigSpec.IntValue FOG_INTERCEPT_RADIUS;
    public static final ModConfigSpec.IntValue FOG_INTERCEPT_CLEAR;
    /** F619 (D-0034): "the plan fell" - a chat line when a force falls back on its own. */
    public static final ModConfigSpec.BooleanValue PLAN_FELL_NOTICE;
    public static final ModConfigSpec.IntValue PLAN_FELL_DELAY;

    // Scale (E1-E)
    public static final ModConfigSpec.IntValue MAX_GUARDS_PER_TICK;
    public static final ModConfigSpec.IntValue LEDGER_PAGE_SIZE;
    public static final ModConfigSpec.IntValue ARROW_TTL_TICKS; // F504
    /** F564 (O2): orders - fresh ad-hoc units (F510), one slot plan per directive (F546), anchor fit (F552/F556/F558). */
    public static final ModConfigSpec.BooleanValue FRESH_ADHOC_ORDERS, SLOT_PLAN, ANCHOR_FIT, FLEE_ORDER;
    /** F571 (O7): how a guard waits before the first step of a player's group instruction (command/SlotQueue):
     *  delay (the leader's response delay, the old behaviour), none, or stagger (uuid spread over N ticks). */
    public static final ModConfigSpec.ConfigValue<String> LEADER_WAIT;
    public static final ModConfigSpec.IntValue LEADER_WAIT_STAGGER_TICKS;
    /** F575 (D-0030): a goat horn sounds when the player orders a retreat (order/RetreatHorn). */
    public static final ModConfigSpec.BooleanValue RETREAT_HORN;
    /** F670 (D-0027): the four items of the 3-Jan demo. Off = no recipe and no effect; the item stays registered. */
    public static final ModConfigSpec.BooleanValue ITEM_MINE;
    public static final ModConfigSpec.BooleanValue ITEM_SANDBAG;
    public static final ModConfigSpec.BooleanValue ITEM_SPEAR;
    public static final ModConfigSpec.BooleanValue ITEM_SPEAR_REACH;
    public static final ModConfigSpec.BooleanValue ITEM_GUARDS_PLACE_MINES;
    public static final ModConfigSpec.BooleanValue ITEM_MINE_SPARES_OWNER;
    public static final ModConfigSpec.BooleanValue ITEM_RETREAT_HORN;
    public static final ModConfigSpec.BooleanValue ITEM_TRIBUTE;
    public static final ModConfigSpec.BooleanValue ITEM_CONSECRATION_ALTAR;
    public static final ModConfigSpec.IntValue CONSECRATION_DAYS;
    /** 2026-12-30 (David): the friends' server version - package {@code friends}. */
    public static final ModConfigSpec.BooleanValue WAR;
    public static final ModConfigSpec.BooleanValue WAR_ONLINE_ONLY;
    public static final ModConfigSpec.IntValue MAX_GUARDS_PER_PLAYER;
    public static final ModConfigSpec.BooleanValue VILLAGE_TRIBUTE;
    public static final ModConfigSpec.IntValue VILLAGERS_PER_TRIBUTE;
    public static final ModConfigSpec.BooleanValue WAGES;
    public static final ModConfigSpec.IntValue WAGES_FREE_GUARDS;
    public static final ModConfigSpec.IntValue GUARDS_PER_WAGE;
    public static final ModConfigSpec.IntValue WAGES_GRACE_DAYS;
    public static final ModConfigSpec.BooleanValue BOATS;
    public static final ModConfigSpec.BooleanValue BOMBER;
    public static final ModConfigSpec.BooleanValue BOMBER_BREAKS_BLOCKS;
    public static final ModConfigSpec.BooleanValue DUELS;
    public static final ModConfigSpec.BooleanValue UNIFORMS;
    public static final ModConfigSpec.BooleanValue HQ_ALARM;
    public static final ModConfigSpec.BooleanValue MEDIC;
    public static final ModConfigSpec.BooleanValue MAGE;
    public static final ModConfigSpec.BooleanValue ARENA;
    public static final ModConfigSpec.BooleanValue MARKET;
    public static final ModConfigSpec.BooleanValue CARAVANS;
    public static final ModConfigSpec.BooleanValue BANDS;
    public static final ModConfigSpec.BooleanValue MISSIONS;
    public static final ModConfigSpec.BooleanValue ENGINEERS;
    public static final ModConfigSpec.BooleanValue POWERS;
    public static final ModConfigSpec.IntValue FAR_MOBS;
    public static final ModConfigSpec.BooleanValue WORKS;
    // 2027-01-01
    public static final ModConfigSpec.BooleanValue TECHNIQUES, ARTS, SPOILS, LOYALTY, DIPLOMACY, WINGS, SEATS, PILOTS, STOREKEEPERS, SHIP_GUNS, SPIES, GROWTH, LESSONS, DIMENSIONS, PACK_MULES, DUTIES, BARRACKS, TERRITORY, ARS_REPERTOIRE, WILDS, ENCOUNTERS, SCOUTS;
    public static final ModConfigSpec.DoubleValue ARROWS_AT_GUARDS;
    public static final ModConfigSpec.BooleanValue CROWDED_ARCHERS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> WEAPON_ARTS;
    public static final ModConfigSpec.BooleanValue PARACHUTES;
    public static final ModConfigSpec.BooleanValue WORLD_CHRONICLE;
    public static final ModConfigSpec.BooleanValue GUIDE;
    public static final ModConfigSpec.IntValue CONSECRATED_DAMAGE;
    public static final ModConfigSpec.IntValue RAID_CHANCE, FIRST_DAY, MAX_BANDS;
    public static final ModConfigSpec.BooleanValue GUARD_CRIMES;
    /** F576 (D-0030, D-0034): one chronicle line in the owner's chat when a squad's fight closes. */
    public static final ModConfigSpec.BooleanValue CHRONICLE_CHAT_LINE;
    public static final ModConfigSpec.BooleanValue CHRONICLE_LEDGER_LINES;
    /** F630 (D-0021): one battle report when a battle of 2+ squads of the same owner ends. */
    public static final ModConfigSpec.BooleanValue CHRONICLE_BATTLE_REPORT;
    /** F649 (D-0034): a delayed chat alarm when a far squad makes contact (veterancy/ContactAlarm). */
    public static final ModConfigSpec.BooleanValue CONTACT_ALARM;
    public static final ModConfigSpec.IntValue CONTACT_ALARM_DELAY, CONTACT_ALARM_RADIUS, CONTACT_ALARM_COOLDOWN;
    /** F655: the captain says the order on the owner's action bar (command/CaptainCallout). */
    public static final ModConfigSpec.BooleanValue CAPTAIN_CALLOUTS;
    /** F659: the Ledger's Muster buttons place a ghost of the formation on the ground before the order goes. */
    public static final ModConfigSpec.BooleanValue ORDER_GHOST;
    public static final ModConfigSpec.BooleanValue EAGLE_VIEW;
    public static final ModConfigSpec.IntValue CAPTAIN_CALLOUT_RADIUS, CAPTAIN_CALLOUT_COOLDOWN;

    // Field manual (torneo de doctrinas, docs/MANUAL_DE_CAMPO.md; David 2026-11-04)
    public static final ModConfigSpec.DoubleValue FRIEND_CLEARANCE, EAT_BELOW, EAT_CALM_BELOW;
    public static final ModConfigSpec.BooleanValue CREEPER_TARGETING, SHIELD_DOCTRINE, SHIELD_DURING_RETREAT, FOLLOW_SHIELD_DURING_RETREAT, RETREAT_TARGET_GATE, LEFT_HAND_POLICY, HOLD_AGAINST_SHOOTERS,
            CREEPER_DODGE, ESCORT_V1, ESCORT_SCREEN, TESTUDO_ALL_SHIELDS, KITE_FROM_MELEE, ENDERMAN_FIGHT_BACK, STAND_OFF_VS_GUNS,
            STAND_OFF_ADAPTIVE, PROTECT_GUARD_KITS, SYNC_FIRE, SPREAD_FIRE, KITE_BIG, RIDER_KITE, BREACH_DOORS,
            STAND_OFF_COVER;
    public static final ModConfigSpec.IntValue SHIELD_THREAT_MIN_RANK;
    public static final ModConfigSpec.IntValue EAT_COOLDOWN_TICKS;

    // Optional systems
    public static final ModConfigSpec.BooleanValue ENGAGEMENT_CAP;
    public static final ModConfigSpec.BooleanValue RANGED_FIRE;
    public static final ModConfigSpec.BooleanValue MOUNT_DRIVER;
    public static final ModConfigSpec.BooleanValue MOUNTS_FROM_TAG_ONLY;
    public static final ModConfigSpec.BooleanValue PACK_RESUPPLY;
    public static final ModConfigSpec.BooleanValue MCA_GUARD;

    // Diagnostics
    public static final ModConfigSpec.BooleanValue LOG_MOUNT_DAMAGE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("Ranged fire: weapon ranges in blocks, volley limits").push("ranged");
        FINITE_ARROWS = b.comment("Guards need real arrows (pack / off hand) for every bow or crossbow shot, 1 item per 4 shots")
                .define("finiteArrows", true);
        BOW_MAX = b.defineInRange("bowMaxRange", 40, 8, 128);
        BOW_OPTIMAL = b.defineInRange("bowOptimalRange", 15, 4, 64);
        BOW_MIN = b.defineInRange("bowMinRange", 5, 0, 32);
        CROSSBOW_MAX = b.defineInRange("crossbowMaxRange", 44, 8, 128);
        CROSSBOW_OPTIMAL = b.defineInRange("crossbowOptimalRange", 16, 4, 64);
        CROSSBOW_MIN = b.defineInRange("crossbowMinRange", 5, 0, 32);
        GUN_MAX = b.comment("Scorched Guns weapons (their own AI fires them; these set the post leash and approach)")
                .defineInRange("gunMaxRange", 40, 8, 128);
        GUN_OPTIMAL = b.defineInRange("gunOptimalRange", 20, 4, 64);
        GUN_MIN = b.defineInRange("gunMinRange", 6, 0, 32);
        VOLLEY_MAX_RANGE = b.defineInRange("volleyMaxRange", 64, 16, 160);
        VOLLEY_ARROWS_PER_SQUAD_PER_SECOND = b.defineInRange("volleyArrowsPerSquadPerSecond", 10, 1, 200);
        // 2026-11-08 (David): the bow's physical limit, one full draw per second (was 1.5 s; sonda de techo, rondas 23-24:
        // esqueletos 80 -> 100 % with it). New key so existing configs pick up the new default instead of keeping 30.
        ARROWS_AT_GUARDS = b.comment("How much an arrow shot by a guard hurts another guard or a player (1 = as it hurts a monster). On level ground a line of shields should be able to reach a line of bows").defineInRange("arrowsAtGuards", 0.75D, 0.1D, 2.0D);
        CROWDED_ARCHERS = b.comment("An archer with an enemy guard or player within three blocks shoots at half the pace").define("crowdedArchers", true);
        RANGED_COOLDOWN_TICKS = b.comment("Ticks between two Rally-fired shots of one archer (20 = one full bow draw per second)")
                .defineInRange("bowCadenceTicks", 20, 20, 200);
        LEGACY_POWER_WEAPONS = b.comment("Weapon classes whose own release code adds Power to the arrow's base damage "
                        + "(guards then add base + 0.5 x Power + 0.5, like that weapon's player shot)")
                .defineListAllowEmpty("legacyPowerWeaponClasses",
                        List.of("com.iafenvoy.iceandfire.item.tool.DragonBowItem"), o -> o instanceof String);
        RANGE_PER_RANK = b.comment("Extra reach per veterancy rank, as a fraction of the weapon's range (0.15 = +15% per rank)")
                .defineInRange("rangePerRank", 0.15D, 0.0D, 1.0D);
        VOLLEY_SPREAD_PER_RANK = b.comment("Volley/long-shot spread reduction per veterancy rank (0.12 = 12% tighter per rank)")
                .defineInRange("volleySpreadPerRank", 0.12D, 0.0D, 0.2D);
        RANGE_RANK_CAP = b.comment("E3B R7: most extra reach rank can give, as a fraction (0.75 = +75 % at most; E3A gave rank 5 +75 %)")
                .defineInRange("rangeRankCap", 0.75D, 0.0D, 2.0D);
        SPREAD_RANK_FLOOR = b.comment("E3B R7: tightest spread rank can give, as a factor (0.3 = never below 30 % of the recruit's)")
                .defineInRange("spreadRankFloor", 0.3D, 0.05D, 1.0D);
        b.pop();

        b.comment("Melee combat (F232)").push("combat");
        MELEE_SYNC = b.comment("The owned guard waits up to half a second instead of striking a target that has just been hit",
                        "(the blow would be wasted on its invulnerability window). Off = Guard Villagers' plain melee")
                .define("meleeSync", true);
        QUICK_RETARGET = b.comment("F382: if the archer's target is in its half second of invulnerability and the archer switches to another,",
                        "it shoots right away instead of waiting half a cycle. Off = the old 10-tick wait")
                .define("quickRetarget", true);
        BOW_WALK = b.comment("F275: an archer given a new post (order) more than 2 blocks away less than 10 s ago keeps walking there",
                        "instead of stepping to its shooting distance; it still shoots. Default on since F277. Off = the old behaviour")
                .define("bowWalk", true);
        STANDOFF_STALE = b.comment("F404/F408 (O2): a shooter keeping its distance from a gunner lets go of the stand-off once the siege has",
                        "stalled - standoffStaleTicks without line of sight to the gunner AND without being hurt by a mob; sight or a hit",
                        "brings it back (village vs Pax, hard O2: 47/40 -> 87/83 % wins). David approved it for the game with its own key",
                        "(issue #5, 2026-12-14); on by default since F564 (2026-12-18: David lifted the escort rule in #5). false = the",
                        "stand-off holds as before")
                .define("standoffStale", true);
        STANDOFF_STALE_TICKS = b.comment("Ticks of stalled siege before standoffStale lets go (F408: 200)")
                .defineInRange("standoffStaleTicks", 200, 20, 2000);
        WEAPON_ON_HIT = b.comment("F567: an owned guard's melee blow also runs its weapon's own on-hit effect (Item#hurtEnemy: Ice and Fire's",
                        "ice freezes, silver hurts the undead more). Minecraft's mob attack never calls it; only a player's does.",
                        "David approved it for the game (issue #5, 2026-12-14). false = Guard Villagers' plain blow")
                .define("weaponOnHit", true);
        WEAPON_ON_HIT_EXCLUDE = b.comment("F567: item ids whose on-hit effect a guard never runs (F276: the dragonsteel lightning sword's bolt",
                        "made the fight slower)")
                .defineListAllowEmpty("weaponOnHitExclude", List.of("iceandfire:dragonsteel_lightning_sword"), o -> o instanceof String);
        GUN_BUTT = b.comment("F569: an owned guard holding a Scorched Guns gun strikes with the butt (the gun's own melee damage and reach,",
                        "one blow a second) when its target is close; Scorched Guns only gives that blow to players. David approved it",
                        "(issue #5). false = the gunner just stands there when a target is on top of it.",
                        "F569 (t569-culata, n=30 paired, seed 80800): vs vindicators +1.23 alive of 8, z 2.1, below the pre-set",
                        "2.5 SE bar; F574 repeated it (union n = 60: +1.93 alive, 4.8 SE). Sim tag gun:buttRaw forces it on, off:gunButt off.",
                        "F579: default since F569+F574, n = 60")
                .define("gunButt", true);
        ROUT_TARGET = b.comment("F613: an enemy guard whose morale breaks drops its target, so Rally stops treating it as hostile and",
                        "it walks away alive. On = it stays a target for our guards if it attacked our side in the last 60 s (a guard",
                        "of another player that panics without ever attacking us is still left alone). F612 (sim, n = 30): the line",
                        "finishes the rout without leaving its post. Sim tag rout:game forces it on, off:routTarget off.",
                        "F652 (David, #7, 2026-12-23): ON by default - F613 (seed 84700, n = 30): with the 60 s memory the line wins",
                        "11 of the 14 runs with a rout (reds alive 0.21 vs 8.42 in the control), no memory misses, the line holds")
                .define("routTarget", true);
        b.pop();

        b.comment("Field manual: what the doctrine tournament PROVED works (docs/MANUAL_DE_CAMPO.md). Each switch off = the old behaviour")
                .push("fieldManual");
        FRIEND_CLEARANCE = b.comment("Point-blank fire: an archer still shoots when a friend is this close (blocks) to the target. Our own",
                        "arrows pass through our guards, so the old 5 only cost shots (manual: +17..+50 points). 5 = old behaviour")
                .defineInRange("friendClearance", 1.0D, 0.0D, 8.0D);
        CREEPER_TARGETING = b.comment("Shooters and shield-bearers of a player attack creepers (Guard Villagers' blacklist keeps",
                        "everyone else away; swordsmen without a shield still ignore them - manual: worse when they attack)")
                .define("creeperTargeting", true);
        SHIELD_DOCTRINE = b.comment("Shield up against shooters: a shield-bearer under fire (its target shoots, a shooter hit it in the",
                        "last 5 s, or an enemy shooter that sees it is within 24 blocks) and not surrounded keeps the shield raised",
                        "(manual, ronda 5: shields vs skeletons 65-73 % survivors instead of 10-14 %; no change vs zombies)")
                .define("shieldUpAgainstShooters", true);
        SHIELD_DURING_RETREAT = b.comment("F677: the shield doctrine above also applies during an ordered retreat (Retreat order, R key, horn).",
                        "false = no doctrine shield until the guard reaches its post (<= 2 blocks) or 30 s pass; Guard Villagers' own",
                        "shield behaviour is unchanged. Under measurement: true = as before")
                .define("shieldDuringRetreat", true);
        FOLLOW_SHIELD_DURING_RETREAT = b.comment("F689: during an ordered retreat (Retreat order, R key, horn) an owned guard without a bow still",
                        "follows a nearby guard holding its shield up (Guard Villagers' FollowShieldGuards 'phalanx' goal).",
                        "false = it keeps to the retreat path until it reaches its post or 30 s pass. Under measurement: true = as before")
                .define("followShieldDuringRetreat", true);
        RETREAT_TARGET_GATE = b.comment("F691: during an ordered retreat (Retreat order, R key, horn) an owned guard takes no new target farther",
                        "than 3 blocks (self-defence in melee only) until it reaches its post or 30 s pass. false = as before")
                .define("retreatTargetGate", true); // David 2026-12-30 (#9 a)
        HOLD_AGAINST_SHOOTERS = b.comment("Shoot from where they stand against shooters: an archer whose target shoots, is in sight and",
                        "within the archer's own reach does not walk in to its 'optimal range' (15 blocks, inside a skeleton's reach) but fires",
                        "from where it is (manual: archers vs skeletons 100 % instead of 63-77 %). Farther or hidden, it closes in",
                        "as before. An explicit fire-mode order still wins")
                .define("holdGroundAgainstShooters", true);
        CREEPER_DODGE = b.comment("Get away from a swelling creeper: a guard with a creeper lighting its fuse within 7 blocks runs 9 blocks",
                        "the other way (a creeper calls its fuse off once its target is more than 7 away). Ronda 6: explosions were",
                        "what killed the groups in mixed waves")
                .define("dodgeSwellingCreepers", true);
        ESCORT_V1 = b.comment("Escort (Defend): an even ring led ahead of the one escorted, a 10-block leash to it, one threat each, and",
                        "our guards' arrows pass through it (ronda 17: a villager crossing three mixed waves arrives 77-81 % of the",
                        "time with a line escort instead of 13-30 %). false = phase 3H Defend")
                .define("escortV1", true);
        KITE_FROM_MELEE = b.comment("A shooter on foot steps back from a ground melee enemy within 6 blocks to 11, then shoots again",
                        "(sonda de techo, rondas 23-24: 8 archers vs 60 zombies 30 % -> 100 % wins with the oracle's version)")
                .define("kiteFromMelee", true);
        STAND_OFF_VS_GUNS = b.comment("Shooters against an enemy holding a firearm (Scorched Guns) keep 48-56 blocks away and fire in volleys",
                        "(rounds 36-37: 8 archers vs 16 Pax pillagers 0 % -> 100 % wins; a line of 8 beats 32 of them)")
                .define("standOffVsGuns", true);
        STAND_OFF_COVER = b.comment("When a shooter steps back from a gunner it ends 3 blocks behind the nearest own shield bearer instead of in",
                        "a straight line, never more than 4 blocks closer (F68/F71, village vs 16 Pax n = 60 paired: +1.2 alive of 8,",
                        "archers +0.6 of 4, with the sim-only line-of-fire release). Off by default since F82 (2026-11-22): in the",
                        "village as the game runs it costs 0.6 archers of 4 and 10 points of clean wins. false = straight line")
                .define("standOffCover", false);
        STAND_OFF_ADAPTIVE = b.comment("Stand-off distance learned in battle: starts at 36, +4 each time the guard is hit by a bullet, -1 every",
                        "2 s without one (24-60); direct fire within the bow's reach, long shots only beyond it (David 2026-11-11)")
                .define("standOffAdaptive", false);
        PROTECT_GUARD_KITS = b.comment("Scorched Guns gives every new Guard Villagers guard a random gun (data/scguns/entity/gunner_mobs.json,",
                        "chance 1.0). true = guards keep the kit Guard Villagers and the player give them (David 2026-11-11)")
                .define("protectGuardKitsFromGuns", true);
        SYNC_FIRE = b.comment("Archers don't loose an arrow that would land while the target is still invulnerable from the last hit:",
                        "they take another target or wait for the window (rounds 38-43: same wins, 30-75 % fewer arrows; 95 skeletons",
                        "vs 8 archers 38 -> 75 % wins)")
                .define("syncFire", true);
        SPREAD_FIRE = b.comment("Archers spread their shots: an arrow that would land while the target is still invulnerable goes to another",
                        "enemy whose window is free; with no such enemy they shoot anyway (F35/F37, n = 60 paired: 8 archers vs 48 Pax",
                        "+1.8 alive, 95 % wins). Takes precedence over syncFire; false = syncFire decides")
                .define("spreadFire", true);
        KITE_BIG = b.comment("Against an enemy with max health >= 200 a shooter on foot steps back from 14 blocks to 22 instead of 6 to 11",
                        "(F34/F36, n = 60: Ignis vs 8 archers 80 % alive, 60 of 60 wins). false = the 6-11 rule for every enemy")
                .define("kiteBig", true);
        BREACH_DOORS = b.comment("A guard whose target hides behind a closed wooden door opens it, and shuts it again once no enemy is within",
                        "24 blocks (F44/F46/F49: village vs 16 Pax 57 -> 98 % wins, n = 60; F53). false = guards wait outside the door")
                .define("breachDoors", true);
        RIDER_KITE = b.comment("Mounted archers keep their distance: 48-56 blocks from a gunner, and gallop out to 24 when a melee enemy",
                        "comes within 14 (round 49, n = 30: vs 32 vindicators 0 -> 87 % wins, vs 16 Pax 47 -> 100 %, vs 40 zombies",
                        "73 -> 100 %; mounted archers alone 100 % with 96-98 % alive). false = the old 12-block stop")
                .define("riderKite", true);
        ENDERMAN_FIGHT_BACK = b.comment("Guards with a melee weapon fight back an angry enderman (Guard Villagers blacklists endermen for",
                        "every guard; round 25: 3 endermen killed a line of 8 that never struck back)")
                .define("endermanFightBack", true);
        ESCORT_SCREEN = b.comment("Escort: against shooters, shield-bearers stand between them and the one escorted, facing them",
                        "(ronda 17: line escort vs skeletons 42-52 % arrive instead of 7-10 %)")
                .define("escortShieldScreen", true);
        TESTUDO_ALL_SHIELDS = b.comment("Testudo: the scutum blocks projectiles from any side while a testudo comrade stands next to it",
                        "(the roof and flanks of the block); true = any shield does it")
                .define("testudoAllShields", false);
        SHIELD_THREAT_MIN_RANK = b.comment("Shield up against what breathes or throws without being a 'shooter' (#rallyguard:shield_threats:",
                        "blazes, ghasts, Ice and Fire's dragons) from this veterancy rank: within 16 blocks, within 32 two ranks",
                        "above. Veterancy decides what a guard knows to fear, never how much the shield stops. 6 = never")
                .defineInRange("shieldThreatMinRank", 1, 0, 6);
        LEFT_HAND_POLICY = b.comment("Left hand (David): shield stays; else a totem from the pack goes to the left hand; else food,",
                        "so Guard Villagers' own 'step away and eat' can use it (manual: biggest effect measured)")
                .define("leftHandPolicy", true);
        EAT_BELOW = b.comment("Eat from the pack below this share of health").defineInRange("eatBelow", 0.4D, 0.1D, 0.95D);
        EAT_CALM_BELOW = b.comment("When calm (no target, no hostile within 12 blocks) eat from the pack below this share of health,",
                        "to come back to full between fights (ronda 10: a shield-bearer's left hand is taken, so Guard Villagers never",
                        "tops it up; a 20 s pause between waves recovered +5..+9 health for the whole group)")
                .defineInRange("eatCalmBelow", 0.9D, 0.1D, 1.0D);
        EAT_COOLDOWN_TICKS = b.comment("At most one pack meal per guard every N ticks").defineInRange("eatCooldownTicks", 100, 20, 600);
        b.pop();

        b.comment("Command: capacity per veterancy rank, subunits, succession (E2A)").push("command");
        COMMAND_CAPACITY = b.comment("How many guards a guard of rank 0..5 can coordinate (the unit's captain is the one with the most)")
                .defineList("capacityByRank", List.of(4, 10, 25, 45, 80, 120), o -> o instanceof Integer i && i > 0);
        MIN_SUBUNIT = b.comment("Smallest subunit a large group is split into, even under a low-capacity captain")
                .defineInRange("minSubunitSize", 8, 2, 200);
        MAX_SUBUNIT = b.comment("Largest subunit, whatever the captain's capacity")
                .defineInRange("maxSubunitSize", 120, 4, 1000);
        SLOTS_PER_TICK = b.comment("Formation slots handed out per tick (a 200-guard muster takes 200 / this ticks)")
                .defineInRange("slotsPerTick", 12, 1, 500);
        MAX_RELIEFS = b.comment("Times a unit's command passes to the next captain before the unit routs")
                .defineInRange("maxReliefs", 3, 0, 10);
        MAX_RELIEFS_LARGE = b.defineInRange("maxReliefsLargeArmy", 4, 0, 10);
        LARGE_ARMY = b.comment("A unit at least this big counts as a large army (uses maxReliefsLargeArmy)")
                .defineInRange("largeArmySize", 100, 2, 100000);
        ROUT_FLEE_SHARE = b.comment("Share of a routed unit that flees (the rest break ranks)")
                .defineInRange("routFleeShare", 0.35D, 0.0D, 1.0D);
        // F268 (round t288, n = 30 paired, seed 28800, regression green): FLANK guards with no slot at 10 s 33/31 % -> 0 %.
        SLOT_KEEP_TURN = b.comment("F268: a guard already waiting for a formation slot that gets a new destination keeps its turn",
                        "and its wait; only the destination changes (off = re-queued at the back with a fresh wait)")
                .define("slotKeepTurn", true);
        // F269 (round t289, n = 30 paired, seed 28900, regression green): refugeBlueIn 0.28 -> 0.82 vs vindicators.
        RETREAT_REPATH = b.comment("F269: in an ordered retreat, a guard with no target that ended up more than 2 blocks from",
                        "its post walks back towards it")
                .define("retreatRepath", true);
        HOLD_FIRM = b.comment("F310 (O7): a guard of a unit under HOLD walks back to its post when pushed off it (a melee guard keeps",
                        "fighting only within 4 blocks of the post; an archer gets no 10 s walk window). David approved it for the game",
                        "(issue #5, 2026-12-14); on by default since F564 (2026-12-18: escort rule lifted in #5). false = as before")
                .define("holdFirm", true);
        RETREAT_DEAF = b.comment("F266 (O3): in a retreat ordered by the player, a guard drops its target on every pass unless it is",
                        "within 3 blocks (a morale rout is not affected). David approved it for player retreats (issue #5, 2026-12-14);",
                        "on by default since F564 (2026-12-18: escort rule lifted in #5). false = as before")
                .define("retreatDeaf", true);
        b.pop();

        b.comment("Leadership score and how a leader changes EXECUTION - never health, damage or speed (E3A A1)").push("leadership");
        LEADERSHIP_WEIGHTS = b.comment("Score weights (0..100 total): rank, leader trait, command XP, unit experience, command mastery path")
                .defineList("scoreWeights", List.of(40.0D, 15.0D, 20.0D, 15.0D, 10.0D), o -> o instanceof Number n && n.doubleValue() >= 0);
        MAX_DIRECT_SUBORDINATES = b.comment("Most guards one captain commands directly; bigger units split into subunits under the next best score")
                .defineInRange("maxDirectSubordinates", 24, 2, 500);
        MAX_RESPONSE_DELAY = b.comment("Ticks a unit under the WORST leader waits before carrying out a new directive (best leader: 0)")
                .defineInRange("maxResponseDelayTicks", 40, 0, 400);
        MAX_RELIEF_DELAY = b.comment("Ticks a unit needs to reorganize after losing its captain under the worst next leader (best: 0)")
                .defineInRange("maxReliefDelayTicks", 100, 0, 1200);
        PURSUIT_BEST = b.comment("Post-leash multiplier under the best leader (less over-pursuit)").defineInRange("pursuitBest", 0.85D, 0.3D, 1.5D);
        PURSUIT_WORST = b.defineInRange("pursuitWorst", 1.15D, 0.3D, 2.0D);
        TOLERANCE_BEST = b.comment("Formation tolerance multiplier before breaking (best leader keeps it tighter)")
                .defineInRange("formationToleranceBest", 0.7D, 0.2D, 2.0D);
        TOLERANCE_WORST = b.defineInRange("formationToleranceWorst", 1.3D, 0.2D, 3.0D);
        PLAYER_OVERRIDE_SECONDS = b.comment("E3A A2: seconds a player's explicit order beats automatic force/plan/captain directives")
                .defineInRange("playerOverrideSeconds", 60, 0, 3600);
        b.pop();

        b.comment("HQ zones: the area around an HQ banner (E3A A4/A6)").push("hq");
        HQ_RADIUS = b.comment("Radius of an HQ zone in blocks: arriving inside relaxes guards; the Battle Planner table must be inside one")
                .defineInRange("radius", 16, 4, 128);
        HQ_RELAX = b.comment("Guards that arrive at their HQ break ranks, park their mounts and relax until the next order")
                .define("relaxOnArrival", true);
        b.pop();

        b.comment("Veterancy: ranks 0..5 earned only in real combat (E2A)").push("veterancy");
        RANK_NAMES = b.comment("Optional rank names 0..5; empty = the translated defaults (Recruit, Trained, Experienced, Veteran, Elite, Legend)")
                .defineListAllowEmpty("rankNames", List.of(), o -> o instanceof String);
        RANK_XP = b.comment("XP needed for ranks 1..5")
                .defineList("xpForRank", List.of(100, 350, 900, 2000, 4500), o -> o instanceof Integer i && i > 0);
        XP_PER_THREAT = b.comment("E3A V1: XP for taking a whole threat-1 enemy (a zombie) from full health to dead, "
                        + "shared by contribution; scaled by the enemy's threat (health, damage, flying, ranged, boss)")
                .defineInRange("xpPerThreat", 20.0D, 0.0D, 1000.0D);
        XP_MAX_VICTIM_SHARE = b.comment("Most XP one guard takes from one enemy, as a share of its current rank band (bosses can't skip ranks)")
                .defineInRange("maxXpPerVictimShare", 0.5D, 0.05D, 1.0D);
        XP_PER_MINUTE_CAP = b.comment("Most combat XP a guard earns per minute").defineInRange("xpPerMinuteCap", 80, 1, 100000);
        XP_INFERIORITY_MAX = b.comment("XP multiplier cap when fighting outnumbered (enemies / allies nearby)")
                .defineInRange("inferiorityBonusMax", 2.0D, 1.0D, 5.0D);
        XP_COVER_BONUS = b.comment("Extra share for hitting an enemy that was attacking a comrade (covering it)")
                .defineInRange("coverBonus", 0.5D, 0.0D, 5.0D);
        XP_NEAR_DEATH_SURVIVED = b.comment("XP for a fight survived after dropping under 3 hearts")
                .defineInRange("nearDeathSurvivedXp", 15, 0, 10000);
        XP_IMMOBILE_SECONDS = b.comment("An enemy that hasn't moved or fought for this long gives no XP (farms)")
                .defineInRange("immobileSeconds", 5, 1, 600);
        XP_REPEAT_VICTIM_SECONDS = b.comment("Hitting the SAME enemy for longer than this stops paying (a stuck mob)")
                .defineInRange("repeatVictimSeconds", 45, 5, 3600);
        CMD_XP_SURVIVAL = b.comment("E3A V2: command XP for a captain per fight, times the share of its unit that survived")
                .defineInRange("commandSurvivalXp", 20, 0, 10000);
        CMD_XP_WIN = b.comment("Command XP when the captain's unit is left holding the field (no enemies near)")
                .defineInRange("commandWinXp", 15, 0, 10000);
        CMD_XP_FORMATION = b.comment("Command XP when the unit kept together (cohesion) through the fight")
                .defineInRange("commandFormationXp", 10, 0, 10000);
        LEGEND_CAPACITY_STEPS = b.comment("E3A V0: command-capacity steps a rank-5 guard gains from extra XP (0 = none; capacity comes from leadership)")
                .defineInRange("legendCapacitySteps", 0, 0, 10);
        PATH_CAP = b.comment("Ceiling of each post-rank-5 path (survival, command, mount bond, history)")
                .defineInRange("pathCap", 100.0D, 1.0D, 10000.0D);
        PATH_SCALE = b.comment("XP for a path to reach ~63 % of its cap (diminishing returns)")
                .defineInRange("pathScale", 2000.0D, 10.0D, 1.0E7D);
        ADVANCED_BUDGET_MS = b.comment("E3A V5: ms per tick the rank-5 advanced decision core may use; above it guards fall back to the normal ladder")
                .defineInRange("advancedBudgetMs", 0.25D, 0.01D, 50.0D);
        COMBAT_MINUTES_PER_DAY = b.comment("Minutes of combat in a 'day of regular play' (only for the sim's veterancy-pace estimate)")
                .defineInRange("combatMinutesPerDay", 10, 1, 1440);
        PATH_EFFECTS = b.comment("E3B V1/V4: mount bond (faster mount reaction, tighter mounted formation) and unit bond (better "
                        + "tolerance / response) take effect; off = measured only")
                .define("pathEffects", true);
        THREAT_MEMORY = b.comment("E3B V2: guards remember what nearly killed them (by enemy type) and keep their distance from it")
                .define("threatMemory", true);
        RARE_TRAITS = b.comment("F665 (D-0037): rare traits earned by use and never lost (Elite Marksman: 40 arrow hits from > 30 blocks;",
                        "Survivor: 3 fights ended alive at <= 20 % health; numbers provisional). Decisions only. false = nothing counted or applied")
                .define("rareTraits", true);
        OUTNUMBERED_NEEDS_HURT = b.comment("Rank-5 OUTNUMBERED retreat also requires health < 50 % (F525/F526: +2 to +6 survivors of 8 in melee, no row worse)",
                        "On by default since F564 (2026-12-18) as a measured tactical rule (n >= 30, two seeds, regression green, F535);",
                        "no literal yes from David - he is told in issue #5. false = today's rule")
                .define("outnumberedNeedsHurt", true);
        MOUNT_BOND_SECONDS = b.comment("E3B V1: seconds ridden for ~63 % of the mount bond (the rest comes from the post-rank-5 path)")
                .defineInRange("mountBondSeconds", 3600, 60, 1000000);
        MOUNT_BOND_HEALTH = b.comment("2026-11-13 (David): extra max health a fully bonded rider's mount gets (0.5 = +50 %), scaled by the",
                        "bond; round 50: vs 32 Pax mounted archers 65 -> 77 % alive with diamond armour + 50 % health (0 = off)")
                .defineInRange("mountBondHealth", 0.5D, 0.0D, 2.0D);
        THREAT_MEMORY_HALF_LIFE_DAYS = b.comment("E3B V2: game days for a remembered threat to fade by half")
                .defineInRange("threatMemoryHalfLifeDays", 3, 1, 100);
        MCA_ACCESSORS = b.comment("E3A V6: no-argument method chains tried by reflection to read an MCA personality / traits from a guard "
                        + "(each 'a.b.c'); unknown = genetics from the UUID")
                .defineListAllowEmpty("mcaPersonalityAccessors",
                        List.of("getVillagerBrain.getPersonality", "getPersonality"), o -> o instanceof String);
        XP_LONG_FIGHT_SECONDS = b.defineInRange("longFightSeconds", 12, 1, 600);
        XP_LONG_FIGHT = b.comment("XP for surviving a fight longer than longFightSeconds")
                .defineInRange("longFightXp", 15, 0, 10000);
        XP_NEW_ENEMY_TYPE = b.comment("XP the first time a guard fights a new enemy type")
                .defineInRange("newEnemyTypeXp", 25, 0, 10000);
        XP_KILL = b.defineInRange("killXp", 10, 0, 10000);
        XP_REPEAT_DECAY = b.comment("Each repeat against the same enemy type multiplies its XP by this (diminishing returns)")
                .defineInRange("repeatDecay", 0.9D, 0.1D, 1.0D);
        TOTEM_DELAY_TICKS = b.comment("Ticks a guard needs to bring a totem to hand after taking it from its pack")
                .defineInRange("totemDelayTicks", 60, 0, 1200);
        TOTEM_DELAY_TANK_TICKS = b.defineInRange("totemDelayTankTicks", 20, 0, 1200);
        KAMIKAZE_REVIVES = b.comment("Totem revives within kamikazeWindowSeconds that can turn a guard reckless")
                .defineInRange("kamikazeRevives", 3, 1, 50);
        KAMIKAZE_WINDOW_SECONDS = b.defineInRange("kamikazeWindowSeconds", 600, 10, 86400);
        KAMIKAZE_CHANCE = b.defineInRange("kamikazeChance", 0.35D, 0.0D, 1.0D);
        b.pop();

        b.comment("Simulation v2 (/rally sim batch): ground arena, speed, units (E2A)").push("simulation");
        SIM_ARENA_SIZE = b.comment("Arena side in blocks (square, flat, solid floor)")
                .defineInRange("arenaSize", 96, 48, 256);
        SIM_ARENA_DISTANCE = b.comment("How far from the player the arena is placed (blocks); its chunks are force-loaded while a batch runs")
                .defineInRange("arenaDistance", 128, 48, 2048);
        SIM_FLOOR_BLOCK = b.comment("Floor block id").define("floorBlock", "minecraft:stone");
        SIM_TICKRATE = b.comment("Default speed: normal or sprint (vanilla /tick sprint)").define("tickrate", "normal");
        SIM_GUN_ITEM = b.comment("Item id handed to the 'gunner' role (a Scorched Guns gun); empty = crossbow stands in")
                .define("gunItem", "");
        SIM_MAX_PER_SIDE = b.comment("Most units per side (performance cap; bigger scenarios are clipped and say so)")
                .defineInRange("maxUnitsPerSide", 400, 1, 1000);
        SIM_STUCK_SECONDS = b.comment("A run with no damage for this long while both sides live counts as stuck (retried once)")
                .defineInRange("stuckSeconds", 45, 10, 600);
        SIM_LAB_CHANCE = b.comment("E3A A9 improvisation lab: chance each blue guard tries the run's off-script action, every 5 s",
                "(only scenarios tagged \"lab\"; half their runs are the unmodified baseline)")
                .defineInRange("labChance", 0.1D, 0.0D, 1.0D);
        b.pop();

        b.comment("E3B G: groups - formation geometry, group profile, instructions (docs/GRUPOS_Y_SUBGRUPOS.md)").push("groups");
        LAYOUT_ENABLED = b.comment("Formation layout (density, load, lanes); off = every formation uses the pre-E3B geometry")
                .define("layoutEnabled", true);
        LAYOUT_TRANSITION_SECONDS = b.comment("A layout change re-forms the group over this many seconds (staggered)")
                .defineInRange("layoutTransitionSeconds", 8, 1, 10);
        PROFILE_ENABLED = b.comment("Group profile (composition, consistency, identity, warnings); off = no effect on execution")
                .define("profileEnabled", true);
        PROFILE_WEIGHTS = b.comment("Consistency penalty weights: [archetype entropy, mount entropy, rank spread]")
                .defineList("profileWeights", List.of(0.7D, 0.2D, 0.1D), o -> o instanceof Number n && n.doubleValue() >= 0);
        PROFILE_MIN_IDENTITY = b.comment("Consistency at or above which a group gets its dominant archetype as identity")
                .defineInRange("minIdentityScore", 65, 0, 100);
        PROFILE_HIGH_ARMOR = b.comment("Armor points at or above which a guard counts as heavily armored")
                .defineInRange("highArmor", 12, 0, 40);
        PROFILE_QUALITY_CAP = b.comment("Most the consistency moves the execution quality of its leader (±)")
                .defineInRange("qualityCap", 0.15D, 0.0D, 0.15D);
        INSTRUCTIONS_ENABLED = b.comment("General instructions interpreted per subgroup profile (config/rallyguard-instructions.json)")
                .define("instructionsEnabled", true);
        ADVANCE_CHARGE = b.comment("F639 (2026-12-22, measured tactical rule, F633/F637/F638): an ADVANCE unit whose anchor stopped (or in",
                        "contact) and that neither dealt nor took a hit for max(2, cycle) s charges the enemy centre, and keeps",
                        "charging while it sees an enemy. Applies to every ADVANCE instruction. Off = the old stalled advance")
                .define("advanceCharge", true);
        b.pop();

        b.comment("E3B M: morale and cohesion (docs/MORAL_Y_COHESION.md). Morale changes DECISIONS, never health, damage or speed")
                .push("morale");
        MORALE_ENABLED = b.comment("Off = no morale at all (E3A behaviour)").define("enabled", true);
        MORALE_STRENGTH = b.comment("0 = only measured and shown, 1 = full effect on decisions")
                .defineInRange("strength", 0.6D, 0.0D, 1.0D);
        MORALE_SHOW_ICONS = b.comment("Show morale above guards (server particles): sweat = wavering, grey smoke = routed, green = rallied")
                .define("showIcons", true);
        MORALE_WEIGHTS = b.comment("Weights: [hit (per 100 % health), flank/back hit extra, ally death near, captain death extra,",
                        "casualties pressure, outnumbered, low health, isolated, huge threat, no captain, fatigue, contagion,",
                        "leader near (+), HQ near (+), momentum (+), reinforcements (+), formation kept (+), rest (+), drift to base (+)]")
                .defineList("weights", List.of(30.0D, 0.5D, 6.0D, 10.0D, 3.0D, 1.5D, 1.0D, 1.0D, 1.5D, 1.0D, 1.0D, 2.0D,
                        1.5D, 0.5D, 1.5D, 2.0D, 0.3D, 0.33D, 0.5D), o -> o instanceof Number n && n.doubleValue() >= 0);
        MORALE_SENSITIVITY = b.comment("Multiplier of negative factors by rank 0..5 (Steady or Tank × 0.85)")
                .defineList("sensitivityByRank", List.of(1.0D, 0.9D, 0.8D, 0.68D, 0.55D, 0.45D), o -> o instanceof Number n && n.doubleValue() >= 0);
        MORALE_THRESHOLDS = b.comment("Hysteresis: [down to INQUIETO, down to VACILANTE, down to ROTO, up to FIRME, up to INQUIETO, up to VACILANTE, rally]")
                .defineList("thresholds", List.of(55.0D, 38.0D, 20.0D, 62.0D, 45.0D, 28.0D, 30.0D), o -> o instanceof Number n);
        MORALE_WAR_FEAR = b.comment("How much fear weighs while guards fight other guards (1 = as against monsters; 0 = nobody runs)").defineInRange("warFear", 0.4D, 0.0D, 2.0D);
        MORALE_OPEN_FIELD = b.comment("A broken guard with no captain or headquarters near runs from the enemy (or to its player) and pulls itself together near its player, out of danger, or when the enemy around it is broken too")
                .define("openFieldRally", true);
        MORALE_RALLY_RADIUS = b.comment("A broken or wavering guard rallies when its captain or HQ banner is this close")
                .defineInRange("rallyRadius", 16, 4, 64);
        // 2026-11-09 (David): "la funcionalidad va primero": veterans never fear or break (rounds 33-34: morale halved the
        // guards' strength against bosses). 6 = nobody is fearless.
        MORALE_FEARLESS_RANK = b.comment("Guards of this rank or higher never fear or break (veterans)")
                .defineInRange("fearlessRank", 3, 0, 6);
        MORALE_SHATTERED_REST = b.comment("Seconds of rest at the HQ a shattered guard needs")
                .defineInRange("shatteredRestSeconds", 120, 10, 3600);
        MORALE_MIN_STATE_SECONDS = b.comment("Minimum seconds in a state before the next change (anti-flicker)")
                .defineInRange("minStateSeconds", 5, 0, 60);
        MORALE_SURRENDER = b.comment("F663: a broken guard surrounded (enemies within 12 blocks on 3 of 4 sides, under a third as many",
                        "allies) for 3 s surrenders: stands still, takes no target, and owned guards stop attacking it. Off = as before")
                .define("surrender", false);
        b.pop();

        b.comment("E3B C: classes - scouts (RECON) and engineers (ENGINEER); off = no class capability").push("classes");
        CLASSES_ENABLED = b.define("enabled", true);
        RECON_RADIUS = b.comment("E3B C1: how far a RECON unit (scouts) sees and reports enemies to its force, in blocks")
                .defineInRange("reconRadius", 48, 16, 128);
        b.pop();

        b.comment("E3B P: Battle Planner v2 - complex links, gap filling and scenario responses").push("planner");
        PLANNER_V2_LINKS = b.comment("Run the v2 links (AMBUSH, OPEN_LANE, COUNTERATTACK, DELAY, PINCER, MOVING_SCREEN, SIGNAL_RESERVE)")
                .define("v2Links", true);
        FILL_POLICY = b.comment("Fill the gaps a lost unit leaves with its substitutes (plan importance / fill chain)")
                .define("fillPolicy", true);
        SCENARIOS_ENABLED = b.comment("Detect scenarios (ambush, wave, boss...) and run the plan's responses; off = plans only")
                .define("scenariosEnabled", true);
        SCENARIO_AMBUSH_RANGE = b.comment("Enemies appearing this close (blocks) out of nowhere are an ambush")
                .defineInRange("ambushRange", 10, 4, 32);
        SCENARIO_WAVE_SIZE = b.comment("This many enemies seen at once is a wave")
                .defineInRange("waveSize", 12, 4, 200);
        SCENARIO_STRUCTURE_RADIUS = b.comment("Enemies this close to the force's HQ (blocks) start DEFENSA_DE_ESTRUCTURA")
                .defineInRange("structureRadius", 32, 8, 128);
        PLANNER_FOG = b.comment("F618 (D-0034): fog on the planning table. Units (and the enemies they report) farther than fogLiveRadius",
                        "from the player show their last known report, greyed, with its age; a courier renews it every",
                        "distance / fogCourierSpeed seconds (at least 5 s) with the picture from when it left. Orders still arrive",
                        "at once. false = the table sees everything live, as before")
                .define("fog", true);
        FOG_LIVE_RADIUS = b.comment("F618: units within this many blocks of the player are seen live on the table")
                .defineInRange("fogLiveRadius", 96, 16, 1024);
        FOG_COURIER_SPEED = b.comment("F618: the courier's speed in blocks per second (8 = a rider)")
                .defineInRange("fogCourierSpeed", 8.0D, 1.0D, 100.0D);
        FOG_INTERCEPT = b.comment("F650 (D-0034): a courier whose way to the player passes near an enemy your forces know about is",
                        "intercepted and never arrives: the table keeps the old report and says 'report lost'. false = F618's fog")
                .define("fogIntercept", true);
        FOG_INTERCEPT_RADIUS = b.comment("F650: an enemy this close (blocks) to the courier's way catches it")
                .defineInRange("fogInterceptRadius", 12, 1, 128);
        FOG_INTERCEPT_CLEAR = b.comment("F650: enemies closer than this (blocks) to where the courier leaves don't count (it leaves the fight)")
                .defineInRange("fogInterceptClear", 24, 0, 256);
        PLAN_FELL_NOTICE = b.comment("F619 (D-0034): when a force falls back on its own (plan casualties or the force-retreat rule), its",
                        "owner, if online, gets one chat line after planFellDelay seconds ('<force>: the plan fell (...)'), and",
                        "another when it regroups and re-enters its plan's phase. At most one per force every 30 s; never in the sim")
                .define("planFellNotice", true);
        PLAN_FELL_DELAY = b.comment("F619: seconds between the retreat starting and its chat line (no line if the retreat ended first)")
                .defineInRange("planFellDelay", 3, 0, 60);
        b.pop();

        b.comment("Scale").push("scale");
        MAX_GUARDS_PER_TICK = b.comment("Most guards the stance loop processes in one tick (the rest wait for the next pass)")
                .defineInRange("maxGuardsProcessedPerTick", 200, 10, 10000);
        LEDGER_PAGE_SIZE = b.comment("Rows per Ledger page sent by the server (at most 2000)")
                .defineInRange("ledgerPageSize", 500, 50, 2000); // E3B R6 (B9): 2000 rows came close to the 1 MiB payload cap
        ARROW_TTL_TICKS = b.comment("F504 (O9): arrows (not tridents, not player-owned) that have lain still this many ticks are",
                        "removed, checked once a second per level (event/ArrowCleanup). 0 = off (default). Measured as the sim tag",
                        "arrows:ttl:N in F406/F492/F501; David approved 100 ticks in issue #5 (2026-12-14); 100 by default since F564")
                .defineInRange("arrowTtlTicks", 100, 0, 2000);
        b.pop();

        b.comment("Orders (F564, 2026-12-18): measured order fixes, on by default. Each switch off = the old behaviour").push("orders");
        FRESH_ADHOC_ORDERS = b.comment("F510: when an ad-hoc unit (guards without a squad) ends, its guards forget which version of that",
                        "unit's order they applied, so the next unit with the same key is obeyed (chain orders 2-5 went from 0-4 % to",
                        "~100 %). Measured tactical rule (n >= 30, two seeds, regression green), no literal yes from David: told in #5.",
                        "Sim tag ord:fresh forces it on, off:freshAdhocOrders off")
                .define("freshAdhocOrders", true);
        SLOT_PLAN = b.comment("F546/F549: the guard -> slot map of a HOLD / MOVE / FALLBACK directive is computed once and read by",
                        "every guard of it (no slot swapped mid-walk). Measured tactical rule (n >= 30, two seeds, regression green),",
                        "no literal yes from David: told in #5. Sim tag slots:plan forces it on, off:slotPlan off")
                .define("slotPlan", true);
        ANCHOR_FIT = b.comment("F552/F556/F558/F560: with no point marked, a group instruction's formation is centred on the group",
                        "(not row 0 on its centre), except with a live enemy within 32 blocks or when the instruction advances.",
                        "A marked point is always the anchor as is. David approved the anchor package in #5 (2026-12-18).",
                        "Sim tag off:anchorFit turns it off for a run")
                .define("anchorFit", true);
        FLEE_ORDER = b.comment("F566 (David, #5, 2026-12-18, option c): the FLEE order (HUIR) - straight to the refuge (the squad's",
                        "HQ banner, else away from the enemy) without stopping to fight; WITHDRAW (RETIRARSE) stays the fighting",
                        "withdrawal. Off: no Flee button, and a FLEE order is carried out as WITHDRAW")
                .define("fleeOrder", true);
        LEADER_WAIT = b.comment("F571 (David, #5 point 4): wait before the first step of a player's group instruction. delay = the",
                        "leader's response delay (0-40 ticks, the old behaviour); none = no wait; stagger = each guard waits",
                        "0..leaderWaitStaggerTicks-1 ticks spread by its id, whoever the leader is. Only the player's instructions;",
                        "unit and force orders keep the leader's delay. Sim tags ord:nodelay / ord:stagger:N force it, off:leaderWait = delay")
                .define("leaderWait", "stagger", o -> o instanceof String str
                        && (str.equals("delay") || str.equals("none") || str.equals("stagger")));
        LEADER_WAIT_STAGGER_TICKS = b.comment("F571: the spread of leaderWait = stagger, in ticks (F469 measured 10)")
                .defineInRange("leaderWaitStaggerTicks", 10, 1, 40);
        RETREAT_HORN = b.comment("D-0030, F575, 2026-12-18: a goat horn (the 'call' variant) sounds at the player when they order a",
                        "retreat (Shift+H, the Ledger's Retreat, WITHDRAW or FLEE), heard as far as a goat horn (256 blocks); at most",
                        "once per player every 40 ticks. Never in the simulation or on automatic orders. Off = no sound")
                .define("retreatHorn", true);
        b.pop();

        b.comment("Chronicle (D-0030, D-0034, F576, 2026-12-18)").push("chronicle");
        CHRONICLE_CHAT_LINE = b.comment("When a squad of 2+ guards ends a fight (10 s after the last blow), its owner, if online, gets",
                        "one grey chat line: length, guards back / at start, outcome, and the guard with the most kills. The",
                        "same line goes into the captain's story. Never in the simulation. Off = no line")
                .define("chatLine", true);
        CHRONICLE_LEDGER_LINES = b.comment("F584: hovering a guard in the Ledger lists its last 5 chronicle lines (the fights it led as",
                        "captain), newest first. Off = no block")
                .define("ledgerLines", true);
        CHRONICLE_BATTLE_REPORT = b.comment("F630 (D-0021): when 2+ squads of the same owner fought and none of them has fought for 15 s, the",
                        "owner, if online, gets one battle report (up to 6 lines): length, squads, guards back / at start,",
                        "enemies killed, each squad (hardest hit first), the fallen, the guard with the most kills. Never in",
                        "the simulation. Off = no report (the per-squad chronicle lines are unaffected)")
                .define("battleReport", true);
        CONTACT_ALARM = b.comment("F649 (D-0034): when a squad of 2+ guards starts a fight, its owner, if online, in the same dimension and",
                        "farther than contactAlarmRadius blocks, gets one yellow chat line contactAlarmDelay seconds later: squad,",
                        "~enemies within 16 blocks, distance and 8-point bearing (data from the moment of contact). At most one per",
                        "squad every contactAlarmCooldown s and 3 per player per minute. Never in the simulation. Off = no alarm")
                .define("contactAlarm", true);
        CONTACT_ALARM_DELAY = b.comment("F649: seconds between the contact and its alarm line")
                .defineInRange("contactAlarmDelay", 4, 0, 30);
        CONTACT_ALARM_RADIUS = b.comment("F649: no alarm if the player is this close (blocks) to the squad's captain: you see it")
                .defineInRange("contactAlarmRadius", 48, 0, 1024);
        CONTACT_ALARM_COOLDOWN = b.comment("F649: seconds between two alarms of the same squad (captain)")
                .defineInRange("contactAlarmCooldown", 60, 0, 3600);
        b.pop();

        b.comment("Interface (F655, 2026-12-24)").push("ui");
        CAPTAIN_CALLOUTS = b.comment("F655: when you give a squad of 2+ guards a formation (Muster / Reform), Hold the line, Advance,",
                        "Withdraw or Flank, its captain says it on your action bar (one line per squad, not per guard). Not sent",
                        "from farther than captainCalloutRadius blocks or another dimension. Never in the simulation. Off = no line")
                .define("captainCallouts", true);
        ORDER_GHOST = b.comment("F659: a Muster button (LINE / COLUMN / V / CIRCLE / TESTUDO) of the Ledger closes it and shows one point",
                        "per selected guard on the ground where you look (<= 64 blocks). Mouse wheel = turn 15 degrees, left click",
                        "= give the order there, right click or Esc = cancel. Off = the order goes at once, as before")
                .define("orderGhost", true);
        EAGLE_VIEW = b.comment("F661: in general mode (Y), numpad 5 puts the camera 32 blocks above you looking down (wheel = height 12-64,",
                        "WASD = move the view up to 48 blocks; your body stays put and can be hurt). Off = the key does nothing")
                .define("eagleView", true);
        CAPTAIN_CALLOUT_RADIUS = b.comment("F655: no callout if you are farther than this (blocks) from the squad's captain")
                .defineInRange("captainCalloutRadius", 64, 0, 1024);
        CAPTAIN_CALLOUT_COOLDOWN = b.comment("F655: seconds between two callouts of the same squad (and one per player per second)")
                .defineInRange("captainCalloutCooldown", 3, 0, 600);
        b.pop();

        b.comment("Items (F670, 2026-12-26): off = the item's recipe is not loaded and it does nothing; it stays registered",
                "so worlds that hold it keep loading. Recipes are read when the world loads").push("items");
        ITEM_MINE = b.comment("The mine: explodes (no block damage) when a hostile mob or an enemy guard steps on it; never its owner,",
                        "the owner's guards or pets").define("mine", true);
        ITEM_SANDBAG = b.comment("The sandbag: a one-block wall that stops arrows and bullets; guards behind it shoot over it")
                .define("sandbag", true);
        ITEM_SPEAR = b.comment("The spear: an iron melee weapon, a little less damage than the iron sword and +1 block of reach for",
                        "players (Guard Villagers' melee goal uses a fixed reach, so guards get the damage, not the reach)")
                .define("spear", true);
        ITEM_SPEAR_REACH = b.comment("F679: owned guards with a spear in the main hand strike from 1 block further (Guard Villagers' own",
                        "melee test grown by 1 block; cooldown and line of sight unchanged). Off = guards get the damage, not the reach")
                .define("spearReach", true);
        ITEM_GUARDS_PLACE_MINES = b.comment("F680: an owned guard told to HOLD (posted where it stands) lays up to 2 mines from its off hand or",
                        "pack, 2-4 blocks ahead of its post (once per post; not again within 4 blocks). Off = only players lay mines")
                .define("guardsPlaceMines", true);
        ITEM_MINE_SPARES_OWNER = b.comment("F682: the blast of a mine with an owner never hurts that owner, the owner's guards or pets (they are",
                        "taken out of the explosion). A mine nobody owns is unchanged. Off = the blast hurts everyone in range")
                .define("mineSparesOwner", true);
        ITEM_RETREAT_HORN = b.comment("The retreat horn: using it gives the same order as Shift+H (retreat of the selection, horn sound);",
                        "3 s cooldown").define("retreatHorn", true);
        ITEM_TRIBUTE = b.comment("F676: Tribute (stack 7, can't go in bundles or packs). No recipe yet (how it is made is David's open",
                        "decision): creative only. Off = the altar refuses it").define("tribute", true);
        ITEM_CONSECRATION_ALTAR = b.comment("F676: the consecration altar - right-click it with Tribute and your nearest guard within 4 blocks of it",
                        "gets its main-hand weapon consecrated (full weapon mastery: cadence, aim, reach..., never damage) for",
                        "consecrationDays; it decays on its own. Off = no recipe, the altar does nothing and consecrated weapons give nothing")
                .define("consecrationAltar", true);
        CONSECRATION_DAYS = b.comment("F676: how long a consecration lasts, in Minecraft days (24000 ticks)")
                .defineInRange("consecrationDays", 3, 1, 365);
        b.pop();

        b.comment("The friends' server version (David, 2026-12-30)").push("friends");
        WAR = b.comment("Declared war, alliance and peace between players (/guerra). At war, both armies are enemies on sight")
                .define("war", true);
        WAR_ONLINE_ONLY = b.comment("A declared war only makes guards fight on sight while both owners are online")
                .define("warOnlineOnly", true);
        MAX_GUARDS_PER_PLAYER = b.comment("How many guards one player can hire (0 = no limit)")
                .defineInRange("maxGuardsPerPlayer", 20, 0, 10000);
        VILLAGE_TRIBUTE = b.comment("Every morning the village around your oldest headquarters leaves Tribute in a chest next to the banner")
                .define("villageTribute", true);
        VILLAGERS_PER_TRIBUTE = b.comment("Working villagers needed for each Tribute per day (at least 1 Tribute with one worker)")
                .defineInRange("villagersPerTribute", 1, 1, 100); // 2026-12-31: was 3; two a day never paid for anything
        WAGES = b.comment("Guards beyond wagesFreeGuards cost Tribute every morning, taken from the headquarters chest")
                .define("wages", true);
        WAGES_FREE_GUARDS = b.comment("Guards that never cost wages").defineInRange("wagesFreeGuards", 8, 0, 10000);
        GUARDS_PER_WAGE = b.comment("Guards (beyond the free ones) paid by each Tribute").defineInRange("guardsPerWage", 4, 1, 1000);
        WAGES_GRACE_DAYS = b.comment("Unpaid mornings in a row before unpaid guards get Weakness and Slowness for the day (they never leave)")
                .defineInRange("wagesGraceDays", 3, 0, 365);
        BOATS = b.comment("Guards board boats (vanilla, Small Ships, any seat a mob can take), stay seated and shoot from there")
                .define("boats", true);
        BOMBER = b.comment("A guard with TNT (vanilla or Lucky TNT) in the off hand throws it at enemies 7-18 blocks away, never near friends")
                .define("bomber", true);
        BOMBER_BREAKS_BLOCKS = b.comment("Whether the bomber's TNT breaks blocks").define("bomberBreaksBlocks", false);
        DUELS = b.comment("/duelo: two players' guards fight until one is down; nobody dies").define("duels", true);
        HQ_ALARM = b.comment("When someone attacks an owner's guards or villagers near a headquarters, bells near the banner ring and every",
                        "lightning rod within 4 blocks of it gives redstone power").define("hqAlarm", true);
        GUARD_CRIMES = b.comment("With MCA Crime installed, a guard that hurts or kills a villager (or murders a player outside a war) counts",
                        "as its owner's crime").define("guardCrimes", true);
        ARENA = b.comment("/arena: team fights and creatures in a ring marked by a banner, with bets in emeralds")
                .define("arena", true);
        MAGE = b.comment("With Ars Nouveau installed, a guard holding a spell book or caster tome casts the spell written in it")
                .define("mage", true);
        MEDIC = b.comment("A guard with splash potions of healing or regeneration in the off hand throws them at wounded friends")
                .define("medic", true);
        UNIFORMS = b.comment("Guards wear a tabard with the colour of their owner's banner").define("uniforms", true);
        b.pop();

        b.comment("The campaign (2026-12-30): what there is to fight for").push("campaign");
        MARKET = b.comment("Market tables: Tribute reserves, sealed loads, trade and guards for hire or sale").define("market", true);
        CARAVANS = b.comment("/caravana: Tribute sent from market to market with an escort").define("caravans", true);
        BANDS = b.comment("Armed bands: camps, ambushes on the road, raids on headquarters, truces and hired militia").define("bands", true);
        RAID_CHANCE = b.comment("Chance (%) each morning that a hostile band raids an online player's base of middling exposure (score 62 of 100, /faccion riesgo); up to twice that for the most exposed, never for a small, poor or hidden one; 0 = no raids").defineInRange("raidChance", 25, 0, 100);
        WILDS = b.comment("Bands also live around players without a headquarters, wherever they explore or sleep (never within 200 blocks of a bed, a headquarters or claimed land)").define("bandsWithoutHq", true);
        FIRST_DAY = b.comment("The day of the world from which they do; 0 = the first").defineInRange("bandsFirstDay", 2, 0, 1000);
        MAX_BANDS = b.comment("No more bands than these in the world, garrisons of villages apart").defineInRange("maxBands", 24, 1, 200);
        ENCOUNTERS = b.comment("On the road: patrols of the bands around, and now and then a peddler").define("bandEncounters", true);
        SCOUTS = b.comment("A band of six or more sends somebody to look for the weakest side before a raid; without them they come blind").define("bandScouts", true);
        MISSIONS = b.comment("/mision: scout, burn, plunder and kidnap").define("missions", true);
        ENGINEERS = b.comment("Guards with a shovel: bridges, sandbag parapets and digging themselves out").define("engineers", true);
        POWERS = b.comment("Relics, necromancers and each role's power (/poder)").define("powers", true);
        TECHNIQUES = b.comment("A veteran (rank 2) who masters a weapon uses its technique in a fight").define("techniques", true);
        ARTS = b.comment("Guards use the powers of other mods' special weapons (the list is weaponArts)").define("weaponArtsOn", true);
        SPOILS = b.comment("After a battle the guards pick up what is worth it, and share it through the chests of their headquarters").define("spoils", true);
        LOYALTY = b.comment("Guards have a loyalty: unpaid and badly led ones leave, sell themselves or form a band").define("loyalty", true);
        DIPLOMACY = b.comment("Every people of the world remembers what a player did: gifts, pacts, hostages, revenge").define("diplomacy", true);
        WINGS = b.comment("Guards fly tamed hippogryphs and the like").define("wings", true);
        SEATS = b.comment("Guards take the seats of Create: trains, contraptions, airships").define("createSeats", true);
        PILOTS = b.comment("/piloto: a guard at the steering wheel of a Create Aeronautics ship flies it with the ship's own controls").define("airshipPilots", true);
        STOREKEEPERS = b.comment("/intendente: a guard carries what is needed between the containers you mark").define("quartermasters", true);
        SHIP_GUNS = b.comment("Guards aboard fire the ship's cannons and harpoons, and one of them can steer").define("shipGuns", true);
        SPIES = b.comment("/mision espiar and sobornar, and messengers").define("spies", true);
        DUTIES = b.comment("In a band's camp everybody has a duty: wall, gate, rounds, patrol; and there is an alarm").define("bandDuties", true);
        BARRACKS = b.comment("At night, guards at ease in their headquarters sleep in its free beds and heal").define("barracks", true);
        TERRITORY = b.comment("A warning when enemies enter a headquarters or a claimed chunk of an online player's").define("territoryAlarm", true);
        ARS_REPERTOIRE = b.comment("With Ars Nouveau, mages with a sceptre or an empty book cast real spells of their school").define("arsRepertoire", true);
        PACK_MULES = b.comment("/acemila: a donkey or mule with a chest goes with the army and gives out its arrows").define("packMules", true);
        GROWTH = b.comment("A protected village of Rally's grows by itself").define("villageGrowth", true);
        LESSONS = b.comment("Armies and bands remember which plan worked against whom").define("lessons", true);
        DIMENSIONS = b.comment("Peoples of the Nether and, some days after somebody has reached it, of the End").define("otherDimensions", true);
        WEAPON_ARTS = b.comment("item, ticks to hold it, nearest, farthest (blocks), rest (ticks) and, if needed, how: ground, dual, left, sneak").defineListAllowEmpty("weaponArts", List.of("cataclysm:the_incinerator 62 3 20 320", "cataclysm:infernal_forge 0 0 6 240 ground", "cataclysm:void_forge 0 0 12 260 ground", "cataclysm:the_immolator 46 0 6 300 dual", "cataclysm:the_annihilator 41 0 6 300 dual", "cataclysm:ancient_spear 0 2 14 120 left", "cataclysm:coral_spear 20 5 24 100", "cataclysm:coral_bardiche 20 5 24 100", "cataclysm:gauntlet_of_maelstrom 20 4 16 300", "cataclysm:gauntlet_of_bulwark 22 0 6 200", "cataclysm:cursed_bow 22 4 30 120", "cataclysm:wrath_of_the_desert 25 3 24 160", "cataclysm:astrape 22 4 24 160", "cataclysm:brontes 22 4 20 200", "cataclysm:ceraunus 22 3 16 160", "cataclysm:laser_gatling 40 4 28 200", "cataclysm:wither_assault_shoulder_weapon 20 6 32 260", "cataclysm:meat_shredder 30 0 3 160", "iceandfire:lich_staff 5 3 28 70", "iceandfire:cockatrice_scepter 40 2 16 220", "iceandfire:tide_trident 20 5 28 120", "alexscaves:raygun 40 4 24 200", "alexscaves:sea_staff 5 4 24 100", "alexscaves:ortholance 22 3 12 160", "alexscaves:dreadbow 30 4 30 140", "alexscaves:sugar_staff 5 3 16 160", "alexsmobs:stink_ray 20 2 12 200"), o -> o instanceof String);
        WORKS = b.comment("/obra: a coliseum or a market hall, raised on natural ground").define("works", true);
        FAR_MOBS = b.comment("Animals and monsters more than 48 blocks from every player think once every this many ticks; 1 = every tick, as without Rally").defineInRange("farMobThinkEvery", 3, 1, 10);
        PARACHUTES = b.comment("A parachute opens by itself in a fall of more than 6 blocks").define("parachutes", true);
        WORLD_CHRONICLE = b.comment("/cronica, villagers' rumours and guards' titles").define("chronicle", true);
        GUIDE = b.comment("/guia: the first ten minutes, step by step, for whoever joins for the first time").define("guide", true);
        CONSECRATED_DAMAGE = b.comment("How much harder (%) a consecrated weapon hits while it has Tribute charge; 0 = no difference").defineInRange("consecratedDamage", 35, 0, 200);
        b.pop();

        b.comment("Optional systems (turn off to isolate a problem)").push("systems");
        ENGAGEMENT_CAP = b.define("engagementCap", true);
        RANGED_FIRE = b.define("rangedFire", true);
        MOUNT_DRIVER = b.define("mountDriver", true);
        MOUNTS_FROM_TAG_ONLY = b.comment("Only mobs in the entity type tag rallyguard:guard_mounts can be steered as mounts")
                .define("mountsFromTagOnly", false);
        PACK_RESUPPLY = b.define("packResupply", true);
        MCA_GUARD = b.comment("Keep MCA Mob Compat from taking over hiring, movement or ownership of guards")
                .define("mcaGuard", true);
        b.pop();

        b.comment("Diagnostics").push("debug");
        LOG_MOUNT_DAMAGE = b.comment("Log (INFO) every hit on a mount ridden by an owned guard")
                .define("logMountDamage", true);
        DECISION_TRACE = b.comment("E3A V11: keep each guard's last 8 decision reasons (/rally debug why); on during simulations")
                .define("decisionTrace", false);
        b.pop();

        SPEC = b.build();
    }

    /** A config value, or {@code fallback} if the config isn't loaded (or the read fails). */
    public static <T> T get(Supplier<T> value, T fallback) {
        try {
            T v = value.get();
            return v == null ? fallback : v;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    public static boolean on(ModConfigSpec.BooleanValue flag) {
        return get(flag::get, Boolean.TRUE);
    }

    public static int i(ModConfigSpec.IntValue value, int fallback) {
        return get(value::get, fallback);
    }

    public static double d(ModConfigSpec.DoubleValue value, double fallback) {
        return get(value::get, fallback);
    }

    /** Element {@code index} of an int list setting, the list's last element past its end,
     *  or {@code fallback[index]} (clamped) if the config isn't readable. */
    public static int at(ModConfigSpec.ConfigValue<List<? extends Integer>> list, int index, int[] fallback) {
        List<? extends Integer> values = get(list::get, List.of());
        if (values.isEmpty()) return fallback[Math.max(0, Math.min(index, fallback.length - 1))];
        return values.get(Math.max(0, Math.min(index, values.size() - 1)));
    }
}
