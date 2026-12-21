package net.hfstack.rallyguard.force;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.ForceRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * F619 (D-0034: "the plan that falls is announced", "a chat alarm with a slight delay") - one chat line to the force's
 * owner when the force starts falling back on its own (the rising edge of ForceBrain's force retreat), sent
 * {@code [planner] planFellDelay} seconds later and only if that retreat is still running; at most one per force every
 * 30 s. When the retreat ends and the plan re-enters its phase, a "regrouped" line (only if the first one went out).
 * Reads the edge only: it never changes what ForceBrain decides. Never in the sim (same test as the F576 chronicle).
 */
public final class PlanFellNotice {
    private PlanFellNotice() {
    }

    private record Pending(long due, String ruleId, boolean casualtiesMetric, int percent, boolean hadPlan, boolean hq) {
    }

    private static final Map<String, Pending> PENDING = new HashMap<>();
    private static final Map<String, Long> LAST_SENT = new HashMap<>();
    /** Forces whose "plan fell" line went out for the retreat now running (they get the "regrouped" line). */
    private static final Set<String> ANNOUNCED = new HashSet<>();
    private static final long MIN_GAP_TICKS = 600L; // 30 s

    private static boolean active() {
        return RallyConfig.on(RallyConfig.PLAN_FELL_NOTICE) && !net.hfstack.rallyguard.debug.SimProbe.isActive()
                && !net.hfstack.rallyguard.debug.sim.SimExtras.running() && !net.hfstack.rallyguard.debug.SimAutorun.active();
    }

    /** The force retreat just started (rising edge). {@code rule} is the force rule that asked for it. */
    static void started(ServerLevel level, ForceRegistry.Force force, @Nullable ForceRules.Rule rule, double casualties,
                        java.util.List<Forces.UnitView> units, long now) {
        if (!active()) return;
        String fkey = ForceBrain.forceKey(force);
        ANNOUNCED.remove(fkey);
        boolean hq = false;
        for (Forces.UnitView u : units) {
            if (u.members().isEmpty()) continue;
            hq = UnitOrders.hqOf(level, u.members().get(0)) != null; // where RETREAT_HQ sends them (none: they follow)
            break;
        }
        long delay = Math.max(0, RallyConfig.i(RallyConfig.PLAN_FELL_DELAY, 3)) * 20L;
        PENDING.put(fkey, new Pending(now + delay, rule == null ? "" : rule.id(),
                rule != null && rule.metric() == ForceRules.Metric.CASUALTIES, (int) Math.round(casualties * 100.0D),
                Plans.active(force) != null, hq));
    }

    /** Called every force step while the retreat runs: sends the line once it is due. */
    static void running(ServerLevel level, ForceRegistry.Force force, long now) {
        String fkey = ForceBrain.forceKey(force);
        Pending p = PENDING.get(fkey);
        if (p == null || now < p.due()) return;
        PENDING.remove(fkey);
        if (!active()) return;
        Long last = LAST_SENT.get(fkey);
        if (last != null && now - last < MIN_GAP_TICKS) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(force.owner);
        if (player == null) return;
        Component cause = p.casualtiesMetric()
                ? Component.translatable("rallyguard.planfell.cause.casualties", p.percent())
                : Component.translatableWithFallback("rallyguard.planfell.rule." + p.ruleId().toLowerCase(Locale.ROOT), p.ruleId());
        String key = "rallyguard.planfell." + (p.hadPlan() ? "fell" : "retreat") + (p.hq() ? "" : "_nohq");
        player.sendSystemMessage(Component.translatable(key, force.squad, cause).withStyle(ChatFormatting.GOLD));
        LAST_SENT.put(fkey, now);
        ANNOUNCED.add(fkey);
    }

    /** The retreat ended (or the player took over): an unsent line is dropped. */
    static void ended(ForceRegistry.Force force) {
        PENDING.remove(ForceBrain.forceKey(force));
    }

    /** The retreat ended on its own and the plan re-enters its phase {@code phase} (0-based). */
    static void reentered(ServerLevel level, ForceRegistry.Force force, int phase) {
        String fkey = ForceBrain.forceKey(force);
        PENDING.remove(fkey);
        if (!ANNOUNCED.remove(fkey) || phase < 0 || !active()) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(force.owner);
        if (player == null) return;
        player.sendSystemMessage(Component.translatable("rallyguard.planfell.regrouped", force.squad, phase + 1)
                .withStyle(ChatFormatting.GOLD));
    }

    static void forget(String fkey) {
        PENDING.remove(fkey);
        LAST_SENT.remove(fkey);
        ANNOUNCED.remove(fkey);
    }

    static void clearAll() {
        PENDING.clear();
        LAST_SENT.clear();
        ANNOUNCED.clear();
    }
}
