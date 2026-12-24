package net.hfstack.rallyguard.debug.sim;

import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.order.MountDriver;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * F234 (O3, SIMULATION ONLY; nothing of this exists in play - a downed state for the player's guards is David's
 * decision, D-0030). Tags, read by SimExtras.begin:
 * <ul>
 *   <li>{@code wound:K:P} - the first K blue guards (bows / crossbows first) start the fight at P % health;
 *       {@code wound:K:P:melee} (F628) puts the guards without a projectile weapon first instead; extra
 *       {@code woundMelee} = how many wounded guards have no projectile weapon;</li>
 *   <li>{@code downed} - a blue guard that would take a lethal blow is left at 1 health, with no AI and not moving
 *       (it is "out of combat"); the next blow of any kind kills it;</li>
 *   <li>{@code carry} (with {@code downed}) - the nearest healthy shield guard walks to a downed guard and, within
 *       2 blocks, carries it: the downed guard travels with it, the carrier walks to its own post (the retreat's
 *       post) at 60 % speed and does not fight; the nearest other healthy shield guard places itself between the
 *       carrier and the nearest red unit. Without {@code carry} the group follows its order without the downed one.</li>
 * </ul>
 * <ul>
 *   <li>{@code downed:ignored} (F272, with {@code downed}) - red units drop a downed guard as their target (every tick
 *       and at the fall) and cannot pick it again ({@link #refuseTarget}, from SimRunner's LivingChangeTargetEvent);
 *       area blows (sweep) can still kill it.</li>
 * </ul>
 * Carrier and screen are skipped by {@code Tactics.step} while busy ({@link #busy}), so the retreat's own repath does
 * not take them off their task; the guard's mode is never changed (GuardModes rule), only its navigation.
 * Extras: {@code downedAt} (tick of the first fall, -1 never), {@code downedCount}, {@code downedKilled},
 * {@code carryStart} (tick of the first pick-up, -1 never), {@code carryCount}, {@code carrierHits},
 * {@code woundBack} (1 = every wounded guard alive inside the refuge at the end), {@code woundAlive},
 * {@code allBack} (1 = every blue guard alive inside the refuge), {@code othersAlive} (blue alive that were not
 * wounded), {@code woundInT} (seconds until the wounded guard first stood inside the refuge, -1 never),
 * {@code downedLifeTicks} (F272: sum over downed guards of the ticks each stayed alive after falling, until it died or
 * the run ended), {@code downedSaved} (F272: downed guards alive at the end), {@code redTargetDrops} (F272).
 * <p>F288 (with {@code carry}): Guard Villagers' navigation reports {@code isDone()} whenever a patrolling guard with
 * no target stands on its post block, so a path given to a carrier standing on its refuge post was never walked.
 * The carrier's (and the screen's) POST now moves instead, through {@link GuardModes#postAndMove}: to the downed
 * guard when picked, back to the post it had before ({@code HOME}) when the carry starts; a released carrier or
 * screen (downed dead, carrier replaced, carrier home) is posted back to its {@code HOME}. Extras:
 * {@code carrierPicked} (1 = a carrier was picked), {@code carryWalkTicks} (sum of ticks from pick to pick-up),
 * {@code downedBack} (downed guards alive inside the refuge at the end), {@code carrierFrozen} (ticks a carrier not yet
 * carrying had a finished navigation more than 2 blocks from its downed guard).
 * <p>F622 (with {@code carry}): two measures in every carry arm - {@code carrierNoPath} (after each move order given to
 * a carrier: no path, or a path that cannot reach its end), {@code carrierPostLost} (times a carrier's post was no
 * longer the one this class gave it the tick before; it is then re-read, so one count per loss), and every 10 ticks with
 * a carrier picked {@code carryDoorChecks} / {@code carryDoorOpen} (refuge door open, or a doorless gap). Tag
 * {@code carry:v2}: while a carrier is picked the refuge door is opened every 10 ticks ({@code carryDoorOpened});
 * the carrier walks to its downed guard with a fresh move order every 10 ticks while more than 2 blocks away (no
 * 40-tick retry); the carried guard sits at the carrier's exact position, and {@code IN_WALL} damage to a carried
 * guard is cancelled ({@code carryWallSaved}). Without {@code carry:v2} the F288 behaviour is unchanged.
 * <p>F625 (with {@code carry}): {@code carrierNullPath} / {@code carrierPartial} split {@code carrierNoPath};
 * {@code carryTargetLifted} (a path towards the downed guard ends more than 1 block above it - GroundPathNavigation
 * lifts a "solid" target block such as a door, checked in the 1.21.1 bytecode); {@code downedInDoor} (a guard falls
 * within 1 block of the refuge door). Tag {@code carry:v3} (implies {@code carry:v2}): the carrier walks to the
 * nearest WALKABLE cell around the downed guard instead of its block ({@code carryTargetMoved} when they differ).
 * <p>F626 (with {@code carry}): {@code carrierTargetSet} (a picked carrier not yet carrying is about to get a non-null
 * target, LivingChangeTargetEvent before any cancel) and {@code carrierPathStolen} (in this class's tick, the
 * navigation of a carrier not yet carrying is finished, or aims more than 2 blocks from its downed guard). Tag
 * {@code carry:v4} (implies {@code carry:v2}, not {@code carry:v3}): a carrier's non-null targets are refused
 * ({@code carrierTargetRefused}) - Guard Villagers' target goals would start GuardMeleeGoal, whose start() replaces
 * the path and whose stop() stops the navigation (MeleeAttackGoal, checked in the 1.21.1 bytecode).
 */
public final class SimDowned {
    private SimDowned() {
    }

    public static int woundK = 0;
    public static int woundPct = 100;
    public static boolean woundMeleeFirst = false; // F628: wound:K:P:melee
    public static boolean downed = false;
    public static boolean carry = false;
    public static boolean ignored = false; // F272: downed:ignored
    public static boolean carryV2 = false; // F622: carry:v2
    public static boolean carryV3 = false; // F625: carry:v3 (implies carry:v2)
    public static boolean carryV4 = false; // F626: carry:v4 (implies carry:v2, not carry:v3)
    /** F657: carry:calm:N (implies carry:v2) - a carrier is picked, and walks to the downed guard, only while no live
     *  red unit is within N blocks of the downed guard or of the carrier; -1 = off. A carrier already carrying goes on. */
    public static int carryCalm = -1;
    private static boolean calmPicked; // F657: calmFirstPickS already written this run

    private static final double SPEED = 1.25D;
    private static final double CARRY_SPEED = SPEED * 0.6D;

    private static final Set<UUID> WOUNDED = new HashSet<>();
    private static final Map<UUID, Integer> DOWNED = new HashMap<>(); // downed guard -> tick it fell
    private static final Map<UUID, UUID> CARRIER_OF = new HashMap<>(); // downed -> carrier (walking to it or carrying)
    private static final Set<UUID> CARRYING = new HashSet<>(); // downed guards being carried
    private static final Set<UUID> BUSY = new HashSet<>(); // carriers and screens this tick
    private static final Map<UUID, BlockPos> HOME = new HashMap<>(); // F288: carrier/screen -> its post before the task
    private static final Map<UUID, Integer> PICK_TICK = new HashMap<>(); // F288: downed -> tick its carrier was picked
    private static final Map<UUID, UUID> SCREEN_OF = new HashMap<>(); // F288: carrier -> its screen
    private static final Map<UUID, Vec3> SCREEN_SPOT = new HashMap<>(); // F288: screen -> last spot it was posted at
    private static final Map<UUID, Integer> SCREEN_TICK = new HashMap<>(); // F288: screen -> tick of that post
    private static final Map<UUID, BlockPos> GIVEN = new HashMap<>(); // F622: carrier -> the post this class gave it
    private static boolean woundDone;
    private static int woundInTick;
    private static int lastTick;
    private static long lifeTicks; // F272: ticks alive after the fall, of downed guards already dead

    /** Called by SimExtras.begin with the run's tags. */
    public static void begin(SimScenario s) {
        WOUNDED.clear();
        DOWNED.clear();
        CARRIER_OF.clear();
        CARRYING.clear();
        BUSY.clear();
        HOME.clear();
        PICK_TICK.clear();
        SCREEN_OF.clear();
        SCREEN_SPOT.clear();
        SCREEN_TICK.clear();
        GIVEN.clear();
        woundDone = false;
        woundInTick = -1;
        lastTick = 0;
        lifeTicks = 0;
        woundK = 0;
        woundPct = 100;
        woundMeleeFirst = false;
        String w = s.tag("wound");
        if (!w.isEmpty()) {
            try {
                String[] p = w.split(":");
                woundK = Math.max(0, Integer.parseInt(p[0]));
                woundPct = p.length > 1 ? Math.max(1, Math.min(100, Integer.parseInt(p[1]))) : 25;
                woundMeleeFirst = p.length > 2 && "melee".equals(p[2]);
            } catch (NumberFormatException ignored) {
                woundK = 0;
            }
        }
        downed = s.tags().contains("downed");
        carry = downed && s.tags().contains("carry");
        ignored = downed && s.tags().contains("downed:ignored");
        carryV3 = carry && s.tags().contains("carry:v3");
        carryV4 = carry && s.tags().contains("carry:v4");
        carryCalm = -1;
        calmPicked = false;
        if (carry) {
            for (String t : s.tags()) { // F657: exact prefix carry:calm:, integer N
                if (!t.startsWith("carry:calm:")) continue;
                try {
                    carryCalm = Math.max(0, Integer.parseInt(t.substring("carry:calm:".length())));
                } catch (NumberFormatException ignoredN) {
                    carryCalm = -1;
                }
            }
        }
        carryV2 = carry && (carryV3 || carryV4 || carryCalm >= 0 || s.tags().contains("carry:v2"));
        if (downed) {
            SimExtras.put("downedAt", -1);
            SimExtras.put("carryStart", -1);
            SimExtras.put("downedLifeTicks", 0);
            SimExtras.put("downedSaved", 0);
            SimExtras.put("downedBack", 0);
        }
        if (carry) {
            SimExtras.put("carrierPicked", 0);
            SimExtras.put("carryWalkTicks", 0);
            SimExtras.put("carrierFrozen", 0);
            SimExtras.put("carrierNoPath", 0); // F622
            SimExtras.put("carrierNullPath", 0); // F625
            SimExtras.put("carrierPartial", 0);
            SimExtras.put("carryTargetLifted", 0);
            SimExtras.put("downedInDoor", 0);
            SimExtras.put("carrierPostLost", 0);
            SimExtras.put("carryDoorChecks", 0);
            SimExtras.put("carryDoorOpen", 0);
            SimExtras.put("carrierTargetSet", 0); // F626
            SimExtras.put("carrierPathStolen", 0);
            if (carryV2) {
                SimExtras.put("carryV2", 1);
                SimExtras.put("carryDoorOpened", 0);
                SimExtras.put("carryWallSaved", 0);
            }
            if (carryV3) {
                SimExtras.put("carryV3", 1);
                SimExtras.put("carryTargetMoved", 0);
            }
            if (carryV4) {
                SimExtras.put("carryV4", 1);
                SimExtras.put("carrierTargetRefused", 0);
            }
            if (carryCalm >= 0) { // F657 (calmFirstPickS is written only at the first pick)
                SimExtras.put("carryCalm", carryCalm);
                SimExtras.put("calmWaitTicks", 0);
                SimExtras.put("calmAborts", 0);
            }
        }
    }

    public static boolean active() {
        return woundK > 0 || downed;
    }

    /** True for a carrier or a screen with a task: Tactics leaves its movement alone. */
    public static boolean busy(Guard guard) {
        return !BUSY.isEmpty() && guard != null && BUSY.contains(guard.getUUID());
    }

    public static boolean isDowned(LivingEntity e) {
        return !DOWNED.isEmpty() && e != null && DOWNED.containsKey(e.getUUID());
    }

    /** F272 (downed:ignored): true when a red unit is about to target a downed guard (SimRunner cancels it). */
    public static boolean refuseTarget(LivingEntity mob, LivingEntity newTarget) {
        return ignored && newTarget != null && isDowned(newTarget);
    }

    /** F626: LivingChangeTargetEvent on a blue guard (SimRunner, sim only). Counts a non-null target about to be set
     *  on a carrier not yet carrying; true (cancel it) under carry:v4 for any carrier. Null always passes. */
    public static boolean carrierTarget(LivingEntity guard, LivingEntity newTarget) {
        if (!carry || newTarget == null || guard == null || CARRIER_OF.isEmpty()) return false;
        UUID id = guard.getUUID();
        for (Map.Entry<UUID, UUID> e : CARRIER_OF.entrySet()) {
            if (!id.equals(e.getValue())) continue;
            if (!CARRYING.contains(e.getKey())) SimExtras.count("carrierTargetSet");
            if (!carryV4) return false;
            SimExtras.count("carrierTargetRefused");
            return true;
        }
        return false;
    }

    private static boolean shield(Guard g) {
        return g.getOffhandItem().canPerformAction(ItemAbilities.SHIELD_BLOCK);
    }

    private static boolean healthy(Guard g) {
        return g.isAlive() && !isDowned(g) && g.getHealth() >= 0.5F * g.getMaxHealth();
    }

    /** LivingDamageEvent.Pre on a blue guard (SimRunner, sim only). */
    public static void pre(LivingDamageEvent.Pre event, Guard guard, int tick) {
        if (!downed) return;
        if (carryV2 && CARRYING.contains(guard.getUUID())
                && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) { // F622: no suffocation while carried
            event.setNewDamage(0.0F);
            SimExtras.count("carryWallSaved");
            return;
        }
        if (isDowned(guard)) { // the next blow kills it
            event.setNewDamage(Math.max(event.getNewDamage(), guard.getHealth() + guard.getAbsorptionAmount() + 100.0F));
            SimExtras.count("downedKilled");
            return;
        }
        float hp = guard.getHealth(), abs = guard.getAbsorptionAmount();
        if (event.getNewDamage() - abs < hp) return; // not lethal
        event.setNewDamage(Math.max(0.0F, hp - 1.0F + abs));
        DOWNED.put(guard.getUUID(), tick);
        guard.setNoAi(true);
        if (guard.getTarget() != null) guard.setTarget(null);
        guard.setAggressive(false);
        guard.getNavigation().stop();
        guard.setDeltaMovement(Vec3.ZERO);
        SimExtras.count("downedCount");
        if (carry) { // F625: did it fall at the refuge door?
            BlockPos door = net.hfstack.rallyguard.debug.SimRunner.refugeDoor();
            BlockPos at = guard.blockPosition();
            if (door != null && Math.abs(at.getX() - door.getX()) <= 1 && Math.abs(at.getY() - door.getY()) <= 1
                    && Math.abs(at.getZ() - door.getZ()) <= 1) SimExtras.count("downedInDoor");
        }
        if (SimExtras.get("downedAt") < 0) SimExtras.put("downedAt", tick);
        if (ignored && event.getSource().getEntity() instanceof net.minecraft.world.entity.Mob m
                && m.getTarget() == guard) { // F272: the one that felled it lets go at once
            m.setTarget(null);
            SimExtras.count("redTargetDrops");
        }
    }

    /** LivingDamageEvent.Post on a blue guard: blows taken by a carrier while carrying. */
    public static void post(Guard guard) {
        if (CARRYING.isEmpty()) return;
        for (UUID d : CARRYING) {
            if (guard.getUUID().equals(CARRIER_OF.get(d))) {
                SimExtras.count("carrierHits");
                return;
            }
        }
    }

    /** Once per simulation tick (SimRunner.fightTick). {@code inRefuge} = the arena's refuge test. */
    public static void tick(int tick, List<Guard> blue, List<LivingEntity> red, Predicate<LivingEntity> inRefuge) {
        if (!woundDone) {
            woundDone = true;
            wound(blue);
        }
        if (woundInTick < 0 && !WOUNDED.isEmpty() && inRefuge != null) {
            for (Guard g : blue) {
                if (WOUNDED.contains(g.getUUID()) && g.isAlive() && inRefuge.test(g)) {
                    woundInTick = tick;
                    break;
                }
            }
        }
        BUSY.clear();
        lastTick = tick;
        if (!downed || DOWNED.isEmpty()) return;
        if (ignored) { // F272: no red unit keeps a downed guard as its target
            for (LivingEntity r : red) {
                if (r instanceof net.minecraft.world.entity.Mob m && m.isAlive() && isDowned(m.getTarget())) {
                    m.setTarget(null);
                    SimExtras.count("redTargetDrops");
                }
            }
        }
        Map<UUID, Guard> byId = new HashMap<>();
        for (Guard g : blue) byId.put(g.getUUID(), g);
        if (carry && tick % 10 == 0 && !CARRIER_OF.isEmpty() && !blue.isEmpty()) refugeDoor(blue.get(0).level()); // F622
        for (UUID d : new ArrayList<>(DOWNED.keySet())) {
            Guard dg = byId.get(d);
            if (dg == null || !dg.isAlive()) { // dead (guardsOf lists only the living)
                lifeTicks += Math.max(0, tick - DOWNED.get(d)); // F272
                DOWNED.remove(d);
                UUID was = CARRIER_OF.remove(d);
                if (was != null) release(was, byId); // F288: the carrier (and its screen) go back to their posts
                CARRYING.remove(d);
                PICK_TICK.remove(d);
                continue;
            }
            dg.getNavigation().stop();
            if (!carry) continue;
            Guard c = byId.get(CARRIER_OF.get(d));
            if (c == null || !healthy(c) || !shield(c)) { // pick (or replace) a carrier: nearest healthy free shield
                CARRYING.remove(d);
                UUID was = CARRIER_OF.remove(d);
                if (was != null) release(was, byId); // F288: a replaced carrier goes back to its post
                c = null;
                boolean calmDowned = carryCalm < 0 || !redNear(dg, red); // F657: red near the downed guard -> it waits
                double best = Double.MAX_VALUE;
                for (Guard g : blue) {
                    if (!calmDowned) break;
                    if (!healthy(g) || !shield(g) || CARRIER_OF.containsValue(g.getUUID())) continue;
                    if (carryCalm >= 0 && redNear(g, red)) continue; // F657: never a candidate with red within N
                    double ds = g.distanceToSqr(dg);
                    if (ds < best) {
                        best = ds;
                        c = g;
                    }
                }
                if (c == null) {
                    if (carryCalm >= 0) SimExtras.count("calmWaitTicks"); // F657: one per waiting downed guard per tick
                    continue;
                }
                if (carryCalm >= 0 && !calmPicked) { // F657
                    calmPicked = true;
                    SimExtras.put("calmFirstPickS", tick / 20.0D);
                }
                CARRIER_OF.put(d, c.getUUID());
                SCREEN_OF.values().remove(c.getUUID()); // F288: a screen promoted to carrier keeps its HOME, not its spot
                SCREEN_SPOT.remove(c.getUUID());
                SCREEN_TICK.remove(c.getUUID());
                // F288: move the carrier's POST to the downed guard (a path alone is never walked on its own post)
                if (!HOME.containsKey(c.getUUID())) HOME.put(c.getUUID(), CommandTargeting.postOf(c));
                Vec3 goal = carryV3 ? Vec3.atBottomCenterOf(approach(c, dg)) : dg.position(); // F625
                GIVEN.put(c.getUUID(), GuardModes.postAndMove(c, goal, SPEED));
                pathCheck(c, dg); // F622
                PICK_TICK.put(d, tick);
                SimExtras.put("carrierPicked", 1);
            }
            if (carryCalm >= 0 && !CARRYING.contains(d) && (redNear(dg, red) || redNear(c, red))) {
                // F657: a carrier not yet carrying that sees red within N goes back to its post; picked again in calm
                CARRIER_OF.remove(d);
                PICK_TICK.remove(d);
                release(c.getUUID(), byId);
                SimExtras.count("calmAborts");
                continue;
            }
            BUSY.add(c.getUUID());
            if (c.getTarget() != null) c.setTarget(null); // the carrier does not fight (null always passes the gate)
            if (GIVEN.containsKey(c.getUUID())) { // F622: was the post we gave taken away since the last tick?
                BlockPos now = CommandTargeting.postOf(c);
                if (!java.util.Objects.equals(now, GIVEN.get(c.getUUID()))) {
                    SimExtras.count("carrierPostLost");
                    GIVEN.put(c.getUUID(), now);
                }
            }
            if (!CARRYING.contains(d)) {
                if (c.distanceToSqr(dg) <= 4.0D) {
                    CARRYING.add(d);
                    SimExtras.count("carryCount");
                    if (SimExtras.get("carryStart") < 0) SimExtras.put("carryStart", tick);
                    Integer picked = PICK_TICK.get(d);
                    if (picked != null) SimExtras.put("carryWalkTicks", SimExtras.get("carryWalkTicks") + (tick - picked));
                    BlockPos home = HOME.get(c.getUUID());
                    if (home != null) {
                        GIVEN.put(c.getUUID(), GuardModes.postAndMove(c, Vec3.atBottomCenterOf(home), CARRY_SPEED)); // F288
                        pathCheck(c, null); // F622
                    }
                } else {
                    boolean stopped = c.getNavigation().isDone();
                    if (stopped) SimExtras.count("carrierFrozen");
                    BlockPos aim = c.getNavigation().getTargetPos(); // F626: is its path still towards the downed guard?
                    if (stopped || aim == null || Vec3.atBottomCenterOf(aim).distanceToSqr(dg.position()) > 4.0D)
                        SimExtras.count("carrierPathStolen");
                    Integer picked = PICK_TICK.get(d);
                    int since = picked == null ? 0 : tick - picked;
                    if (carryV2) { // F622: a fresh move order to the downed guard every 10 ticks (its post is already there)
                        if (tick % 10 == 0) {
                            MountDriver.moveTo(c, carryV3 ? approach(c, dg) : dg.blockPosition(), SPEED); // F625
                            pathCheck(c, dg);
                        }
                    } else if (stopped && since >= 40 && since % 40 == 0) {
                        GIVEN.put(c.getUUID(), GuardModes.postAndMove(c, dg.position(), SPEED)); // F288 retry
                        pathCheck(c, dg); // F622
                    }
                    continue;
                }
            }
            // carrying: the downed guard travels just behind the carrier (F622 carry:v2: on it); the carrier walks to its post slowly
            if (carryV2) {
                dg.teleportTo(c.getX(), c.getY(), c.getZ());
            } else {
                Vec3 back = Vec3.directionFromRotation(0, c.getYRot()).multiply(-0.8D, 0, -0.8D);
                dg.teleportTo(c.getX() + back.x, c.getY(), c.getZ() + back.z);
            }
            dg.setDeltaMovement(Vec3.ZERO);
            BlockPos home = HOME.get(c.getUUID());
            BlockPos post = home != null ? home : CommandTargeting.postOf(c);
            boolean atHome = post == null || c.position().distanceToSqr(Vec3.atBottomCenterOf(post)) <= 4.0D;
            if (!atHome && tick % 10 == 0 && c.getNavigation().isDone()
                    && !c.blockPosition().equals(post)) {
                MountDriver.moveTo(c, post, CARRY_SPEED); // F288: re-route only
                pathCheck(c, null); // F622
            }
            if (atHome) releaseScreen(c.getUUID(), byId); // F288: carry over, the screen goes back
            else screen(tick, c, blue, red);
        }
    }

    /** F622: after a move order to a carrier - no path, or a path that cannot reach its end. F625: which of the two,
     *  and (towards a downed guard {@code dg}) whether the path ends more than 1 block above it. */
    private static void pathCheck(Guard c, Guard dg) {
        net.minecraft.world.level.pathfinder.Path p = c.getNavigation().getPath();
        if (p == null || !p.canReach()) SimExtras.count("carrierNoPath");
        if (p == null) SimExtras.count("carrierNullPath");
        else if (!p.canReach()) SimExtras.count("carrierPartial");
        if (p != null && dg != null) {
            net.minecraft.world.level.pathfinder.Node end = p.getEndNode();
            if (end != null && end.y > dg.blockPosition().getY() + 1) SimExtras.count("carryTargetLifted");
        }
    }

    /** F625 (carry:v3): the WALKABLE cell nearest the carrier among the downed guard's cell and its neighbours
     *  (same y, y-1, y+1), as Guard#canTeleportTo tests it; the downed guard's own block if none is. */
    private static BlockPos approach(Guard c, Guard dg) {
        BlockPos base = dg.blockPosition();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos cell = base.offset(dx, dy, dz);
                    if (net.minecraft.world.level.pathfinder.WalkNodeEvaluator.getPathTypeStatic(c, cell)
                            != net.minecraft.world.level.pathfinder.PathType.WALKABLE) continue;
                    double d = c.distanceToSqr(Vec3.atBottomCenterOf(cell));
                    if (d < bestD) {
                        bestD = d;
                        best = cell;
                    }
                }
            }
        }
        if (best == null) return base;
        if (!best.equals(base)) SimExtras.count("carryTargetMoved");
        return best;
    }

    /** F622: every 10 ticks with a carrier picked - is the refuge door open (proof); under carry:v2 open it. */
    private static void refugeDoor(net.minecraft.world.level.Level level) {
        BlockPos door = net.hfstack.rallyguard.debug.SimRunner.refugeDoor();
        if (door == null) return;
        SimExtras.count("carryDoorChecks");
        net.minecraft.world.level.block.state.BlockState st = level.getBlockState(door);
        if (st.getBlock() instanceof net.minecraft.world.level.block.DoorBlock block) {
            boolean open = st.getValue(net.minecraft.world.level.block.DoorBlock.OPEN);
            if (!open && carryV2) {
                block.setOpen(null, level, st, door, true);
                SimExtras.count("carryDoorOpened");
                open = true;
            }
            if (open) SimExtras.count("carryDoorOpen");
        } else if (st.isAir()) {
            SimExtras.count("carryDoorOpen"); // stand:gap: a doorway with no door
        }
    }

    /** F288: a carrier leaves its task - back to its post, and its screen too. */
    /** F657: a live red unit within {@code carryCalm} blocks of {@code e}. */
    private static boolean redNear(LivingEntity e, List<LivingEntity> red) {
        double r2 = (double) carryCalm * carryCalm;
        for (LivingEntity r : red) {
            if (r != null && r.isAlive() && r.distanceToSqr(e) <= r2) return true;
        }
        return false;
    }

    private static void release(UUID carrier, Map<UUID, Guard> byId) {
        GIVEN.remove(carrier); // F622
        releaseScreen(carrier, byId);
        goHome(carrier, byId);
    }

    private static void releaseScreen(UUID carrier, Map<UUID, Guard> byId) {
        UUID sc = SCREEN_OF.remove(carrier);
        if (sc != null) goHome(sc, byId);
    }

    private static void goHome(UUID id, Map<UUID, Guard> byId) {
        SCREEN_SPOT.remove(id);
        SCREEN_TICK.remove(id);
        if (!HOME.containsKey(id)) return;
        BlockPos home = HOME.remove(id);
        Guard g = byId.get(id);
        if (home != null && g != null && g.isAlive() && !isDowned(g)) GuardModes.postAndMove(g, Vec3.atBottomCenterOf(home), SPEED);
    }

    /** The nearest other healthy shield guard stands 2 blocks from the carrier, towards the nearest red unit. */
    private static void screen(int tick, Guard carrier, List<Guard> blue, List<LivingEntity> red) {
        LivingEntity foe = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity r : red) {
            if (!r.isAlive()) continue;
            double ds = r.distanceToSqr(carrier);
            if (ds < best) {
                best = ds;
                foe = r;
            }
        }
        if (foe == null) return;
        Map<UUID, Guard> byId = new HashMap<>();
        for (Guard g : blue) byId.put(g.getUUID(), g);
        Guard sc = byId.get(SCREEN_OF.get(carrier.getUUID())); // F288: the screen sticks while it can
        if (sc != null && (!healthy(sc) || !shield(sc) || CARRIER_OF.containsValue(sc.getUUID()))) {
            releaseScreen(carrier.getUUID(), byId);
            sc = null;
        }
        if (sc == null) {
            best = Double.MAX_VALUE;
            for (Guard g : blue) {
                if (g == carrier || !healthy(g) || !shield(g) || CARRIER_OF.containsValue(g.getUUID())
                        || SCREEN_OF.containsValue(g.getUUID())) continue;
                double ds = g.distanceToSqr(carrier);
                if (ds < best) {
                    best = ds;
                    sc = g;
                }
            }
            if (sc == null) return;
            SCREEN_OF.put(carrier.getUUID(), sc.getUUID());
            if (!HOME.containsKey(sc.getUUID())) HOME.put(sc.getUUID(), CommandTargeting.postOf(sc));
        }
        BUSY.add(sc.getUUID());
        Vec3 dir = foe.position().subtract(carrier.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() < 1.0E-4) return;
        Vec3 spot = carrier.position().add(dir.normalize().scale(2.0D));
        Vec3 last = SCREEN_SPOT.get(sc.getUUID());
        Integer movedAt = SCREEN_TICK.get(sc.getUUID());
        // F288: move the screen's POST (at most every 10 ticks, and only when the spot moved more than 1.5 blocks)
        if ((last == null || last.distanceToSqr(spot) > 2.25D) && (movedAt == null || tick - movedAt >= 10)) {
            GuardModes.postAndMove(sc, spot, SPEED);
            SCREEN_SPOT.put(sc.getUUID(), spot);
            SCREEN_TICK.put(sc.getUUID(), tick);
            SimExtras.count("screenMoves");
        }
    }

    private static void wound(List<Guard> blue) {
        if (woundK <= 0) return;
        List<Guard> order = new ArrayList<>();
        // F628: wound:K:P:melee puts the guards WITHOUT a projectile weapon first (the front rank); without it, bows first.
        for (Guard g : blue) if ((g.getMainHandItem().getItem() instanceof ProjectileWeaponItem) != woundMeleeFirst) order.add(g);
        for (Guard g : blue) if (!order.contains(g)) order.add(g);
        int melee = 0;
        for (int i = 0; i < Math.min(woundK, order.size()); i++) {
            Guard g = order.get(i);
            g.setHealth(Math.max(1.0F, g.getMaxHealth() * woundPct / 100.0F));
            WOUNDED.add(g.getUUID());
            if (!(g.getMainHandItem().getItem() instanceof ProjectileWeaponItem)) melee++;
        }
        SimExtras.put("woundK", WOUNDED.size());
        SimExtras.put("woundMelee", melee);
    }

    /** At the end of a run with a refuge: the F234 extras. {@code all} = every blue unit of the run (dead included). */
    public static void end(List<LivingEntity> all, Predicate<LivingEntity> inRefuge) {
        if (!active()) return;
        if (downed) { // F272: the ones still downed at the end are alive (dead ones left DOWNED in tick)
            long life = lifeTicks;
            int saved = 0;
            for (LivingEntity e : all) {
                Integer fell = DOWNED.get(e.getUUID());
                if (fell == null || !e.isAlive()) continue;
                saved++;
                life += Math.max(0, lastTick - fell);
            }
            SimExtras.put("downedLifeTicks", life);
            SimExtras.put("downedSaved", saved);
            int back = 0; // F288: rescued = alive inside the refuge
            for (LivingEntity e : all) if (DOWNED.containsKey(e.getUUID()) && e.isAlive() && inRefuge.test(e)) back++;
            SimExtras.put("downedBack", back);
        }
        int woundIn = 0, woundAlive = 0, others = 0, allIn = 0;
        for (LivingEntity e : all) {
            boolean alive = e.isAlive();
            boolean in = alive && inRefuge.test(e);
            if (in) allIn++;
            if (WOUNDED.contains(e.getUUID())) {
                if (alive) woundAlive++;
                if (in) woundIn++;
            } else if (alive) others++;
        }
        SimExtras.put("woundBack", !WOUNDED.isEmpty() && woundIn == WOUNDED.size() ? 1 : 0);
        SimExtras.put("woundAlive", woundAlive);
        SimExtras.put("othersAlive", others);
        SimExtras.put("allBack", !all.isEmpty() && allIn == all.size() ? 1 : 0);
        SimExtras.put("woundInT", woundInTick < 0 ? -1 : Math.round(woundInTick / 2.0D) / 10.0D);
    }
}
