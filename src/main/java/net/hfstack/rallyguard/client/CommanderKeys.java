package net.hfstack.rallyguard.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.network.payload.CommandKeyC2SPayload;
import net.hfstack.rallyguard.network.payload.OpenGuardCommandC2SPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Phase 3H: the commander's hotkeys (rebindable in Controls, category "Rally of the
 * Guard"). The client only reports "key X pressed, sneaking or not"; the server decides
 * what it means from what the player is looking at ({@code order.CommanderHotkeys}).
 * <ul>
 *     <li><b>G - Command:</b> attack / defend / move / follow / select, by context.</li>
 *     <li><b>H - Fire:</b> hold fire / fire at will. Sneak + H: retreat.</li>
 *     <li><b>J - Ledger:</b> opens the Commander's Ledger without the item in hand.</li>
 * </ul>
 * Registration: {@code RegisterKeyMappingsEvent} is a mod-bus event (it implements
 * {@code IModBusEvent}). E1: the explicit {@code bus = MOD} was dropped - the build
 * warned it is deprecated, because FML routes each {@code @SubscribeEvent} to the right
 * bus by its event type (as this mod's {@code ModClient} already relies on). The key
 * polling runs on the game bus in {@link Ticker}. {@code KeyMapping(String, IKeyConflictContext,
 * InputConstants.Type, int, String)} and {@code KeyConflictContext.IN_GAME} verified in
 * NeoForge's 1.21.1 {@code KeyMapping.java.patch} / {@code KeyConflictContext.java}.
 */
@EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT)
public final class CommanderKeys {
    private CommanderKeys() {
    }

    private static final String CATEGORY = "key.categories.rallyguard";

    public static final KeyMapping COMMAND = new KeyMapping("key.rallyguard.command",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping FIRE = new KeyMapping("key.rallyguard.fire",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyMapping LEDGER = new KeyMapping("key.rallyguard.ledger",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY);
    /** 2026-12-31: the campaign panel. */
    public static final KeyMapping CAMPAIGN = new KeyMapping("key.rallyguard.campaign",
            KeyConflictContext.IN_GAME, net.neoforged.neoforge.client.settings.KeyModifier.SHIFT, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY); // K is Quark's rotation lock in David's pack

    /** 2026-12-31: every selected guard uses its role's power. */
    public static final KeyMapping POWER = new KeyMapping("key.rallyguard.power",
            KeyConflictContext.IN_GAME, net.neoforged.neoforge.client.settings.KeyModifier.ALT, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(COMMAND);
        event.register(FIRE);
        event.register(LEDGER);
        event.register(CAMPAIGN);
        event.register(POWER);
    }

    /** Game-bus half: turns key presses into payloads once per client tick. */
    @EventBusSubscriber(modid = RallyOfTheGuard.MOD_ID, value = Dist.CLIENT)
    public static final class Ticker {
        private Ticker() {
        }

        /** E3A A4: G is also a modifier - G + number selects force N, G + sneak + number runs an
         *  operation shortcut. The G order itself is sent on release, unless G was used as a modifier. */
        private static boolean orderPending, pendingSneak, usedAsModifier;

        /** Pre: before vanilla reads the hotbar keys, so G + number never switches the hotbar slot. */
        @SubscribeEvent
        public static void onClientTickPre(ClientTickEvent.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.getConnection() == null || mc.screen != null || !COMMAND.isDown()) return;
            for (int i = 0; i < 9; i++) {
                while (mc.options.keyHotbarSlots[i].consumeClick()) {
                    usedAsModifier = true;
                    String key = (mc.player.isShiftKeyDown() ? "OP:" : "FORCE:") + (i + 1);
                    PacketDistributor.sendToServer(new CommandKeyC2SPayload(key, mc.player.isShiftKeyDown()));
                }
            }
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.getConnection() == null) {
                orderPending = false; // E3B R6 (B9): reset on disconnect
                usedAsModifier = false;
                return;
            }
            if (orderPending && (mc.screen != null || !mc.isWindowActive())) {
                orderPending = false; // E3B R6 (B9): a screen opened or focus lost with G held - no phantom order
                usedAsModifier = false;
            }
            boolean sneaking = mc.player.isShiftKeyDown();
            while (COMMAND.consumeClick()) {
                if (!orderPending) {
                    orderPending = true;
                    pendingSneak = sneaking;
                    usedAsModifier = false;
                }
            }
            if (orderPending && !COMMAND.isDown()) {
                if (!usedAsModifier) PacketDistributor.sendToServer(new CommandKeyC2SPayload("ORDER", pendingSneak));
                orderPending = false;
                usedAsModifier = false;
            }
            while (FIRE.consumeClick()) {
                PacketDistributor.sendToServer(new CommandKeyC2SPayload("FIRE", sneaking));
            }
            while (POWER.consumeClick()) PacketDistributor.sendToServer(new CommandKeyC2SPayload("POWER", false));
            while (CAMPAIGN.consumeClick()) net.hfstack.rallyguard.screen.CampaignScreen.request();
            while (LEDGER.consumeClick()) {
                net.hfstack.rallyguard.screen.GuardCommandScreen.markRequested(); // E3B R6
                PacketDistributor.sendToServer(new OpenGuardCommandC2SPayload());
            }
        }
    }
}
