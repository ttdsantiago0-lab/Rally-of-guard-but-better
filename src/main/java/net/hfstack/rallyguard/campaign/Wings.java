package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.power.Sides;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2027-01-01 (David, "monturas hasta hipogrifos"; D-0015 and D-0019): guards who fly. Ice and Fire lets only a player steer a
 * hippogryph or an amphithere, so here the guard's wishes do: to its commander when they are far or in the air, to its post,
 * or at its enemy. Who shoots circles out of reach and shoots down; who carries a blade dives, strikes as it goes by and
 * climbs again. On the ground, with nothing to do, it lands. If the mount dies up there, there is the parachute.
 */
public final class Wings {
    private static final Set<String> KINDS = Set.of("iceandfire:hippogryph", "iceandfire:amphithere");
    private static final double HIGH = 9.0D, ROUND = 11.0D;

    private static final class Flight {
        Vec3 to = null;
        boolean aloft;
        int dive, rest;
        double angle;
        double speed = 0.5D;
    }

    private static final Map<Mob, Flight> FLIGHTS = new WeakHashMap<>();
    private static final Map<Class<?>, Method[]> SETTERS = new HashMap<>();
    static int dives;

    public static boolean is(@Nullable Entity e) {
        return e instanceof Mob && RallyConfig.on(RallyConfig.WINGS) && KINDS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
    }

    /** Somebody else's tamed one, or a wild one, isn't for taking. */
    public static boolean mayRide(@Nullable UUID commander, Entity e) {
        return !is(e) || e instanceof TamableAnimal t && t.isTame() && t.getOwnerUUID() != null && t.getOwnerUUID().equals(commander);
    }

    public static boolean flying(Guard g) {
        return is(g.getVehicle()) && FLIGHTS.containsKey((Mob) g.getVehicle()) && FLIGHTS.get((Mob) g.getVehicle()).aloft;
    }

    private static void fly(Mob m, boolean up) {
        Method[] s = SETTERS.computeIfAbsent(m.getClass(), c -> {
            Method[] out = new Method[2];
            try {
                out[0] = c.getMethod("setFlying", boolean.class);
                out[1] = c.getMethod("setHovering", boolean.class);
            } catch (ReflectiveOperationException ignored) {
                // one of them may not exist
            }
            return out;
        });
        try {
            if (s[0] != null) s[0].invoke(m, up);
            if (s[1] != null && !up) s[1].invoke(m, false);
        } catch (ReflectiveOperationException ignored) {
            // it stays as it is
        }
    }

    // ==== What it wants, twice a second; the flight itself, every tick ====

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !RallyConfig.on(RallyConfig.WINGS)) return;
        long now = level.getGameTime();
        if (now % 10 == 2) for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) if (is(g.getVehicle()) && g.isAlive()) think(level, g, (Mob) g.getVehicle(), FLIGHTS.computeIfAbsent((Mob) g.getVehicle(), k -> new Flight()));
        if (!FLIGHTS.isEmpty()) for (Mob m : List.copyOf(FLIGHTS.keySet())) {
            if (m.level() != level) continue;
            if (!m.isAlive() || !(m.getFirstPassenger() instanceof Guard g)) {
                FLIGHTS.remove(m);
                if (m.isAlive()) fly(m, false);
                continue;
            }
            steer(level, g, m, FLIGHTS.get(m));
        }
    }

    private static double floor(ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        return level.isLoaded(p) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) : at.y;
    }

    private static void think(ServerLevel level, Guard g, Mob m, Flight f) {
        m.setTarget(null);
        if (m instanceof TamableAnimal t && t.isOrderedToSit()) t.setOrderedToSit(false);
        LivingEntity foe = g.getTarget();
        UUID owner = GuardOwnership.getOwner(g);
        double ground = floor(level, m.position());
        boolean shoots = GuardPack.ammoFor(g.getMainHandItem()) != null && !GuardPack.isOutOfAmmo(g);
        if (foe != null && foe.isAlive() && foe.distanceToSqr(m) < 96.0D * 96.0D) {
            f.aloft = true;
            f.angle += 0.38D;
            double base = Math.max(foe.getY(), Math.min(floor(level, foe.position()), foe.getY() + 6.0D));
            if (!shoots && f.dive == 0 && --f.rest <= 0 && m.distanceTo(foe) < 30.0D && m.hasLineOfSight(foe)) f.dive = 40; // down it goes
            f.to = new Vec3(foe.getX() + Math.cos(f.angle) * ROUND, base + HIGH + (shoots ? 1.0D : 0.0D), foe.getZ() + Math.sin(f.angle) * ROUND);
            f.speed = 0.62D;
            return;
        }
        f.dive = 0;
        f.speed = 0.6D;
        LivingEntity boss = g.isFollowing() ? g.getOwner() : null;
        if (boss != null && boss.level() == level) {
            double off = (g.getUUID().hashCode() & 7) - 3.5D;
            Vec3 side = Vec3.directionFromRotation(0.0F, boss.getYRot() + 90.0F).scale(off * 1.3D), back = Vec3.directionFromRotation(0.0F, boss.getYRot()).scale(-4.0D);
            boolean high = boss.getY() - floor(level, boss.position()) > 4.0D || boss.isFallFlying();
            double far = m.distanceTo(boss);
            if (high || far > 14.0D || f.aloft && far > 7.0D) {
                f.aloft = true;
                f.to = boss.position().add(side).add(back).add(0.0D, high ? 1.5D : Math.max(5.0D, 0.0D), 0.0D);
                f.speed = Mth.clamp(far * 0.05D, 0.5D, 1.5D);
                if (far > 110.0D) m.teleportTo(boss.getX() + side.x, boss.getY() + 6.0D, boss.getZ() + side.z);
            } else land(level, m, f, ground);
            return;
        }
        BlockPos post = g.isPatrolling() ? g.getPatrolPos() : null;
        if (post != null && Kit.flat(m.position(), Vec3.atBottomCenterOf(post)) > 5.0D) {
            f.aloft = true;
            Vec3 at = Vec3.atBottomCenterOf(post);
            double d = Kit.flat(m.position(), at);
            f.to = new Vec3(at.x, d < 12.0D ? post.getY() + 2.0D : Math.max(post.getY(), ground) + 12.0D, at.z);
            f.speed = d < 12.0D ? 0.4D : 0.8D;
        } else if (post != null && m.getY() - post.getY() > 1.5D && post.getY() > ground - 2.0D) land(level, m, f, post.getY());
        else land(level, m, f, ground);
    }

    private static void land(ServerLevel level, Mob m, Flight f, double ground) {
        if (!f.aloft) return;
        if (m.onGround() || m.getY() - ground < 1.3D) {
            f.aloft = false;
            f.to = null;
            fly(m, false);
            return;
        }
        f.to = new Vec3(m.getX(), ground - 0.5D, m.getZ());
        f.speed = 0.35D;
    }

    private static void steer(ServerLevel level, Guard g, Mob m, Flight f) {
        if (!f.aloft || f.to == null) return;
        LivingEntity foe = g.getTarget();
        Vec3 to = f.to;
        double speed = f.speed;
        if (f.dive > 0 && foe != null && foe.isAlive()) {
            f.dive--;
            to = foe.position().add(0.0D, foe.getBbHeight() * 0.5D, 0.0D);
            speed = 0.95D;
            if (m.getBoundingBox().inflate(1.4D).intersects(foe.getBoundingBox())) {
                hit(level, g, m, foe);
                f.dive = 0;
                f.rest = Math.max(4, 9 - Veterancy.rank(g));
            } else if (f.dive == 0) f.rest = 4;
        }
        Vec3 way = to.subtract(m.position());
        double d = way.length();
        Vec3 want = d < 0.01D ? Vec3.ZERO : way.scale(Math.min(speed, d * 0.25D) / d);
        if (m.horizontalCollision && f.dive == 0) want = new Vec3(want.x * 0.3D, 0.5D, want.z * 0.3D); // over it
        Vec3 v = m.getDeltaMovement().lerp(want, f.dive > 0 ? 0.45D : 0.22D);
        fly(m, true);
        m.setNoGravity(false);
        m.setDeltaMovement(v.x, v.y, v.z);
        m.hasImpulse = true;
        m.fallDistance = 0.0F;
        g.fallDistance = 0.0F;
        if (v.horizontalDistanceSqr() > 0.003D) {
            float yaw = (float) Math.toDegrees(Math.atan2(-v.x, v.z));
            m.setYRot(m.getYRot() + Mth.clamp(Mth.wrapDegrees(yaw - m.getYRot()), -9.0F, 9.0F));
            m.yBodyRot = m.yHeadRot = m.getYRot();
        }
        m.getNavigation().stop();
    }

    private static void hit(ServerLevel level, Guard g, Mob m, LivingEntity foe) {
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null || !Sides.foe(level, owner, foe)) return;
        float blade = (float) Math.max(3.0D, g.getAttributeValue(Attributes.ATTACK_DAMAGE)), claws = m.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 4.0F : (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE);
        foe.invulnerableTime = 0;
        foe.hurt(level.damageSources().mobAttack(g), blade * 1.4F + claws);
        Vec3 v = m.getDeltaMovement();
        foe.knockback(1.3D, -v.x, -v.z);
        m.setDeltaMovement(v.x, 0.45D, v.z);
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        level.sendParticles(ParticleTypes.CLOUD, foe.getX(), foe.getY(0.5D), foe.getZ(), 10, 0.5D, 0.3D, 0.5D, 0.05D);
        level.playSound(null, m.blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.NEUTRAL, 1.5F, 0.8F);
        dives++;
    }
}
