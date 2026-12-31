package net.hfstack.rallyguard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.friends.Gladiators;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * 2026-12-31: mail on a beast: its own model once more, with a texture of rings and plates that lets its hide through. Any
 * model of any mod works, since a texture's coordinates go from 0 to 1 whatever its size is.
 */
public final class BardingLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation MAIL = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "textures/entity/beast_mail.png");

    public BardingLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        Gladiators.Mail m = e.isInvisible() ? null : Gladiators.mail(e);
        if (m == null) return;
        pose.pushPose();
        pose.translate(0.0F, 1.501F, 0.0F); // grow around the feet of the model
        pose.scale(1.025F, 1.02F, 1.025F);
        pose.translate(0.0F, -1.501F, 0.0F);
        getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(MAIL)), light, LivingEntityRenderer.getOverlayCoords(e, 0.0F), m.color);
        pose.popPose();
    }
}
