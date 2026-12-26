package net.hfstack.rallyguard.client;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.formation.Formation;
import net.hfstack.rallyguard.formation.FormationShape;
import net.hfstack.rallyguard.network.payload.Destination;
import net.hfstack.rallyguard.network.payload.IssueMusterOrderC2SPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * F659 (O7, product lane): the order's ghost. With {@code [ui] orderGhost} on, a Muster button of the Ledger closes the
 * screen and shows, on the ground where the crosshair points (block within {@link #REACH}, else at the player's feet as
 * the Ledger does today), one point per selected guard. Mouse wheel = turn 15 degrees; left click = confirm (the same
 * {@link IssueMusterOrderC2SPayload} as today, with this anchor and yaw); right click, Esc (any screen opening) or
 * leaving the world = cancel, nothing is sent. The points come from {@link Formation#positions}, the same call
 * {@code MusterOrder} and the Battle Planner's tokens use: no second position calculation. Client only; the points
 * are particles (vanilla {@code ClientLevel#addParticle}), so no render hook is needed.
 * <p>
 * One approximation: the server splits a group bigger than one captain's command capacity into subunits
 * ({@code CommandStructure.partition}) and forms each beside the first; the client does not know that split, so the
 * ghost shows the group as one formation (exact up to one subunit, which covers the usual Ledger selection).
 */
@EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT)
public final class OrderGhost {
    private OrderGhost() {
    }

    static final double REACH = 64.0D;
    private static final float STEP = 15.0F;

    private static boolean active;
    private static String shape = "LINE";
    private static final List<Integer> IDS = new ArrayList<>();
    private static float turn;
    private static int age;

    public static boolean active() {
        return active;
    }

    /** From the Ledger's Muster bar: closes the screen and starts placing {@code shapeName} for {@code ids}. */
    public static void start(String shapeName, List<Integer> ids) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || ids.isEmpty()) return;
        shape = shapeName;
        IDS.clear();
        IDS.addAll(ids);
        turn = 0.0F;
        age = 0;
        active = true;
        mc.setScreen(null);
        hint(mc);
    }

    private static void cancel(Minecraft mc, boolean say) {
        active = false;
        IDS.clear();
        if (say && mc.player != null) mc.player.displayClientMessage(Component.translatable("gui.rallyguard.ghost.cancelled"), true);
    }

    private static void hint(Minecraft mc) {
        if (mc.player == null) return;
        mc.player.displayClientMessage(Component.translatable("gui.rallyguard.ghost.hint",
                Component.translatable("gui.rallyguard.formation." + shape.toLowerCase(Locale.ROOT)), IDS.size()), true);
    }

    /** The ground anchor: the face of the block the crosshair points at (<= REACH), else the player's own block. */
    private static Vec3 anchor(Minecraft mc) {
        // F661: from the eagle's view the ground is aimed from the sky camera (straight down, under the crosshair)
        net.minecraft.world.entity.Entity eye = EagleView.active() ? EagleView.camera() : mc.player;
        HitResult hit = eye.pick(EagleView.active() ? REACH + EagleView.MAX : REACH, 1.0F, false);
        if (hit instanceof BlockHitResult bh && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos p = bh.getBlockPos().relative(bh.getDirection());
            return Vec3.atBottomCenterOf(p);
        }
        return Vec3.atBottomCenterOf(mc.player.blockPosition());
    }

    private static float yaw(Minecraft mc) {
        float y = mc.player.getYRot() + turn;
        return ((y % 360.0F) + 360.0F) % 360.0F;
    }

    private static FormationShape shapeEnum() {
        try {
            return FormationShape.valueOf(shape);
        } catch (IllegalArgumentException e) {
            return FormationShape.LINE;
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getConnection() == null) {
            cancel(mc, false);
            return;
        }
        if (mc.screen != null) { // Esc opens the pause menu; any screen ends the placement without an order
            cancel(mc, true);
            return;
        }
        age++;
        if (age % 40 == 0) hint(mc);
        if (age % 3 != 0) return;
        Vec3 a = anchor(mc);
        float facing = yaw(mc);
        List<Vec3> points = new Formation(shapeEnum(), Formation.DEFAULT_SPACING).positions(a, facing, IDS.size());
        for (Vec3 p : points) {
            mc.level.addParticle(ParticleTypes.HAPPY_VILLAGER, p.x, p.y + 0.15D, p.z, 0.0D, 0.0D, 0.0D);
        }
        double r = Math.toRadians(facing); // the front: forward = (-sin(yaw), cos(yaw)), the project's convention
        for (int k = 1; k <= 3; k++) {
            mc.level.addParticle(ParticleTypes.FLAME, a.x - Math.sin(r) * k, a.y + 0.15D, a.z + Math.cos(r) * k, 0.0D, 0.0D, 0.0D);
        }
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.screen != null || event.getScrollDeltaY() == 0.0D) return;
        turn += event.getScrollDeltaY() > 0 ? STEP : -STEP;
        event.setCanceled(true); // the hotbar does not scroll while placing
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.player == null) return;
        if (event.isAttack()) {
            Vec3 a = anchor(mc);
            int yaw = Math.round(yaw(mc)) % 360;
            PacketDistributor.sendToServer(new IssueMusterOrderC2SPayload(new ArrayList<>(IDS),
                    new Destination((int) Math.floor(a.x), (int) Math.floor(a.y), (int) Math.floor(a.z), yaw), shape + IssueMusterOrderC2SPayload.AT_SUFFIX));
            active = false;
            IDS.clear();
        } else if (event.isUseItem()) {
            cancel(mc, true);
        } else {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
    }
}
