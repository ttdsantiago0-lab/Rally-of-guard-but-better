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
import net.minecraft.world.entity.LivingEntity;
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
public final class UniformLayer<T extends LivingEntity> extends RenderLayer<T, HumanoidModel<T>> {
    private static final ResourceLocation CLOTH =
            ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "textures/entity/tabard.png");
    private static final int GOLD = 0xFFFFC83D;
    /** Vanilla's flag is 20x40 pixels: 0.42 of it is 8.4 wide and 16.8 long, chest to mid thigh. */
    private static final float FLAG_SCALE = 0.42F;

    private final ModelPart torso;
    private final ModelPart belt;
    private final ModelPart shoulders;
    private final ModelPart flag;

    public UniformLayer(RenderLayerParent<T, HumanoidModel<T>> parent) {
        super(parent);
        ModelPart root = cloth().bakeRoot();
        torso = root.getChild("torso");
        belt = root.getChild("belt");
        shoulders = root.getChild("shoulders");
        flag = flag().bakeRoot().getChild("flag");
        near = clothes(false).bakeRoot();
        far = clothes(true).bakeRoot();
        gear = gear().bakeRoot();
    }

    // ==== 2027-01-01: whole dresses ====

    private final ModelPart near, far, gear;
    private static final java.util.Map<Tailor.Order, ResourceLocation[]> SEWN = new java.util.LinkedHashMap<>(64, 0.75F, true);
    private static int sheets;

    /** What {@code e} wears, or null: a guard its owner's, a player his own when he asked for it. */
    @javax.annotation.Nullable
    public static UniformRegistry.Uniform of(LivingEntity e) {
        if (!RallyConfig.on(RallyConfig.UNIFORMS)) return null;
        if (e instanceof Guard g) return Uniforms.worn(g.getOwnerId());
        UniformRegistry.Uniform u = e instanceof net.minecraft.world.entity.player.Player ? Uniforms.worn(e.getUUID()) : null;
        return u != null && u.self() ? u : null;
    }

    /** {@code mixin/HideArmorMixin}. */
    public static boolean hidesArmour(LivingEntity e) {
        UniformRegistry.Uniform u = e instanceof Guard || e instanceof net.minecraft.world.entity.player.Player ? of(e) : null;
        return u != null && u.cut() != UniformRegistry.Cut.BANNER && u.armour() == UniformRegistry.Armour.HIDDEN;
    }

    /** {@code mixin/GuardModelMixin}: what the villagers' leather would stick out of. */
    public static boolean dressed(LivingEntity e) {
        UniformRegistry.Uniform u = of(e);
        return u != null && u.cut() != UniformRegistry.Cut.BANNER;
    }

    private static boolean plated(LivingEntity e, net.minecraft.world.entity.EquipmentSlot s) {
        return e.getItemBySlot(s).getItem() instanceof net.minecraft.world.item.ArmorItem;
    }

    private static LayerDefinition clothes(boolean over) {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        float a = over ? 1.12F : 0.38F;
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(a)), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(a - 0.08F)), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(a - 0.08F)), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.26F)), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.ZERO);
        root.addOrReplaceChild("right_skirt", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(a + 0.07F, 0.1F, a + 0.07F)), PartPose.ZERO);
        root.addOrReplaceChild("left_skirt", CubeListBuilder.create().texOffs(16, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(a + 0.06F, 0.1F, a + 0.06F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Every box at the place {@link Tailor} paints it. Hats sit on a villager's head, ten high. */
    private static LayerDefinition gear() {
        MeshDefinition mesh = new MeshDefinition();
        var r = mesh.getRoot();
        r.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.35F, -0.1F, 0.35F)), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.07F, 0.0F, 0.0F));
        r.addOrReplaceChild("beret", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.2F, -0.35F, 0.2F)), PartPose.offsetAndRotation(-0.6F, -9.7F, 0.2F, -0.04F, 0.0F, -0.11F));
        r.addOrReplaceChild("kepi", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(-0.75F, 0.25F, -0.75F)), PartPose.offsetAndRotation(0.0F, -11.0F, 0.3F, 0.16F, 0.0F, 0.0F));
        r.addOrReplaceChild("band", CubeListBuilder.create().texOffs(0, 13).addBox(-4.0F, -11.2F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.5F, 0.0F, 0.5F)), PartPose.ZERO);
        r.addOrReplaceChild("low_band", CubeListBuilder.create().texOffs(0, 13).addBox(-4.0F, -11.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.45F, -0.5F, 0.45F)), PartPose.ZERO);
        r.addOrReplaceChild("visor", CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 1.0F, 3.0F, new CubeDeformation(0.2F, -0.25F, 0.0F)), PartPose.offsetAndRotation(0.0F, -9.0F, -4.3F, 0.35F, 0.0F, 0.0F));
        r.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(0, 24).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.75F)), PartPose.ZERO);
        r.addOrReplaceChild("scarf", CubeListBuilder.create().texOffs(0, 24).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.3F)), PartPose.ZERO);
        r.addOrReplaceChild("iron", CubeListBuilder.create().texOffs(0, 24).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(1.12F)), PartPose.ZERO);
        r.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(32, 24).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 7.0F, 6.0F, new CubeDeformation(0.9F, 0.55F, 0.35F)), PartPose.offset(0.0F, -0.35F, 0.0F));
        r.addOrReplaceChild("helmet", CubeListBuilder.create().texOffs(0, 42).addBox(-4.5F, -12.0F, -4.5F, 9.0F, 6.0F, 9.0F, new CubeDeformation(0.35F, 0.0F, 0.35F)), PartPose.ZERO);
        r.addOrReplaceChild("goggles", CubeListBuilder.create().texOffs(40, 4).addBox(-4.0F, -10.6F, -5.7F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.1F)), PartPose.ZERO);
        r.addOrReplaceChild("pack", CubeListBuilder.create().texOffs(36, 42).addBox(-3.0F, 1.5F, 2.5F, 6.0F, 7.0F, 3.0F, new CubeDeformation(0.15F)), PartPose.ZERO);
        r.addOrReplaceChild("roll", CubeListBuilder.create().texOffs(36, 52).addBox(-4.0F, -1.4F, 2.6F, 8.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.ZERO);
        r.addOrReplaceChild("pouches", CubeListBuilder.create().texOffs(40, 7).addBox(-4.3F, 9.6F, -3.9F, 3.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(40, 7).addBox(1.3F, 9.6F, -3.9F, 3.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.ZERO);
        r.addOrReplaceChild("satchel", CubeListBuilder.create().texOffs(52, 14).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(5.0F, 9.0F, 0.5F, 0.0F, 1.5708F, 0.0F));
        r.addOrReplaceChild("plume", CubeListBuilder.create().texOffs(54, 7).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, -12.4F, -3.6F));
        r.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(54, 7).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, -10.8F, 0.0F));
        r.addOrReplaceChild("right_shoulder", CubeListBuilder.create().texOffs(33, 13).addBox(-3.9F, -2.9F, -2.0F, 5.0F, 1.0F, 4.0F, new CubeDeformation(0.0F, -0.15F, 0.1F)), PartPose.ZERO);
        r.addOrReplaceChild("left_shoulder", CubeListBuilder.create().texOffs(33, 13).mirror().addBox(-1.1F, -2.9F, -2.0F, 5.0F, 1.0F, 4.0F, new CubeDeformation(0.0F, -0.15F, 0.1F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static ResourceLocation[] sew(Tailor.Order o) {
        ResourceLocation[] had = SEWN.get(o);
        if (had != null) return had;
        var textures = net.minecraft.client.Minecraft.getInstance().getTextureManager();
        if (SEWN.size() >= 256) { // the one that nobody has worn for longest
            var oldest = SEWN.entrySet().iterator().next();
            for (ResourceLocation r : oldest.getValue()) textures.release(r);
            SEWN.remove(oldest.getKey());
        }
        ResourceLocation[] made = new ResourceLocation[2];
        for (int k = 0; k < 2; k++) {
            int[] px = k == 0 ? Tailor.clothes(o) : Tailor.gear(o);
            var image = new com.mojang.blaze3d.platform.NativeImage(Tailor.SIZE, Tailor.SIZE, true);
            for (int i = 0; i < px.length; i++) image.setPixelRGBA(i % Tailor.SIZE, i / Tailor.SIZE, px[i] & 0xFF00FF00 | (px[i] & 0xFF) << 16 | px[i] >> 16 & 0xFF);
            made[k] = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "uniform/" + sheets++);
            textures.register(made[k], new net.minecraft.client.renderer.texture.DynamicTexture(image));
        }
        SEWN.put(o, made);
        return made;
    }

    /** The cloth's colour and the two most seen ones of the drawing on the banner. */
    private static int[] colours(UniformRegistry.Uniform u) {
        int base = u.base().getTextureDiffuseColor(), trim = 0, extra = 0;
        for (var l : u.patterns().layers()) {
            int c = l.color().getTextureDiffuseColor();
            if (c == base) continue;
            if (trim == 0) trim = c;
            else if (c != trim && extra == 0) extra = c;
        }
        int light = (base >> 16 & 255) * 3 + (base >> 8 & 255) * 6 + (base & 255);
        if (trim == 0) trim = light > 1500 ? 0xFF2B2B33 : 0xFFC9B37A;
        return new int[]{base, trim, extra == 0 ? trim : extra};
    }

    private void dress(PoseStack pose, MultiBufferSource buffers, int light, T e, UniformRegistry.Uniform u) {
        HumanoidModel<T> m = getParentModel();
        boolean player = e instanceof net.minecraft.world.entity.player.Player;
        net.hfstack.rallyguard.friends.Badge b = player ? new net.hfstack.rallyguard.friends.Badge(5, net.hfstack.rallyguard.friends.Badge.Trade.NONE, 6, true) : net.hfstack.rallyguard.friends.Badge.of(e);
        boolean shown = u.armour() != UniformRegistry.Armour.HIDDEN, over = u.armour() == UniformRegistry.Armour.OVER;
        boolean chest = shown && plated(e, net.minecraft.world.entity.EquipmentSlot.CHEST), legs = shown && (plated(e, net.minecraft.world.entity.EquipmentSlot.LEGS) || plated(e, net.minecraft.world.entity.EquipmentSlot.FEET));
        boolean head = !e.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty() && (shown || !plated(e, net.minecraft.world.entity.EquipmentSlot.HEAD));
        int[] c = colours(u);
        int cut = u.cut().ordinal(), trade = b.trade().ordinal(), overlay = LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        ResourceLocation[] bare = sew(new Tailor.Order(cut, c[0], c[1], c[2], b.rank(), trade, b.medals(), b.captain(), false));
        ResourceLocation[] plate = over && (chest || head || legs) ? sew(new Tailor.Order(cut, c[0], c[1], c[2], b.rank(), trade, b.medals(), b.captain(), true)) : bare;
        ModelPart cloth = chest && over ? far : near;
        VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(chest && over ? plate[0] : bare[0]));
        put(pose, v, light, overlay, m.body, cloth, "body");
        put(pose, v, light, overlay, m.rightArm, cloth, "right_arm");
        put(pose, v, light, overlay, m.leftArm, cloth, "left_arm");
        put(pose, v, light, overlay, m.rightLeg, cloth, "right_skirt");
        put(pose, v, light, overlay, m.leftLeg, cloth, "left_skirt");
        if (!legs) {
            v = buffers.getBuffer(RenderType.entityCutoutNoCull(bare[0]));
            put(pose, v, light, overlay, m.rightLeg, near, "right_leg");
            put(pose, v, light, overlay, m.leftLeg, near, "left_leg");
        }

        boolean hooded = trade == Tailor.SNIPER || trade == Tailor.MAGE || trade == Tailor.NECROMANCER;
        boolean short_ = player || !(m instanceof tallestegg.guardvillagers.client.models.GuardModel); // a player's head is eight high
        v = buffers.getBuffer(RenderType.entityCutoutNoCull(head && over ? plate[1] : bare[1]));
        pose.pushPose();
        m.head.translateAndRotate(pose);
        if (short_) pose.translate(0.0F, 2.0F / 16.0F, 0.0F);
        if (head) {
            if (over && plated(e, net.minecraft.world.entity.EquipmentSlot.HEAD)) {
                gear.getChild("iron").render(pose, v, light, overlay);
                if (b.captain() || b.rank() >= 4) gear.getChild("crest").render(pose, v, light, overlay);
            }
        } else if (hooded) gear.getChild("hood").render(pose, v, light, overlay);
        else {
            switch (u.cut()) {
                case DRESS -> parts(pose, v, light, overlay, "band", "crown", "visor");
                case LINE -> {
                    parts(pose, v, light, overlay, "band", "kepi", "visor");
                    if (b.captain() || b.rank() >= 3) gear.getChild("plume").render(pose, v, light, overlay);
                }
                case FIELD -> parts(pose, v, light, overlay, "low_band", "beret");
                default -> parts(pose, v, light, overlay, "helmet", "goggles", "scarf");
            }
            if (trade == Tailor.ENGINEER && u.cut() != UniformRegistry.Cut.TACTICAL) gear.getChild("goggles").render(pose, v, light, overlay);
        }
        pose.popPose();

        v = buffers.getBuffer(RenderType.entityCutoutNoCull(bare[1]));
        pose.pushPose();
        m.body.translateAndRotate(pose);
        if (hooded || trade == Tailor.GUNNER || trade == Tailor.RIDER) gear.getChild("mantle").render(pose, v, light, overlay);
        boolean bow = m instanceof tallestegg.guardvillagers.client.models.GuardModel g && g.quiver.visible;
        boolean back = e.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem() instanceof net.minecraft.world.item.ElytraItem;
        if (!hooded && !bow && !back && !b.captain() && (u.cut() == UniformRegistry.Cut.LINE || u.cut() == UniformRegistry.Cut.TACTICAL || u.cut() == UniformRegistry.Cut.FIELD && b.rank() > 0)) parts(pose, v, light, overlay, "pack", "roll");
        if (trade == Tailor.ENGINEER || trade == Tailor.BOMBER || u.cut() == UniformRegistry.Cut.TACTICAL || u.cut() == UniformRegistry.Cut.FIELD) gear.getChild("pouches").render(pose, v, light, overlay);
        if (trade == Tailor.MEDIC || trade == Tailor.ENGINEER) gear.getChild("satchel").render(pose, v, light, overlay);
        pose.popPose();
        if (!hooded && trade != Tailor.GUNNER && trade != Tailor.RIDER && (b.captain() || b.rank() >= 3 || u.cut() == UniformRegistry.Cut.LINE) && (!chest || over)) {
            pose.pushPose();
            m.rightArm.translateAndRotate(pose);
            if (chest) pose.scale(1.28F, 1.28F, 1.28F);
            gear.getChild("right_shoulder").render(pose, v, light, overlay);
            pose.popPose();
            pose.pushPose();
            m.leftArm.translateAndRotate(pose);
            if (chest) pose.scale(1.28F, 1.28F, 1.28F);
            gear.getChild("left_shoulder").render(pose, v, light, overlay);
            pose.popPose();
        }
        patch(pose, buffers, light, m, u, e, chest && over);
    }

    private static void put(PoseStack pose, VertexConsumer v, int light, int overlay, ModelPart limb, ModelPart from, String name) {
        pose.pushPose();
        limb.translateAndRotate(pose);
        from.getChild(name).render(pose, v, light, overlay);
        pose.popPose();
    }

    private void parts(PoseStack pose, VertexConsumer v, int light, int overlay, String... names) {
        for (String n : names) gear.getChild(n).render(pose, v, light, overlay);
    }

    /** The banner itself, whole drawing, as a patch high on the right sleeve: only from close by. */
    private void patch(PoseStack pose, MultiBufferSource buffers, int light, HumanoidModel<T> m, UniformRegistry.Uniform u, T e, boolean plated) {
        var eye = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (e.distanceToSqr(eye) > 20.0D * 20.0D) return;
        pose.pushPose();
        m.rightArm.translateAndRotate(pose);
        pose.translate((plated ? -4.15F : -3.4F) / 16.0F, -1.6F / 16.0F, 0.0F);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
        pose.scale(0.105F, 0.072F, 0.05F);
        BannerRenderer.renderPatterns(pose, buffers, light, OverlayTexture.NO_OVERLAY, flag, ModelBakery.BANNER_BASE, true, u.base(), u.patterns());
        pose.popPose();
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
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T guard, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (guard.isInvisible()) return;
        UniformRegistry.Uniform uniform = of(guard);
        if (uniform == null) return;
        if (uniform.cut() != UniformRegistry.Cut.BANNER) {
            dress(pose, buffers, light, guard, uniform);
            return;
        }
        int overlay = LivingEntityRenderer.getOverlayCoords(guard, 0.0F);
        HumanoidModel<T> model = getParentModel();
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
                living.addLayer(new UniformLayer<>((RenderLayerParent<Guard, HumanoidModel<Guard>>) living));
            }
            for (var skin : event.getSkins()) if (event.getSkin(skin) instanceof LivingEntityRenderer player && player.getModel() instanceof HumanoidModel) player.addLayer(new UniformLayer<>((RenderLayerParent) player));
        }
    }
}
