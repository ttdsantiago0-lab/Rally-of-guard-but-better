package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-30 (TRIBUTO.md §7): guards away from the loaded world. {@link #pack} takes a guard out of the level into its own
 * saved data and {@link #unpack} puts the very same one back (same UUID, so its squad, rank, backpack and story, which
 * Rally keeps by UUID, are untouched). It leaves the way a guard leaves with its chunk, never as a death. Guards whose
 * journey ended somewhere nobody is wait in {@link Waiting} until that place is loaded.
 */
public final class Travel {
    /** On a guard that is part of a caravan or a mission: other modules leave it alone. */
    public static final String BUSY = "rallyguard:busy";

    public static boolean busy(Guard g) {
        return g.getPersistentData().contains(BUSY);
    }

    public static void setBusy(Guard g, @Nullable String what) {
        if (what == null) g.getPersistentData().remove(BUSY);
        else g.getPersistentData().putString(BUSY, what);
    }

    /** Takes the guard out of the world; null if it can't be saved (dead, or already gone). */
    @Nullable
    public static CompoundTag pack(Guard g) {
        if (!g.isAlive() || g.isRemoved()) return null;
        g.stopRiding();
        g.ejectPassengers();
        CommandTargeting.disengage(g);
        CompoundTag tag = new CompoundTag();
        if (!g.save(tag)) return null;
        g.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        return tag;
    }

    @Nullable
    public static Guard unpack(ServerLevel level, CompoundTag tag, Vec3 at) {
        UUID id = tag.hasUUID("UUID") ? tag.getUUID("UUID") : null;
        if (id != null && level.getEntity(id) != null) return null; // it is already here: never two of the same
        Entity e = EntityType.loadEntityRecursive(tag.copy(), level, x -> {
            x.moveTo(at.x, at.y, at.z, x.getYRot(), x.getXRot());
            return x;
        });
        if (!(e instanceof Guard g) || !level.addFreshEntity(g)) return null;
        GuardModes.postHere(g);
        return g;
    }

    public static String name(CompoundTag tag, HolderLookup.Provider registries) {
        if (!tag.contains("CustomName", Tag.TAG_STRING)) return "";
        var c = net.minecraft.network.chat.Component.Serializer.fromJson(tag.getString("CustomName"), registries);
        return c == null ? "" : c.getString();
    }

    // ==== Waiting for a place to load ====

    record Stop(String dimension, BlockPos pos, CompoundTag guard) {
    }

    static final class Waiting extends SavedData {
        final List<Stop> stops = new ArrayList<>();

        static Waiting get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Waiting::new, Waiting::load, null), "rallyguard_waiting");
        }

        static Waiting load(CompoundTag tag, HolderLookup.Provider registries) {
            Waiting w = new Waiting();
            for (Tag x : tag.getList("Stops", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                w.stops.add(new Stop(t.getString("Dimension"), BlockPos.of(t.getLong("Pos")), t.getCompound("Guard")));
            }
            return w;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Stop s : stops) {
                CompoundTag t = new CompoundTag();
                t.putString("Dimension", s.dimension);
                t.putLong("Pos", s.pos.asLong());
                t.put("Guard", s.guard);
                l.add(t);
            }
            tag.put("Stops", l);
            return tag;
        }
    }

    /** Puts the guard down at {@code pos} now, or as soon as somebody loads the place. */
    public static void arrive(ServerLevel level, BlockPos pos, CompoundTag guard) {
        Waiting w = Waiting.get(level);
        w.stops.add(new Stop(Kit.dimension(level), pos, guard));
        w.setDirty();
        settle(level, w);
    }

    private static void settle(ServerLevel any, Waiting w) {
        for (Iterator<Stop> it = w.stops.iterator(); it.hasNext(); ) {
            Stop s = it.next();
            ServerLevel level = Kit.level(any.getServer(), s.dimension);
            if (level == null || !level.isPositionEntityTicking(s.pos)) continue;
            double x = s.pos.getX() + 0.5D + level.random.nextInt(5) - 2, z = s.pos.getZ() + 0.5D + level.random.nextInt(5) - 2;
            BlockPos floor = BlockPos.containing(x, s.pos.getY(), z);
            if (!level.getBlockState(floor).getCollisionShape(level, floor).isEmpty()) {
                x = s.pos.getX() + 0.5D;
                z = s.pos.getZ() + 0.5D;
            }
            Guard g = unpack(level, s.guard, new Vec3(x, s.pos.getY(), z));
            if (g != null) setBusy(g, null);
            it.remove();
            w.setDirty();
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 40 != 7) return;
        Waiting w = Waiting.get(event.getServer().overworld());
        if (!w.stops.isEmpty()) settle(event.getServer().overworld(), w);
    }
}
