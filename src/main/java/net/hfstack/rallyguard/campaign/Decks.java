package net.hfstack.rallyguard.campaign;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 2027-01-01: the moving structures of Sable (the ships of Create Aeronautics), by name. Their blocks are kept in a far
 * corner of the same level ("the plot") and drawn elsewhere: a block of a ship has an ordinary {@link BlockPos} there, and
 * {@link #world} says where it is seen. Without Sable, everything answers "no ship" and a place is where it is.
 */
final class Decks {
    private static Object helper;
    private static Method containing, intersecting, project;
    private static java.lang.reflect.Constructor<?> box;
    private static boolean looked;

    private Decks() {
    }

    static boolean ready() {
        if (!looked) {
            looked = true;
            if (ModList.get().isLoaded("sable")) try {
                Class<?> c = Class.forName("dev.ryanhcode.sable.companion.SableCompanion"), b = Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3dc");
                helper = c.getField("INSTANCE").get(null);
                containing = c.getMethod("getContaining", Level.class, Vec3i.class);
                intersecting = c.getMethod("getAllIntersecting", Level.class, b);
                project = c.getMethod("projectOutOfSubLevel", Level.class, Vec3.class);
                box = Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3d").getConstructor(AABB.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                helper = null;
            }
        }
        return helper != null;
    }

    /** The ship that block belongs to. */
    @Nullable
    static Object at(Level level, BlockPos p) {
        if (!ready()) return null;
        try {
            return containing.invoke(helper, level, p);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    static List<Object> near(Level level, AABB where) {
        List<Object> out = new ArrayList<>();
        if (ready()) try {
            for (Object s : (Iterable<?>) intersecting.invoke(helper, level, box.newInstance(where))) out.add(s);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return out;
        }
        return out;
    }

    /** Where a place is seen: the same, unless it is on a ship. */
    static Vec3 world(Level level, Vec3 v) {
        if (!ready()) return v;
        try {
            return (Vec3) project.invoke(helper, level, v);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return v;
        }
    }

    static Vec3 world(Level level, BlockPos p) {
        return world(level, Vec3.atCenterOf(p));
    }

    static UUID id(Object ship) {
        return (UUID) Reflect.call(ship, "getUniqueId");
    }

    /** Its box in the world. */
    static AABB bounds(Object ship) {
        Object b = Reflect.call(ship, "boundingBox");
        return (AABB) Reflect.call(b, "toMojang");
    }

    /** Where its centre of mass is. */
    static Vec3 centre(Object ship) {
        org.joml.Vector3dc v = (org.joml.Vector3dc) Reflect.call(Reflect.call(ship, "logicalPose"), "position");
        return new Vec3(v.x(), v.y(), v.z());
    }

    /** A direction of its deck, as it points in the world now. */
    static Vec3 turned(Object ship, Vec3 deck) {
        return (Vec3) Reflect.call(Reflect.call(ship, "logicalPose"), "transformNormal", deck);
    }

    /** Everything aboard that does something. */
    static List<BlockEntity> machines(ServerLevel level, Object ship) {
        List<BlockEntity> out = new ArrayList<>();
        Object b = Reflect.call(Reflect.call(ship, "getPlot"), "getBoundingBox");
        if (b == null) return out;
        int x0 = SectionPos.blockToSectionCoord((int) Reflect.call(b, "minX")), x1 = SectionPos.blockToSectionCoord((int) Reflect.call(b, "maxX"));
        int z0 = SectionPos.blockToSectionCoord((int) Reflect.call(b, "minZ")), z1 = SectionPos.blockToSectionCoord((int) Reflect.call(b, "maxZ"));
        if ((long) (x1 - x0 + 1) * (z1 - z0 + 1) > 1024L) return out;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if (level.getChunk(x, z) instanceof LevelChunk c) out.addAll(c.getBlockEntities().values());
        return out;
    }

    /** Whose it is, when somebody has claimed it with Aero Claims. */
    @Nullable
    static UUID owner(Object ship) {
        if (!ModList.get().isLoaded("aeroclaims")) return null;
        try {
            Object r = Reflect.callStatic(Reflect.type("com.mapter.aeroclaims.sublevel.RegisteredSublevelManager"), "getRegistration", Reflect.callStatic(Reflect.type("com.mapter.aeroclaims.sublevel.SableShipUtils"), "getShipId", ship));
            Object o = r == null ? null : Reflect.get(r, "ownerUuid");
            return o == null ? null : UUID.fromString((String) o);
        } catch (RuntimeException | LinkageError e) {
            return null;
        }
    }
}
