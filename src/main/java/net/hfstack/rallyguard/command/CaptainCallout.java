package net.hfstack.rallyguard.command;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * F655 (Indicaciones 2026-12-23 point 2.1, own idea) - the captain says the order: when the player gives a squad a
 * formation (Muster / Reform), MANTENER_LINEA, AVANZAR, RETIRARSE (HUIR) or FLANQUEAR, the owner gets one action-bar
 * line {@code «<captain>»: ¡<phrase>!} per squad (never per guard). Called once per order from the two player order
 * entry points ({@code GuardCommandNetworking.musterOrder} and {@code issueResolvedOrder}). Squads are split by squad
 * path like {@code InstructionRunner.start} (the loose guards form one ad-hoc group); a squad of 1 or with no captain
 * says nothing. Not sent if the owner is in another dimension or farther than {@code [ui] captainCalloutRadius} from
 * the captain. Brake: one line per squad every {@code [ui] captainCalloutCooldown} s and one per owner every second.
 * Off with {@code [ui] captainCallouts}; never in the simulation (same check as {@code ContactAlarm}). Reads only:
 * never changes combat, AI or orders.
 */
public final class CaptainCallout {
    private CaptainCallout() {
    }

    /** What was ordered; the lang key is {@code rallyguard.callout.<name lower case>}. */
    public enum Kind { FORMATION, HOLD, CHARGE, WITHDRAW, FLANK }

    private static final Map<String, Long> LAST_UNIT = new HashMap<>();  // squad key -> game tick of its last line
    private static final Map<UUID, Long> LAST_OWNER = new HashMap<>();   // owner -> game tick of their last line
    private static final long OWNER_GAP_TICKS = 20L;

    private static boolean active() {
        return RallyConfig.on(RallyConfig.CAPTAIN_CALLOUTS) && !net.hfstack.rallyguard.debug.SimProbe.isActive()
                && !net.hfstack.rallyguard.debug.sim.SimExtras.running() && !net.hfstack.rallyguard.debug.SimAutorun.active();
    }

    /** The callout kind of a Ledger / hotkey order id, or null if that order has no callout. */
    public static Kind kindOfOrder(String orderId) {
        if (orderId == null) return null;
        switch (orderId.toUpperCase(Locale.ROOT)) {
            case "REFORM":
                return Kind.FORMATION;
            case "INSTR_MANTENER_LINEA":
                return Kind.HOLD;
            case "INSTR_AVANZAR":
                return Kind.CHARGE;
            case "INSTR_RETIRARSE":
            case "INSTR_HUIR":
                return Kind.WITHDRAW;
            case "INSTR_FLANQUEAR":
                return Kind.FLANK;
            default:
                return null;
        }
    }

    /** One order to these guards (all the owner's): one line per squad of 2+, within the brakes. */
    public static void say(ServerPlayer owner, List<Guard> guards, Kind kind) {
        if (owner == null || kind == null || guards == null || guards.size() < 2 || !active()) return;
        if (kind != Kind.FORMATION && !RallyConfig.on(RallyConfig.INSTRUCTIONS_ENABLED)) return; // the order did nothing
        ServerLevel level = owner.serverLevel();
        SquadRegistry squads = SquadRegistry.get(level);
        Map<String, List<Guard>> byPath = new LinkedHashMap<>();
        for (Guard g : guards) {
            if (g == null || !g.isAlive()) continue;
            Optional<String> path = squads.pathOf(g.getUUID());
            byPath.computeIfAbsent(path.orElse(""), k -> new ArrayList<>()).add(g);
        }
        long now = level.getGameTime();
        for (Map.Entry<String, List<Guard>> e : byPath.entrySet()) {
            if (e.getValue().size() < 2) continue;
            Guard captain = CommandStructure.captainOf(e.getValue());
            if (captain == null) continue;
            String key = owner.getUUID() + "#" + (e.getKey().isEmpty() ? "adhoc#" + captain.getUUID() : e.getKey());
            if (say(owner, key, captain, kind, now)) return; // one line per owner per second: the rest would be dropped
        }
    }

    private static boolean say(ServerPlayer owner, String unitKey, Guard captain, Kind kind, long now) {
        if (!owner.level().dimension().equals(captain.level().dimension())) return false;
        double r = Math.max(0, RallyConfig.i(RallyConfig.CAPTAIN_CALLOUT_RADIUS, 64));
        if (owner.distanceToSqr(captain) > r * r) return false; // far villages do not talk
        Long lastOwner = LAST_OWNER.get(owner.getUUID());
        if (lastOwner != null && now >= lastOwner && now - lastOwner < OWNER_GAP_TICKS) return true;
        Long lastUnit = LAST_UNIT.get(unitKey);
        long cooldown = Math.max(0, RallyConfig.i(RallyConfig.CAPTAIN_CALLOUT_COOLDOWN, 3)) * 20L;
        if (lastUnit != null && now >= lastUnit && now - lastUnit < cooldown) return false;
        owner.displayClientMessage(Component.translatable("rallyguard.callout.line", captain.getName(),
                Component.translatable("rallyguard.callout." + kind.name().toLowerCase(Locale.ROOT))), true);
        if (LAST_UNIT.size() > 2048) LAST_UNIT.clear();
        if (LAST_OWNER.size() > 512) LAST_OWNER.clear();
        LAST_UNIT.put(unitKey, now);
        LAST_OWNER.put(owner.getUUID(), now);
        return true;
    }
}
