package net.hfstack.rallyguard.client;

import com.mojang.blaze3d.shaders.FogShape;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** 2026-12-31: what it is like inside somebody else's simoom: sand in the eyes and nothing beyond a few blocks. */
@EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT)
public final class SandstormFog {
    private static float thick;

    private SandstormFog() {
    }

    private static boolean inside() {
        return Minecraft.getInstance().getCameraEntity() instanceof LivingEntity e && e.hasEffect(ModEffects.SANDSTORM);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        thick = Mth.clamp(thick + (inside() ? 0.05F : -0.03F), 0.0F, 1.0F);
        if (thick < 0.2F || mc.getCameraEntity() == null) return;
        var sand = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        var r = mc.level.random;
        for (int i = 0; i < 14; i++) mc.level.addParticle(sand, mc.getCameraEntity().getX() + (r.nextDouble() - 0.5D) * 14.0D, mc.getCameraEntity().getEyeY() + (r.nextDouble() - 0.3D) * 6.0D,
                mc.getCameraEntity().getZ() + (r.nextDouble() - 0.5D) * 14.0D, 0.25D, 0.0D, 0.1D);
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        if (thick <= 0.0F) return;
        float far = Mth.lerp(thick, event.getFarPlaneDistance(), 9.0F);
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), Mth.lerp(thick, event.getNearPlaneDistance(), 1.0F)));
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onColor(ViewportEvent.ComputeFogColor event) {
        if (thick <= 0.0F) return;
        event.setRed(Mth.lerp(thick, event.getRed(), 0.80F));
        event.setGreen(Mth.lerp(thick, event.getGreen(), 0.64F));
        event.setBlue(Mth.lerp(thick, event.getBlue(), 0.38F));
    }
}
