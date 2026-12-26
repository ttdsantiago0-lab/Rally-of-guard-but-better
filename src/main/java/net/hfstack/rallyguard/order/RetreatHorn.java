package net.hfstack.rallyguard.order;

import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F575 (D-0030, D-0034): the retreat horn. A player's retreat order (Shift+H, the Ledger's Retreat, the WITHDRAW /
 * FLEE instructions) sounds a goat horn at the player, for everyone in hearing range. Only player orders call this:
 * never {@link RetreatPlanner#retreat} itself (CaptainSuccession uses it with no player order) nor the simulation.
 *
 * <p>Verified against the 1.21.1 server jar + Mojang mappings (2026-12-18): {@code SoundEvents.GOAT_HORN_SOUND_VARIANTS}
 * is an ImmutableList of sound holders; {@code Instruments.bootstrap} gives CALL_GOAT_HORN index 5, range 256f;
 * {@code InstrumentItem.play} plays it with volume = range / 16 and pitch 1.
 */
public final class RetreatHorn {

    private static final int CALL_VARIANT = 5;     // Instruments.CALL_GOAT_HORN
    private static final float RANGE = 256.0F;     // Instruments.GOAT_HORN_RANGE_BLOCKS
    private static final long COOLDOWN_TICKS = 40L;
    private static final Map<UUID, Long> LAST = new ConcurrentHashMap<>();

    private RetreatHorn() {
    }

    public static void blow(ServerPlayer player) {
        if (player == null) return;
        net.hfstack.rallyguard.demo.DemoGuide.onRetreat(player); // F669: the demo's step 5 sees the retreat order
        if (!RallyConfig.on(RallyConfig.RETREAT_HORN)) return;
        long now = player.serverLevel().getGameTime();
        Long last = LAST.get(player.getUUID());
        if (last != null && now >= last && now - last < COOLDOWN_TICKS) return;
        LAST.put(player.getUUID(), now);
        Holder<SoundEvent> sound = SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(CALL_VARIANT);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), sound,
                SoundSource.PLAYERS, RANGE / 16.0F, 1.0F);
    }
}
