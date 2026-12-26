package net.hfstack.rallyguard.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.network.payload.CommandKeyC2SPayload;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * F615 (D-0021 "modo general", step 1): one key (default Y) toggles GENERAL MODE. While it is on, a HUD line says
 * "GENERAL MODE" with the letter sheet below it (each shortcut with its current key), the numpad keys of category
 * {@code key.categories.rallyguard_general} send {@code MODE:<ORDER>} (shortcuts to existing orders only - the server
 * whitelist is in {@code order.CommanderHotkeys}), and 1-9 without G pick force N (the same {@code FORCE:n} as
 * G + number, consumed in {@code ClientTickEvent.Pre} so the hotbar slot never changes). With the mode off nothing
 * here acts and G / H / J behave exactly as before. The mode ends on disconnect.
 * <p>
 * APIs (verified 2026-12-20 in NeoForge 1.21.1 source): {@code RegisterGuiLayersEvent#registerAboveAll(ResourceLocation,
 * LayeredDraw.Layer)} (mod bus, {@code IModBusEvent}); {@code LayeredDraw.Layer#render(GuiGraphics, DeltaTracker)}
 * as called by {@code GuiLayerManager}. Key mappings as in {@link CommanderKeys}.
 */
@EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT)
public final class GeneralMode {
    private GeneralMode() {
    }

    private static final String CATEGORY = "key.categories.rallyguard_general";

    public static final KeyMapping TOGGLE = new KeyMapping("key.rallyguard.general_mode",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, "key.categories.rallyguard");

    /** Shortcut keys, in sheet order; each one's server key is {@code MODE:} + {@link #ORDERS}[i]. */
    public static final KeyMapping[] KEYS = {
            key("hold", GLFW.GLFW_KEY_KP_1),
            key("reform", GLFW.GLFW_KEY_KP_2),
            key("recall", GLFW.GLFW_KEY_KP_3),
            key("retreat", GLFW.GLFW_KEY_KP_4),
            key("fire", GLFW.GLFW_KEY_KP_0),
    };
    /** F661: the eagle's view on / off ({@link EagleView}; acts only in general mode and with {@code [ui] eagleView}). */
    public static final KeyMapping EAGLE = key("eagle", GLFW.GLFW_KEY_KP_5);
    private static final String[] ORDERS = {"HOLD", "REFORM", "RECALL", "RETIRARSE", "FIRE"}; // F651: HUIR = RETIRARSE, no key of its own

    private static boolean active;

    private static KeyMapping key(String name, int glfw) {
        return new KeyMapping("key.rallyguard.general." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, glfw, CATEGORY);
    }

    public static boolean active() {
        return active;
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE);
        for (KeyMapping k : KEYS) event.register(k);
        event.register(EAGLE); // F661
    }

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "general_mode"),
                GeneralMode::render);
    }

    /** Pre: before vanilla reads the hotbar keys - 1-9 pick force N instead of a slot (G + number keeps its own path). */
    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.player == null || mc.getConnection() == null || mc.screen != null
                || CommanderKeys.COMMAND.isDown()) return;
        for (int i = 0; i < 9; i++) {
            while (mc.options.keyHotbarSlots[i].consumeClick()) {
                PacketDistributor.sendToServer(new CommandKeyC2SPayload("FORCE:" + (i + 1), mc.player.isShiftKeyDown()));
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            active = false; // the mode ends on disconnect
            return;
        }
        while (TOGGLE.consumeClick()) active = !active;
        boolean sneaking = mc.player.isShiftKeyDown();
        for (int i = 0; i < KEYS.length; i++) {
            while (KEYS[i].consumeClick()) {
                // Mode off: the press is dropped (no stale order when the mode is switched on later).
                if (active) PacketDistributor.sendToServer(new CommandKeyC2SPayload("MODE:" + ORDERS[i], sneaking));
            }
        }
    }

    private static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.player == null || mc.options.hideGui) return;
        int x = 4;
        int y = 4;
        g.drawString(mc.font, Component.translatable("gui.rallyguard.general.title"), x, y, 0xFFFFD24A);
        y += 11;
        g.drawString(mc.font, line(TOGGLE.getTranslatedKeyMessage(), Component.translatable("gui.rallyguard.general.exit")),
                x, y, 0xFFE0E0E0);
        for (KeyMapping k : KEYS) {
            y += 10;
            g.drawString(mc.font, line(k.getTranslatedKeyMessage(), Component.translatable(k.getName())), x, y, 0xFFE0E0E0);
        }
        if (net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.EAGLE_VIEW)) { // F661
            y += 10;
            g.drawString(mc.font, line(EAGLE.getTranslatedKeyMessage(), Component.translatable(EAGLE.getName())), x, y, 0xFFE0E0E0);
        }
        y += 10;
        g.drawString(mc.font, line(Component.literal("1-9"), Component.translatable("gui.rallyguard.general.forces")),
                x, y, 0xFFE0E0E0);
    }

    private static Component line(Component key, Component what) {
        return Component.translatable("gui.rallyguard.general.line", key, what);
    }
}
