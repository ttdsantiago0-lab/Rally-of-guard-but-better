package net.hfstack.rallyguard.debug.sim;

import net.hfstack.rallyguard.order.CommandTargeting;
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
 *   <li>{@code wound:K:P} - the first K blue guards (bows / crossbows first) start the fight at P % health;</li>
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
 */
public final class SimDowned {
    private SimDowned() {
    }

    public static int woundK = 0;
    public static int woundPct = 100;
    public static boolean downed = false;
    public static boolean carry = false;
    public static boolean ignored = false; // F272: downed:ignored

    private static final double SPEED = 1.25D;
    private static final double CARRY_SPEED = SPEED * 0.6D;

    private static final Set<UUID> WOUNDED = new HashSet<>();
    private static final Map<UUID, Integer> DOWNED = new HashMap<>(); // downed guard -> tick it fell
    private static final Map<UUID, UUID> CARRIER_OF = new HashMap<>(); // downed -> carrier (walking to it or carrying)
    private static final Set<UUID> CARRYING = new HashSet<>(); // downed guards being carried
    private static final Set<UUID> BUSY = new HashSet<>(); // carriers and screens this tick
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
        woundDone = false;
        woundInTick = -1;
        lastTick = 0;
        lifeTicks = 0;
        woundK = 0;
        woundPct = 100;
        String w = s.tag("wound");
        if (!w.isEmpty()) {
            try {
                String[] p = w.split(":");
                woundK = Math.max(0, Integer.parseInt(p[0]));
                woundPct = p.length > 1 ? Math.max(1, Math.min(100, Integer.parseInt(p[1]))) : 25;
            } catch (NumberFormatException ignored) {
                woundK = 0;
            }
        }
        downed = s.tags().contains("downed");
        carry = downed && s.tags().contains("carry");
        ignored = downed && s.tags().contains("downed:ignored");
        if (downed) {
            SimExtras.put("downedAt", -1);
            SimExtras.put("carryStart", -1);
            SimExtras.put("downedLifeTicks", 0);
            SimExtras.put("downedSaved", 0);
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

    private static boolean shield(Guard g) {
        return g.getOffhandItem().canPerformAction(ItemAbilities.SHIELD_BLOCK);
    }

    private static boolean healthy(Guard g) {
        return g.isAlive() && !isDowned(g) && g.getHealth() >= 0.5F * g.getMaxHealth();
    }

    /** LivingDamageEvent.Pre on a blue guard (SimRunner, sim only). */
    public static void pre(LivingDamageEvent.Pre event, Guard guard, int tick) {
        if (!downed) return;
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
        for (UUID d : new ArrayList<>(DOWNED.keySet())) {
            Guard dg = byId.get(d);
            if (dg == null || !dg.isAlive()) { // dead (guardsOf lists only the living)
                lifeTicks += Math.max(0, tick - DOWNED.get(d)); // F272
                DOWNED.remove(d);
                CARRIER_OF.remove(d);
                CARRYING.remove(d);
                continue;
            }
            dg.getNavigation().stop();
            if (!carry) continue;
            Guard c = byId.get(CARRIER_OF.get(d));
            if (c == null || !healthy(c) || !shield(c)) { // pick (or replace) a carrier: nearest healthy free shield
                CARRYING.remove(d);
                CARRIER_OF.remove(d);
                c = null;
                double best = Double.MAX_VALUE;
                for (Guard g : blue) {
                    if (!healthy(g) || !shield(g) || CARRIER_OF.containsValue(g.getUUID())) continue;
                    double ds = g.distanceToSqr(dg);
                    if (ds < best) {
                        best = ds;
                        c = g;
                    }
                }
                if (c == null) continue;
                CARRIER_OF.put(d, c.getUUID());
            }
            BUSY.add(c.getUUID());
            if (c.getTarget() != null) c.setTarget(null); // the carrier does not fight (null always passes the gate)
            if (!CARRYING.contains(d)) {
                if (c.distanceToSqr(dg) <= 4.0D) {
                    CARRYING.add(d);
                    SimExtras.count("carryCount");
                    if (SimExtras.get("carryStart") < 0) SimExtras.put("carryStart", tick);
                } else {
                    if (tick % 10 == 0 || c.getNavigation().isDone()) MountDriver.moveTo(c, dg.blockPosition(), SPEED);
                    continue;
                }
            }
            // carrying: the downed guard travels just behind the carrier; the carrier walks to its post slowly
            Vec3 back = Vec3.directionFromRotation(0, c.getYRot()).multiply(-0.8D, 0, -0.8D);
            dg.teleportTo(c.getX() + back.x, c.getY(), c.getZ() + back.z);
            dg.setDeltaMovement(Vec3.ZERO);
            BlockPos post = CommandTargeting.postOf(c);
            if (post != null && c.position().distanceToSqr(Vec3.atBottomCenterOf(post)) > 4.0D
                    && (tick % 10 == 0 || c.getNavigation().isDone())) MountDriver.moveTo(c, post, CARRY_SPEED);
            screen(tick, c, blue, red);
        }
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
        Guard sc = null;
        best = Double.MAX_VALUE;
        for (Guard g : blue) {
            if (g == carrier || !healthy(g) || !shield(g) || CARRIER_OF.containsValue(g.getUUID())) continue;
            double ds = g.distanceToSqr(carrier);
            if (ds < best) {
                best = ds;
                sc = g;
            }
        }
        if (sc == null) return;
        BUSY.add(sc.getUUID());
        Vec3 dir = foe.position().subtract(carrier.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() < 1.0E-4) return;
        Vec3 spot = carrier.position().add(dir.normalize().scale(2.0D));
        if (sc.position().distanceToSqr(spot) > 2.25D && (tick % 10 == 0 || sc.getNavigation().isDone())) {
            sc.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED);
            SimExtras.count("screenMoves");
        }
    }

    private static void wound(List<Guard> blue) {
        if (woundK <= 0) return;
        List<Guard> order = new ArrayList<>();
        for (Guard g : blue) if (g.getMainHandItem().getItem() instanceof ProjectileWeaponItem) order.add(g);
        for (Guard g : blue) if (!order.contains(g)) order.add(g);
        for (int i = 0; i < Math.min(woundK, order.size()); i++) {
            Guard g = order.get(i);
            g.setHealth(Math.max(1.0F, g.getMaxHealth() * woundPct / 100.0F));
            WOUNDED.add(g.getUUID());
        }
        SimExtras.put("woundK", WOUNDED.size());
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
