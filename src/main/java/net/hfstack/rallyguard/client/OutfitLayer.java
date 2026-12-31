package net.hfstack.rallyguard.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.faction.Look;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.slf4j.LoggerFactory;
import tallestegg.guardvillagers.common.entities.Guard;

import java.io.Reader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 2026-12-31: a faction's outfit on a guard ({@link Look}). The pieces (boxes per body part, and the rank that wears each)
 * come from {@code assets/rallyguard/outfits/<culture>.json}, made with the texture by {@code art/outfits.py}; read again with
 * every resource reload, when the layer is created.
 */
public final class OutfitLayer extends RenderLayer<Guard, HumanoidModel<Guard>> {
    private static final ResourceLocation RIBBON = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "textures/entity/tabard.png");

    private record Piece(ModelPart part, String on, int tiers, String anim, float xRot, boolean glows) {
    }

    private record Outfit(ResourceLocation texture, ResourceLocation glow, List<Piece> pieces) {
    }

    private final Map<Culture, Outfit> outfits = new EnumMap<>(Culture.class);
    private final ModelPart ribbon;

    public OutfitLayer(RenderLayerParent<Guard, HumanoidModel<Guard>> parent) {
        super(parent);
        for (Culture c : Culture.values()) {
            Outfit o = read(c.name().toLowerCase(Locale.ROOT));
            if (o != null) outfits.put(c, o);
        }
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("r", CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 1.0F, -2.0F, 4.0F, 1.6F, 4.0F, new CubeDeformation(1.05F, 0.2F, 1.05F))
                .texOffs(0, 32).addBox(2.8F, 1.4F, -0.8F, 0.4F, 5.0F, 1.6F, new CubeDeformation(0.6F, 0.2F, 0.0F)), PartPose.ZERO);
        ribbon = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("r");
    }

    private static Outfit read(String name) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "outfits/" + name + ".json");
        try (Reader in = Minecraft.getInstance().getResourceManager().openAsReader(file)) {
            JsonObject root = JsonParser.parseReader(in).getAsJsonObject();
            int size = root.get("size").getAsInt();
            List<Piece> pieces = new ArrayList<>();
            for (JsonElement e : root.getAsJsonArray("boxes")) {
                JsonObject b = e.getAsJsonObject();
                float[] from = floats(b, "from"), dim = floats(b, "size"), pivot = floats(b, "pivot"), rot = floats(b, "rot"), uv = floats(b, "uv");
                MeshDefinition mesh = new MeshDefinition();
                mesh.getRoot().addOrReplaceChild("p", CubeListBuilder.create().texOffs((int) uv[0], (int) uv[1])
                                .addBox(from[0], from[1], from[2], dim[0], dim[1], dim[2], new CubeDeformation(b.get("inflate").getAsFloat())),
                        PartPose.offsetAndRotation(pivot[0], pivot[1], pivot[2], rot[0] * Mth.DEG_TO_RAD, rot[1] * Mth.DEG_TO_RAD, rot[2] * Mth.DEG_TO_RAD));
                int tiers = 0;
                for (JsonElement t : b.getAsJsonArray("tiers")) tiers |= 1 << t.getAsInt();
                pieces.add(new Piece(LayerDefinition.create(mesh, size, size).bakeRoot().getChild("p"), b.get("part").getAsString(), tiers, b.get("anim").getAsString(), rot[0] * Mth.DEG_TO_RAD, b.get("glow").getAsBoolean()));
            }
            return new Outfit(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "textures/entity/outfit_" + name + ".png"),
                    root.get("glow").getAsBoolean() ? ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "textures/entity/outfit_" + name + "_glow.png") : null, pieces);
        } catch (Exception x) {
            LoggerFactory.getLogger("rallyguard").warn("[rallyguard] outfit {} can't be read: {}", name, x.toString());
            return null;
        }
    }

    private static float[] floats(JsonObject o, String key) {
        JsonArray a = o.getAsJsonArray(key);
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat();
        return f;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, Guard guard, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (guard.isInvisible()) return;
        Look.Worn worn = Look.of(guard);
        Outfit o = worn == null ? null : outfits.get(worn.culture());
        if (o == null) return;
        HumanoidModel<Guard> m = getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(guard, 0.0F);
        float stride = Math.max(Math.abs(m.rightLeg.xRot), Math.abs(m.leftLeg.xRot));
        VertexConsumer cloth = buffers.getBuffer(RenderType.entityCutoutNoCull(o.texture));
        for (Piece p : o.pieces) if ((p.tiers >> worn.tier() & 1) != 0) draw(pose, cloth, light, overlay, m, p, guard, stride, limbSwingAmount, ageInTicks, 0xFFFFFFFF);
        if (worn.mark().color != 0) {
            pose.pushPose();
            m.leftArm.translateAndRotate(pose);
            ribbon.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(RIBBON)), light, overlay, worn.mark().color);
            pose.popPose();
        }
        if (o.glow == null) return;
        VertexConsumer shine = buffers.getBuffer(RenderType.eyes(o.glow));
        for (Piece p : o.pieces) if (p.glows && (p.tiers >> worn.tier() & 1) != 0) draw(pose, shine, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, m, p, guard, stride, limbSwingAmount, ageInTicks, 0xFFFFFFFF);
    }

    private static void draw(PoseStack pose, VertexConsumer to, int light, int overlay, HumanoidModel<Guard> m, Piece p, Guard g, float stride, float speed, float age, int color) {
        pose.pushPose();
        (switch (p.on) {
            case "head" -> m.head;
            case "right_arm" -> m.rightArm;
            case "left_arm" -> m.leftArm;
            case "right_leg" -> m.rightLeg;
            case "left_leg" -> m.leftLeg;
            default -> m.body;
        }).translateAndRotate(pose);
        boolean seated = g.isPassenger();
        float breeze = Mth.sin(age * 0.07F + g.getId()) * 0.03F;
        p.part.xRot = p.xRot + switch (p.anim) { // cloth follows the legs, and falls over them when riding
            case "cape" -> 0.06F + Math.min(speed, 1.0F) * 0.55F + breeze - (seated ? -0.25F : 0.0F);
            case "front" -> seated ? -1.15F : -stride * 0.75F;
            case "back" -> seated ? 0.5F : stride * 0.75F + breeze;
            default -> 0.0F;
        };
        p.part.render(pose, to, light, overlay, color);
        pose.popPose();
    }
}
