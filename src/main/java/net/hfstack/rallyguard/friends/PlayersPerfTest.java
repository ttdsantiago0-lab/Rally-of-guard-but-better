package net.hfstack.rallyguard.friends;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** 2026-12-31: what an evening costs. {@code -Drally.playersPerf=N}: N pretend players far apart in a natural world (so animals, monsters and
 *  world generation are the real ones), each with ten guards; first standing still, then walking into new land. Pair it with a flight recording. */
public final class PlayersPerfTest {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int N = Integer.getInteger("rally.playersPerf", 0), APART = Integer.getInteger("rally.playersApart", 600), GUARDS = Integer.getInteger("rally.playersGuards", 10);

    private record Bot(ServerPlayer player, EmbeddedChannel wire) {
    }

    private final List<Bot> bots = new ArrayList<>();
    private int tick, slow;
    private long began, spent, worst, ticks;

    private static final java.lang.management.ThreadMXBean CPU = java.lang.management.ManagementFactory.getThreadMXBean();
    private volatile long since;
    private long cpuFrom, cpu;
    private final Map<String, Integer> stuck = new java.util.concurrent.ConcurrentHashMap<>();
    private Thread watch;

    @SubscribeEvent
    public void onBegin(ServerTickEvent.Pre event) {
        if (N <= 0) return;
        began = System.nanoTime();
        since = began;
        cpuFrom = CPU.getCurrentThreadCpuTime();
        if (watch != null) return;
        Thread main = Thread.currentThread();
        watch = new Thread(() -> { // what the server is doing when a tick has already taken 0.25 s
            while (true) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    return;
                }
                if (since == 0 || System.nanoTime() - since < 250_000_000L) continue;
                StringBuilder key = new StringBuilder();
                int n = 0;
                boolean wait = false;
                for (StackTraceElement f : main.getStackTrace()) {
                    String at = f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1) + "." + f.getMethodName();
                    if (at.contains("managedBlock") || at.contains("AwaitChunk")) wait = true;
                    if (f.getClassName().startsWith("java.") || f.getClassName().startsWith("jdk.") || at.contains("ServerChunkCache") || at.contains("EventLoop") || at.contains(".getChunk")) continue;
                    if (at.contains("lambda$tick$") || n >= 7) break;
                    key.append(at).append(" < ");
                    n++;
                }
                stuck.merge((wait ? "ESPERA CHUNK " : "") + key, 50, Integer::sum);
            }
        }, "rally-watch");
        watch.setDaemon(true);
        watch.start();
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (N <= 0) return;
        long took = System.nanoTime() - began;
        since = 0;
        cpu += CPU.getCurrentThreadCpuTime() - cpuFrom;
        spent += took;
        ticks++;
        worst = Math.max(worst, took);
        if (took > 50_000_000L) slow++;
        if (took > 400_000_000L && tick > 60) LOG.info("[PLAYERS] tiron de {} ms en el tick {}, acaba {}", took / 1_000_000L, tick, java.time.LocalTime.now());
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        tick++;
        if (tick == 19) record("entrada");
        if (tick == 60) record(null);
        if (tick == 20) for (int i = 0; i < N; i++) join(server, level, i);
        for (Bot b : bots) answer(b);
        if (tick < 60 || bots.isEmpty()) return;
        if (tick == 1590) record("guardias");
        if (tick == 1700) record(null);
        if (tick == 1600) for (Bot b : bots) for (int g = 0; g < GUARDS; g++) {
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, b.player.blockPosition().offset(g % 5 * 2 - 4, 0, 3 + g / 5 * 2));
            Guard x = tallestegg.guardvillagers.GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
            if (x != null) x.setOwnerId(b.player.getUUID());
            if (g == 0) LOG.info("[PLAYERS] guardias de {} en {}: {}", b.player.getScoreboardName(), at.toShortString(), x);
        }
        if (tick == 2000) {
            reset();
            record("quietos");
        }
        if (tick == 3200) {
            record("corriendo");
            say(level, "quietos, con guardias");
        }
        if (tick >= 3200 && tick < 4400) for (Bot b : bots) walk(level, b.player, 0.28D); // sprinting into new land
        if (tick == 4400) say(level, "corriendo a tierra nueva");
        if (tick == 4401) {
            record(null);
            stuck.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(25).forEach(e -> LOG.info("[PLAYERS] ATASCO {} ms {}", e.getValue(), e.getKey()));
            LOG.info("[PLAYERS] END");
            server.halt(false);
        }
    }

    private jdk.jfr.Recording tape;

    /** Closes the running flight recording into {@code /tmp/players-<name>.jfr} and starts the next one. */
    private void record(String next) {
        try {
            if (tape != null) {
                tape.dump(java.nio.file.Path.of("/tmp/players-" + tape.getName() + ".jfr"));
                tape.close();
            }
            tape = next == null ? null : new jdk.jfr.Recording(jdk.jfr.Configuration.getConfiguration("profile"));
            if (tape != null) {
                tape.setName(next);
                tape.start();
            }
        } catch (Exception e) {
            LOG.warn("[PLAYERS] sin grabacion", e);
        }
    }

    private void reset() {
        spent = worst = ticks = slow = 0;
        cpu = 0;
    }

    private void say(ServerLevel level, String what) {
        Map<String, Integer> kinds = new TreeMap<>();
        int all = 0;
        for (Entity e : level.getAllEntities()) {
            all++;
            kinds.merge(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> top = new ArrayList<>(kinds.entrySet());
        top.sort((a, b) -> b.getValue() - a.getValue());
        LOG.info("[PLAYERS] {}: CPU {} ms, {} ms por tick, peor {}, ticks de mas de 50 ms {} de {} | {} entidades, {} chunks | {}", what, String.format(Locale.ROOT, "%.1f", cpu / 1e6D / Math.max(1, ticks)), String.format(Locale.ROOT, "%.1f", spent / 1e6D / Math.max(1, ticks)),
                worst / 1_000_000L, slow, ticks, all, level.getChunkSource().getLoadedChunksCount(), top.subList(0, Math.min(14, top.size())));
        reset();
    }

    private void walk(ServerLevel level, ServerPlayer p, double step) {
        double x = p.getX() + step, z = p.getZ();
        if (!level.isPositionEntityTicking(BlockPos.containing(x, 70, z))) return; // a client waits for the land too
        p.moveTo(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)), z, -90.0F, 0.0F);
        level.getChunkSource().move(p);
    }

    private void join(MinecraftServer server, ServerLevel level, int i) {
        GameProfile who = new GameProfile(new UUID(77L, i), "Bot" + i);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(who, false);
        ServerPlayer p = new ServerPlayer(server, level, who, cookie.clientInformation());
        Connection c = new Connection(PacketFlow.SERVERBOUND);
        EmbeddedChannel wire = new EmbeddedChannel(c);
        NetworkRegistry.configureMockConnection(c);
        long t0 = System.nanoTime();
        server.getPlayerList().placeNewPlayer(c, p, cookie);
        LOG.info("[PLAYERS] entrar costo {} ms", (System.nanoTime() - t0) / 1_000_000L);
        int x = (i % 2 * 2 - 1) * APART / 2, z = (i / 2 * 2 - 1) * APART / 2;
        level.getChunk(x >> 4, z >> 4);
        p.teleportTo(level, x + 0.5D, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5D, 0.0F, 0.0F);
        level.getChunkSource().move(p);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, -1, 9, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.SATURATION, -1, 0, false, false));
        bots.add(new Bot(p, wire));
        LOG.info("[PLAYERS] {} entra en {}", who.getName(), p.blockPosition().toShortString());
    }

    /** What a client's network would answer by itself. */
    private void answer(Bot b) {
        for (Object o; (o = b.wire.readOutbound()) != null; ) {
            if (o instanceof ClientboundKeepAlivePacket k) b.player.connection.handleKeepAlive(new ServerboundKeepAlivePacket(k.getId()));
            else if (o instanceof ClientboundChunkBatchFinishedPacket) b.player.connection.handleChunkBatchReceived(new ServerboundChunkBatchReceivedPacket(20.0F));
            else if (o instanceof net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket t)
                b.player.connection.handleAcceptTeleportPacket(new net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket(t.getId()));
            else if (!(o instanceof Packet<?>)) io.netty.util.ReferenceCountUtil.release(o);
        }
    }
}
