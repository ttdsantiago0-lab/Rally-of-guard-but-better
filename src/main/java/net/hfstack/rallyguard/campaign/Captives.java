package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.UUID;

/**
 * 2026-12-31: people somebody holds against their will. A raid that finds no Tribute may take a villager to the band's
 * camp, and a camp may have one of its own; {@code /mision rescatar} brings the nearest one home, whoever holds it. The
 * villager is always the same one: it travels as its own saved data and is never copied.
 */
final class Captives {
    private static final String TAG = "rallyguard:captive";
    static final int REWARD = 3;

    private Captives() {
    }

    static boolean is(@Nullable Entity e) {
        return e != null && e.getPersistentData().hasUUID(TAG);
    }

    static void hold(LivingEntity e, UUID by) {
        e.getPersistentData().putUUID(TAG, by);
    }

    static void release(Entity e) {
        e.getPersistentData().remove(TAG);
    }

    /** The nearest one within {@code reach} that isn't held by this player. */
    @Nullable
    static AbstractVillager near(ServerLevel level, Vec3 at, double reach, UUID player) {
        return level.getEntitiesOfClass(AbstractVillager.class, new AABB(at, at).inflate(reach), e -> e.isAlive() && is(e) && !e.isPassenger()
                && !player.equals(e.getPersistentData().getUUID(TAG))).stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(at))).orElse(null);
    }

    /** Takes a villager near {@code at} out of the world; its data, or null when there is nobody to take. */
    @Nullable
    static CompoundTag take(ServerLevel level, BlockPos at, UUID by) {
        AbstractVillager v = level.getEntitiesOfClass(AbstractVillager.class, new AABB(at).inflate(24.0D, 8.0D, 24.0D), e -> e.isAlive() && !e.isBaby() && !is(e) && e instanceof Villager
                && !e.isPassenger() && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(e)).stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(Vec3.atCenterOf(at)))).orElse(null);
        if (v == null) return null;
        v.stopSleeping();
        hold(v, by);
        CompoundTag tag = new CompoundTag();
        if (!v.save(tag)) return null;
        v.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        return tag;
    }

    /** With MCA installed, one of its people: it replaces vanilla villagers on sight and what we wrote on them would be lost. */
    @Nullable
    static AbstractVillager person(ServerLevel level) {
        Entity e = EntityType.byString(level.random.nextBoolean() ? "mca:male_villager" : "mca:female_villager").map(t -> (Entity) t.create(level)).orElseGet(() -> EntityType.VILLAGER.create(level));
        if (e instanceof net.minecraft.world.entity.Mob m) net.neoforged.neoforge.event.EventHooks.finalizeMobSpawn(m, level, level.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.EVENT, null);
        return e instanceof AbstractVillager v ? v : null;
    }

    static String name(ServerLevel level, CompoundTag tag) {
        String n = Travel.name(tag, level.registryAccess());
        return n.isEmpty() ? Kit.text("captive.someone").getString() : n;
    }

    /** Puts one in a cage at the camp: the one in {@code tag}, or somebody new when it is null. */
    static boolean cage(ServerLevel level, BlockPos camp, @Nullable CompoundTag tag, UUID by) {
        BlockPos c = Kit.ground(level, camp.getX() - 3, camp.getZ() + 3);
        if (c == null || Math.abs(c.getY() - camp.getY()) > 5) c = camp.above();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) Camps.put(level, c.offset(x, 0, z), Blocks.SPRUCE_FENCE.defaultBlockState());
        Vec3 at = Vec3.atBottomCenterOf(c);
        if (tag == null) {
            AbstractVillager v = person(level);
            if (v == null) return false;
            v.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            v.setPersistenceRequired();
            hold(v, by);
            return level.addFreshEntity(v);
        }
        if (tag.hasUUID("UUID") && level.getEntity(tag.getUUID("UUID")) != null) return true;
        Entity e = EntityType.loadEntityRecursive(tag.copy(), level, x -> {
            x.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            return x;
        });
        return e != null && level.addFreshEntity(e);
    }

    /** Home at last: gratitude is a little Tribute and a good name in the village. */
    static void home(ServerLevel level, LivingEntity v, UUID rescuer, BlockPos at) {
        release(v);
        Kit.drop(level, Vec3.atCenterOf(at), REWARD);
        ServerPlayer p = Kit.player(level.getServer(), rescuer);
        if (p != null) p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 20 * 60 * 10));
        Kit.tell(level.getServer(), rescuer, Kit.text("captive.thanks", v.getDisplayName(), REWARD).withStyle(ChatFormatting.GOLD));
        Chronicle.add(level, "rescue", Chronicle.playerName(level.getServer(), rescuer), v.getName().getString());
    }

    /** With the band gone nobody holds them any more. */
    static void freeAll(ServerLevel level, BlockPos camp, UUID band) {
        for (AbstractVillager v : level.getEntitiesOfClass(AbstractVillager.class, new AABB(camp).inflate(24.0D), e -> is(e) && band.equals(e.getPersistentData().getUUID(TAG)))) release(v);
    }
}
