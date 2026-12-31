package net.hfstack.rallyguard.campaign;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 2026-12-30 (TRIBUTO.md §3, decided by David): Tribute doesn't go into backpacks. Vanilla boxes obey the item itself
 * ({@code canFitInsideContainerItems}); Sophisticated Backpacks only looks at its own server list, so Rally adds the Tribute
 * to it while the server runs (its file is not rewritten). Read from the mod's {@code Config.Server.DisallowedItems}, 3.25.41.
 */
public final class PackRules {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String TRIBUTE = "rallyguard:tribute";

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onStarted(ServerStartedEvent event) {
        if (!ModList.get().isLoaded("sophisticatedbackpacks")) return;
        try {
            Object server = Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.Config").getField("SERVER").get(null);
            Object rule = server.getClass().getField("disallowedItems").get(server);
            Field list = rule.getClass().getDeclaredField("disallowedItemsList"), read = rule.getClass().getDeclaredField("initialized");
            list.setAccessible(true);
            read.setAccessible(true);
            @SuppressWarnings("unchecked")
            ModConfigSpec.ConfigValue<List<? extends String>> value = (ModConfigSpec.ConfigValue<List<? extends String>>) list.get(rule);
            if (!value.get().contains(TRIBUTE)) {
                List<String> more = new ArrayList<>(value.get());
                more.add(TRIBUTE);
                value.set(more);
            }
            read.setBoolean(rule, false); // so it reads the list again
            LOG.info("[rallyguard] Sophisticated Backpacks: Tribute doesn't go into backpacks");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOG.warn("[rallyguard] Sophisticated Backpacks changed: add \"{}\" to disallowedItems in its server config by hand ({})", TRIBUTE, e.toString());
        }
    }
}
