package net.hfstack.rallyguard.order;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.hfstack.rallyguard.compat.ScorchedGunsCompat;
import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Phase 3F: lets a guard actually RIDE its mount into battle (approved design,
 * docs/INVESTIGACION_CBC_MONTURAS.md section 2) - horses first.
 * <p>
 * Why this is needed: a vanilla horse only lets a {@code Player} control it
 * ({@code AbstractHorse#getControllingPassenger}), so a guard in the saddle is just a
 * passenger and the horse keeps wandering on its own AI; Guard Villagers' movement goals
 * steer the GUARD's navigation, which does nothing while it is carried. Until now Rally
 * simply dismounted any guard that had to go somewhere.
 * <p>
 * The driver doesn't write any movement AI: it reads what the guard wants - fight its
 * target, hold its post, follow its commander - and hands that destination to the
 * MOUNT's own navigation ({@link #drive}), refreshed every half second by
 * {@code GuardMountDisciplineHandler}. Guard Villagers already fights from the saddle
 * ({@code GuardMeleeGoal#mobHitBox} widens the reach by the vehicle's box; bows and
 * crossbows just work), so combat needs nothing else. Any {@link PathfinderMob} not
 * steered by a player counts as drivable (horses, donkeys, mules, llamas, and most
 * modded ground mounts); boats, minecarts and the like are not, and still dismount.
 * Flying mounts (Ice and Fire's hippogryph) are a later, separate step.
 */
public final class MountDriver {
    private MountDriver() {
    }

    /** Navigation speed modifiers for the mount (multiplied by its own speed stat). */
    public static final double CHARGE_SPEED = 2.0D;
    public static final double MARCH_SPEED = 1.6D;
    public static final double FOLLOW_SPEED = 1.8D;
    /** E1-D: "con G, el guardia montado va lo más rápido posible" - full gallop until
     *  {@link #GALLOP_UNTIL} blocks from the destination, then a march to settle. */
    public static final double GALLOP_SPEED = 3.0D;
    private static final double GALLOP_UNTIL = 3.0D;
    private static final double GALLOP_DISTANCE = 14.0D;

    private static final double ARRIVE_DISTANCE = 1.5D;
    private static final double RANGED_STANDOFF = 12.0D;
    private static final double FOLLOW_START = 7.0D;
    private static final double FOLLOW_STOP = 4.0D;
    private static final double FOLLOW_TELEPORT = 48.0D;

    /** E1-D: ground mounts guards ride, by entity type tag (datapacks can add modded
     *  mounts; default list in {@code data/rallyguard/tags/entity_type/guard_mounts.json}:
     *  horse, mule, donkey, llamas, camel, saddled pig, strider). */
    public static final TagKey<EntityType<?>> GUARD_MOUNTS =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("rallyguard", "guard_mounts"));

    /** True for a vehicle Rally can steer for a guard: a pathfinding mob no player is
     *  controlling, that isn't a guard, and is in {@link #GUARD_MOUNTS} - or, unless the
     *  config limits mounts to the tag ({@code systems.mountsFromTagOnly}), any other
     *  non-hostile pathfinding mob (keeps datapack mounts like Candicorn working). A pig
     *  must be saddled. Flying mounts are not handled (on hold). */
    public static boolean isDrivable(@Nullable Entity vehicle) {
        if (!(vehicle instanceof PathfinderMob mob) || mob instanceof Guard
                || mob.getControllingPassenger() instanceof Player || net.hfstack.rallyguard.friends.TandemSaddle.saddled(mob)) return false; // on a saddled dragon a guard is a passenger
        if (mob instanceof Pig pig && !pig.isSaddled()) return false;
        if (mob.getType().is(GUARD_MOUNTS)) return true;
        return !RallyConfig.get(RallyConfig.MOUNTS_FROM_TAG_ONLY::get, Boolean.FALSE) && !(mob instanceof Enemy);
    }

    /** The guard's drivable mount, or null if it's on foot (or on something else). */
    @Nullable
    public static PathfinderMob mountOf(Guard guard) {
        Entity vehicle = guard.getVehicle();
        return isDrivable(vehicle) ? (PathfinderMob) vehicle : null;
    }

    /** Dismounts only from vehicles the driver can't steer (boat, minecart...) - and not from one it was told to board
     *  ({@code friends/Boarding}): that one it leaves only when told to get off. */
    public static void dismountIfUndrivable(Guard guard) {
        if (net.hfstack.rallyguard.friends.Boarding.aboard(guard)) return;
        if (guard.isPassenger() && mountOf(guard) == null) {
            guard.stopRiding();
        }
    }

    /** Teleports the guard - WITH its mount if it has a drivable one (the rider comes
     *  along), otherwise dismounting first as every order did before (a vehicle re-drives
     *  its passenger's position every tick, so moving only the rider doesn't stick). */
    public static void relocate(Guard guard, double x, double y, double z) {
        PathfinderMob mount = mountOf(guard);
        if (mount != null) {
            mount.teleportTo(x, y, z);
            mount.getNavigation().stop();
            return;
        }
        if (guard.isPassenger()) {
            guard.stopRiding();
        }
        guard.moveTo(x, y, z, guard.getYRot(), guard.getXRot());
    }

    /** Starts the guard (or its mount) walking to {@code pos} right away. */
    public static void moveTo(Guard guard, BlockPos pos, double footSpeed) {
        PathfinderMob mount = mountOf(guard);
        if (mount != null) {
            double dx = mount.getX() - (pos.getX() + 0.5D), dz = mount.getZ() - (pos.getZ() + 0.5D);
            boolean far = dx * dx + dz * dz > GALLOP_UNTIL * GALLOP_UNTIL;
            mount.getNavigation().moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, cap(mount, far ? GALLOP_SPEED : MARCH_SPEED));
        } else if (!net.hfstack.rallyguard.friends.Boarding.aboard(guard)) {
            guard.getNavigation().moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, footSpeed);
        }
    }

    /**
     * One steering update, in priority order: fight the guard's target (ranged riders
     * keep a stand-off distance and let the horse stand still so they can shoot); else
     * go to / stay on the guard's post; else keep up with the commander if following
     * (teleporting horse and rider when left far behind, like Guard Villagers does for
     * guards on foot); else leave the mount alone.
     */
    public static void drive(ServerLevel level, Guard guard, PathfinderMob mount) {
        // F15b (simulation only, tag relayNoCharge): a relay rider in the flee lets go of its target and rides to its post.
        if (guard.getTarget() != null && net.hfstack.rallyguard.debug.sim.SimExtras.relayRiderFleeing(guard)) {
            guard.setTarget(null);
            net.hfstack.rallyguard.debug.sim.SimExtras.count("relayDropTarget");
        }
        LivingEntity target = guard.getTarget();
        if (target != null && target.isAlive()) {
            boolean ranged = guard.getMainHandItem().getItem() instanceof ProjectileWeaponItem
                    || ScorchedGunsCompat.isGun(guard.getMainHandItem());
            // Ronda 11 (2026-11-05): stopping a mounted archer at its own reach against shooters (as on foot) was
            // measured and REVERTED - vs skeletons the cavalry's wins fell from 77-87 % to 9-11 % (n = 30, two seed
            // sets): from 40 blocks on horseback they don't kill them. The 12-block stand-off stays.
            if (ranged && !riderMode().isEmpty() && riderSim(level, guard, mount, target)) return;
            if (!ranged && simMelee.equals("hitrun") && hitAndRun(level, guard, mount, target)) return;
            if (ranged && mount.distanceToSqr(target) < RANGED_STANDOFF * RANGED_STANDOFF) {
                mount.getNavigation().stop();
            } else {
                repath(level, mount, target, CHARGE_SPEED);
            }
            return;
        }

        BlockPos post = CommandTargeting.postOf(guard);
        if (post != null) {
            Vec3 spot = Vec3.atBottomCenterOf(post);
            double dx = mount.getX() - spot.x;
            double dz = mount.getZ() - spot.z;
            if (dx * dx + dz * dz > ARRIVE_DISTANCE * ARRIVE_DISTANCE) {
                double far = dx * dx + dz * dz;
                repath(level, mount, null, spot.x, spot.y, spot.z,
                        far > GALLOP_UNTIL * GALLOP_UNTIL ? GALLOP_SPEED : MARCH_SPEED);
            } else {
                mount.getNavigation().stop();
            }
            return;
        }

        if (guard.isFollowing()) {
            UUID ownerId = guard.getOwnerId();
            Player owner = ownerId == null ? null : level.getPlayerByUUID(ownerId);
            if (owner == null) return;
            double d2 = mount.distanceToSqr(owner);
            if (d2 > FOLLOW_TELEPORT * FOLLOW_TELEPORT && owner.onGround()) {
                double ox = (level.getRandom().nextDouble() - 0.5D) * 6.0D;
                double oz = (level.getRandom().nextDouble() - 0.5D) * 6.0D;
                relocate(guard, owner.getX() + ox, owner.getY(), owner.getZ() + oz);
            } else if (d2 > FOLLOW_START * FOLLOW_START) {
                // Phase 3H.1 (user: the horse "no corre" when called): gallop while far
                // behind, settle to a trot once close.
                repath(level, mount, owner, d2 > GALLOP_DISTANCE * GALLOP_DISTANCE ? GALLOP_SPEED : FOLLOW_SPEED);
            } else if (d2 < FOLLOW_STOP * FOLLOW_STOP) {
                mount.getNavigation().stop();
            }
        }
    }

    // ==== F2 (2026-11-11, cola de Fable): cavalry diagnosis arms, simulation only ====
    /** Simulation tag {@code rider:standoff} (arm e: hold 48-56 from the target, still, long shots), {@code rider:kite}
     *  (gunner: 48-56; melee enemy closer than 14: gallop out to 24; otherwise the 12-block rule) or {@code rider:off} (the
     *  old 12-block stop). "" = the game's rule: kite since 2026-11-11 (config {@code riderKite}; round 49). */
    public static String simRider = "";

    public static String riderMode() {
        if (!simRider.isEmpty()) return simRider.equals("off") ? "" : simRider;
        return RallyConfig.on(RallyConfig.RIDER_KITE) ? "kite" : "";
    }

    private static boolean riderSim(ServerLevel level, Guard guard, PathfinderMob mount, LivingEntity target) {
        double d = mount.distanceTo(target);
        boolean gunner = net.hfstack.rallyguard.combat.FieldManual.gunner(target);
        double near, far;
        String mode = riderMode();
        if (mode.equals("ring") || mode.equals("ringStop")) return riderRing(level, guard, mount, target, d, gunner);
        if (mode.equals("standoff") || gunner) {
            near = 48.0D;
            far = 56.0D;
        } else if (mode.equals("kite") && !(target instanceof net.minecraft.world.entity.monster.RangedAttackMob)) {
            near = 14.0D;
            far = 24.0D;
        } else {
            return false;
        }
        if (d >= near && d <= far + 8.0D) {
            mount.getNavigation().stop();
            return true;
        }
        if (d > far + 8.0D) return false; // too far: the normal rule rides in
        Vec3 away = mount.position().subtract(target.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
        Vec3 spot = mount.position().add(away.scale(far - d));
        repath(level, mount, null, spot.x, spot.y, spot.z, GALLOP_SPEED);
        net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:riderOut");
        return true;
    }

    /** F489 (2026-12-15), simulation tag {@code rider:ring}: harassment ring (David's indication 24, the Cantabrian
     *  circle). Same bands as {@code kite} against melee (14-24) and gunners (48-56), plus 24-32 against other shooters
     *  (kite leaves those to the 12-block rule). A Guard Villagers guard without a bow/crossbow/gun in hand counts as
     *  melee here (GV's Guard implements RangedAttackMob). Inside the band, instead of stopping, the rider gallops to
     *  the point at the band's middle radius rotated 25 degrees counterclockwise (every rider the same way) around the target; below
     *  the band it rides out like kite; beyond it the normal rule rides in. Off without the tag; no game default. */
    private static final double RING_STEP = Math.toRadians(25.0D);

    private static boolean riderRing(ServerLevel level, Guard guard, PathfinderMob mount, LivingEntity target,
                                     double d, boolean gunner) {
        double near, far;
        boolean shooter = target instanceof net.minecraft.world.entity.monster.RangedAttackMob;
        if (shooter && target instanceof Guard) {
            net.minecraft.world.item.ItemStack hand = target.getMainHandItem();
            shooter = hand.getItem() instanceof ProjectileWeaponItem || ScorchedGunsCompat.isGun(hand);
        }
        if (gunner) {
            near = 48.0D;
            far = 56.0D;
        } else if (!shooter) {
            near = 14.0D;
            far = 24.0D;
        } else {
            near = 24.0D;
            far = 32.0D;
        }
        // Fidelity: is the rider in its band (+-8)?
        net.hfstack.rallyguard.debug.SimProbe.count(guard,
                d >= near - 8.0D && d <= far + 8.0D ? "ring:in" : "ring:out");
        if (d > far + 8.0D) return false; // too far: the normal rule rides in
        if (d < near) {
            Vec3 away = mount.position().subtract(target.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
            Vec3 spot = mount.position().add(away.scale(far - d));
            repath(level, mount, null, spot.x, spot.y, spot.z, GALLOP_SPEED);
            net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:riderOut");
            return true;
        }
        if (riderMode().equals("ringStop") && ringStopPaused(level, guard, mount)) return true;
        double dx = mount.getX() - target.getX();
        double dz = mount.getZ() - target.getZ();
        // x east, z south: subtracting from atan2(dz, dx) turns counterclockwise on a north-up map.
        double angle = (dx * dx + dz * dz < 1.0E-4 ? 0.0D : Math.atan2(dz, dx)) - RING_STEP;
        double r = (near + far) / 2.0D;
        double x = target.getX() + Math.cos(angle) * r;
        double z = target.getZ() + Math.sin(angle) * r;
        repath(level, mount, null, x, mount.getY(), z, GALLOP_SPEED);
        net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:ringStep");
        return true;
    }

    /** F603 (2026-12-19), simulation tag {@code rider:ringStop}: the ring of F489 (David's indication 24, the Cantabrian
     *  circle) alternating STOP AND SHOOT with ONE TURNING STEP inside the band, per mount: a pause phase of
     *  {@value #RING_PAUSE_TICKS} ticks (navigation stopped), then a step phase of up to {@value #RING_MOVE_TICKS} ticks
     *  (the ring's +25 degree repath), and back to pause. Entering the band (or a stale entry: the rider was out of the
     *  band or the mount is gone) starts in pause. Below and beyond the band it behaves like {@code ring}. Off without the
     *  tag; no game default. Value: {phase end game time, 1 = step / 0 = pause}. */
    private static final long RING_PAUSE_TICKS = 40L;
    private static final long RING_MOVE_TICKS = 20L;
    /** An entry whose phase ended more than this long ago is stale (drive runs every 10 ticks per guard). */
    private static final long RING_STALE_TICKS = 40L;
    private static final java.util.Map<java.util.UUID, long[]> RING_PHASE = new java.util.HashMap<>();

    /** True = pause phase (navigation stopped); false = step phase (the caller repaths around the ring). */
    private static boolean ringStopPaused(ServerLevel level, Guard guard, PathfinderMob mount) {
        long now = level.getGameTime();
        if (RING_PHASE.size() > 256) RING_PHASE.values().removeIf(v -> now > v[0] + RING_STALE_TICKS);
        long[] ph = RING_PHASE.get(mount.getUUID());
        if (ph == null || now > ph[0] + RING_STALE_TICKS) {
            ph = new long[]{now + RING_PAUSE_TICKS, 0L};
            RING_PHASE.put(mount.getUUID(), ph);
        } else if (now >= ph[0]) {
            boolean wasStep = ph[1] == 1L;
            ph[0] = now + (wasStep ? RING_PAUSE_TICKS : RING_MOVE_TICKS);
            ph[1] = wasStep ? 0L : 1L;
        }
        if (ph[1] == 0L) {
            mount.getNavigation().stop();
            net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:ringPause");
            return true;
        }
        return false;
    }

    /** F2c (2026-11-12), simulation tag {@code melee:hitrun}: a rider with a melee weapon charges, strikes, rides out
     *  12 blocks for 1.5 s, and charges again (instead of staying in the crowd). "" = the game's charge. */
    public static String simMelee = "";
    private static final java.util.Map<java.util.UUID, Long> RIDE_OUT = new java.util.HashMap<>();

    private static boolean hitAndRun(ServerLevel level, Guard guard, PathfinderMob mount, LivingEntity target) {
        long now = level.getGameTime();
        Long until = RIDE_OUT.get(guard.getUUID());
        if (until != null && now < until) return true; // still riding out
        if (guard.getLastHurtMob() == target && guard.tickCount - guard.getLastHurtMobTimestamp() <= 10
                && (until == null || now - until > 20)) {
            Vec3 away = mount.position().subtract(target.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
            Vec3 spot = mount.position().add(away.scale(12.0D));
            mount.getNavigation().moveTo(spot.x, spot.y, spot.z, cap(mount, GALLOP_SPEED));
            if (RIDE_OUT.size() > 256) RIDE_OUT.values().removeIf(t -> t < now);
            RIDE_OUT.put(guard.getUUID(), now + 30L);
            net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:rideOut");
            return true;
        }
        return false;
    }

    // ==== Mount bond -> mount health (David 2026-11-13: "lo de la caballería está perfecto") ====
    private static final ResourceLocation BOND_HEALTH = ResourceLocation.fromNamespaceAndPath("rallyguard", "mount_bond_health");

    /**
     * The rider's mount bond (0..1, {@code Veterancy.mountBond}: time ridden plus the MOUNT path) gives its mount up to
     * {@code mountBondHealth} extra max health, refreshed twice a second while it rides; the health share is kept when the
     * bonus changes. Another rider (or none) brings it back to that rider's bond. Round 50: the horse only matters
     * against many gunners, where +50 % health with diamond armour closed 60 % of the gap to an immortal horse.
     */
    public static void applyBondHealth(Guard guard, PathfinderMob mount) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance hp =
                mount.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (hp == null) return;
        double want = RallyConfig.d(RallyConfig.MOUNT_BOND_HEALTH, 0.5D)
                * net.hfstack.rallyguard.veterancy.Veterancy.mountBond(guard);
        want = Math.round(want * 50.0D) / 50.0D; // steps of 2 %: no churn every half second
        net.minecraft.world.entity.ai.attributes.AttributeModifier cur = hp.getModifier(BOND_HEALTH);
        double have = cur == null ? 0.0D : cur.amount();
        if (Math.abs(have - want) < 1.0E-6) return;
        float share = mount.getHealth() / Math.max(1.0F, mount.getMaxHealth());
        hp.removeModifier(BOND_HEALTH);
        if (want > 0.0D) hp.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(BOND_HEALTH, want,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        mount.setHealth(Math.max(1.0F, share * mount.getMaxHealth()));
    }

    // ==== E2A B10: path budget (FEEDBACK_E1: single 35 ms "mounts" spike with 200 guards) ====

    /** Most NEW mount paths computed per server tick across all riders; the rest keep
     *  their current path and try again on their next drive (half a second later). */
    private static final int PATHS_PER_TICK = 6;
    /** A running path whose end is this close to the wanted spot is kept as is. */
    private static final double KEEP_PATH_WITHIN = 2.5D;

    /**
     * 2026-12-30: vanilla's {@code SitWhenOrderedToGoal} sits a tamed animal down whenever its owner isn't in the level
     * (offline, or in another dimension), order or no order - so a commander's cavalry froze under its riders as soon as he
     * left. While a guard rides it and nobody ordered it to sit, the goals that move the animal are held off, exactly as the
     * game does for a horse under a mob; the flags come back by themselves (Mob#updateControlFlags) once it gets off.
     */
    public static void keepStanding(Guard guard) {
        if (!(guard.getVehicle() instanceof net.minecraft.world.entity.TamableAnimal t) || !t.isTame() || t.isOrderedToSit()
                || t.getFirstPassenger() != guard || t.getOwner() != null) return;
        t.goalSelector.setControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE, false);
        t.goalSelector.setControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.JUMP, false);
        if (t.isInSittingPose()) t.setInSittingPose(false);
    }

    private static final java.util.Map<PathfinderMob, Long> FOREIGN_SINCE = new java.util.WeakHashMap<>();
    /** Citadel (Alex's Mobs, Alex's Caves) and Ice and Fire animals bring their own path finder, which refuses any speed over
     *  2.0 with an error in the log and doesn't move: at Rally's gallop (3.0) the elephant, gorilla, tusklin, tremorsaurus,
     *  atlatitan and hippogryph stood still (seen 2026-12-30 on a server with the real mods). */
    private static final double FOREIGN_MAX_SPEED = 1.9D;

    private static boolean foreign(PathfinderMob mount) {
        for (Class<?> c = mount.getNavigation().getClass(); c != null; c = c.getSuperclass()) {
            if (c.getSimpleName().startsWith("AdvancedPathNavigate")) return true;
        }
        return false;
    }

    private static double cap(PathfinderMob mount, double speed) {
        return foreign(mount) ? Math.min(speed, FOREIGN_MAX_SPEED) : speed;
    }

    private static long budgetTick = Long.MIN_VALUE;
    private static int budgetUsed;

    private static void repath(ServerLevel level, PathfinderMob mount, Entity target, double speed) {
        repath(level, mount, target, target.getX(), target.getY(), target.getZ(), speed);
    }

    /**
     * Sends the mount toward a spot (or an entity) without re-running A* every drive: an
     * unfinished path already ending near the spot only gets its speed refreshed, and new
     * paths are capped per tick ({@link #PATHS_PER_TICK}) so a whole cavalry squad
     * re-pathing on the same tick can't stack up into one lag spike.
     */
    private static void repath(ServerLevel level, PathfinderMob mount, Entity target,
                               double x, double y, double z, double wanted) {
        double speed = cap(mount, wanted);
        if (foreign(mount) && !mount.getNavigation().isDone()) {
            // That navigation never tells where it is going (getTargetPos is null): keep a path that is running for 2 s.
            Long since = FOREIGN_SINCE.get(mount);
            if (since != null && level.getGameTime() - since < 40L) return;
        }
        if (foreign(mount)) FOREIGN_SINCE.put(mount, level.getGameTime());
        BlockPos end = mount.getNavigation().isDone() ? null : mount.getNavigation().getTargetPos();
        if (end != null && end.distToCenterSqr(x, y, z) < KEEP_PATH_WITHIN * KEEP_PATH_WITHIN) {
            mount.getNavigation().setSpeedModifier(speed);
            return;
        }
        long now = level.getGameTime();
        if (now != budgetTick) {
            budgetTick = now;
            budgetUsed = 0;
        }
        if (budgetUsed >= PATHS_PER_TICK) return;
        budgetUsed++;
        if (target != null) {
            mount.getNavigation().moveTo(target, speed);
        } else {
            mount.getNavigation().moveTo(x, y, z, speed);
        }
    }
}
