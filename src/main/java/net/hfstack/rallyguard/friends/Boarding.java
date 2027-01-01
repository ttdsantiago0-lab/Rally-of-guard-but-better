package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.order.CommanderHotkeys;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.order.GuardPosts;
import net.hfstack.rallyguard.order.MountDriver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-30 (David): guards aboard boats and other seats that aren't living mounts - vanilla boats and minecarts, and
 * modded vehicles such as Small Ships' (no dependency on them: the vehicle itself says whether it has room, through
 * {@code Entity#startRiding}). Sneak + G on one boards the guards in command; again, with nobody left to board or no
 * room, they all get off.
 * <p>
 * Aboard = the guard sits in such a vehicle AND was told to ({@link #ABOARD} in its persistent data). A guard a vanilla
 * boat merely scooped up isn't aboard, so an order still gets it out as before. While aboard, movement orders leave it
 * seated ({@code MountDriver.dismountIfUndrivable}, {@code GuardPosts.post}), and it keeps no post: a post on land
 * would leash its targets to a spot the boat has left. Shooting needs nothing else: {@code RangedFireGoal} fires from
 * any seat and doesn't walk, and the Scorched Guns goal only loses its (useless) navigation. The player steers.
 */
public final class Boarding {
    private static final String ABOARD = "rallyguard:aboard";
    /** How far a guard walks (is taken) to the boat. */
    private static final double RADIUS = 16.0D;

    private static Method canAddPassenger;
    private static boolean lookedUp;

    public Boarding() {
    }

    public static boolean on() {
        return RallyConfig.on(RallyConfig.BOATS);
    }

    /** A vehicle guards can board: a boat, a rideable minecart, or a modded entity one can point at that isn't alive. */
    public static boolean isVessel(@Nullable Entity e) {
        if (!on() || e == null || e instanceof LivingEntity || e instanceof Projectile || !e.isPickable()) return false;
        if (e instanceof Boat) return true;
        if (e instanceof AbstractMinecart cart) return cart.getMinecartType() == AbstractMinecart.Type.RIDEABLE;
        return !"minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace());
    }

    /** True while the guard sits in a vessel it was told to board. */
    public static boolean aboard(Guard guard) {
        Entity v = guard.getVehicle();
        return v != null && (!(v instanceof LivingEntity l) || TandemSaddle.saddled(l)) && on() && guard.getPersistentData().getBoolean(ABOARD);
    }

    /** Sneak + G on a vessel. */
    public static void toggle(ServerPlayer player, Entity vessel) {
        if (player.level() instanceof ServerLevel l && !Boarders.crew(l, vessel, player.getUUID(), true).isEmpty()) {
            Boarders.order(player, vessel); // theirs: at them
            return;
        }
        List<Guard> waiting = new ArrayList<>();
        for (Guard g : CommanderHotkeys.scope(player)) {
            if (!g.isPassenger() && g.distanceToSqr(vessel) <= RADIUS * RADIUS) waiting.add(g);
        }
        waiting.sort(Comparator.comparingDouble(g -> g.distanceToSqr(vessel)));
        boolean keepSeat = vessel instanceof Boat && player.getVehicle() != vessel;
        int boarded = board(vessel, waiting, keepSeat);
        if (boarded > 0) {
            say(player, Component.translatable("gui.rallyguard.boat.boarded", boarded, vessel.getName().getString()));
            return;
        }
        int off = alight(vessel, player.getUUID());
        if (off > 0) say(player, Component.translatable("gui.rallyguard.boat.alighted", off));
        else say(player, waiting.isEmpty() ? Component.translatable("gui.rallyguard.boat.nobody", (int) RADIUS)
                : Component.translatable("gui.rallyguard.boat.full"));
    }

    /** Seats as many as fit, in order; with {@code keepSeat} one place is left free. Returns how many boarded. */
    public static int board(Entity vessel, List<Guard> guards, boolean keepSeat) {
        int boarded = 0;
        for (Guard g : guards) {
            if (keepSeat && !hasRoom(vessel, g)) break;
            if (!g.startRiding(vessel)) {
                if (!hasRoom(vessel, g)) break; // full
                continue; // this one can't right now (it has just got off something)
            }
            // Asked about someone who isn't seated: Small Ships refuses any entity that already rides something, so asking about
            // the guard that has just sat down always said "full" there and nobody boarded (seen on the real server).
            if (keepSeat && !hasRoom(vessel, stranger(vessel))) { // that was the commander's seat
                g.stopRiding();
                break;
            }
            g.getPersistentData().putBoolean(ABOARD, true);
            g.setFollowing(false);
            GuardPosts.unpost(g);
            g.getNavigation().stop();
            boarded++;
        }
        return boarded;
    }

    /** Every guard of {@code owner} gets off, and holds where it lands. */
    public static int alight(Entity vessel, UUID owner) {
        int n = 0;
        for (Entity p : new ArrayList<>(vessel.getPassengers())) {
            if (!(p instanceof Guard g) || !GuardOwnership.isOwnedBy(g, owner)) continue;
            g.stopRiding();
            GuardModes.postHere(g);
            n++;
        }
        return n;
    }

    /** Somebody who rides nothing, only to ask with; never added to the world. */
    private static Entity stranger(Entity vessel) {
        Guard g = GuardEntityType.GUARD.get().create(vessel.level());
        if (g != null) g.setPos(vessel.position());
        return g;
    }

    /** Asks the vehicle itself ({@code Entity#canAddPassenger} is protected; the name is Mojang's at run time too). */
    private static boolean hasRoom(Entity vessel, Entity passenger) {
        if (!lookedUp) {
            lookedUp = true;
            try {
                canAddPassenger = Entity.class.getDeclaredMethod("canAddPassenger", Entity.class);
                canAddPassenger.setAccessible(true);
            } catch (ReflectiveOperationException | RuntimeException e) {
                canAddPassenger = null;
            }
        }
        if (canAddPassenger != null) {
            try {
                return (Boolean) canAddPassenger.invoke(vessel, passenger);
            } catch (ReflectiveOperationException | RuntimeException e) {
                canAddPassenger = null;
            }
        }
        return !(vessel instanceof Boat) || vessel.getPassengers().size() < 2;
    }

    /** Off for any reason (order, boat sunk): the mark goes, so a boat that scoops it up later doesn't keep it. */
    /** Mounts that hold their rider under them: on the ground a guard on one suffocates in the floor (Alex's Caves' subterranodon). */
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> NO_RIDERS = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rallyguard", "no_guard_riders"));

    @SubscribeEvent
    public void onMount(net.neoforged.neoforge.event.entity.EntityMountEvent event) {
        if (event.isMounting() && event.getEntityMounting() instanceof tallestegg.guardvillagers.common.entities.Guard && event.getEntityBeingMounted() != null
                && event.getEntityBeingMounted().getType().is(NO_RIDERS)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onDismount(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityMounting() instanceof Guard g && !event.getLevel().isClientSide()) {
            g.getPersistentData().remove(ABOARD);
        }
    }

    private static void say(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    // ==== Self test ====

    public static List<String> selfTest(ServerLevel level, BlockPos at) {
        List<String> out = new ArrayList<>();
        UUID owner = UUID.randomUUID();
        List<Guard> guards = new ArrayList<>();
        Boat boat = new Boat(level, at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D);
        try {
            check(out, "boat spawned", level.addFreshEntity(boat));
            for (int i = 0; i < 3; i++) {
                Guard g = GuardEntityType.GUARD.get().spawn(level, at.offset(2 + i, 0, 0), MobSpawnType.COMMAND);
                if (g == null) {
                    out.add("FAIL boats: guard spawn");
                    return out;
                }
                g.setOwnerId(owner);
                guards.add(g);
            }
            check(out, "keeps the commander's seat (1 of 3 boards)", board(boat, guards, true) == 1);
            check(out, "all get off", alight(boat, owner) == 1 && boat.getPassengers().isEmpty());
            List<Guard> fresh = List.of(guards.get(2), spare(level, at, owner, guards));
            check(out, "two board a boat", board(boat, fresh, false) == 2);
            for (Guard g : fresh) {
                GuardModes.postAndMove(g, Vec3.atBottomCenterOf(at.offset(12, 0, 0)), 1.0D);
                MountDriver.dismountIfUndrivable(g);
            }
            check(out, "still seated after a move order", fresh.stream().allMatch(g -> g.getVehicle() == boat && aboard(g)));
            check(out, "seated guards keep no post on land", fresh.stream().noneMatch(Guard::isPatrolling));
            check(out, "get off by order", alight(boat, owner) == 2 && fresh.stream().noneMatch(Guard::isPassenger));
            check(out, "hold where they land", fresh.stream().allMatch(Guard::isPatrolling));
        } finally {
            for (Guard g : guards) g.discard();
            boat.discard();
        }
        return out;
    }

    /** A guard that has never ridden: one that has just got off can't board again for 3 s (vanilla). */
    private static Guard spare(ServerLevel level, BlockPos at, UUID owner, List<Guard> guards) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, at.offset(0, 0, 3), MobSpawnType.COMMAND);
        if (g == null) throw new IllegalStateException("guard spawn");
        g.setOwnerId(owner);
        guards.add(g);
        return g;
    }

    private static void check(List<String> out, String what, boolean ok) {
        out.add((ok ? "PASS" : "FAIL") + " boats: " + what);
    }
}
