package net.hfstack.rallyguard.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hfstack.rallyguard.client.UniformLayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 2027-01-01: {@code /uniforme armadura oculta}: the armour is worn and protects, and isn't drawn. */
@Mixin(HumanoidArmorLayer.class)
public abstract class HideArmorMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void rallyguard$hide(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity e, float a, float b, float c, float d, float f, float g, CallbackInfo ci) {
        if (UniformLayer.hidesArmour(e)) ci.cancel();
    }
}
