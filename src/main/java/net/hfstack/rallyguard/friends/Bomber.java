package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.KamikazeOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-30 (friends' version): the bomber. The role is the item, like every Rally role: an owned guard with TNT in
 * the OFF hand ({@link KamikazeOrder#isArmed}: vanilla or any block extending {@code TntBlock}, so Lucky TNT too)
 * throws it at its current target {@link #MIN_RANGE}-{@link #MAX_RANGE} blocks away, with line of sight, a free arc and
 * nobody friendly within {@link #SAFETY} blocks of where it lands or of the end of its flight. One item per throw, one
 * throw every {@link #COOLDOWN_TICKS} per guard. A kamikaze run and a duel never throw.
 * <p>
 * v1: a Lucky TNT block is spent but a vanilla {@link PrimedTnt} flies; its own primed entity (and its own effect) is
 * left for later. The blast breaks no blocks unless {@code [friends] bomberBreaksBlocks}, and never hurts the owner's side.
 */
public final class Bomber {
    public static final double MIN_RANGE = 7.0D;
    public static final double MAX_RANGE = 18.0D;
    public static final double SAFETY = 5.0D;
    public static final long COOLDOWN_TICKS = 160L;
    /** Each guard is looked at twice a second. */
    private static final int CHECK_EVERY = 10;
    /** The last ticks of the flight that must also be clear of friends. */
    private static final int FINAL_TICKS = 6;
    private static final double GRAVITY = 0.04D; // PrimedTnt#getDefaultGravity
    private static final double DRAG = 0.98D;    // PrimedTnt#tick
    private static final String OWNER_KEY = "rallyguard:bomberOwner";

    private static final Map<UUID, Long> NEXT_THROW = new HashMap<>();

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % CHECK_EVERY != 0) return;
        if (!RallyConfig.on(RallyConfig.BOMBER)) return;
        for (Guard guard : new ArrayList<>(GuardStanceHandler.loaded(level.dimension()))) {
            if (!guard.isAlive() || guard.isRemoved() || !KamikazeOrder.isArmed(guard) && dynamite(guard) == null) continue;
            LivingEntity target = guard.getTarget();
            if (target != null) tryThrow(level, guard, target, level.getGameTime());
        }
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        NEXT_THROW.clear();
    }

    /** Every condition of the class comment, then the throw. True if a charge flew. */
    private static boolean tryThrow(ServerLevel level, Guard guard, LivingEntity target, long now) {
        if (!target.isAlive() || target.level() != level || !GuardOwnership.hasOwner(guard)) return false;
        if (KamikazeOrder.isRunning(guard) || Duels.inDuel(guard)) return false;
        double dist = guard.distanceTo(target);
        if (!inRange(dist)) return false;
        Long next = NEXT_THROW.get(guard.getUUID());
        if (next != null && now < next) return false;
        if (!guard.getSensing().hasLineOfSight(target)) return false;

        Vec3 from = guard.getEyePosition();
        Vec3 to = target.position().add(0.0D, 0.2D, 0.0D);
        int flight = flightTicks(dist);
        InteractionHand stick = dynamite(guard);
        double gravity = stick != null ? 0.05D : GRAVITY, drag = stick != null ? 0.99D : DRAG;
        Vec3 speed = launch(from, to, flight, gravity, drag);
        List<Vec3> path = path(from, speed, flight, gravity, drag);
        if (friendNear(level, guard, target, path) || !arcIsFree(level, guard, path)) return false;

        if (stick != null) { // Lucky TNT's own dynamite, with its own effect
            if (!light(level, guard, stick, from, speed)) return false;
            if (NEXT_THROW.size() > 4096) NEXT_THROW.clear();
            NEXT_THROW.put(guard.getUUID(), now + COOLDOWN_TICKS / 2);
            return true;
        }
        PrimedTnt tnt = new PrimedTnt(level, from.x, from.y, from.z, guard);
        tnt.setDeltaMovement(speed);
        tnt.setFuse(flight + 1);
        tnt.getPersistentData().putUUID(OWNER_KEY, GuardOwnership.getOwner(guard));
        if (!level.addFreshEntity(tnt)) return false;
        guard.getOffhandItem().shrink(1);
        guard.swing(InteractionHand.OFF_HAND);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.TNT_PRIMED, SoundSource.NEUTRAL, 1.0F, 1.2F);
        if (NEXT_THROW.size() > 4096) NEXT_THROW.clear();
        NEXT_THROW.put(guard.getUUID(), now + COOLDOWN_TICKS);
        return true;
    }

    // ==== Lucky TNT's dynamite (2026-12-31) ====

    /** Those whose whole effect is the blast; the rest (lava, islands, forests, tunnels...) remake the land and fly only with bomberBreaksBlocks. */
    private static final java.util.Set<String> TAME = java.util.Set.of("dynamite", "dynamitex5", "dynamitex20", "accelerating_dynamite", "animal_dynamite", "arrow_dynamite", "big_dynamite", "bouncing_dynamite", "christmas_dynamite", "cluster_dynamite",
            "dynamite_firework", "end_dynamite", "ender_dynamite", "erupting_dynamite", "floating_dynamite", "gravity_dynamite", "homing_dynamite", "ice_meteor_dynamite", "lightning_dynamite", "meteor_dynamite", "multiplying_dynamite",
            "pulse_dynamite", "rainbow_dynamite", "reaction_dynamite", "ring_dynamite", "sensor_dynamite", "shatterproof_dynamite", "spiral_dynamite", "timer_dynamite", "ultralight_dynamite", "withering_dynamite");
    private static java.lang.reflect.Method shoot;
    private static boolean shootLooked;
    /** The guard's dynamite whose effect is running now: whatever it throws out is ours too. */
    private static UUID running;
    public static int sticks;

    private static boolean isDynamite(ItemStack s) {
        if (s.isEmpty()) return false;
        var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!id.getNamespace().equals("luckytntmod") || !id.getPath().contains("dynamite")) return false;
        return TAME.contains(id.getPath()) || RallyConfig.get(RallyConfig.BOMBER_BREAKS_BLOCKS::get, Boolean.FALSE);
    }

    private static InteractionHand dynamite(Guard g) {
        return isDynamite(g.getOffhandItem()) ? InteractionHand.OFF_HAND : isDynamite(g.getMainHandItem()) ? InteractionHand.MAIN_HAND : null;
    }

    /** TNT of any kind or Lucky TNT's dynamite: that is what makes a bomber. */
    public static boolean carries(Guard g) {
        return KamikazeOrder.isArmed(g) || g.getMainHandItem().is(Items.TNT) || dynamite(g) != null;
    }

    private static boolean light(ServerLevel level, Guard g, InteractionHand hand, Vec3 from, Vec3 speed) {
        ItemStack stack = g.getItemInHand(hand);
        try {
            if (!shootLooked) {
                shootLooked = true;
                shoot = Class.forName("luckytntlib.item.LDynamiteItem").getMethod("shoot", net.minecraft.world.level.Level.class, double.class, double.class, double.class, Vec3.class, float.class, LivingEntity.class);
            }
            if (shoot == null) return false;
            Entity e = (Entity) shoot.invoke(stack.getItem(), level, from.x, from.y, from.z, speed.normalize(), (float) speed.length(), g);
            if (e == null) return false;
            e.getPersistentData().putUUID(OWNER_KEY, GuardOwnership.getOwner(g));
            stack.shrink(1);
            g.swing(hand);
            sticks++;
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError x) {
            shoot = null;
            org.slf4j.LoggerFactory.getLogger("rallyguard").warn("[rallyguard] Lucky TNT's dynamite can't be thrown by guards: {}", x.toString());
            return false;
        }
    }

    /** {@code mixin/compat/LuckyBlastMixin}: true while the blast must leave the land as it is. */
    public static boolean spareLand(Entity bomb) {
        return bomb != null && bomb.getPersistentData().hasUUID(OWNER_KEY) && !RallyConfig.get(RallyConfig.BOMBER_BREAKS_BLOCKS::get, Boolean.FALSE);
    }

    public static void effect(Entity bomb, boolean begins) {
        running = begins && bomb.getPersistentData().hasUUID(OWNER_KEY) ? bomb.getPersistentData().getUUID(OWNER_KEY) : null;
    }

    @SubscribeEvent
    public void onSpawned(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (running != null && !event.getLevel().isClientSide() && !event.getEntity().getPersistentData().hasUUID(OWNER_KEY)) event.getEntity().getPersistentData().putUUID(OWNER_KEY, running);
    }

    /** What it threw out (arrows, meteors, blasts) never hurts the side that threw it. */
    @SubscribeEvent
    public void onHurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        Entity by = event.getSource().getDirectEntity();
        if (by != null && !(by instanceof LivingEntity) && by.getPersistentData().hasUUID(OWNER_KEY) && ourSide(by.getPersistentData().getUUID(OWNER_KEY), event.getEntity())) event.setCanceled(true);
    }

    static boolean inRange(double dist) {
        return dist >= MIN_RANGE && dist <= MAX_RANGE;
    }

    static int flightTicks(double dist) {
        return (int) Math.round(10.0D + dist * 0.9D);
    }

    /** The speed that takes a PrimedTnt from {@code from} to {@code to} in {@code ticks} (gravity, move, then drag). */
    static Vec3 launch(Vec3 from, Vec3 to, int ticks) {
        return launch(from, to, ticks, GRAVITY, DRAG);
    }

    static Vec3 launch(Vec3 from, Vec3 to, int ticks, double gravity, double drag) {
        double reach = (1.0D - Math.pow(drag, ticks)) / (1.0D - drag);
        double fall = 0.0D, vy = 0.0D;
        for (int i = 0; i < ticks; i++) {
            vy -= gravity;
            fall += vy;
            vy *= drag;
        }
        Vec3 d = to.subtract(from);
        return new Vec3(d.x / reach, (d.y - fall) / reach, d.z / reach);
    }

    /** Where the charge is after each tick of its flight. */
    static List<Vec3> path(Vec3 from, Vec3 speed, int ticks) {
        return path(from, speed, ticks, GRAVITY, DRAG);
    }

    static List<Vec3> path(Vec3 from, Vec3 speed, int ticks, double gravity, double drag) {
        List<Vec3> out = new ArrayList<>(ticks + 1);
        out.add(from);
        Vec3 p = from, v = speed;
        for (int i = 0; i < ticks; i++) {
            v = v.add(0.0D, -gravity, 0.0D);
            p = p.add(v);
            v = v.scale(drag);
            out.add(p);
        }
        return out;
    }

    /** No block on the way (looked at every 3 ticks of flight), except right at the end. */
    private static boolean arcIsFree(ServerLevel level, Guard guard, List<Vec3> path) {
        for (int i = 0; i + 3 < path.size() - 2; i += 3) {
            if (level.clip(new ClipContext(path.get(i), path.get(i + 3), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, guard)).getType() != HitResult.Type.MISS) return false;
        }
        return true;
    }

    /** Somebody we don't want to hit within {@link #SAFETY} of the last {@link #FINAL_TICKS} ticks of the flight. */
    private static boolean friendNear(ServerLevel level, Guard guard, LivingEntity target, List<Vec3> path) {
        List<Vec3> end = path.subList(Math.max(0, path.size() - FINAL_TICKS), path.size());
        AABB box = new AABB(end.get(0), end.get(end.size() - 1)).inflate(SAFETY + 1.0D);
        return !level.getEntitiesOfClass(LivingEntity.class, box, e -> e != target && e.isAlive()
                && !e.isSpectator() && spared(guard, target, e) && closeTo(end, e)).isEmpty();
    }

    private static boolean closeTo(List<Vec3> points, Entity e) {
        for (Vec3 p : points) if (e.distanceToSqr(p) < SAFETY * SAFETY) return true;
        return false;
    }

    /** Our side, villagers, any guard we aren't fighting, and any player who isn't the one we are fighting. */
    private static boolean spared(Guard guard, LivingEntity target, LivingEntity e) {
        UUID owner = GuardOwnership.getOwner(guard);
        if (e == guard || ourSide(owner, e) || e instanceof AbstractVillager && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(e)) return true;
        if (e instanceof Guard other) return !CommandTargeting.isHostileGuard(guard, other);
        if (e instanceof Player p) {
            Player commander = guard.level().getPlayerByUUID(owner);
            return (commander != null && commander.isAlliedTo(p)) || !GuardOwnership.isOwnedBy(target, p.getUUID());
        }
        return false;
    }

    /** The owner, the owner's guards and animals, and what carries them. */
    private static boolean ourSide(UUID owner, Entity e) {
        if (owner == null) return false;
        if (e.getUUID().equals(owner) || GuardOwnership.isOwnedBy(e, owner)) return true;
        if (e instanceof OwnableEntity pet && owner.equals(pet.getOwnerUUID())) return true;
        for (Entity rider : e.getPassengers()) {
            if (rider.getUUID().equals(owner) || GuardOwnership.isOwnedBy(rider, owner)) return true;
        }
        return false;
    }

    /** A thrown charge breaks nothing (config) and never hurts the side that threw it. */
    @SubscribeEvent
    public void onDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) return;
        Entity bomb = event.getExplosion().getDirectSourceEntity();
        if (bomb == null || !bomb.getPersistentData().hasUUID(OWNER_KEY)) return;
        UUID owner = bomb.getPersistentData().getUUID(OWNER_KEY);
        if (!RallyConfig.get(RallyConfig.BOMBER_BREAKS_BLOCKS::get, Boolean.FALSE)) event.getAffectedBlocks().clear();
        event.getAffectedEntities().removeIf(e -> ourSide(owner, e));
    }

    // ==== Self test (FriendsSelfTest) ====

    public static List<String> selfTest(ServerLevel level, BlockPos at) {
        List<String> out = new ArrayList<>();
        List<Entity> made = new ArrayList<>();
        try {
            check(out, "bomber range 7-18", !inRange(6.9D) && inRange(7.0D) && inRange(18.0D) && !inRange(18.1D));
            double worst = 0.0D;
            for (double d : new double[]{7.0D, 12.0D, 18.0D}) {
                Vec3 a = new Vec3(0.0D, 1.6D, 0.0D), b = new Vec3(d, -1.0D, 2.0D);
                int n = flightTicks(d);
                List<Vec3> p = path(a, launch(a, b, n), n);
                worst = Math.max(worst, p.get(p.size() - 1).distanceTo(b));
            }
            check(out, "bomber lands on target (error " + String.format(java.util.Locale.ROOT, "%.3f", worst) + ")", worst < 0.05D);

            UUID owner = UUID.randomUUID();
            Guard guard = spawn(level, at, made, owner);
            Guard enemy = spawn(level, at.offset(12, 0, 0), made, UUID.randomUUID());
            if (guard == null || enemy == null) {
                out.add("FAIL bomber: could not spawn guards");
                return out;
            }
            guard.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TNT, 2));
            Vec3 from = guard.getEyePosition(), to = enemy.position();
            int n = flightTicks(guard.distanceTo(enemy));
            List<Vec3> p = path(from, launch(from, to, n), n);
            check(out, "bomber: clear landing point", !friendNear(level, guard, enemy, p));
            Entity villager = EntityType.VILLAGER.spawn(level, at.offset(14, 0, 0), MobSpawnType.COMMAND);
            if (villager != null) made.add(villager);
            check(out, "bomber: villager at 2 blocks stops the throw", villager != null && friendNear(level, guard, enemy, p));
            if (villager != null) villager.discard();
            Guard mate = spawn(level, at.offset(10, 0, 0), made, owner);
            check(out, "bomber: own guard at 2 blocks stops the throw", mate != null && friendNear(level, guard, enemy, p));
            check(out, "bomber: own guard spared, enemy not", mate != null && ourSide(owner, mate) && !ourSide(owner, enemy));
            if (mate != null) mate.discard();
            long now = level.getGameTime();
            boolean first = tryThrow(level, guard, enemy, now), second = tryThrow(level, guard, enemy, now + 20L);
            List<PrimedTnt> bombs = level.getEntitiesOfClass(PrimedTnt.class, new AABB(at).inflate(6.0D), t -> t.getOwner() == guard);
            made.addAll(bombs);
            check(out, "bomber: throws once, spends one TNT, waits (thrown=" + first + " again=" + second + ")",
                    first && !second && guard.getOffhandItem().getCount() == 1 && bombs.size() == 1);
            NEXT_THROW.remove(guard.getUUID());
        } finally {
            for (Entity e : made) e.discard();
        }
        return out;
    }

    private static Guard spawn(ServerLevel level, BlockPos pos, List<Entity> made, UUID owner) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, pos, MobSpawnType.COMMAND);
        if (g != null) {
            g.setOwnerId(owner);
            made.add(g);
        }
        return g;
    }

    private static void check(List<String> out, String what, boolean ok) {
        out.add((ok ? "PASS " : "FAIL ") + what);
    }
}
