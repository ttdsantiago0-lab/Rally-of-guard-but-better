package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.friends.Boarders;
import net.hfstack.rallyguard.friends.Boarding;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-31: whoever sails the open sea may be seen by the Brotherhood of the Tide: a ship with a captain and a crew that gives
 * chase, throws its hooks and boards ({@link Boarders}). Take it, and the ship is yours. It lives only while there is somebody to
 * chase; nothing of it is saved with the world.
 */
public final class Pirates {
    static final String TAG = "rallyguard:pirate";
    private static final int EVERY = 600, ONE_IN = 14, PATIENCE = 6000;

    private static final class Hunt {
        ServerLevel level;
        Bands.Band band;
        Entity ship;
        long until, again;
        Vec3 last = Vec3.ZERO;
        int stuck;
    }

    private static final List<Hunt> HUNTS = new ArrayList<>();

    static boolean hunting() {
        return !HUNTS.isEmpty();
    }

    /** A ship of theirs {@code far} blocks away over open water; null when there is none. */
    @Nullable
    static Entity appear(ServerLevel level, Vec3 near, double far, int men) {
        BlockPos at = null;
        for (int i = 0; i < 24 && at == null; i++) {
            double a = level.random.nextDouble() * Math.PI * 2.0D;
            BlockPos q = BlockPos.containing(near.x + Math.cos(a) * far, 0, near.z + Math.sin(a) * far);
            if (!level.isPositionEntityTicking(q)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, q.getX(), q.getZ());
            boolean open = true;
            for (int x = -4; x <= 4 && open; x += 4) for (int z = -4; z <= 4 && open; z += 4) for (int d = 1; d <= 3 && open; d++) open = level.getFluidState(new BlockPos(q.getX() + x, y - d, q.getZ() + z)).is(net.minecraft.tags.FluidTags.WATER);
            if (open) at = q.atY(y);
        }
        if (at == null) return null;
        boolean mod = ModList.get().isLoaded("smallships");
        EntityType<?> type = mod ? BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath("smallships", men > 5 ? "brigg" : "cog")).orElse(EntityType.BOAT) : EntityType.BOAT;
        Entity ship = type.create(level);
        if (ship == null) return null;
        ship.moveTo(at.getX() + 0.5D, at.getY() + 0.2D, at.getZ() + 0.5D, (float) Math.toDegrees(Math.atan2(-(near.x - at.getX()), near.z - at.getZ())), 0.0F);
        if (ship instanceof Boat b) b.setVariant(Boat.Type.DARK_OAK);
        ship.getPersistentData().putBoolean(TAG, true);
        if (!level.addFreshEntity(ship)) return null;
        Bands.Band b = Bands.create(level, at, Bands.Kind.BANDITS, Culture.SEA);
        b.parent = b.id; // of nobody and nowhere: no camp, no raids, no politics
        b.placed = true;
        b.treasury = 0;
        b.power = Math.max(4, men);
        for (ServerPlayer p : level.players()) b.known.add(p.getUUID());
        List<Guard> crew = new ArrayList<>();
        for (int i = 0; i < (type == EntityType.BOAT ? 2 : men); i++) {
            Guard g = Bands.sailor(level, b, at.above(), i);
            if (g == null) continue;
            g.getPersistentData().putBoolean(TAG, true);
            b.members.add(g.getUUID());
            if (i == 0) Chiefs.crown(level, b, g);
            crew.add(g);
        }
        Boarding.board(ship, crew, false);
        for (Guard g : crew) if (!g.isPassenger()) g.discard(); // no more than she seats
        Hunt h = new Hunt();
        h.level = level;
        h.band = b;
        h.ship = ship;
        h.until = level.getGameTime() + PATIENCE;
        HUNTS.add(h);
        for (ServerPlayer p : level.players()) if (Kit.flat(p.position(), ship.position()) < 160.0D) {
            p.sendSystemMessage(Kit.text("pirates.seen", b.name).withStyle(ChatFormatting.DARK_RED));
            p.playNotifySound(SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
        }
        return ship;
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % EVERY != 333 || !RallyConfig.on(RallyConfig.BANDS)) return;
        for (ServerPlayer p : event.getServer().getPlayerList().getPlayers()) {
            ServerLevel level = p.serverLevel();
            if (!Boarding.isVessel(p.getVehicle()) || p.isCreative() || p.isSpectator() || level.getDifficulty() == Difficulty.PEACEFUL || !level.getBiome(p.blockPosition()).is(BiomeTags.IS_OCEAN)
                    || HUNTS.stream().anyMatch(h -> h.level == level && h.ship.distanceTo(p) < 300.0F) || level.random.nextInt(ONE_IN) != 0) continue;
            int friends = Sides.count(level, p.getUUID(), p.position(), 24.0D);
            appear(level, p.position(), 72.0D, Math.clamp(2 + friends, 3, 7));
        }
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (HUNTS.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        for (Hunt h : List.copyOf(HUNTS)) {
            if (h.level != level) continue;
            boolean crewed = h.ship.getPassengers().stream().anyMatch(e -> e instanceof Guard g && h.band.members.contains(g.getUUID()));
            if (h.ship.isRemoved() || !crewed) { // taken, sunk or empty: whoever swims goes on fighting
                if (!h.ship.isRemoved()) prize(h);
                HUNTS.remove(h);
                Bands.Book.get(level).setDirty();
                continue;
            }
            if (now > h.until && !Boarders.grappled(h.ship) || Kit.nearestPlayer(level, h.ship.position()) > 170.0D && !Boolean.getBoolean("rally.powersTest")) {
                dismiss(h);
                continue;
            }
            if (Boarders.grappled(h.ship)) continue;
            LivingEntity foe = now % 20 == 0 || h.last == Vec3.ZERO ? target(h) : null;
            if (foe != null) h.last = foe.position();
            if (h.last == Vec3.ZERO) continue;
            if (now % 100 == 0) h.stuck = h.ship.getDeltaMovement().horizontalDistanceSqr() < 0.0004D ? h.stuck + 1 : 0;
            Boarders.sail(h.ship, h.stuck > 0 && h.stuck % 3 == 1 ? h.ship.position().add(h.ship.position().subtract(h.last)) : h.last, 0.24F); // aground: back off a while
            if (now % 10 != 0 || now < h.again) continue;
            Entity prey = Boarders.prey(level, h.band.id, h.ship, REACH);
            if (prey != null && Boarders.grapple(level, h.band.id, h.ship, prey, won -> h.again = level.getGameTime() + 200)) {
                for (ServerPlayer p : level.players()) if (p.distanceTo(prey) < 24.0F) p.sendSystemMessage(Kit.text("pirates.hooks").withStyle(ChatFormatting.RED));
            }
        }
    }

    private static final double REACH = 14.0D;

    @Nullable
    private static LivingEntity target(Hunt h) {
        LivingEntity best = null;
        for (ServerPlayer p : h.level.players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive() || p.distanceTo(h.ship) > 170.0F) continue;
            if (best == null || p.distanceToSqr(h.ship) < best.distanceToSqr(h.ship)) best = p;
        }
        if (best != null) return best;
        return h.level.getEntitiesOfClass(Guard.class, h.ship.getBoundingBox().inflate(90.0D, 20.0D, 90.0D), g -> g.isPassenger() && Sides.foe(h.level, h.band.id, g)).stream().min(java.util.Comparator.comparingDouble(h.ship::distanceToSqr)).orElse(null);
    }

    /** What she carried goes to whoever is aboard now, or stays in the water. */
    private static void prize(Hunt h) {
        h.ship.getPersistentData().remove(TAG);
        var r = h.level.random;
        List<ItemStack> hold = List.of(new ItemStack(Items.EMERALD, 8 + r.nextInt(14)), new ItemStack(ModItems.TRIBUTE.get(), 2 + r.nextInt(4)), new ItemStack(Items.GOLD_INGOT, 3 + r.nextInt(6)), new ItemStack(Items.GUNPOWDER, 4 + r.nextInt(8)));
        ServerPlayer p = h.ship.getPassengers().stream().map(e -> e instanceof ServerPlayer x ? x : e instanceof Guard g ? Kit.player(h.level.getServer(), g.getOwnerId()) : null).filter(java.util.Objects::nonNull).findFirst().orElse(null);
        for (ItemStack s : hold) {
            if (p != null) Kit.give(p, s, s.getCount());
            else h.ship.spawnAtLocation(s, 1.0F);
        }
        if (p != null) p.sendSystemMessage(Kit.text("pirates.prize", h.band.name).withStyle(ChatFormatting.GOLD));
    }

    private static void dismiss(Hunt h) {
        HUNTS.remove(h);
        for (UUID id : List.copyOf(h.band.members)) if (h.level.getEntity(id) instanceof Guard g) g.discard();
        h.band.members.clear();
        Bands.Book.get(h.level).bands.remove(h.band.id);
        Bands.Book.get(h.level).setDirty();
        if (h.ship.getPersistentData().getBoolean(TAG)) h.ship.discard();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && event.getEntity().getPersistentData().getBoolean(TAG)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Hunt h : List.copyOf(HUNTS)) dismiss(h);
    }
}
