package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** 2026-12-31 (David: more imposing): the ballista's bolt as what it is, two blocks of wood with an iron head. The game's arrow does the work inside it. */
public final class Bolts {
    private static final class Flight {
        ServerLevel level;
        AbstractArrow arrow;
        final List<Entity> seen = new ArrayList<>();
        int stuck;
    }

    private static final List<Flight> ALL = new ArrayList<>();

    static void follow(ServerLevel level, AbstractArrow arrow) {
        Flight f = new Flight();
        f.level = level;
        f.arrow = arrow;
        BlockState shaft = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z);
        f.seen.add(Relics.block(level, arrow.position(), shaft, 0.17F, 0.17F, 2.6F, -0.085F, -0.085F, -2.1F));
        f.seen.add(Relics.block(level, arrow.position(), Blocks.IRON_BLOCK.defaultBlockState(), 0.26F, 0.26F, 0.4F, -0.13F, -0.13F, 0.45F));
        f.seen.add(Relics.block(level, arrow.position(), Blocks.RED_WOOL.defaultBlockState(), 0.44F, 0.04F, 0.6F, -0.22F, -0.02F, -2.0F));
        f.seen.add(Relics.block(level, arrow.position(), Blocks.RED_WOOL.defaultBlockState(), 0.04F, 0.44F, 0.6F, -0.02F, -0.22F, -2.0F));
        f.seen.removeIf(java.util.Objects::isNull);
        Vec3 v = arrow.getDeltaMovement();
        place(f, arrow.position(), v);
        ALL.add(f);
    }

    private static void place(Flight f, Vec3 at, Vec3 v) {
        for (Entity e : f.seen) {
            e.setPos(at);
            if (v.lengthSqr() < 1.0E-4D) continue;
            e.setYRot((float) Math.toDegrees(Math.atan2(-v.x, v.z)));
            e.setXRot((float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        for (Flight f : ALL.isEmpty() ? List.<Flight>of() : List.copyOf(ALL)) {
            Vec3 v = f.arrow.getDeltaMovement();
            boolean done = f.arrow.isRemoved() || f.arrow.tickCount > 200;
            if (!done && f.stuck == 0 && v.lengthSqr() > 0.05D) {
                place(f, f.arrow.position(), v);
                continue;
            }
            if (f.stuck++ == 0) f.level.playSound(null, f.arrow.blockPosition(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.BLOCKS, 1.5F, 0.6F);
            if (f.stuck < 60 && !done) continue; // it stays there a while, standing in the ground
            f.seen.forEach(Entity::discard);
            f.arrow.discard();
            ALL.remove(f);
        }
    }

    /** Whoever it goes through is thrown back and can't run for a moment. */
    @SubscribeEvent
    public void onHurt(LivingDamageEvent.Post event) {
        Entity e = event.getSource().getDirectEntity();
        if (e == null || !e.getPersistentData().hasUUID("rallyguard:bolt") || !(event.getEntity().level() instanceof ServerLevel level) || Sides.friend(level, e.getPersistentData().getUUID("rallyguard:bolt"), event.getEntity())) return;
        Vec3 v = e.getDeltaMovement();
        event.getEntity().knockback(1.6D, -v.x, -v.z);
        event.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, event.getEntity().getX(), event.getEntity().getY(0.6D), event.getEntity().getZ(), 8, 0.2D, 0.2D, 0.2D, 0.2D);
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Flight f : ALL) f.seen.forEach(Entity::discard);
        ALL.clear();
    }
}
