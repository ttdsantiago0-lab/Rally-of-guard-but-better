package net.hfstack.rallyguard.veterancy;

import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * F649 (D-0034: "a chat alarm with a slight delay", cheap for the server) - when a squad of 2+ guards opens a NEW F576
 * chronicle (its first contact), its owner gets one yellow chat line {@code [chronicle] contactAlarmDelay} seconds later,
 * only if online, in the same dimension and farther than {@code contactAlarmRadius} blocks from the captain (closer, you
 * see it). The data is the snapshot taken at contact (captain position, squad name, real enemies within 16 blocks), not
 * live. At most one per squad (captain) every {@code contactAlarmCooldown} s and 3 per player per minute. A line whose
 * chronicle closed before delivery still goes out (the report already left). Fed only by
 * {@code VeterancyEvents.UnitFights.opened}, which never opens a chronicle in the simulation. Reads only: never changes
 * combat, AI or orders. Enemy count: one box query at contact with {@code VeterancyEvents.realEnemy} (the same rule the
 * chronicle's outcome and command XP use), cheaper than touching SituationReports.
 */
public final class ContactAlarm {
    private ContactAlarm() {
    }

    private record Pending(long due, UUID owner, UUID captain, String squad, ResourceKey<Level> dim, double x, double z,
                           int enemies) {
    }

    private static final Map<UUID, Pending> PENDING = new HashMap<>(); // captain -> pending alarm
    private static final Map<UUID, Long> LAST_SENT = new HashMap<>();   // captain -> tick of its last alarm
    private static final Map<UUID, Deque<Long>> PER_PLAYER = new HashMap<>(); // owner -> ticks of alarms in the last minute
    private static final double COUNT_RADIUS = 16.0D;
    private static final int MAX_PER_MINUTE = 3;
    private static final long MINUTE_TICKS = 1200L;
    private static final String[] POINTS = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};

    private static boolean active() {
        return RallyConfig.on(RallyConfig.CONTACT_ALARM) && !net.hfstack.rallyguard.debug.SimProbe.isActive()
                && !net.hfstack.rallyguard.debug.sim.SimExtras.running() && !net.hfstack.rallyguard.debug.SimAutorun.active();
    }

    /** A new squad chronicle opened (2+ guards): take the snapshot and queue the alarm. */
    static void opened(ServerLevel level, UUID owner, UUID captainId, Guard captain, String squad, long now) {
        if (owner == null || captainId == null || !active()) return;
        if (PENDING.containsKey(captainId)) return;
        if (PENDING.size() > 256) PENDING.clear();
        Vec3 pos = captain.position();
        int enemies = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(COUNT_RADIUS, 8.0D, COUNT_RADIUS),
                LivingEntity::isAlive)) {
            if (e.distanceToSqr(pos) <= COUNT_RADIUS * COUNT_RADIUS && VeterancyEvents.realEnemy(captain, e)) enemies++;
        }
        long delay = Math.max(0, RallyConfig.i(RallyConfig.CONTACT_ALARM_DELAY, 4)) * 20L;
        PENDING.put(captainId, new Pending(now + delay, owner, captainId, squad, level.dimension(), pos.x, pos.z, enemies));
    }

    /** Once a second (server tick, only while something is queued): sends the alarms that are due. */
    static void tick(MinecraftServer server) {
        if (PENDING.isEmpty()) return;
        long now = server.overworld().getGameTime();
        if (now % 20L != 0L) return;
        if (!active()) {
            PENDING.clear();
            return;
        }
        Iterator<Pending> it = PENDING.values().iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            if (now < p.due()) continue;
            it.remove();
            send(server, p, now);
        }
    }

    private static void send(MinecraftServer server, Pending p, long now) {
        Long last = LAST_SENT.get(p.captain());
        long cooldown = Math.max(0, RallyConfig.i(RallyConfig.CONTACT_ALARM_COOLDOWN, 60)) * 20L;
        if (last != null && now - last < cooldown && now >= last) return;
        ServerPlayer player = server.getPlayerList().getPlayer(p.owner());
        if (player == null || !player.level().dimension().equals(p.dim())) return;
        double dx = p.x() - player.getX(), dz = p.z() - player.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist <= RallyConfig.i(RallyConfig.CONTACT_ALARM_RADIUS, 48)) return; // close: you see and hear it
        Deque<Long> sent = PER_PLAYER.computeIfAbsent(p.owner(), k -> new ArrayDeque<>());
        while (!sent.isEmpty() && (now - sent.peekFirst() >= MINUTE_TICKS || now < sent.peekFirst())) sent.pollFirst();
        if (sent.size() >= MAX_PER_MINUTE) return;
        long rounded = Math.max(10L, Math.round(dist / 10.0D) * 10L);
        // Bearing from the player: 0 = north (-Z), 90 = east (+X).
        double deg = Math.toDegrees(Math.atan2(dx, -dz));
        int idx = Math.floorMod((int) Math.round(deg / 45.0D), 8);
        Component point = Component.translatable("rallyguard.alarm.point." + POINTS[idx]);
        Component line = p.enemies() > 0
                ? Component.translatable("rallyguard.alarm.contact", p.squad(), p.enemies(), rounded, point)
                : Component.translatable("rallyguard.alarm.contact_nocount", p.squad(), rounded, point);
        player.sendSystemMessage(line.copy().withStyle(ChatFormatting.YELLOW));
        if (LAST_SENT.size() > 2048) LAST_SENT.clear();
        LAST_SENT.put(p.captain(), now);
        sent.addLast(now);
    }

    static void forgetPlayer(UUID owner) {
        PER_PLAYER.remove(owner);
        PENDING.values().removeIf(p -> p.owner().equals(owner));
    }

    static void clearAll() {
        PENDING.clear();
        LAST_SENT.clear();
        PER_PLAYER.clear();
    }

    /** Registered on the game bus: delivery once a second, per-player memory off on logout. */
    public static final class Events {
        @SubscribeEvent
        public void onServerTick(ServerTickEvent.Post event) {
            tick(event.getServer());
        }

        @SubscribeEvent
        public void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
            forgetPlayer(event.getEntity().getUUID());
        }
    }
}
