package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-31 (David): Create Radars, known to the guards. What one of its radars sees counts for Rally - the alarm, the mark on whoever
 * comes, the longer reach of the machines around it. Its networks know sides: a guard of an enemy at war is a hostile contact, and the
 * automatic turrets never pick one of ours. An engineer posted at a network controller ({@code /ingeniero operar}) picks the targets, and
 * a gunner at a mount with automatic controllers keeps it loaded and leaves the aiming to them ({@link Duties}). By reflection: without
 * the mod none of this exists.
 */
public final class CreateRadars {
    public static boolean installed() {
        return ModList.get().isLoaded("create_radar");
    }

    /** What a radar remembers of what it last told. */
    private static final Map<String, Catapults.Machine> TOLD = new HashMap<>();
    static int picked, kept;

    private static boolean ours(net.minecraft.world.level.block.state.BlockState s) {
        var id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
        return id.getNamespace().equals("create_radar") && (id.getPath().equals("radar_bearing") || id.getPath().equals("plane_radar") || id.getPath().equals("network_filterer"));
    }

    @SubscribeEvent
    public void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !ours(event.getPlacedBlock())) return;
        UUID who = event.getEntity() instanceof Player p ? p.getUUID() : event.getEntity() instanceof Guard g ? GuardOwnership.getOwner(g) : null;
        if (who != null) Book.get(level).put(level, event.getPos(), who);
    }

    /** Whoever placed it; for one from before, whoever has the nearest headquarters. */
    @Nullable
    static UUID owner(ServerLevel level, BlockPos at) {
        UUID who = Book.get(level).of(level, at);
        if (who != null) return who;
        return HqRegistry.get(level).all().stream().filter(h -> h.dimension.equals(Kit.dimension(level)) && h.pos.closerThan(at, 96.0D)).min(Comparator.comparingDouble(h -> h.pos.distSqr(at))).map(h -> h.owner).orElse(null);
    }

    static void claim(ServerLevel level, BlockPos at, UUID who) {
        Book.get(level).put(level, at, who);
    }

    @Nullable
    private static BlockEntity radar(ServerLevel level, BlockPos at) {
        if (!level.isLoaded(at)) return null;
        BlockEntity be = level.getBlockEntity(at);
        return be != null && Reflect.is(be, "IRadar") ? be : null;
    }

    /** Whom it sees, among those who matter to its owner. */
    private static List<LivingEntity> found(ServerLevel level, BlockEntity radar, UUID owner) {
        List<LivingEntity> out = new ArrayList<>();
        if (!(boolean) Reflect.call(radar, "isRunning")) return out;
        for (Object track : List.copyOf((Collection<?>) Reflect.call(radar, "getTracks"))) {
            LivingEntity e = of(level, track);
            if (e != null && Catapults.news(level, owner, e)) out.add(e);
        }
        return out;
    }

    @Nullable
    private static LivingEntity of(ServerLevel level, Object track) {
        try {
            return level.getEntity(UUID.fromString((String) Reflect.call(track, "id"))) instanceof LivingEntity e && e.isAlive() ? e : null;
        } catch (IllegalArgumentException e) {
            return null; // a ship
        }
    }

    /** Whether one of this owner's, turning, is this near. */
    static boolean near(ServerLevel level, UUID owner, BlockPos at, double within) {
        if (!installed()) return false;
        for (BlockPos q : Book.get(level).here(level, owner)) if (q.closerThan(at, within)) {
            BlockEntity be = radar(level, q);
            if (be != null && (boolean) Reflect.call(be, "isRunning")) return true;
        }
        return false;
    }

    /** Where its radars turn, and how far each sees. */
    static Map<BlockPos, Integer> sites(ServerLevel level, UUID owner) {
        Map<BlockPos, Integer> out = new HashMap<>();
        for (BlockPos q : Book.get(level).here(level, owner)) {
            BlockEntity be = radar(level, q);
            if (be != null && (boolean) Reflect.call(be, "isRunning")) out.put(q, Math.round((float) Reflect.call(be, "getRange")));
        }
        return out;
    }

    /** Whom any of this owner's radars near here sees. */
    static List<LivingEntity> seen(ServerLevel level, UUID owner, BlockPos at, double within) {
        List<LivingEntity> out = new ArrayList<>();
        if (!installed()) return out;
        for (BlockPos q : Book.get(level).here(level, owner)) if (q.closerThan(at, within)) {
            BlockEntity be = radar(level, q);
            if (be != null) for (LivingEntity e : found(level, be, owner)) if (!out.contains(e)) out.add(e);
        }
        return out;
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        int t = event.getServer().getTickCount();
        if (t % 80 != 37) return;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (t % 400 == 37) adopt(level);
            for (var e : Map.copyOf(Book.get(level).all(level)).entrySet()) {
                BlockEntity be = radar(level, e.getKey());
                if (be == null) continue;
                try {
                    List<LivingEntity> who = found(level, be, e.getValue());
                    Catapults.Machine m = TOLD.computeIfAbsent(Kit.dimension(level) + e.getKey().asLong(), k -> new Catapults.Machine(Catapults.Kind.RADAR, e.getValue(), Kit.dimension(level), e.getKey(), 0.0F));
                    if (who.isEmpty()) {
                        m.told = "";
                        continue;
                    }
                    for (LivingEntity x : who) x.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
                    Catapults.alarm(level, e.getValue(), m, who, level.getGameTime());
                } catch (RuntimeException x) { // another version of the mod
                    com.mojang.logging.LogUtils.getLogger().warn("[rallyguard] a Create radar could not be read", x);
                    Book.get(level).drop(level, e.getKey());
                }
            }
        }
    }

    /** Radars from before this was here: those within six chunks of a headquarters are its owner's. */
    private static void adopt(ServerLevel level) {
        for (var h : HqRegistry.get(level).all()) {
            if (!h.dimension.equals(Kit.dimension(level)) || !level.isLoaded(h.pos)) continue;
            for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
                var c = level.getChunkSource().getChunkNow((h.pos.getX() >> 4) + x, (h.pos.getZ() >> 4) + z);
                if (c == null) continue;
                for (BlockPos q : List.copyOf(c.getBlockEntities().keySet())) if (ours(c.getBlockState(q)) && Book.get(level).of(level, q) == null) claim(level, q.immutable(), h.owner);
            }
        }
    }

    // ==== Its networks (called from RadarNetworkMixin) ====

    /** The contacts as this network should see them: whoever is at war with its owner is hostile, whatever they are. */
    public static Collection<Object> contacts(BlockEntity network, Collection<Object> tracks) {
        if (!(network.getLevel() instanceof ServerLevel level)) return tracks;
        UUID owner = owner(level, network.getBlockPos());
        if (owner == null) return tracks;
        List<Object> out = new ArrayList<>(tracks.size());
        for (Object t : tracks) {
            LivingEntity e = of(level, t);
            out.add(e instanceof Guard && Sides.foe(level, owner, e) ? hostile(t) : t);
        }
        return out;
    }

    private static Object hostile(Object t) {
        try {
            Class<?> category = Reflect.type("com.happysg.radar.block.radar.track.TrackCategory");
            Object hostile = null;
            for (Object c : category.getEnumConstants()) if (c.toString().equals("HOSTILE")) hostile = c;
            return t.getClass().getConstructor(String.class, Vec3.class, Vec3.class, long.class, category, String.class, float.class)
                    .newInstance(Reflect.call(t, "id"), Reflect.call(t, "position"), Reflect.call(t, "velocity"), Reflect.call(t, "scannedTime"), hostile, Reflect.call(t, "entityType"), Reflect.call(t, "getEnityHeight"));
        } catch (ReflectiveOperationException e) {
            return t;
        }
    }

    /** What its automatic turrets may choose from: nobody of ours, no neutral person, no animal of anybody's. */
    public static Collection<Object> fair(BlockEntity network, Collection<Object> tracks) {
        if (!(network.getLevel() instanceof ServerLevel level)) return tracks;
        UUID owner = owner(level, network.getBlockPos());
        List<Object> out = new ArrayList<>(tracks.size());
        for (Object t : tracks) {
            LivingEntity e = of(level, t);
            boolean person = e instanceof Guard || e instanceof Player || e instanceof net.minecraft.world.entity.npc.AbstractVillager || e instanceof net.minecraft.world.entity.OwnableEntity p && p.getOwnerUUID() != null;
            if (e != null && (owner == null ? e instanceof Guard : person && !Sides.foe(level, owner, e) || Sides.friend(level, owner, e))) {
                kept++;
                continue;
            }
            out.add(t);
        }
        return out;
    }

    // ==== Somebody at it ====

    /** One look of the operator's: the worst of those a turret of the network can reach, and its turrets go for it. False: no network here any more. */
    static boolean operate(ServerLevel level, Guard g, BlockPos at) {
        BlockEntity desk = level.getBlockEntity(at);
        if (desk == null || !Reflect.is(desk, "NetworkFiltererBlockEntity")) return false;
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null) return false;
        Object now = Reflect.get(desk, "activeTrackCache");
        LivingEntity on = now == null ? null : of(level, now);
        if (on != null && Sides.foe(level, owner, on) && level.getGameTime() % 100 >= 20 && inSight(level, desk, g, on)) return true; // until it falls, or a look every five seconds
        Object best = null;
        double most = -1.0E9D;
        for (Object t : List.copyOf((Collection<?>) Reflect.get(desk, "cachedTracks"))) {
            LivingEntity e = of(level, t);
            if (e == null || !Sides.foe(level, owner, e) || !(boolean) Reflect.call(desk, "anyCannonCanEngage", level, t, false) || !inSight(level, desk, g, e)) continue;
            double worth = e.getMaxHealth() * 0.5D - e.distanceTo(g) + (e == on ? 15.0D : 0.0D) + (e instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null && Sides.friend(level, owner, m.getTarget()) ? 40.0D : 0.0D);
            if (worth <= most) continue;
            most = worth;
            best = t;
        }
        if (best == null ? now == null : on != null && on == of(level, best)) return true;
        Reflect.call(desk, "receiveSelectedTargetFromMonitor", best, new ArrayList<>((List<?>) Reflect.get(desk, "safeZones")));
        if (best != null) {
            picked++;
            g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            Trade.learn(level, g, 2.0D);
        }
        return true;
    }

    /** Whether one of its turrets has a clear line, with nobody of ours on it or beside the target: the mod's own test also counts whoever stands beside the gun. */
    private static boolean inSight(ServerLevel level, Object desk, Guard g, LivingEntity e) {
        for (Object pitch : (Collection<?>) Reflect.call(desk, "getWeaponEndpointBlockEntities")) {
            Vec3 from = Vec3.atCenterOf(((BlockEntity) pitch).getBlockPos().above(2)), to = e.getBoundingBox().getCenter(), way = to.subtract(from);
            if (Duties.friends(level, g, from, to)) continue;
            if (way.length() < 4.0D || level.clip(new net.minecraft.world.level.ClipContext(from.add(way.normalize().scale(3.0D)), to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, e)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) return true;
        }
        return false;
    }

    /** Whether this cannon mount has its own automatic controllers: then whoever serves it only loads. */
    static boolean selfAiming(ServerLevel level, BlockPos mount) {
        if (!installed()) return false;
        try {
            Object data = Reflect.callStatic(Reflect.type("com.happysg.radar.block.behavior.networks.WeaponNetworkData"), "get", level);
            return Reflect.call(data, "getGroup", level.dimension(), mount) != null;
        } catch (RuntimeException e) {
            return false;
        }
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        TOLD.clear();
    }

    static final class Book extends SavedData {
        private final Map<String, Map<BlockPos, UUID>> by = new HashMap<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_radars");
        }

        Map<BlockPos, UUID> all(ServerLevel level) {
            return by.computeIfAbsent(Kit.dimension(level), k -> new HashMap<>());
        }

        void put(ServerLevel level, BlockPos at, UUID who) {
            all(level).put(at.immutable(), who);
            setDirty();
        }

        void drop(ServerLevel level, BlockPos at) {
            if (all(level).remove(at) != null) setDirty();
        }

        @Nullable
        UUID of(ServerLevel level, BlockPos at) {
            UUID who = all(level).get(at);
            if (who != null && level.isLoaded(at) && !ours(level.getBlockState(at))) { // gone since
                drop(level, at);
                return null;
            }
            return who;
        }

        List<BlockPos> here(ServerLevel level, UUID who) {
            return all(level).entrySet().stream().filter(e -> e.getValue().equals(who)).map(Map.Entry::getKey).toList();
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("All", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                b.by.computeIfAbsent(t.getString("Dimension"), k -> new HashMap<>()).put(BlockPos.of(t.getLong("Pos")), t.getUUID("Owner"));
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            by.forEach((d, m) -> m.forEach((q, who) -> {
                CompoundTag t = new CompoundTag();
                t.putString("Dimension", d);
                t.putLong("Pos", q.asLong());
                t.putUUID("Owner", who);
                l.add(t);
            }));
            tag.put("All", l);
            return tag;
        }
    }
}
