package net.hfstack.rallyguard.demo;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.network.GuardCommandNetworking;
import net.hfstack.rallyguard.network.payload.CommandKeyC2SPayload;
import net.hfstack.rallyguard.network.payload.Destination;
import net.hfstack.rallyguard.network.payload.IssueMusterOrderC2SPayload;
import net.hfstack.rallyguard.network.payload.SetSelectionC2SPayload;
import net.hfstack.rallyguard.order.CommanderHotkeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * F669: the demo's rehearsal in CI - preset {@code demo} of {@code /rally sim batch} (so {@code build.yml} runs it with
 * {@code -f preset=demo}; {@code SimRunner.startBatch} hands it here). A fake player (the CI commander of
 * {@code SimAutorun}) builds the scene and plays each built step through the same server path as the client: it calls
 * the payload handlers of {@link GuardCommandNetworking} with a context whose player is the fake one (selection, LINE
 * muster, muster with the ghost's anchor, Shift+H). It waits up to {@link #STEP_CAP} ticks per step for the guide to
 * see the step done, runs {@code repetir} once in step 5, then {@code limpiar}, checks that every recorded block is
 * back and no demo entity is left, and writes {@code rally-sim/<batch>-demo/summary.md}: one row per step,
 * {@code armado / completado / limpio / sin probar a la vista}.
 */
public final class DemoRehearsal {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int STEP_CAP = 120 * 20, ACT_AT = 40, REPEAT_AT = 60, RETREAT_AT = 120;

    /** Step titles for the summary (a dedicated server may not resolve the mod's lang files). */
    private static final String[] TITLES = {"", "Los ítems nuevos", "Formar una línea", "Mover las dos escuadras desde arriba",
            "La mesa de batalla", "Herido y en apuros: el cuerno", "Un veterano con rasgo raro", "Los elfos del bosque"};
    private static boolean active;
    @Nullable
    private static ServerPlayer player;
    private static int lastStep, stepTicks, endTicks;
    private static long startedAt;
    private static boolean cleaned, sprinting;
    private static final boolean[] ARMED = new boolean[DemoState.STEPS + 1];
    private static final boolean[] TIMED_OUT = new boolean[DemoState.STEPS + 1];
    private static final double[] SECONDS = new double[DemoState.STEPS + 1];
    private static int repeats;
    @Nullable
    private static DemoState.Scene scene;
    @Nullable
    private static DemoScene.Cleanup cleanup;
    private static final List<Long> FORCED = new ArrayList<>();
    private static final List<String> NOTES = new ArrayList<>();
    @Nullable
    private static String buildError;

    public static boolean active() {
        return active;
    }

    /** Starts the rehearsal for {@code p}; returns an error, or null when started (a scene that can't be built still
     *  writes its summary and ends the batch). */
    @Nullable
    public static Component start(ServerPlayer p, @Nullable String speed) {
        if (active) return Component.translatable("gui.rallyguard.sim.busy");
        active = true;
        player = p;
        lastStep = 0;
        stepTicks = 0;
        endTicks = 0;
        repeats = 0;
        cleaned = false;
        cleanup = null;
        buildError = null;
        NOTES.clear();
        java.util.Arrays.fill(ARMED, false);
        java.util.Arrays.fill(TIMED_OUT, false);
        java.util.Arrays.fill(SECONDS, 0.0D);
        ServerLevel level = p.serverLevel();
        startedAt = level.getGameTime();
        // A fake player loads no chunks: keep the scene's (and the enemy's) chunks ticking while the rehearsal runs.
        int pcx = p.blockPosition().getX() >> 4, pcz = p.blockPosition().getZ() >> 4;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (level.setChunkForced(pcx + dx, pcz + dz, true)) FORCED.add(net.minecraft.world.level.ChunkPos.asLong(pcx + dx, pcz + dz));
            }
        }
        DemoGuide.registerFake(p);
        Component error = DemoScene.build(p);
        if (error != null) {
            buildError = error.getString();
            finish(level);
            return null;
        }
        scene = DemoState.get(level).scene(p.getUUID());
        if ("sprint".equalsIgnoreCase(speed)) sprinting = level.getServer().tickRateManager().requestGameToSprint(20 * 60 * 60);
        LOG.info("[rallyguard] demo rehearsal: scene at {} ({} blocks, {} guards)", scene.centre.toShortString(),
                scene.blocks.size(), scene.guards.size());
        for (String id : new String[] {"mine", "sandbag", "spear", "retreat_horn"}) { // F670: their registry, in the log
            ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("rallyguard", id);
            LOG.info("[rallyguard] F670 item {}: {}", rl, BuiltInRegistries.ITEM.containsKey(rl) ? "registered" : "MISSING");
        }
        DemoGuide.start(p, scene);
        return null;
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (!active || player == null) return;
        ServerLevel level = player.serverLevel();
        try {
            tick(level);
        } catch (RuntimeException e) {
            LOG.error("[rallyguard] demo rehearsal failed", e);
            NOTES.add("Excepción: " + e);
            if (!cleaned && scene != null) {
                cleanUp(level);
            }
            finish(level);
        }
    }

    private static void tick(ServerLevel level) {
        DemoState.Scene s = scene;
        if (s == null) return;
        if (cleaned) {
            if (++endTicks == 20) { // a second later: discarded entities have left the level
                cleanup = DemoScene.verify(level, s);
                finish(level);
            }
            return;
        }
        if (s.step > DemoState.STEPS) {
            if (lastStep >= 1 && lastStep <= DemoState.STEPS) SECONDS[lastStep] = stepTicks / 20.0D;
            cleanUp(level);
            return;
        }
        if (s.step != lastStep) {
            if (lastStep >= 1 && lastStep <= DemoState.STEPS) SECONDS[lastStep] = stepTicks / 20.0D;
            lastStep = s.step;
            stepTicks = 0;
            ARMED[s.step] = DemoScene.aliveGuards(level, s).size() >= 4 && (s.step != 5 || !s.enemies.isEmpty());
        }
        stepTicks++;
        int cx = s.centre.getX(), cz = s.centre.getZ();
        switch (s.step) {
            case 2 -> {
                if (stepTicks == ACT_AT) {
                    // The commander stands south of the field facing north (yaw 180) and musters a LINE where it stands,
                    // as the Ledger's LINE button does without the ghost.
                    placeCommander(level, cx, cz + 9, 180.0F);
                    List<Integer> all = ids(DemoScene.aliveGuards(level, s));
                    GuardCommandNetworking.handleSetSelection(new SetSelectionC2SPayload(all), ctx());
                    BlockPos at = player.blockPosition();
                    GuardCommandNetworking.handleIssueMusterOrder(new IssueMusterOrderC2SPayload(all,
                            new Destination(at.getX(), at.getY(), at.getZ(), 180), "LINE"), ctx());
                }
            }
            case 3 -> {
                if (stepTicks == ACT_AT) {
                    // Each squad to its own spot with the ghost's anchor (what the eagle's view + ghost send).
                    // 7 blocks from step 2's line (z + 9), 6+ from the refuge's door (z - 3): step 5 is a real walk.
                    musterAt(level, DemoScene.alive(level, s.lancers), cx - 6, cz + 2);
                    musterAt(level, DemoScene.alive(level, s.archers), cx + 6, cz + 2);
                }
            }
            case 5 -> {
                if (stepTicks == REPEAT_AT && repeats == 0) {
                    repeats++;
                    DemoGuide.repeat(player, s); // /rally demo repetir: the enemy taken away and set up again
                    ARMED[5] = ARMED[5] && !s.enemies.isEmpty();
                }
                if (stepTicks == RETREAT_AT) {
                    StringBuilder where = new StringBuilder("Paso 5, guardias al ordenar la retirada (x, z respecto al centro; refugio x -2..2, z -8..-4):");
                    for (Guard g : DemoScene.aliveGuards(level, s)) {
                        where.append(String.format(Locale.ROOT, " (%.0f, %.0f)", g.getX() - cx - 0.5D, g.getZ() - cz - 0.5D));
                    }
                    NOTES.add(where.toString());
                    List<Integer> all = ids(DemoScene.aliveGuards(level, s));
                    GuardCommandNetworking.handleSetSelection(new SetSelectionC2SPayload(all), ctx());
                    GuardCommandNetworking.handleCommandKey(new CommandKeyC2SPayload(CommanderHotkeys.KEY_FIRE, true), ctx()); // Shift+H
                }
            }
            default -> {
            }
        }
        if (stepTicks >= STEP_CAP && s.step >= 1 && s.step <= DemoState.STEPS) {
            TIMED_OUT[s.step] = true;
            NOTES.add("Paso " + s.step + ": no se completó en " + STEP_CAP / 20 + " s");
            DemoGuide.skip(player, s);
        }
    }

    private static void musterAt(ServerLevel level, List<Guard> squad, int x, int z) {
        if (squad.isEmpty() || player == null) return;
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        List<Integer> ids = ids(squad);
        GuardCommandNetworking.handleSetSelection(new SetSelectionC2SPayload(ids), ctx());
        GuardCommandNetworking.handleIssueMusterOrder(new IssueMusterOrderC2SPayload(ids,
                new Destination(x, y, z, 180), "LINE" + IssueMusterOrderC2SPayload.AT_SUFFIX), ctx());
    }

    private static void placeCommander(ServerLevel level, int x, int z, float yaw) {
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        player.moveTo(x + 0.5D, y, z + 0.5D, yaw, 0.0F);
        player.setYHeadRot(yaw);
    }

    private static List<Integer> ids(Collection<Guard> guards) {
        List<Integer> out = new ArrayList<>();
        for (Guard g : guards) out.add(g.getId());
        return out;
    }

    private static void cleanUp(ServerLevel level) {
        if (scene == null || player == null) return;
        DemoState state = DemoState.get(level);
        DemoScene.cleanup(level, scene);
        state.remove(scene.owner);
        cleaned = true;
        endTicks = 0;
    }

    private static void finish(ServerLevel level) {
        active = false;
        for (long c : FORCED) level.setChunkForced(net.minecraft.world.level.ChunkPos.getX(c), net.minecraft.world.level.ChunkPos.getZ(c), false);
        FORCED.clear();
        if (sprinting) level.getServer().tickRateManager().stopSprinting();
        sprinting = false;
        if (player != null) DemoGuide.unregisterFake(player.getUUID());
        try {
            writeSummary();
        } catch (IOException e) {
            LOG.error("[rallyguard] demo rehearsal: could not write the summary", e);
        }
        net.hfstack.rallyguard.debug.SimAutorun.batchFinished(level.getServer());
    }

    private static void writeSummary() throws IOException {
        String batch = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "-demo";
        Path dir = Paths.get("rally-sim", batch);
        Files.createDirectories(dir);
        StringBuilder md = new StringBuilder();
        md.append("# Ensayo de `/rally demo` (F669)\n\n");
        md.append("Lote ").append(batch).append(" · jugador falso del CI · tope ").append(STEP_CAP / 20).append(" s por paso\n\n");
        if (buildError != null) {
            md.append("**Escena no armada:** ").append(buildError).append("\n\n");
        } else if (scene != null) {
            md.append("Escena en ").append(scene.centre.toShortString()).append(" · ").append(scene.blocks.size())
                    .append(" bloques registrados · ").append(scene.guards.size()).append(" guardias creados · ")
                    .append(repeats).append(" `repetir` en el paso 5\n\n");
        }
        boolean clean = cleanup != null && cleanup.clean();
        md.append("| Paso | Título | armado | completado | limpio | sin probar a la vista | segundos | qué vio el servidor |\n");
        md.append("|---|---|---|---|---|---|---|---|\n");
        for (int n = 1; n <= DemoState.STEPS; n++) {
            String title = TITLES[n];
            if (!DemoGuide.built(n)) {
                md.append("| ").append(n).append(" | ").append(title).append(" | pendiente | - | - | - | - | - |\n");
                continue;
            }
            boolean done = scene != null && scene.result[n] == DemoState.Result.DONE;
            md.append("| ").append(n).append(" | ").append(title).append(" | ").append(yes(ARMED[n]))
                    .append(" | ").append(done ? "sí" : TIMED_OUT[n] ? "no (tope)" : "no")
                    .append(" | ").append(yes(clean))
                    .append(" | ").append(n == 3 ? "sí (vista del águila: solo cliente)" : "no")
                    .append(" | ").append(String.format(Locale.ROOT, "%.1f", SECONDS[n]))
                    .append(" | ").append(scene == null || scene.detail[n] == null ? "-" : scene.detail[n]).append(" |\n");
        }
        md.append("\n");
        if (cleanup != null) {
            md.append("Limpieza: ").append(cleanup.blocks()).append(" bloques registrados, ")
                    .append(cleanup.wrongBlocks().size()).append(" distintos de su estado previo, ")
                    .append(cleanup.leftEntities().size()).append(" entidades de la demo quedan.\n");
            for (String w : cleanup.wrongBlocks().subList(0, Math.min(10, cleanup.wrongBlocks().size()))) md.append("- bloque ").append(w).append("\n");
            for (String e : cleanup.leftEntities().subList(0, Math.min(10, cleanup.leftEntities().size()))) md.append("- entidad ").append(e).append("\n");
        } else {
            md.append("Limpieza: no comprobada.\n");
        }
        md.append("\nÍtems F670 en el registro: ");
        for (String id : new String[] {"mine", "sandbag", "spear", "retreat_horn"}) {
            ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("rallyguard", id);
            md.append("`").append(rl).append("` ").append(BuiltInRegistries.ITEM.containsKey(rl) ? "sí" : "NO").append(" · ");
        }
        md.append("(la pestaña creativa es del cliente: sin probar a la vista)\n");
        if (!NOTES.isEmpty()) {
            md.append("\nNotas:\n");
            for (String note : NOTES) md.append("- ").append(note).append("\n");
        }
        Files.writeString(dir.resolve("summary.md"), md.toString(), StandardCharsets.UTF_8);
        LOG.info("[rallyguard] demo rehearsal finished: {}", dir.resolve("summary.md").toAbsolutePath());
        for (String line : md.toString().split("\n")) LOG.info("[rallyguard] demo | {}", line);
    }

    private static String yes(boolean b) {
        return b ? "sí" : "no";
    }

    /** A payload context for the fake player: work runs at once (we are on the server thread already). */
    private static IPayloadContext ctx() {
        ServerPlayer p = player;
        return new IPayloadContext() {
            @Override
            public ICommonPacketListener listener() {
                return p.connection;
            }

            @Override
            public Player player() {
                return p;
            }

            @Override
            public CompletableFuture<Void> enqueueWork(Runnable task) {
                task.run();
                return CompletableFuture.completedFuture(null);
            }

            @Override
            public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
                return CompletableFuture.completedFuture(task.get());
            }

            @Override
            public PacketFlow flow() {
                return PacketFlow.SERVERBOUND;
            }

            @Override
            public void handle(CustomPacketPayload payload) {
            }

            @Override
            public void finishCurrentTask(ConfigurationTask.Type type) {
            }
        };
    }
}
