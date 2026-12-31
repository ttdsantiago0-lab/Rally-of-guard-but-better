package net.hfstack.rallyguard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.friends.UniformRegistry;
import net.hfstack.rallyguard.friends.Uniforms;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

/**
 * 2026-12-30: the tabard of a guard whose owner chose a uniform ({@link Uniforms}): a cloth over the torso (and over the
 * armour) in the banner's colour, and the banner itself - colour and patterns, with vanilla's banner textures - hanging on
 * the chest and the back. A captain also wears golden shoulders and a golden belt.
 */
public final class UniformLayer extends RenderLayer<Guard, HumanoidModel<Guard>> {
    private static final ResourceLocation CLOTH =
            ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "textures/entity/tabard.png");
    private static final int GOLD = 0xFFFFC83D;
    /** Vanilla's flag is 20x40 pixels: 0.42 of it is 8.4 wide and 16.8 long, chest to mid thigh. */
    private static final float FLAG_SCALE = 0.42F;

    private final ModelPart torso;
    private final ModelPart belt;
    private final ModelPart shoulders;
    private final ModelPart flag;

    public UniformLayer(RenderLayerParent<Guard, HumanoidModel<Guard>> parent) {
        super(parent);
        ModelPart root = cloth().bakeRoot();
        torso = root.getChild("torso");
        belt = root.getChild("belt");
        shoulders = root.getChild("shoulders");
        flag = flag().bakeRoot().getChild("flag");
    }

    private static LayerDefinition cloth() {
        MeshDefinition mesh = new MeshDefinition();
        // Outer armour is inflated by 1.0: the cloth goes just over it.
        mesh.getRoot().addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.08F)), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("belt", CubeListBuilder.create().texOffs(0, 32)
                .addBox(-4.0F, 9.5F, -2.0F, 8.0F, 1.0F, 4.0F, new CubeDeformation(1.45F, 0.3F, 1.45F)), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("shoulders", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-8.0F, 0.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(1.2F, 0.4F, 1.2F))
                .texOffs(0, 40).mirror().addBox(4.0F, 0.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(1.2F, 0.4F, 1.2F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** The same box and UV as vanilla's banner flag, so its base and pattern textures fit. */
    private static LayerDefinition flag() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("flag", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-10.0F, 0.0F, -1.0F, 20.0F, 40.0F, 1.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, Guard guard, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (guard.isInvisible() || !RallyConfig.on(RallyConfig.UNIFORMS)) return;
        UniformRegistry.Uniform uniform = Uniforms.worn(guard.getOwnerId());
        if (uniform == null) return;
        int overlay = LivingEntityRenderer.getOverlayCoords(guard, 0.0F);
        HumanoidModel<Guard> model = getParentModel();
        pose.pushPose();
        model.body.translateAndRotate(pose);

        VertexConsumer cloth = buffers.getBuffer(RenderType.entityCutoutNoCull(CLOTH));
        torso.render(pose, cloth, light, overlay, uniform.base().getTextureDiffuseColor());
        if (Uniforms.captain(guard.getUUID())) {
            belt.render(pose, cloth, light, overlay, GOLD);
            shoulders.render(pose, cloth, light, overlay, GOLD);
        }

        // The skirt part swings away from the leg that is forward.
        float swing = guard.isPassenger() ? 0.0F : Math.abs(model.rightLeg.xRot) * 0.12F;
        hang(pose, buffers, light, uniform, false, swing);
        hang(pose, buffers, light, uniform, true, swing);
        pose.popPose();
    }

    private void hang(PoseStack pose, MultiBufferSource buffers, int light, UniformRegistry.Uniform uniform, boolean back, float swing) {
        pose.pushPose();
        if (back) pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
        pose.translate(0.0F, -0.5F / 16.0F, -3.12F / 16.0F);
        pose.mulPose(com.mojang.math.Axis.XP.rotation(-swing));
        pose.scale(FLAG_SCALE, FLAG_SCALE, FLAG_SCALE);
        BannerRenderer.renderPatterns(pose, buffers, light, OverlayTexture.NO_OVERLAY, flag, ModelBakery.BANNER_BASE, true,
                uniform.base(), uniform.patterns());
        pose.popPose();
    }

    /** Adds the layer to Guard Villagers' guard renderer (both of its models are humanoid). */
    @EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT)
    public static final class Setup {
        private Setup() {
        }

        @SubscribeEvent
        @SuppressWarnings({"unchecked", "rawtypes"})
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            for (var type : event.getEntityTypes()) { // mail for beasts: whatever isn't shaped like a person
                if (event.getRenderer(type) instanceof LivingEntityRenderer beast && beast.getModel() != null && !(beast.getModel() instanceof HumanoidModel)
                        && !(beast.getModel() instanceof net.minecraft.client.model.VillagerModel)) beast.addLayer(new BardingLayer(beast));
            }
            EntityRenderer<?> renderer = event.getRenderer(GuardEntityType.GUARD.get());
            if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HumanoidModel) {
                living.addLayer(new OutfitLayer((RenderLayerParent<Guard, HumanoidModel<Guard>>) living));
                living.addLayer(new UniformLayer((RenderLayerParent<Guard, HumanoidModel<Guard>>) living));
            }
        }
    }
}
