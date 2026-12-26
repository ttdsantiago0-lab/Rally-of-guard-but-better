package net.hfstack.rallyguard.client;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

import javax.annotation.Nullable;

/**
 * F661 (O7, D-0021 "modo general"): the eagle's view. In general mode, {@link GeneralMode#EAGLE} (numpad 5) puts the
 * camera {@value #START} blocks above the player looking straight down; the player's body stays where it is, visible
 * below, and can still be hurt. Mouse wheel = height between {@value #MIN} and {@value #MAX} (unless the order ghost of
 * {@link OrderGhost} is placing: there the wheel keeps turning the formation); WASD moves the view (not the player)
 * up to {@value #LEASH} blocks away in the horizontal; the mouse turns the view (the player's yaw). Under a roof the
 * camera stops 2 blocks below it. A hit on the player shows a red "under attack" line for 2 s; the view does not close
 * on its own for that. Leaving general mode, the same key, dying, changing dimension or disconnecting closes it.
 * Key {@code [ui] eagleView} (on by default); off = the key does nothing. Client only: no packet, no server change.
 * <p>
 * API (verified 2026-12-26 against NeoForge 1.21.1's patches, {@code patches/net/minecraft/client/Camera.java.patch}
 * and {@code client/renderer/LevelRenderer.java.patch}): {@code Camera#setup} places the camera at
 * {@code lerp(entity.xo, entity.getX())} (+ eye height) with the entity's view rotation, so
 * {@code Minecraft#setCameraEntity} with a client-only {@link Marker} that is never added to the level moves the view
 * and nothing else; Neo's LevelRenderer patch renders the local player whenever it is not the camera entity. Vanilla
 * {@code LocalPlayer#isControlledCamera} (camera entity == player) gates the player's own movement and its position
 * packets, so the body stays still on both sides. {@code ViewportEvent.ComputeCameraAngles} only sets angles, not the
 * position, so it is not enough alone. Known cost: vanilla's hotbar / health HUD draws only for a camera that is a
 * player ({@code Gui#getCameraPlayer}), so it is hidden while the view is open. No mixin.
 */
@EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT)
public final class EagleView {
    private EagleView() {
    }

    static final double START = 32.0D, MIN = 12.0D, MAX = 64.0D, LEASH = 48.0D;
    private static final double STEP = 4.0D, SPEED = 1.0D;
    private static final int ALARM_TICKS = 40;

    @Nullable
    private static Marker camera;
    private static double height = START, offX, offZ;
    private static float lastHealth = -1.0F;
    private static int alarm;

    public static boolean active() {
        return camera != null;
    }

    /** The camera entity while the view is open (the order ghost aims from it), else null. */
    @Nullable
    public static Entity camera() {
        return camera;
    }

    private static void open(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        camera = new Marker(EntityType.MARKER, mc.level);
        height = START;
        offX = offZ = 0.0D;
        lastHealth = mc.player.getHealth();
        alarm = 0;
        place(mc, true);
        mc.setCameraEntity(camera);
    }

    public static void close() {
        if (camera == null) return;
        camera = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.setCameraEntity(mc.player);
    }

    /** The camera above the player + offset, under any roof in that column, looking down with the player's yaw. */
    private static void place(Minecraft mc, boolean snap) {
        Marker c = camera;
        if (c == null || mc.player == null || mc.level == null) return;
        double px = mc.player.getX(), py = mc.player.getY(), pz = mc.player.getZ();
        double x = px + offX, z = pz + offZ;
        double y = py + height;
        Level level = mc.level;
        int top = (int) Math.floor(py + height);
        for (int by = (int) Math.floor(py) + 2; by <= top; by++) {
            BlockPos p = BlockPos.containing(x, by, z);
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                y = Math.max(py + 1.0D, by - 2.0D);
                break;
            }
        }
        float yaw = mc.player.getYRot();
        if (snap) {
            c.setPos(x, y, z);
            c.xo = x;
            c.yo = y;
            c.zo = z;
            c.yRotO = yaw;
            c.xRotO = 90.0F;
        } else {
            c.xo = c.getX();
            c.yo = c.getY();
            c.zo = c.getZ();
            c.yRotO = c.getYRot();
            c.xRotO = c.getXRot();
            c.setPos(x, y, z);
        }
        c.setYRot(yaw);
        c.setXRot(90.0F);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean toggled = false;
        while (GeneralMode.EAGLE.consumeClick()) toggled = !toggled;
        if (mc.player == null || mc.level == null || mc.getConnection() == null) {
            camera = null; // the level is gone: nothing to restore
            return;
        }
        boolean allowed = RallyConfig.on(RallyConfig.EAGLE_VIEW) && GeneralMode.active();
        if (toggled && allowed && mc.screen == null) {
            if (camera == null) open(mc);
            else close();
        }
        if (camera == null) return;
        if (!allowed || mc.player.isDeadOrDying() || camera.level() != mc.level) {
            close();
            return;
        }
        if (mc.getCameraEntity() != camera) { // someone else (a spectate, another mod) took the camera: give up quietly
            camera = null;
            return;
        }
        // movement keys move the view, relative to its yaw (forward = (-sin, cos), the project's convention)
        if (mc.screen == null) {
            double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
            double left = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
            if (fwd != 0 || left != 0) {
                double r = Math.toRadians(mc.player.getYRot()), len = Math.sqrt(fwd * fwd + left * left);
                offX += SPEED * (left * Math.cos(r) - fwd * Math.sin(r)) / len;
                offZ += SPEED * (fwd * Math.cos(r) + left * Math.sin(r)) / len;
                double d = Math.sqrt(offX * offX + offZ * offZ);
                if (d > LEASH) {
                    offX *= LEASH / d;
                    offZ *= LEASH / d;
                }
            }
        }
        float hp = mc.player.getHealth();
        if (lastHealth >= 0 && hp < lastHealth) alarm = ALARM_TICKS;
        lastHealth = hp;
        if (alarm > 0) alarm--;
        place(mc, false);
    }

    /** The player's body does not walk, jump or sneak while the view is open (its keys belong to the view). */
    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (camera == null) return;
        Input in = event.getInput();
        in.forwardImpulse = 0.0F;
        in.leftImpulse = 0.0F;
        in.up = in.down = in.left = in.right = false;
        in.jumping = false;
        in.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (camera == null || OrderGhost.active() || mc.screen != null || event.getScrollDeltaY() == 0.0D) return;
        height = Math.max(MIN, Math.min(MAX, height + (event.getScrollDeltaY() > 0 ? -STEP : STEP))); // wheel up = closer
        event.setCanceled(true); // the hotbar does not scroll
    }

    /** No floating first-person hand in front of the sky camera. */
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (camera != null) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        camera = null;
    }

    @SubscribeEvent
    public static void onClone(ClientPlayerNetworkEvent.Clone event) { // respawn / dimension change: a new player entity
        close();
    }

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "eagle_view"), EagleView::render);
    }

    private static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (camera == null || mc.options.hideGui) return;
        int w = g.guiWidth(), h = g.guiHeight();
        Component line = Component.translatable("gui.rallyguard.eagle.title", (int) Math.round(height));
        g.drawString(mc.font, line, (w - mc.font.width(line)) / 2, h - 22, 0xFFE0E0E0);
        if (alarm > 0) {
            Component a = Component.translatable("gui.rallyguard.eagle.attacked");
            g.drawString(mc.font, a, (w - mc.font.width(a)) / 2, h / 2 + 16, 0xFFFF3030);
        }
    }
}
