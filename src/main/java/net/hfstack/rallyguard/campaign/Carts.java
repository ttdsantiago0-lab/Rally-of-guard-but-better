package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

/**
 * 2026-12-31: the cart a caravan's mule pulls. Only something to look at: a handful of vanilla block displays that trail
 * the mule, with as many crates on it as it carries. No collision, no model of our own, nothing for a client to install.
 */
public final class Carts {
    private static final String TAG = "rallyguard:cart";
    private static final int EVERY = 2;
    private static final double SHAFT = 2.3D;

    private static final class Cart {
        final List<Entity> parts = new ArrayList<>();
        Vec3 at;
    }

    private static final Map<Mule, Cart> CARTS = new HashMap<>();

    static void hitch(ServerLevel level, Mule mule, int load) {
        Cart c = new Cart();
        c.at = mule.position().subtract(mule.getForward().multiply(1, 0, 1).normalize().scale(SHAFT));
        BlockState axle = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.X);
        // x across, y up, z ahead (towards the mule); each part: block, size, corner
        part(level, c, Blocks.SPRUCE_PLANKS.defaultBlockState(), 1.3F, 0.12F, 1.9F, -0.65F, 0.55F, -0.95F);
        part(level, c, Blocks.SPRUCE_PLANKS.defaultBlockState(), 0.1F, 0.35F, 1.9F, -0.7F, 0.67F, -0.95F);
        part(level, c, Blocks.SPRUCE_PLANKS.defaultBlockState(), 0.1F, 0.35F, 1.9F, 0.6F, 0.67F, -0.95F);
        part(level, c, axle, 1.7F, 0.14F, 0.14F, -0.85F, 0.42F, -0.07F);
        part(level, c, Blocks.DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.X), 0.12F, 0.95F, 0.95F, -0.9F, 0.0F, -0.475F);
        part(level, c, Blocks.DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.X), 0.12F, 0.95F, 0.95F, 0.78F, 0.0F, -0.475F);
        part(level, c, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z), 0.1F, 0.1F, 1.7F, -0.5F, 0.6F, 0.9F);
        part(level, c, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z), 0.1F, 0.1F, 1.7F, 0.4F, 0.6F, 0.9F);
        int crates = Mth.clamp((load + 48) / 49, 1, 4);
        for (int i = 0; i < crates; i++) part(level, c, ModBlocks.SEALED_TRIBUTE.get().defaultBlockState(), 0.55F, 0.55F, 0.55F, i % 2 == 0 ? -0.58F : 0.03F, 0.67F, i < 2 ? 0.2F : -0.6F);
        CARTS.put(mule, c);
    }

    private static void part(ServerLevel level, Cart c, BlockState s, float sx, float sy, float sz, float x, float y, float z) {
        Entity e = EntityType.BLOCK_DISPLAY.create(level);
        if (e == null) return;
        CompoundTag t = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(s));
        CompoundTag shape = new CompoundTag();
        shape.put("translation", floats(x, y, z));
        shape.put("scale", floats(sx, sy, sz));
        shape.put("left_rotation", floats(0, 0, 0, 1));
        shape.put("right_rotation", floats(0, 0, 0, 1));
        t.put("transformation", shape);
        t.putInt("teleport_duration", EVERY + 1);
        t.putFloat("view_range", 1.5F);
        e.load(t);
        e.setPos(c.at);
        e.getPersistentData().putBoolean(TAG, true);
        if (level.addFreshEntity(e)) c.parts.add(e);
    }

    private static ListTag floats(float... f) {
        ListTag l = new ListTag();
        for (float x : f) l.add(FloatTag.valueOf(x));
        return l;
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (CARTS.isEmpty() || event.getServer().getTickCount() % EVERY != 0) return;
        for (Mule m : List.copyOf(CARTS.keySet())) {
            Cart c = CARTS.get(m);
            if (m.isRemoved() || !m.isAlive()) {
                unhitch(c);
                CARTS.remove(m);
                continue;
            }
            Vec3 pull = m.position().subtract(c.at).multiply(1, 0, 1);
            if (pull.lengthSqr() > 64.0D || pull.lengthSqr() < 1.0E-4D) pull = m.getForward().multiply(1, 0, 1); // it was moved
            Vec3 next = m.position().subtract(pull.normalize().scale(SHAFT));
            c.at = new Vec3(next.x, Mth.lerp(0.35D, c.at.y, floor((ServerLevel) m.level(), next, m.getY())), next.z);
            float yaw = (float) Math.toDegrees(Math.atan2(-pull.x, pull.z));
            for (Entity e : c.parts) {
                e.setPos(c.at);
                e.setYRot(yaw);
            }
        }
    }

    private static double floor(ServerLevel level, Vec3 at, double y) {
        for (int dy = 1; dy >= -2; dy--) {
            BlockPos p = BlockPos.containing(at.x, y + dy, at.z);
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (!shape.isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) return p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
        }
        return y;
    }

    private static void unhitch(Cart c) {
        c.parts.forEach(Entity::discard);
    }

    /** One saved with the world by accident is not anybody's. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && event.getEntity().getPersistentData().contains(TAG)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        CARTS.values().forEach(Carts::unhitch);
        CARTS.clear();
    }

    /** Development: how far the cart is behind this mule, or -1. */
    static double behind(Entity mule) {
        Cart c = mule instanceof Mule m ? CARTS.get(m) : null;
        return c == null || c.parts.size() < 9 ? -1.0D : Kit.flat(c.at, mule.position());
    }
}
