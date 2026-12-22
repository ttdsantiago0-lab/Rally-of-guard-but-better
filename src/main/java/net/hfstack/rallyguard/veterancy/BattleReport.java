package net.hfstack.rallyguard.veterancy;

import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * F630 (D-0021 "informe de batalla al final"): the F576 squad chronicles of one owner are summed into one battle.
 * A battle opens with the owner's first squad chronicle (2+ guards), collects every squad chronicle that closes, and
 * ends once no chronicle of that owner is open and none has closed for 15 s; with 2+ squads the owner, if online,
 * gets one report (≤ 6 system lines). Fed only by {@code VeterancyEvents.UnitFights}, which never opens a chronicle
 * in the simulation, so nothing here runs there. No new loop over guards: {@link #tick} runs once a second from the
 * existing per-guard second, throttled to one pass.
 */
final class BattleReport {
    private static final long QUIET_TICKS = 300L;
    private static final Map<UUID, Battle> BATTLES = new HashMap<>();
    private static long lastPass = -1000L;

    private record Squad(String name, int alive, int size, String outcome) {
    }

    private static final class Battle {
        final long start;
        long lastClose;
        final List<Squad> squads = new ArrayList<>();
        final Map<UUID, String> roster = new HashMap<>();
        final Map<UUID, String> fallen = new LinkedHashMap<>();
        final Map<UUID, Integer> kills = new HashMap<>();
        final Map<UUID, String> names = new HashMap<>();

        Battle(long start) {
            this.start = start;
            this.lastClose = start;
        }
    }

    /** A squad chronicle opened: join the owner's open battle or open one; remember who was there. */
    static void opened(UUID owner, long now, Map<UUID, String> members) {
        if (owner == null) return;
        if (BATTLES.size() > 256 && !BATTLES.containsKey(owner)) BATTLES.clear();
        BATTLES.computeIfAbsent(owner, k -> new Battle(now)).roster.putAll(members);
    }

    /** An owned guard died: a fallen comrade if it was in its owner's open battle. */
    static void died(UUID owner, UUID guard, String name) {
        Battle b = owner == null ? null : BATTLES.get(owner);
        if (b != null && b.roster.containsKey(guard)) b.fallen.put(guard, name);
    }

    /** A squad chronicle closed (same alive / size / outcome as its F576 line). */
    static void closed(UUID owner, long now, String squad, int alive, int size, String outcome,
                       Map<UUID, Integer> kills, Map<UUID, String> names) {
        Battle b = owner == null ? null : BATTLES.get(owner);
        if (b == null) return;
        b.squads.add(new Squad(squad, alive, size, outcome));
        kills.forEach((k, v) -> b.kills.merge(k, v, Integer::sum));
        b.names.putAll(names);
        b.lastClose = now;
    }

    /** How many of these members died in the owner's open battle (for a chronicle whose captain fell). */
    static int fallenOf(UUID owner, Set<UUID> members) {
        Battle b = owner == null ? null : BATTLES.get(owner);
        if (b == null) return 0;
        int n = 0;
        for (UUID id : members) if (b.fallen.containsKey(id)) n++;
        return n;
    }

    static boolean pending() {
        return !BATTLES.isEmpty();
    }

    /** True at most once a second (the sweep is called from every guard's second). */
    static boolean due(long now) {
        if (now - lastPass < 20L && now >= lastPass) return false;
        lastPass = now;
        return true;
    }

    /** Ends the battles of owners with no open chronicle and 15 s of quiet. */
    static void tick(ServerLevel level, Set<UUID> ownersWithOpenChronicle) {
        long now = level.getGameTime();
        BATTLES.entrySet().removeIf(e -> {
            Battle b = e.getValue();
            if (ownersWithOpenChronicle.contains(e.getKey()) || now - b.lastClose < QUIET_TICKS) return false;
            if (b.squads.size() >= 2 && RallyConfig.on(RallyConfig.CHRONICLE_BATTLE_REPORT)) send(level, e.getKey(), b, now);
            return true;
        });
    }

    private static void send(ServerLevel level, UUID owner, Battle b, long now) {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        if (player == null) return;
        int alive = 0, size = 0, kills = 0;
        for (Squad s : b.squads) {
            alive += s.alive();
            size += s.size();
        }
        for (int k : b.kills.values()) kills += k;
        long seconds = Math.max(1L, (b.lastClose - b.start) / 20L);
        player.sendSystemMessage(Component.translatable("rallyguard.report.title", seconds, b.squads.size(), alive, size, kills)
                .withStyle(ChatFormatting.GOLD));
        // Hardest hit first: lowest share back. At most 4 lines; the 4th carries " and N more".
        List<Squad> order = new ArrayList<>(b.squads);
        order.sort((x, y) -> Double.compare((double) x.alive() / Math.max(1, x.size()), (double) y.alive() / Math.max(1, y.size())));
        for (int i = 0; i < Math.min(4, order.size()); i++) {
            Squad s = order.get(i);
            Component more = i == 3 && order.size() > 4 ? Component.translatable("rallyguard.report.more", order.size() - 4) : Component.empty();
            player.sendSystemMessage(Component.translatable("rallyguard.report.squad", s.name(), s.alive(), s.size(),
                    Component.translatable("rallyguard.chronicle." + s.outcome()), more).withStyle(ChatFormatting.GRAY));
        }
        // Standout: most kills (>= 1); tie -> more health now (a fallen guard counts as 0) - the F576 rule.
        UUID best = null;
        int bestKills = 0;
        float bestHealth = -1.0F;
        for (Map.Entry<UUID, Integer> e : b.kills.entrySet()) {
            int k = e.getValue();
            float hp = level.getEntity(e.getKey()) instanceof LivingEntity le && le.isAlive() ? le.getHealth() : 0.0F;
            if (k > bestKills || (k == bestKills && k > 0 && hp > bestHealth)) {
                best = e.getKey();
                bestKills = k;
                bestHealth = hp;
            }
        }
        Component standout = best == null || bestKills < 1 ? Component.empty()
                : Component.translatable("rallyguard.report.standout", b.names.getOrDefault(best, "?"), bestKills);
        // Fallen and standout share the last line, so the report is at most 6 lines.
        Component last;
        if (b.fallen.isEmpty()) {
            last = Component.translatable("rallyguard.report.no_fallen", standout);
        } else {
            List<String> names = new ArrayList<>(b.fallen.values());
            String list = String.join(", ", names.subList(0, Math.min(5, names.size())));
            Component more = names.size() > 5 ? Component.translatable("rallyguard.report.more", names.size() - 5) : Component.empty();
            last = Component.translatable("rallyguard.report.fallen", list, more, standout);
        }
        player.sendSystemMessage(last.copy().withStyle(ChatFormatting.GRAY));
    }

    static void clear() {
        BATTLES.clear();
        lastPass = -1000L;
    }
}
