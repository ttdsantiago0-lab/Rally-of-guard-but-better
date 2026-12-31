package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 2026-12-31 (David's idea): a parachute in the inventory - or in a guard's hands or pack - opens by itself in a fall of more than
 *  six blocks: a jump from an airship, or a flying mount shot down. One use of it per landing. */
public final class Parachutes {
    static final float OPENS = 6.0F;
    private static final Map<LivingEntity, Entity> OPEN = new HashMap<>();
    static int opened;

    static boolean flying(LivingEntity e) {
        return OPEN.containsKey(e);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (LivingEntity e : OPEN.isEmpty() ? List.<LivingEntity>of() : new ArrayList<>(OPEN.keySet())) if (e.level() == level || e.isRemoved()) glide(level, e);
        if (!RallyConfig.on(RallyConfig.PARACHUTES)) return;
        for (ServerPlayer p : level.players()) if (falling(p) && !p.isFallFlying() && !p.getAbilities().flying && !p.isSpectator() && !of(p).isEmpty()) open(level, p);
        if (level.getGameTime() % 2 == 0) for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) if (falling(g) && !of(g).isEmpty()) open(level, g);
    }

    private static boolean falling(LivingEntity e) {
        return e.fallDistance > OPENS && e.isAlive() && !e.onGround() && !e.isInWater() && !e.isPassenger() && !OPEN.containsKey(e) && !e.hasEffect(MobEffects.SLOW_FALLING);
    }

    private static ItemStack of(LivingEntity e) {
        for (ItemStack s : e.getHandSlots()) if (s.is(ModItems.PARACHUTE.get())) return s;
        if (e instanceof ServerPlayer p) {
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(ModItems.PARACHUTE.get())) return p.getInventory().getItem(i);
        } else if (e instanceof Guard g && g.level() instanceof ServerLevel level) {
            var pack = GuardPack.of(level, g.getUUID());
            for (int i = 0; i < pack.getContainerSize(); i++) if (pack.getItem(i).is(ModItems.PARACHUTE.get())) return pack.getItem(i);
        }
        return ItemStack.EMPTY;
    }

    private static void open(ServerLevel level, LivingEntity e) {
        Entity canopy = Relics.item(level, e.position(), new ItemStack(ModItems.CANOPY.get()), 3.4F, 2.75F);
        OPEN.put(e, canopy);
        e.setDeltaMovement(e.getDeltaMovement().multiply(1.0D, 0.25D, 1.0D));
        e.hurtMarked = true;
        Relics.sound(level, e.position(), SoundEvents.WOOL_PLACE, 0.5F);
        opened++;
        glide(level, e);
    }

    private static void glide(ServerLevel level, LivingEntity e) {
        Entity canopy = OPEN.get(e);
        if (e.isRemoved() || !e.isAlive() || e.onGround() || e.isInWater() || e.isPassenger() || e instanceof ServerPlayer p && (p.isFallFlying() || p.getAbilities().flying)) {
            OPEN.remove(e);
            if (canopy != null) canopy.discard();
            if (e.isRemoved()) return;
            e.removeEffect(MobEffects.SLOW_FALLING);
            e.fallDistance = 0.0F;
            ItemStack s = of(e);
            if (!s.isEmpty()) s.hurtAndBreak(1, level, e instanceof ServerPlayer p ? p : null, x -> {
            });
            return;
        }
        if (e.tickCount % 10 == 0 || !e.hasEffect(MobEffects.SLOW_FALLING)) e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false, false));
        if (e instanceof ServerPlayer p) ((net.hfstack.rallyguard.mixin.AirTimeAccessor) p.connection).rallyguard$setAirTime(0);
        e.fallDistance = 0.0F;
        if (canopy != null) {
            canopy.setPos(e.getX(), e.getY(), e.getZ());
            canopy.setYRot(e.getYRot());
        }
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        OPEN.values().forEach(c -> {
            if (c != null) c.discard();
        });
        OPEN.clear();
    }
}
