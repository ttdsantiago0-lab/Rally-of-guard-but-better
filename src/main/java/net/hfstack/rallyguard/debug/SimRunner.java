package net.hfstack.rallyguard.debug;

import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.command.CommandStructure;
import net.hfstack.rallyguard.command.SquadDirectives;
import net.hfstack.rallyguard.compat.GunAmmo;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.DirectiveRegistry;
import net.hfstack.rallyguard.contract.ForceRegistry;
import net.hfstack.rallyguard.contract.FormationRegistry;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.contract.PackRegistry;
import net.hfstack.rallyguard.contract.Stance;
import net.hfstack.rallyguard.contract.StanceRegistry;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.debug.sim.SimArena;
import net.hfstack.rallyguard.debug.sim.SimReport;
import net.hfstack.rallyguard.debug.sim.SimRun;
import net.hfstack.rallyguard.debug.sim.SimScenario;
import net.hfstack.rallyguard.formation.Formation;
import net.hfstack.rallyguard.formation.FormationShape;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.Engagement;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * E2A block 3 - simulation v2, a learning platform that runs unattended
 * ({@code docs/SIMULACIONES.md}):
 * <pre>
 *   /rally sim batch &lt;preset|all&gt; [--minutes N] [--seeds N] [--tickrate sprint|normal]
 *   /rally sim stop
 *   /rally sim &lt;A|B|C|D|ALL|scenario id&gt; [seed] [repetitions]   (E1 aliases)
 * </pre>
 * The scenario matrix is data ({@link SimScenario}). Runs go one after another on a ground
 * arena ({@link SimArena}) built once per batch, away from the player and never over a
 * build. Each run: terrain, two sides spawned alternately in formation with IDENTICAL kit
 * and health (blue = simulation commander, red = a second simulation commander, or mobs
 * holding the same equipment), captains computed and directives pushed (block 1), 3 s to
 * settle, then both sides engage; a light driver only re-targets units left with no living
 * enemy, so the guards' own AI (Guard Villagers + Rally's gate, engagement cap, ladder)
 * decides the fight. A run ends when a side is gone, at the time cap, or when no damage
 * happens for {@code simulation.stuckSeconds} (stuck: retried once with another seed).
 * Everything spawned is removed after each run, and veterancy XP is never earned by
 * simulation units (their ranks stay as set). Output: {@link SimReport}.
 */
public final class SimRunner {

    public static final UUID SIM_OWNER = UUID.fromString("5a1d0000-0000-4000-8000-000000000001");
    public static final UUID SIM_RED = UUID.fromString("5a1d0000-0000-4000-8000-000000000002");
    private static final int FORM_TICKS = 60;
    private static final int BUILD_ROWS_PER_TICK = 4;

    private enum Phase { IDLE, BUILD, SETUP, FORM, FIGHT }

    private record Job(String scenario, long seed, int rep, boolean control, boolean retry) {
    }

    private static Phase phase = Phase.IDLE;
    private static ServerPlayer player;
    private static ServerLevel level;
    private static SimArena arena;
    /** F617: this run has the tag sim:clean (InstructionRunner.simReset at start and end). */
    private static boolean simClean;

    /** F616: the refuge house's door this run (null when none is built). */
    @javax.annotation.Nullable
    public static net.minecraft.core.BlockPos refugeDoor() {
        return arena == null ? null : arena.refugeDoor;
    }
    private static SimScenario.Matrix matrix;
    private static final Deque<Job> QUEUE = new ArrayDeque<>();
    private static final List<SimRun> RUNS = new ArrayList<>();
    private static final List<String> NOTES = new ArrayList<>();

    /** F677: a line for the batch notes from the sim helpers. */
    public static void note(String line) {
        NOTES.add(line);
    }
    private static String batchId, presetName, tickrate;
    private static int presetMinutes, minutesOverride;
    private static Path dir;

    /** F201: this batch's output folder (rally-sim/<batch>), or null before the first batch. */
    public static Path batchDir() {
        return dir;
    }
    private static boolean sprinting;

    // ==== Current run ====
    private static Job job;
    private static SimScenario scenario;
    private static int tick, capTicks, lastDamageTick;
    private static final List<List<LivingEntity>> UNITS = List.of(new ArrayList<>(), new ArrayList<>());
    private static final List<Entity> MOUNTS = new ArrayList<>();
    private static final List<Set<UUID>> LEADERS = List.of(new HashSet<>(), new HashSet<>());
    private static final int[] LEADER_DEATHS = new int[2];
    private static double cohesionSum, distSum, perfPeakMs;
    private static int cohesionN, distN;
    private static long perfStart;

    public static boolean running() {
        return phase != Phase.IDLE;
    }

    // ==== Starting ====

    /**
     * Starts a batch. {@code scenarioIds} non-null = exactly those scenarios (aliases);
     * otherwise the preset's. {@code minutes}/{@code seeds} 0 = the preset's. Returns an error
     * message, or null when started.
     */
    public static Component startBatch(ServerPlayer p, String preset, List<String> scenarioIds, long seedBase,
                                       int seeds, int minutes, String speed) {
        if (running()) return Component.translatable("gui.rallyguard.sim.busy");
        // F669: preset "demo" = the rehearsal of /rally demo (its own loop and summary, no scenario matrix)
        if (scenarioIds == null && "demo".equalsIgnoreCase(preset)) return net.hfstack.rallyguard.demo.DemoRehearsal.start(p, speed);
        try {
            matrix = SimScenario.load(FMLPaths.CONFIGDIR.get().resolve("rallyguard-sim-scenarios.json"));
        } catch (IOException | RuntimeException e) {
            return Component.translatable("gui.rallyguard.sim.matrix_error", e.toString());
        }
        NOTES.clear();
        STRAYS.clear();
        RUNS.clear();
        QUEUE.clear();
        List<String> ids;
        int presetSeeds;
        if (scenarioIds != null) {
            ids = new ArrayList<>();
            for (String id : scenarioIds) {
                String key = id.toUpperCase(Locale.ROOT);
                if (key.equals("ALL")) ids.addAll(List.of("A", "B", "C", "D"));
                else if (matrix.scenarios().containsKey(key)) ids.add(key);
                else NOTES.add("Escenario desconocido: " + id);
            }
            presetName = "alias";
            presetSeeds = 1;
            presetMinutes = 2;
        } else {
            SimScenario.Preset pr = matrix.presets().get(preset.toLowerCase(Locale.ROOT));
            if (pr == null && preset.equalsIgnoreCase("all")) {
                pr = new SimScenario.Preset("all", new ArrayList<>(matrix.scenarios().keySet()), 2, 2);
            }
            if (pr == null) return Component.translatable("gui.rallyguard.sim.unknown_preset", preset,
                    String.join(", ", matrix.presets().keySet()));
            ids = new ArrayList<>();
            for (String id : pr.scenarios()) {
                if (matrix.scenarios().containsKey(id)) ids.add(id);
                else NOTES.add("El preset nombra un escenario que no existe: " + id);
            }
            presetName = pr.name();
            presetSeeds = pr.seeds();
            presetMinutes = pr.minutes();
        }
        if (ids.isEmpty()) return Component.translatable("gui.rallyguard.sim.bad_scenario");
        int nSeeds = seeds > 0 ? seeds : presetSeeds;
        minutesOverride = minutes;
        tickrate = speed == null || speed.isEmpty()
                ? RallyConfig.get(RallyConfig.SIM_TICKRATE::get, "normal") : speed.toLowerCase(Locale.ROOT);
        for (int s = 0; s < nSeeds; s++) {
            for (String id : ids) QUEUE.add(new Job(id, seedBase + s, s, false, false));
        }
        if ("sprint".equals(tickrate)) {
            Job first = QUEUE.peekFirst();
            QUEUE.addLast(new Job(first.scenario(), first.seed(), first.rep(), true, false));
        }

        player = p;
        level = p.serverLevel();
        int arenaSize = RallyConfig.i(RallyConfig.SIM_ARENA_SIZE, 96);
        for (String id : ids) { // F5 (2026-11-12): a batch can ask for a bigger arena (tag arena:N), e.g. to measure escapes
            SimScenario sc0 = matrix.scenarios().get(id);
            if (sc0 != null && !sc0.tag("arena").isEmpty()) {
                try {
                    arenaSize = Math.max(arenaSize, Math.min(320, Integer.parseInt(sc0.tag("arena"))));
                } catch (NumberFormatException ignored) {
                    // keep the default
                }
            }
        }
        arena = SimArena.find(level, p.blockPosition(), arenaSize,
                RallyConfig.i(RallyConfig.SIM_ARENA_DISTANCE, 128), RallyConfig.get(RallyConfig.SIM_FLOOR_BLOCK::get, "minecraft:stone"));
        if (arena == null) {
            QUEUE.clear();
            return Component.translatable("gui.rallyguard.sim.no_site");
        }
        arena.forceChunks(true);
        batchId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "-" + presetName;
        dir = Paths.get("rally-sim", batchId);
        if ("sprint".equals(tickrate)) {
            sprinting = level.getServer().tickRateManager().requestGameToSprint(20 * 60 * 60 * 12);
        }
        phase = Phase.BUILD;
        net.hfstack.rallyguard.tactics.DecisionTrace.forced = true; // V11: reasons are counted during batches
        say("gui.rallyguard.sim.batch_started", presetName, QUEUE.size(), arena.cx, arena.y, arena.cz, tickrate);
        return null;
    }

    public static void stop(String reason) {
        if (!running()) return;
        if (job != null) endRun(false, reason);
        QUEUE.clear();
        finishBatch();
    }

    // ==== Tick ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (phase == Phase.IDLE) return;
        long t0 = Perf.t0();
        try {
            if (player != null && player.isRemoved()) {
                // Respawn replaces the ServerPlayer object: follow the same player, stop only if they left.
                player = level.getServer().getPlayerList().getPlayer(player.getUUID());
            }
            if (player == null || player.hasDisconnected()) {
                stop("player left");
                return;
            }
            // 2026-11-06: a sprint lasts 12 game hours; a long batch (480 runs of 6 min) outlived it and the rest of the
            // batch ran at normal speed (seconds per run -> minutes per run). Keep sprinting until the batch says stop.
            if (sprinting && !level.getServer().tickRateManager().isSprinting() && (job == null || !job.control())) {
                level.getServer().tickRateManager().requestGameToSprint(20 * 60 * 60 * 12);
            }
            switch (phase) {
                case BUILD -> {
                    if (arena.buildStep(BUILD_ROWS_PER_TICK)) phase = Phase.SETUP;
                }
                case SETUP -> {
                    job = QUEUE.poll();
                    if (job == null) {
                        finishBatch();
                        return;
                    }
                    if (job.control() && sprinting) {
                        level.getServer().tickRateManager().stopSprinting();
                        sprinting = false;
                    }
                    setupRun();
                    phase = Phase.FORM;
                }
                case FORM -> {
                    tick++;
                    shieldGridFormTick(); // F249: only with shieldgrid: / sg:probe
                    if (tick >= FORM_TICKS) {
                        kitCheck(); // what they really carry when the fight starts (fightTick begins at FORM_TICKS + 1)
                        engage();
                        phase = Phase.FIGHT;
                    }
                }
                case FIGHT -> fightTick();
                default -> {
                }
            }
        } catch (RuntimeException e) {
            com.mojang.logging.LogUtils.getLogger().warn("[rallyguard] simulation stopped after an error", e);
            NOTES.add("Error: " + e);
            stop("error");
        } finally {
            Perf.add(Perf.Sys.SIM, t0);
        }
    }

    /** E3A F9: a formation run is measured this long after the Muster order. */
    private static final int FORMATION_MEASURE_TICKS = 20 * 30;

    private static void fightTick() {
        tick++;
        if (scenario != null && scenario.tags().contains("probe:hp")) hpProbe(false); // F92: measure only
        if (net.hfstack.rallyguard.debug.sim.SimExtras.profileOnly(scenario)) { // E3B G2: measured at spawn
            endRun(false, "");
            return;
        }
        perfPeakMs = Math.max(perfPeakMs, Perf.lastTickNanos() / 1.0e6);
        if (scenario.tags().contains("precedence")) {
            precedenceTick();
            if (job == null) return; // precedenceTick already ended the run (was a NPE in endRun: job == null)
        }
        net.hfstack.rallyguard.debug.sim.SimOracle.tick(level, tick, guardsOf(0), UNITS.get(1)); // sonda de techo
        net.hfstack.rallyguard.debug.sim.AttractionProbe.tick(level, tick, guardsOf(0), UNITS.get(1)); // F1
        net.hfstack.rallyguard.debug.sim.SimCombatStats.tick(tick, guardsOf(0), UNITS.get(1));
        net.hfstack.rallyguard.combat.MeleePairs.tick(tick, UNITS.get(0), UNITS.get(1)); // F380: melee:pair + pairShare
        if (tick % 20 == 0 && scenario.tags().contains("sidearm:sword")) { // F377: dry archers back in the fight on horseback
            for (Guard g : guardsOf(0)) {
                if (!g.isAlive() || !(g.getMainHandItem().getItem() instanceof net.minecraft.world.item.SwordItem)) continue;
                if (!bowInPack(g)) continue; // only archers that swapped (their bow went into the pack)
                SimProbe.count(g, g.isPassenger() ? "act:swordMountedSec" : "act:swordFootSec");
            }
        }
        net.hfstack.rallyguard.debug.sim.SimArsenal.tick(tick); // F244: fx:* one tick after each blue melee hit
        if (net.hfstack.rallyguard.debug.sim.SimDowned.active()) { // F234: wound:K:P / downed / carry
            java.util.function.Predicate<LivingEntity> inRefuge = null;
            if (arena != null && arena.refugeDoor != null) inRefuge = u0 -> arena.inRefuge(u0.getX(), u0.getY(), u0.getZ());
            net.hfstack.rallyguard.debug.sim.SimDowned.tick(tick, guardsOf(0), UNITS.get(1), inRefuge);
        }
        if (net.hfstack.rallyguard.debug.sim.SimExtras.tick(level, player, tick, FORM_TICKS, guardsOf(0))) { // E3B block S checks
            endRun(false, "");
            return;
        }
        if (scenario.formationTest()) {
            if (tick % 20 == 0) sample();
            if (tick >= FORM_TICKS + FORMATION_MEASURE_TICKS) {
                formationKept = formationKept();
                endRun(false, "");
            }
            return;
        }
        if (vip != null && escortTick()) return;
        if (marchShape != null && tick % 20 == 0) marchTick();
        if (tick % 20 == 0) {
            rideTick(); // F581: measure only
            adoptConverted();
            reorderTick(); // F167: off without reorder:N
            drive();
            sample();
        }
        if (!improv.isEmpty() && tick > FORM_TICKS && tick % 100 == 0) improvise();
        if (redWaveK > 0 && redWaveStart < 0 && tick >= FORM_TICKS + redWaveTicks) spawnRedWave();
        int blue = fighting(0), red = fighting(1); // F663: a surrendered guard is out of the fight
        if (red == 0 && blue > 0 && redWaveK > 0 && redWaveStart < 0 && tick < capTicks) { // F99: the 2nd half is still to come
            lastDamageTick = tick;
            return;
        }
        int stuckTicks = 20 * RallyConfig.i(RallyConfig.SIM_STUCK_SECONDS, 45);
        // 2026-11-05 (David): waves. A wave cleared with blue standing -> pause (eat, regroup), then the next wave.
        if (red == 0 && blue > 0 && wavesSpawned < waves && tick < capTicks) {
            if (waveClearTick < 0) {
                waveClearTick = tick;
                waveCleared(blue);
            }
            if (tick - waveClearTick >= wavePauseTicks) spawnWave();
            lastDamageTick = tick; // a pause between waves is not "stuck"
            return;
        }
        if (red == 0 && blue > 0 && waves > 1 && waveClearTick < 0) { // the last wave (once: an escort runs on)
            waveClearTick = tick;
            waveCleared(blue);
        }
        boolean escorting = vip != null; // an escort ends when the VIP arrives or falls, not when red is gone
        // F237: tag fullTime - red at 0 does not end the run (a structure's mobs join red only when adoptConverted finds them)
        boolean fullTime = scenario.tags().contains("fullTime");
        if (blue == 0 || (red == 0 && !escorting && !fullTime) || tick >= capTicks) {
            endRun(false, "");
        } else if (!escorting && tick - Math.max(lastDamageTick, FORM_TICKS) > stuckTicks && !scenario.tags().contains("nostuck")) {
            endRun(true, "");
        }
    }

    // ==== Waves (2026-11-05) ====
    // Tags: waves:N (default 1), wavePause:seconds (default 20) and waveKinds:a,b,... (wave i fights kind i, cycling;
    // same count, role and formation as the scenario's red side). Each wave cleared records in extra:
    // wavesCleared, wave<i>ClearS (seconds since the fight began), wave<i>Blue (guards standing) and wave<i>HpClear /
    // wave<i>HpNext (blue health when it was cleared / when the next wave arrived: what the pause recovered).
    private static int waves = 1, wavesSpawned = 1, waveClearTick = -1, wavePauseTicks = 400;
    private static Vec3 redAnchor;
    private static float redAnchorYaw;
    private static String[] waveKinds;

    private static void setupWaves(Vec3 anchor, float yaw) {
        waves = 1;
        wavesSpawned = 1;
        waveClearTick = -1;
        wavePauseTicks = 400;
        waveKinds = null;
        redAnchor = anchor;
        redAnchorYaw = yaw;
        try {
            if (!scenario.tag("waves").isEmpty()) waves = Math.max(1, Math.min(50, Integer.parseInt(scenario.tag("waves"))));
            if (!scenario.tag("wavePause").isEmpty())
                wavePauseTicks = 20 * Math.max(0, Math.min(300, Integer.parseInt(scenario.tag("wavePause"))));
        } catch (NumberFormatException e) {
            NOTES.add(scenario.id() + ": waves/wavePause no son números");
        }
        if (!scenario.tag("waveKinds").isEmpty()) waveKinds = scenario.tag("waveKinds").split(",");
        if (waves > 1) net.hfstack.rallyguard.debug.sim.SimExtras.put("waves", waves);
    }

    // ==== Split red (F99, 2026-11-22) ====
    // Tag redWave:K:S - K of the scenario's red units do not spawn at the start but S seconds after the fight begins, at
    // red's spawn anchor, in red's formation. Absent/invalid = current behaviour. The run never ends on "red == 0" while
    // the second group is pending. extra: wave2At (ticks since the fight began when it spawned), wave2AtS (seconds),
    // redAliveAtWave / redHpAtWave (first group alive / total health at that moment), redWave1End / redWave2End (alive
    // at the end, per group), redWaveK.
    private static int redWaveK = 0, redWaveTicks = 0, redWaveStart = -1;

    private static SimScenario.Side setupRedWave(SimScenario.Side cfg) {
        redWaveK = 0;
        redWaveTicks = 0;
        redWaveStart = -1;
        String v = scenario.tag("redWave");
        if (v.isEmpty() || cfg == null) return cfg;
        String[] p = v.split(":");
        try {
            int k = Integer.parseInt(p[0].trim());
            int sec = p.length > 1 ? Integer.parseInt(p[1].trim()) : 0;
            if (k <= 0 || k >= cfg.count() || sec < 0) {
                NOTES.add(scenario.id() + ": redWave fuera de rango " + v);
                return cfg;
            }
            redWaveK = k;
            redWaveTicks = 20 * Math.min(sec, 3600);
        } catch (NumberFormatException e) {
            NOTES.add(scenario.id() + ": redWave no son números " + v);
            return cfg;
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("redWaveK", redWaveK);
        return new SimScenario.Side(cfg.kind(), cfg.count() - redWaveK, cfg.role(), cfg.rank(), cfg.leader(),
                cfg.formation(), cfg.mounted(), cfg.fireMode(), cfg.leaderRank());
    }

    private static void spawnRedWave() {
        List<LivingEntity> red = UNITS.get(1);
        double hp = 0;
        for (LivingEntity e : red) if (e.isAlive() && !e.isRemoved()) hp += e.getHealth();
        net.hfstack.rallyguard.debug.sim.SimExtras.put("redAliveAtWave", alive(1));
        net.hfstack.rallyguard.debug.sim.SimExtras.put("redHpAtWave", hp);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("wave2At", tick - FORM_TICKS);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("wave2AtS", (tick - FORM_TICKS) / 20.0D);
        redWaveStart = red.size();
        SimScenario.Side c = scenario.red();
        String waveKind = scenario.tag("redWaveKind"); // F554: the late group may be another mob type
        if (!waveKind.isEmpty()) net.hfstack.rallyguard.debug.sim.SimExtras.put("redWaveKind", 1);
        SimScenario.Side cfg = new SimScenario.Side(waveKind.isEmpty() ? c.kind() : waveKind, redWaveK, c.role(),
                c.rank(), false, c.formation(), c.mounted(), c.fireMode(), c.leaderRank());
        List<Vec3> pos = slots(cfg, redAnchor, redAnchorYaw);
        for (int i = 0; i < pos.size(); i++) spawnUnit(1, cfg, i, pos.get(i), redAnchorYaw);
        drive(); // the new group gets its targets now, not up to a second later
    }

    private static void redWaveEnd() {
        if (redWaveK <= 0 || redWaveStart < 0) return;
        List<LivingEntity> red = UNITS.get(1);
        int a = 0, b = 0;
        for (int i = 0; i < red.size(); i++) {
            LivingEntity e = red.get(i);
            if (!e.isAlive() || e.isRemoved()) continue;
            if (i < redWaveStart) a++; else b++;
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("redWave1End", a);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("redWave2End", b);
    }

    private static void waveCleared(int blue) {
        String w = "wave" + wavesSpawned;
        net.hfstack.rallyguard.debug.sim.SimExtras.put("wavesCleared", wavesSpawned);
        net.hfstack.rallyguard.debug.sim.SimExtras.put(w + "ClearS", Math.max(0, tick - FORM_TICKS) / 20.0D);
        net.hfstack.rallyguard.debug.sim.SimExtras.put(w + "Blue", blue);
        net.hfstack.rallyguard.debug.sim.SimExtras.put(w + "HpClear", blueHealth());
    }

    private static double blueHealth() {
        double h = 0;
        for (LivingEntity e : UNITS.get(0)) if (e.isAlive()) h += e.getHealth();
        return h;
    }

    private static void spawnWave() {
        net.hfstack.rallyguard.debug.sim.SimExtras.put("wave" + wavesSpawned + "HpNext", blueHealth());
        SimScenario.Side cfg = scenario.red();
        if (waveKinds != null) {
            String kind = waveKinds[wavesSpawned % waveKinds.length].trim();
            cfg = new SimScenario.Side(kind, cfg.count(), cfg.role(), cfg.rank(), false, cfg.formation(), cfg.mounted(),
                    cfg.fireMode(), cfg.leaderRank());
        }
        List<Vec3> pos = slots(cfg, redAnchor, redAnchorYaw);
        for (int i = 0; i < pos.size(); i++) spawnUnit(1, cfg, i, pos.get(i), redAnchorYaw);
        wavesSpawned++;
        waveClearTick = -1;
    }

    // ==== Escort (2026-11-06, docs/ESCOLTA_Y_TESTUDO.md) ====
    // Tag escort:defend (blue DEFENDs the VIP: order/Escort) or escort:attack (blue just attacks, the VIP walks alone
    // behind them). The VIP is a villager without AI that walks from blue's start (west) to the east wall at a
    // stroll, across red's front; red goes for it. The run ends when it arrives (vipArrived) or falls (vipDied).
    // extra: vipArrived, vipDied, vipS (seconds since the fight began), vipHpEnd, vipDmgRed / vipDmgBlue / vipDmgOther,
    // vipWalked (blocks).
    private static net.minecraft.world.entity.npc.Villager vip;
    private static String escortMode = "";
    private static double vipX, vipZ, vipStartX, vipEndX, vipDmgRed, vipDmgBlue, vipDmgOther;
    /** Blocks per tick: 1.2 blocks a second, a villager's stroll. */
    private static final double VIP_SPEED = 0.06D;

    private static void setupEscort(int bx, int bz) {
        vipDmgRed = vipDmgBlue = vipDmgOther = 0;
        vipX = vipStartX = bx + 0.5D;
        vipZ = bz + 0.5D;
        vipEndX = arena.cx + arena.half() - 10 + 0.5D;
        net.minecraft.world.entity.npc.Villager v = EntityType.VILLAGER.create(level);
        if (v == null) {
            NOTES.add(scenario.id() + ": no se pudo crear el aldeano de la escolta");
            escortMode = "";
            return;
        }
        v.moveTo(vipX, arena.standY(bx, bz), vipZ, -90.0F, 0.0F);
        v.setNoAi(true);
        v.setPersistenceRequired();
        level.addFreshEntity(v);
        vip = v;
        if ("defend".equals(escortMode)) net.hfstack.rallyguard.order.CommanderHotkeys.defend(player, guardsOf(0), v);
    }

    /** One tick of the VIP's walk; true when the run just ended (arrived or fell). */
    private static boolean escortTick() {
        if (tick <= FORM_TICKS) return false;
        if (!vip.isAlive() || vip.isRemoved()) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("vipDied", 1);
            endRun(false, "VIP caído");
            return true;
        }
        vipX = Math.min(vipEndX, vipX + VIP_SPEED);
        vip.moveTo(vipX, arena.standY((int) Math.floor(vipX), (int) Math.floor(vipZ)), vipZ, -90.0F, 0.0F);
        vip.setYHeadRot(-90.0F);
        if (vipX >= vipEndX) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("vipArrived", 1);
            endRun(false, "");
            return true;
        }
        return false;
    }

    private static void escortReport() {
        net.hfstack.rallyguard.debug.sim.SimExtras.put("vipS", Math.max(0, tick - FORM_TICKS) / 20.0D);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("vipHpEnd", vip.isAlive() ? vip.getHealth() : 0.0D);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("vipDmgRed", vipDmgRed);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("vipDmgBlue", vipDmgBlue);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("vipDmgOther", vipDmgOther);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("vipWalked", vipX - vipStartX);
    }

    // ==== March (2026-11-06, testudo) ====
    // Tag march:<SHAPE> (LINE, TESTUDO...): instead of the free attack, blue musters in that shape facing red and Advances
    // (order/AdvanceOrder, 16 blocks) every 8 s until an enemy is within 12 blocks of its centre; then it holds and
    // fights from the formation. extra: marchAdvances, marchContactS (seconds until it stopped).
    private static FormationShape marchShape;
    private static int lastAdvanceTick;

    private static boolean startMarch() {
        marchShape = null;
        String shape = scenario.tag("march");
        if (shape.isEmpty()) return false;
        try {
            marchShape = FormationShape.valueOf(shape.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            NOTES.add(scenario.id() + ": march:" + shape + " no es una forma");
            return false;
        }
        List<Guard> blue = guardsOf(0);
        if (blue.isEmpty()) return true;
        Vec3 c = centre(blue);
        new net.hfstack.rallyguard.order.MusterOrder(c, 180.0F, marchShape).execute(player, blue);
        lastAdvanceTick = tick;
        return true;
    }

    private static Vec3 centre(List<? extends LivingEntity> units) {
        double x = 0, y = 0, z = 0;
        for (LivingEntity e : units) {
            x += e.getX();
            y += e.getY();
            z += e.getZ();
        }
        return new Vec3(x / units.size(), y / units.size(), z / units.size());
    }

    private static void marchTick() {
        List<Guard> blue = guardsOf(0);
        if (blue.isEmpty() || net.hfstack.rallyguard.debug.sim.SimExtras.get("marchContactS") >= 0) return;
        Vec3 c = centre(blue);
        // marchCharge:<blocks>: the Roman way - march under cover, then break ranks and charge when this close
        double charge = 0;
        try {
            if (!scenario.tag("marchCharge").isEmpty()) charge = Double.parseDouble(scenario.tag("marchCharge"));
        } catch (NumberFormatException ignored) {
        }
        double contact = charge > 0 ? charge : 12.0D;
        for (LivingEntity r : UNITS.get(1)) {
            if (r.isAlive() && r.distanceToSqr(c) < contact * contact) {
                net.hfstack.rallyguard.debug.sim.SimExtras.put("marchContactS", Math.max(0, tick - FORM_TICKS) / 20.0D);
                if (charge > 0) { // free attack from here on (as engage() does for everyone else)
                    for (Guard g : blue) GuardModes.free(g);
                    SquadDirectives.pushOrder(SquadDirectives.Kind.ATTACK, blue, level.getGameTime());
                    marchShape = null;
                }
                return;
            }
        }
        if (tick - lastAdvanceTick >= 160) {
            new net.hfstack.rallyguard.order.AdvanceOrder().execute(player, blue);
            lastAdvanceTick = tick;
            net.hfstack.rallyguard.debug.sim.SimExtras.put("marchAdvances", Math.max(0, net.hfstack.rallyguard.debug.sim.SimExtras.get("marchAdvances")) + 1);
        }
    }

    // ==== Run setup ====

    private static void setupRun() {
        scenario = matrix.scenarios().get(job.scenario());
        int minutes = minutesOverride > 0 ? minutesOverride : scenario.minutes() > 0 ? scenario.minutes() : presetMinutes;
        capTicks = 20 * 60 * Math.max(1, minutes);
        tick = 0;
        lastDamageTick = 0;
        cohesionSum = distSum = perfPeakMs = 0;
        cohesionN = distN = 0;
        LEADER_DEATHS[0] = LEADER_DEATHS[1] = 0;
        for (List<LivingEntity> u : UNITS) u.clear();
        for (Set<UUID> l : LEADERS) l.clear();
        MOUNTS.clear();
        RIDE_LAST.clear(); // F581
        RIDE_DIST.clear();
        camelSitSec = 0;
        simClean = scenario.tags().contains("sim:clean"); // F617
        if (simClean) net.hfstack.rallyguard.command.InstructionRunner.simReset(); // F617: before any guard is made
        SimProbe.begin();
        net.hfstack.rallyguard.debug.sim.SimExtras.begin(scenario); // E3B block S
        net.hfstack.rallyguard.debug.sim.SimGround.begin(level, scenario); // F204: item count; tag noloot
        net.hfstack.rallyguard.debug.sim.SimArrows.begin(scenario); // F406: arrow count; tag arrows:ttl:N
        SimProbe.allowXp = scenario.pace(); // E3A V8: only pace scenarios earn XP
        String gvNote = net.hfstack.rallyguard.debug.sim.SimGvConfig.apply(scenario); // torneo: gv:creepers
        if (!gvNote.isEmpty() && !NOTES.contains(gvNote)) NOTES.add(gvNote);
        net.hfstack.rallyguard.tactics.DecisionTrace.resetCounts();
        DEATH_TICK.clear();
        firstBlueDamage = -1;
        pursuitSum = 0;
        pursuitN = 0;
        perfStart = Perf.allNanos();

        int half = arena.half();
        int d = Math.max(6, Math.min(scenario.distance(), arena.size - 16));
        int bx = arena.cx, bz = arena.cz + d / 2;
        float blueYaw = 180.0F;
        escortMode = scenario.tag("escort"); // 2026-11-06: a VIP walks west -> east across red's front
        if (!escortMode.isEmpty()) bx = arena.cx - (arena.half() - 12);
        int rx, rz;
        float redYaw;
        if ("flank".equals(scenario.position())) {
            rx = arena.cx + Math.min(d / 2 + 8, half - 4);
            rz = bz;
            redYaw = 90.0F;
        } else if ("ring".equals(scenario.position())) { // F663: red in the centre, blue in a ring of radius distance
            rx = arena.cx;
            rz = arena.cz;
            redYaw = 0.0F;
        } else if ("rear".equals(scenario.position())) { // E3B M: red behind blue (blue faces away from it)
            rx = arena.cx;
            rz = Math.min(bz + 12, arena.cz + half - 4);
            redYaw = 180.0F;
        } else {
            rx = arena.cx;
            rz = arena.cz - d / 2;
            redYaw = 0.0F;
        }
        String terrain = "height".equals(scenario.position()) ? "hill" : scenario.terrain();
        int repaired = arena.repair(); // earlier runs' craters (2026-11-05)
        if (repaired > 0) net.hfstack.rallyguard.debug.sim.SimExtras.put("arenaRepaired", repaired);
        arena.villageRowB = scenario.tags().contains("village:rowB"); // F29: the village without row A
        arena.villageOpenDoors = scenario.tags().contains("village:openDoors"); // F44: doors placed open
        arena.refugeOpenDoor = scenario.tags().contains("stand:leash"); // F616: the refuge door placed open
        arena.refugeGap = scenario.tags().contains("stand:gap"); // F620: the refuge doorway left open (no door)
        net.hfstack.rallyguard.combat.Breach.reset(scenario.tags().contains("door:breach")); // F46: open the door in the way
        { // F685: the sandbag row spans blue's slots + 4 each side; its measures exist only on that terrain
            boolean bags = "sandbags".equals(terrain);
            int toRed = rz < bz ? -1 : 1;
            if (bags) {
                double x0 = bx, x1 = bx;
                for (Vec3 p : slots(scenario.blue(), new Vec3(bx + 0.5, arena.y, bz + 0.5), blueYaw)) {
                    x0 = Math.min(x0, p.x);
                    x1 = Math.max(x1, p.x);
                }
                arena.sandbagX0 = (int) Math.floor(x0) - 4;
                arena.sandbagX1 = (int) Math.floor(x1) + 4;
            }
            net.hfstack.rallyguard.debug.sim.SimSandbags.begin(bags, bz + 2 * toRed, toRed);
        }
        arena.terrain(terrain, bx, bz, rx, rz, job.seed());
        if (scenario.tags().contains("refuge:house")) refugeHouse(bx, bz, blueYaw); // F50: the refuge is a house with a door
        placeStructure(bx, bz); // F237/F242: tags place: / placeTpl: / guardians: (a mod's structure, its guards); off without them
        placeShieldGrid(bx, bz); // F249: tag shieldgrid:<tier> (Shield Grid's energy shield over blue); off without it
        net.hfstack.rallyguard.command.InstructionInterpreter.simFleeCompact = scenario.tags().contains("retreat:compact"); // F54
        net.hfstack.rallyguard.command.InstructionInterpreter.simArriveHoldLos = scenario.tags().contains("retreat:arriveHold:los"); // F449
        net.hfstack.rallyguard.command.InstructionInterpreter.simArriveHold = scenario.tags().contains("retreat:arriveHold")
                || net.hfstack.rallyguard.command.InstructionInterpreter.simArriveHoldLos; // F436
        net.hfstack.rallyguard.command.InstructionInterpreter.simRetreatStand = scenario.tags().contains("retreat:stand"); // F611
        net.hfstack.rallyguard.command.InstructionInterpreter.simStallCharge = scenario.tags().contains("adv:stallCharge"); // F633
        net.hfstack.rallyguard.command.InstructionInterpreter.simStallChargeOff = scenario.tags().contains("off:advanceCharge"); // F639
        net.hfstack.rallyguard.order.CommandTargeting.simWarForeign = scenario.tags().contains("war:foreign"); // F641
        net.hfstack.rallyguard.order.CommandTargeting.WAR_FOREIGN_SEEN.clear(); // F641
        if (net.hfstack.rallyguard.command.InstructionInterpreter.stallChargeOn()) net.hfstack.rallyguard.debug.sim.SimExtras.put("act:stallCharge", 0); // F639: also untagged
        net.hfstack.rallyguard.tactics.Tactics.simFirmMeleeR = 0.0D; // F664: tag hold:firmMelee:R
        try {
            String r = scenario.tag("hold:firmMelee");
            if (!r.isEmpty()) net.hfstack.rallyguard.tactics.Tactics.simFirmMeleeR = Math.max(0, Integer.parseInt(r.trim()));
        } catch (NumberFormatException e) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("firmMeleeR:bad", 1.0D);
        }
        if (net.hfstack.rallyguard.tactics.Tactics.simFirmMeleeR > 0.0D)
            net.hfstack.rallyguard.debug.sim.SimExtras.put("firmMeleeR", net.hfstack.rallyguard.tactics.Tactics.simFirmMeleeR);
        net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearReach = 0.0D; // F636: tag hold:engageNear:foot:R
        try {
            String r = scenario.tag("hold:engageNear:foot");
            if (!r.isEmpty()) net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearReach = Math.max(0, Integer.parseInt(r.trim()));
        } catch (NumberFormatException e) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("engageNearReach:bad", 1.0D);
        }
        net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearFoot = scenario.tags().contains("hold:engageNear:foot") // F635
                || net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearReach > 0.0D; // F636
        if (net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearReach > 0.0D)
            net.hfstack.rallyguard.debug.sim.SimExtras.put("engageNearReach", net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearReach);
        net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNear = scenario.tags().contains("hold:engageNear") // F634
                || net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearFoot;
        if (net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNear) net.hfstack.rallyguard.debug.sim.SimExtras.put("act:engageNear", 0);
        if (net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearFoot) net.hfstack.rallyguard.debug.sim.SimExtras.put("act:engageNearSkipMounted", 0);
        net.hfstack.rallyguard.event.GuardStanceHandler.simRoutTarget = scenario.tags().contains("rout:target"); // F612
        net.hfstack.rallyguard.event.GuardStanceHandler.simRoutGame = scenario.tags().contains("rout:game"); // F613
        net.hfstack.rallyguard.event.GuardStanceHandler.simRoutOff = scenario.tags().contains("off:routTarget"); // F652
        // F652: act:routTarget starts at 0 in every run with the rule on (the key's default too, not only the tags)
        if (net.hfstack.rallyguard.event.GuardStanceHandler.simRoutTarget
                || net.hfstack.rallyguard.event.GuardStanceHandler.routGame()) net.hfstack.rallyguard.debug.sim.SimExtras.put("act:routTarget", 0);
        if (net.hfstack.rallyguard.event.GuardStanceHandler.routGame()) net.hfstack.rallyguard.debug.sim.SimExtras.put("act:routMemMiss", 0);
        if (arena.terrainBlocks() > 0) net.hfstack.rallyguard.debug.sim.SimExtras.put("terrainBlocks", arena.terrainBlocks());

        Vec3 lodBack = Vec3.directionFromRotation(0, blueYaw + 180.0F).multiply(1, 0, 1).normalize(); // F127: observer
        net.hfstack.rallyguard.debug.sim.SimAiLod.begin(scenario, bx + 0.5 + lodBack.x * 16, bz + 0.5 + lodBack.z * 16);
        List<Vec3> bluePos = new java.util.ArrayList<>(slots(scenario.blue(), new Vec3(bx + 0.5, arena.y, bz + 0.5), blueYaw));
        if ("ring".equals(scenario.position())) { // F663: same count, spread evenly on a circle around red
            int nb = bluePos.size();
            double ringR = Math.min(d, half - 4);
            bluePos.clear();
            for (int i = 0; i < nb; i++) {
                double ang = 2.0D * Math.PI * i / Math.max(1, nb);
                bluePos.add(new Vec3(arena.clampX(rx + Math.cos(ang) * ringR) + 0.5, arena.y, arena.clampZ(rz + Math.sin(ang) * ringR) + 0.5));
            }
        }
        int lureFwd = net.hfstack.rallyguard.debug.sim.SimCombatStats.lureFwd(scenario); // F621: bait starts D ahead
        if (lureFwd > 0) {
            int lureN = 0;
            try {
                String ls = net.hfstack.rallyguard.debug.sim.SimCombatStats.lureSpec(scenario);
                if (!ls.isEmpty()) lureN = Math.max(0, Integer.parseInt(ls.trim()));
            } catch (NumberFormatException ignored) {
                // lure:bad is already recorded by lureBegin
            }
            double ddx = rx - bx, ddz = rz - bz, len = Math.sqrt(ddx * ddx + ddz * ddz);
            if (lureN > 0 && len > 0) {
                for (int i = Math.max(0, bluePos.size() - lureN); i < bluePos.size(); i++)
                    bluePos.set(i, bluePos.get(i).add(ddx / len * lureFwd, 0, ddz / len * lureFwd));
                net.hfstack.rallyguard.debug.sim.SimExtras.put("lure:fwd", lureFwd);
            }
        }
        SimScenario.Side redFirst = setupRedWave(scenario.red()); // F99: redWave:K:S holds K reds back S seconds
        List<Vec3> redPos = slots(redFirst, new Vec3(rx + 0.5, arena.y, rz + 0.5), redYaw);
        int n = Math.max(bluePos.size(), redPos.size());
        for (int i = 0; i < n; i++) { // alternate sides AND who goes first: no side gets the earlier AI turns
            int first = (i + (int) (job.seed() & 1L)) % 2;
            for (int k = 0; k < 2; k++) {
                int side = (first + k) % 2;
                List<Vec3> pos = side == 0 ? bluePos : redPos;
                if (i < pos.size()) spawnUnit(side, side == 0 ? scenario.blue() : redFirst, i, pos.get(i),
                        side == 0 ? blueYaw : redYaw);
            }
        }
        net.hfstack.rallyguard.debug.sim.SimVillageStats.start(arena, scenario, UNITS.get(1)); // F29
        if (scenario.formationTest()) { // E3A F9: scattered blue, then one Muster in the scenario's shape
            for (LivingEntity e : UNITS.get(0)) {
                double a = level.getRandom().nextDouble() * Math.PI * 2, r = 4 + level.getRandom().nextDouble() * 14;
                int x = arena.clampX(bx + Math.cos(a) * r), z = arena.clampZ(bz + Math.sin(a) * r);
                e.teleportTo(x + 0.5, arena.standY(x, z), z + 0.5);
            }
            FormationShape shape;
            try {
                shape = FormationShape.valueOf(scenario.blue().formation().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                shape = FormationShape.V;
            }
            new net.hfstack.rallyguard.order.MusterOrder(new Vec3(arena.cx + 0.5, arena.y, arena.cz + 0.5), 180.0F, shape)
                    .execute(player, guardsOf(0));
            return;
        }
        setupWaves(new Vec3(rx + 0.5, arena.y, rz + 0.5), redYaw);
        if (scenario.blue().leader()) spawnLeader(0, scenario.blue(), bx, bz + 4, blueYaw);
        if (scenario.red().leader()) spawnLeader(1, scenario.red(), rx, rz - 4, redYaw);
        for (int side = 0; side < 2; side++) organize(side);
        if (!escortMode.isEmpty()) setupEscort(bx, bz);
        if (scenario.tags().contains("force") && !noGroup(0) && !noGroup(1)) { // F79: off:group = no force either (F85: red too)
            setupForces(new Vec3(bx + 0.5, arena.y, bz + 0.5), blueYaw, new Vec3(rx + 0.5, arena.y, rz + 0.5), redYaw, 1);
        } else if (scenario.tags().contains("blueforce") && !noGroup(0)) { // F609: the blue force alone (red untouched, off:group:red allowed)
            setupForces(new Vec3(bx + 0.5, arena.y, bz + 0.5), blueYaw, new Vec3(rx + 0.5, arena.y, rz + 0.5), redYaw, 0);
            net.hfstack.rallyguard.debug.sim.SimExtras.put("blueForce", 1.0D);
        }
        // E3B block S: group profile, instructions (and later systems) on the organized sides.
        if (noRally(1)) net.hfstack.rallyguard.debug.sim.SimExtras.put("noRallyRed", 1.0D); // F139: proof in the telemetry
        if (net.hfstack.rallyguard.combat.FieldManual.simNoLowRetreat) net.hfstack.rallyguard.debug.sim.SimExtras.put("offLowRetreat", 1.0D); // F159
        if (noRallyFight()) net.hfstack.rallyguard.debug.sim.SimExtras.put("noRallyFight", 1.0D); // F205: proof in the telemetry
        if (noRally(0)) net.hfstack.rallyguard.debug.sim.SimExtras.put("noRally", 1.0D); // F75: proof in the telemetry
        else net.hfstack.rallyguard.debug.sim.SimExtras.setup(level, SIM_OWNER, guardsOf(0), new Vec3(bx + 0.5, arena.y, bz + 0.5), blueYaw);
        if (!noRally(1)) net.hfstack.rallyguard.debug.sim.SimExtras.redSetup(level, SIM_RED, guardsOf(1), new Vec3(rx + 0.5, arena.y, rz + 0.5), redYaw); // F631
        if (scenario.tags().contains("off:group")) { // F79: proof in the telemetry - every group piece this tag switches off
            for (String piece : new String[]{"captain", "formation", "orders", "force", "fireWindows", "sharedTarget"})
                net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroup:" + piece, 1.0D);
        } else { // F81: one piece only - the marks of that piece alone
            if (noGroup(0)) for (String piece : new String[]{"captain", "formation", "orders", "force"})
                net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroup:" + piece, 1.0D);
            if (scenario.tags().contains("off:group:fire")) net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroup:fireWindows", 1.0D);
            if (scenario.tags().contains("off:group:target")) net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroup:sharedTarget", 1.0D);
        }
        if (scenario.tags().contains("off:group:red")) { // F85: the same proof for the red side's guards
            for (String piece : new String[]{"captain", "formation", "orders", "force", "fireWindows", "sharedTarget"})
                net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroupRed:" + piece, 1.0D);
        } else {
            if (noGroup(1)) for (String piece : new String[]{"captain", "formation", "orders", "force"})
                net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroupRed:" + piece, 1.0D);
            if (scenario.tags().contains("off:group:red:fire")) net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroupRed:fireWindows", 1.0D);
            if (scenario.tags().contains("off:group:red:target")) net.hfstack.rallyguard.debug.sim.SimExtras.put("offGroupRed:sharedTarget", 1.0D);
        }
        spawnRelays(bx, bz, blueYaw); // F15: relay horses on the way to the refuge (tag relay:N:D)
        // E3A A9: the improvisation lab - half the runs of a "lab" scenario try one off-script action.
        java.util.Random labRnd = new java.util.Random(job.seed() * 7919L + RUNS.size());
        improv = scenario.tags().contains("lab") && labRnd.nextBoolean() ? LAB_ACTIONS[labRnd.nextInt(LAB_ACTIONS.length)] : "";
        improvCount = 0;
    }

    /**
     * F237 (dungeon lab, capability test), simulation only. Tag {@code place:<namespace:path>}: after the arena terrain,
     * {@link net.hfstack.rallyguard.debug.sim.SimArena#placeStructure} runs the vanilla {@code place structure} command
     * at the centre; tag {@code struct} alone (the control) takes the same measures without placing anything. Keys:
     * {@code struct:ok} (1/0), {@code struct:tries}, {@code struct:blocks} (blocks changed in the cube of 48 around the
     * centre), {@code struct:mobs} (living non-players in that cube right after placing, before any sim unit spawns;
     * the hostile ones join red through adoptConverted), {@code struct:err:<text>} (the command's error, text in the
     * key since extra holds numbers only; also a batch note), and {@code struct:prevLeft} / {@code struct:prevRestored}
     * (the previous structure run's restore: blocks still different after it / blocks it put back; prevLeft 0 = this run
     * starts clean). The arena puts the snapshot back in clearTerrain.
     */
    private static void placeStructure(int bx, int bz) {
        String id = scenario.tag("place");
        String tpl = scenario.tag("placeTpl"); // F242
        String guardians = scenario.tag("guardians"); // F242
        boolean probe = scenario.tags().contains("struct");
        if (id.isEmpty() && tpl.isEmpty() && guardians.isEmpty() && !probe) return;
        if (arena.structLeft >= 0) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:prevLeft", arena.structLeft);
            net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:prevRestored", arena.structRestored);
            arena.structLeft = arena.structRestored = -1;
        }
        boolean ok = false;
        if (!id.isEmpty() || !tpl.isEmpty()) {
            ok = tpl.isEmpty() ? arena.placeStructure(id) : arena.placeTemplate(tpl);
            if (!tpl.isEmpty()) id = tpl;
            net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:tries", arena.structTries);
            if (!ok) {
                String err = arena.structError.replaceAll("[^A-Za-z0-9 _.:-]", "").trim();
                if (err.length() > 80) err = err.substring(0, 80);
                net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:err:" + err, 1.0D);
                String note = "place " + id + ": " + arena.structError;
                if (!NOTES.contains(note)) NOTES.add(note);
            }
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:ok", ok ? 1 : 0);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:blocks", arena.structChanged());
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:mobs", level.getEntitiesOfClass(LivingEntity.class, arena.structBox(),
                e -> e.isAlive() && !(e instanceof net.minecraft.world.entity.player.Player)).size());
        // F242: where the piece really is, and how far blue starts from it (blue still starts where it always did)
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:dx", arena.structX - arena.cx);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:dz", arena.structZ - arena.cz);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:spawnDist",
                Math.round(10.0D * Math.hypot(bx - arena.structX, bz - arena.structZ)) / 10.0D);
        if (!guardians.isEmpty()) spawnGuardians(guardians);
    }

    /**
     * F242, simulation only. Tag {@code guardians:<entityId>:<n>}: after placing, n mobs of that id (as the game spawns
     * them: MobSpawnType.COMMAND, own gear) on free spots in a ring of 2 around the structure's real centre; they join
     * RED the same way adoptConverted adopts a stray hostile. Keys: {@code struct:guardians} (how many spawned),
     * {@code struct:guardiansErr:<id>} when the id is not registered. struct:mobs above is measured BEFORE them.
     */
    private static void spawnGuardians(String spec) {
        int cut = spec.lastIndexOf(':');
        int n;
        try {
            n = cut < 0 ? 0 : Integer.parseInt(spec.substring(cut + 1));
        } catch (NumberFormatException e) {
            n = 0;
        }
        String id = cut < 0 ? spec : spec.substring(0, cut);
        ResourceLocation rl = ResourceLocation.tryParse(id.contains(":") ? id : "minecraft:" + id);
        java.util.Optional<EntityType<?>> type = rl == null ? java.util.Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(rl);
        if (type.isEmpty() || n <= 0) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:guardiansErr:" + id.replaceAll("[^A-Za-z0-9_.:-]", ""), 1.0D);
            String note = scenario.id() + ": guardians " + spec + " no valido";
            if (!NOTES.contains(note)) NOTES.add(note);
            return;
        }
        int made = 0;
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            int x = arena.structX + (int) Math.round(2 * Math.cos(a)), z = arena.structZ + (int) Math.round(2 * Math.sin(a));
            BlockPos at = arena.freeSpot(x, z);
            if (at == null) at = new BlockPos(x, arena.standY(x, z), z);
            Entity e = type.get().spawn(level, at, MobSpawnType.COMMAND);
            if (!(e instanceof Mob m)) {
                if (e != null) e.discard();
                continue;
            }
            if (m instanceof Zombie zombie) zombie.setBaby(false);
            m.setPersistenceRequired();
            UNITS.get(1).add(m); // not SimAiLod-tracked: SimAiLod.begin runs after this and resets (as adoptConverted)
            SimProbe.SIDE.put(m.getUUID(), 1);
            SimProbe.count(m, "guardian");
            made++;
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:guardians", made);
    }

    /** F249: the placed Shield Grid core and battery (null = no shield this run). */
    private static BlockPos sgCore, sgBattery;

    /**
     * F249 (arsenal lab, Shield Grid row 0), simulation only. Tag {@code shieldgrid:<iron|diamond|netherite>}: after the
     * terrain, on the floor 4 blocks behind blue's centre (blue faces -Z), a face-touching row of the mod's core
     * {@code shieldgrid:<tier>_shield_grid}, one {@code shield_projector}, one {@code shield_stabilizer} and one
     * {@code shield_battery}, placed by registry id (no compile-time dependency on the jar). NBT through
     * saveWithoutMetadata + loadWithComponents: battery {@code StoredEnergy} = 400, core {@code Durability} = its max
     * and {@code AllowMobEntry} = true (otherwise the mod pushes our own guards out). The core lights itself up in its
     * tickServer. The arena snapshot (as tag place:) puts the ground back in clearTerrain. Tag {@code sg:probe} alone
     * (the control) takes the same measures without placing anything. Keys: {@code sg:err:<id>} (a block not in the
     * registry: nothing placed, the run goes on), {@code sg:placed}, {@code sg:max}, {@code sg:active} (core state
     * property "active" at the 1st second), {@code sg:activeEnd}, {@code sg:energy} / {@code sg:durability} (final),
     * {@code sg:blueHpLostForm} (blue health missing at the end of the forming phase: guards pushed out lose 1 each).
     */
    private static void placeShieldGrid(int bx, int bz) {
        sgCore = sgBattery = null;
        String tier = scenario.tag("shieldgrid");
        if (tier.isEmpty()) return;
        String[] ids = {"shieldgrid:" + tier + "_shield_grid", "shieldgrid:shield_projector",
                "shieldgrid:shield_stabilizer", "shieldgrid:shield_battery"};
        net.minecraft.world.level.block.Block[] blocks = new net.minecraft.world.level.block.Block[ids.length];
        for (int i = 0; i < ids.length; i++) {
            ResourceLocation rl = ResourceLocation.tryParse(ids[i]);
            java.util.Optional<net.minecraft.world.level.block.Block> b = rl == null ? java.util.Optional.empty()
                    : BuiltInRegistries.BLOCK.getOptional(rl);
            if (b.isEmpty()) {
                net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:err:" + ids[i].replaceAll("[^A-Za-z0-9_.:-]", ""), 1.0D);
                String note = scenario.id() + ": shieldgrid sin bloque " + ids[i];
                if (!NOTES.contains(note)) NOTES.add(note);
                return;
            }
            blocks[i] = b.get();
        }
        arena.snapshotIfNone();
        int y = arena.y, z = arena.clampZ(bz + 4);
        for (int i = 0; i < blocks.length; i++) {
            level.setBlock(new BlockPos(bx + i, y, z), blocks[i].defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL);
        }
        sgCore = new BlockPos(bx, y, z);
        sgBattery = new BlockPos(bx + 3, y, z);
        sgSetNbt(sgBattery, "StoredEnergy", 400, null);
        int max = sgInt(sgCore, "getMaxDurability");
        if (max < 0) max = "iron".equals(tier) ? 100 : "netherite".equals(tier) ? 1000 : 500; // F248: tier energy
        sgSetNbt(sgCore, "Durability", max, Boolean.TRUE);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:placed", 1.0D);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:max", max);
    }

    /** F249: writes one int key (and, when allowMob != null, AllowMobEntry) into a block entity's saved NBT. */
    private static void sgSetNbt(BlockPos pos, String key, int value, Boolean allowMob) {
        net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:err:noBlockEntity:" + key, 1.0D);
            return;
        }
        net.minecraft.nbt.CompoundTag tag = be.saveWithoutMetadata(level.registryAccess());
        tag.putInt(key, value);
        if (allowMob != null) tag.putBoolean("AllowMobEntry", allowMob);
        be.loadWithComponents(tag, level.registryAccess());
        be.setChanged();
    }

    /** F249: a public no-arg int getter of the block entity at pos, by reflection (-1 = missing or failed). */
    private static int sgInt(BlockPos pos, String method) {
        net.minecraft.world.level.block.entity.BlockEntity be = pos == null ? null : level.getBlockEntity(pos);
        if (be == null) return -1;
        try {
            Object v = be.getClass().getMethod(method).invoke(be);
            return v instanceof Integer i ? i : -1;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return -1;
        }
    }

    /** F249: the core's "active" block state property (1/0; -1 = no core there or no such property). */
    private static int sgActive() {
        if (sgCore == null) return -1;
        net.minecraft.world.level.block.state.BlockState st = level.getBlockState(sgCore);
        for (java.util.Map.Entry<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> en : st.getValues().entrySet()) {
            if ("active".equals(en.getKey().getName())) return Boolean.TRUE.equals(en.getValue()) ? 1 : 0;
        }
        return -1;
    }

    /** F249: measures during the forming phase (tick 20 = the 1st second; FORM_TICKS = its end). */
    private static void shieldGridFormTick() {
        if (scenario == null || (scenario.tag("shieldgrid").isEmpty() && !scenario.tags().contains("sg:probe"))) return;
        if (tick == 20) net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:active", sgActive());
        if (tick == FORM_TICKS) {
            double lost = 0;
            for (LivingEntity e : UNITS.get(0)) lost += Math.max(0, e.getMaxHealth() - (e.isAlive() ? e.getHealth() : 0));
            net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:blueHpLostForm", Math.round(10.0D * lost) / 10.0D);
        }
    }

    /** F249: final shield measures (before cleanup puts the ground back). */
    private static void shieldGridEnd() {
        if (scenario == null || (scenario.tag("shieldgrid").isEmpty() && !scenario.tags().contains("sg:probe"))) return;
        if (sgCore == null) return;
        net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:activeEnd", sgActive());
        net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:durability", sgInt(sgCore, "getDurability"));
        net.hfstack.rallyguard.debug.sim.SimExtras.put("sg:energy", sgInt(sgBattery, "getStoredEnergy"));
    }

    /** F237: mean horizontal distance of the living blue units to the structure's real centre (F242) at the end (-1 = none alive). */
    private static void structEnd() {
        double sum = 0;
        int n = 0;
        for (LivingEntity e : UNITS.get(0)) {
            if (!e.isAlive()) continue;
            sum += Math.hypot(e.getX() - (arena.structX + 0.5), e.getZ() - (arena.structZ + 0.5)); // F242: real centre
            n++;
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:blueDist", n == 0 ? -1 : Math.round(10.0D * sum / n) / 10.0D);
        // F433: are the reds left sealed away? redLeft = living reds, redSeen = of those, seen by >= 1 living blue mob,
        // redNearBlue = mean distance of each living red to its nearest living blue (-1 without reds or blues)
        int redLeft = 0, redSeen = 0, pairs = 0;
        double near = 0;
        for (LivingEntity r : UNITS.get(1)) {
            if (!r.isAlive()) continue;
            redLeft++;
            boolean seen = false;
            double best = Double.MAX_VALUE;
            for (LivingEntity b : UNITS.get(0)) {
                if (!b.isAlive()) continue;
                best = Math.min(best, b.distanceTo(r));
                if (!seen && b instanceof net.minecraft.world.entity.Mob m && m.getSensing().hasLineOfSight(r)) seen = true;
            }
            if (seen) redSeen++;
            if (best < Double.MAX_VALUE) {
                near += best;
                pairs++;
            }
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:redLeft", redLeft);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:redSeen", redSeen);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("struct:redNearBlue", pairs == 0 ? -1 : Math.round(10.0D * near / pairs) / 10.0D);
    }

    /**
     * F50: builds the refuge house centred on the retreat point - the same point SimExtras.setup computes from the
     * first {@code refuge:D} tag (D blocks behind blue, away from red) - with its door facing blue. Blue always starts
     * facing yaw 180, so "behind" is +Z and the house is aligned with Z.
     */
    private static void refugeHouse(int bx, int bz, float blueYaw) {
        double dist = -1;
        for (String t : scenario.tags()) {
            if (!t.startsWith("refuge:")) continue;
            try {
                dist = Double.parseDouble(t.substring("refuge:".length()));
            } catch (NumberFormatException ignored) {
                continue; // refuge:house itself
            }
            break;
        }
        if (dist <= 0) return;
        Vec3 back = Vec3.directionFromRotation(0, blueYaw + 180.0F).multiply(1, 0, 1).normalize();
        Vec3 p = new Vec3(bx + 0.5, arena.y, bz + 0.5).add(back.scale(dist));
        arena.refugeHouse((int) Math.floor(p.x), (int) Math.floor(p.z), back.z > 0 ? -1 : 1);
    }

    /** F50: at the end - is the refuge door open (0/1), how many living reds and what share of blue are inside. */
    private static void refugeHouseEnd() {
        net.minecraft.world.level.block.state.BlockState door = level.getBlockState(arena.refugeDoor);
        boolean open = arena.refugeGap // F620: a doorway with no door is always open
                || door.getBlock() instanceof net.minecraft.world.level.block.DoorBlock
                && door.getValue(net.minecraft.world.level.block.DoorBlock.OPEN);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("refugeDoorOpen", open ? 1 : 0);
        int redIn = 0, blueIn = 0, deadIn = 0, deadOut = 0, outAlive = 0;
        for (LivingEntity e : UNITS.get(1)) if (e.isAlive() && arena.inRefuge(e.getX(), e.getY(), e.getZ())) redIn++;
        for (LivingEntity e : UNITS.get(0)) {
            boolean in = arena.inRefuge(e.getX(), e.getY(), e.getZ()); // a dead unit keeps its last position
            if (e.isAlive()) {
                if (in) blueIn++;
                else outAlive++;
            } else if (in) deadIn++;
            else deadOut++;
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("refugeRedIn", redIn);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("refugeBlueDeadIn", deadIn); // F54
        net.hfstack.rallyguard.debug.sim.SimExtras.put("refugeBlueDeadOut", deadOut);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("refugeBlueOutAlive", outAlive);
        int start = UNITS.get(0).size();
        net.hfstack.rallyguard.debug.sim.SimExtras.put("refugeBlueIn", start == 0 ? 0 : Math.round(100.0D * blueIn / start) / 100.0D);
        net.hfstack.rallyguard.debug.sim.SimDowned.end(UNITS.get(0), u0 -> arena.inRefuge(u0.getX(), u0.getY(), u0.getZ())); // F234
    }

    private static List<Vec3> slots(SimScenario.Side cfg, Vec3 anchor, float yaw) {
        int max = RallyConfig.i(RallyConfig.SIM_MAX_PER_SIDE, 100);
        try { // F80: tag maxSide:N raises the per-side cap for this scenario (≤ the config's own ceiling, 1000)
            if (!scenario.tag("maxSide").isEmpty()) max = Math.max(max, Math.min(1000, Integer.parseInt(scenario.tag("maxSide"))));
        } catch (NumberFormatException ignored) {
            // keep the config's cap
        }
        int count = cfg.count();
        if (count > max) {
            NOTES.add(scenario.id() + ": bando recortado de " + count + " a " + max + " (simulation.maxUnitsPerSide)");
            count = max;
        }
        FormationShape shape;
        try {
            shape = FormationShape.valueOf(cfg.formation().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            shape = FormationShape.LINE;
        }
        return new Formation(shape, Formation.DEFAULT_SPACING).positions(anchor, yaw, count);
    }

    private static void spawnLeader(int side, SimScenario.Side cfg, int x, int z, float yaw) {
        int rank = cfg.leaderRank() >= 0 ? Math.min(5, cfg.leaderRank()) : Math.min(5, Math.max(cfg.rank() + 2, 4));
        SimScenario.Side leader = new SimScenario.Side("guard", 1, "melee".equals(cfg.role()) || "mixed".equals(cfg.role())
                ? "melee" : cfg.role(), rank, false, cfg.formation(), cfg.mounted(), cfg.fireMode(), -1);
        LivingEntity e = spawnUnit(side, leader, 0, new Vec3(arena.clampX(x) + 0.5, arena.y, arena.clampZ(z) + 0.5), yaw);
        if (e != null) LEADERS.get(side).add(e.getUUID());
    }

    /** F377: true when the guard's Rally pack holds a ranged weapon (a dry archer's bow after the sword swap). */
    private static boolean bowInPack(Guard g) {
        net.minecraft.world.SimpleContainer pack = PackRegistry.get(level).peek(g.getUUID());
        if (pack == null) return false;
        for (int i = 0; i < pack.getContainerSize(); i++)
            if (pack.getItem(i).getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem) return true;
        return false;
    }

    /** F120: the scenario tag "ammo:N" (blue only) = N ammo items in the pack (slot 0), slot 1 empty; -1 = no tag. */
    private static int simAmmoItems() {
        for (String t : scenario.tags()) {
            if (!t.startsWith("ammo:")) continue;
            try { return Math.max(0, Integer.parseInt(t.substring(5).trim())); } catch (NumberFormatException e) { return -1; }
        }
        return -1;
    }

    private static LivingEntity spawnUnit(int side, SimScenario.Side cfg, int index, Vec3 at, float yaw) {
        int x = arena.clampX(at.x), z = arena.clampZ(at.z);
        BlockPos pos = new BlockPos(x, arena.standY(x, z), z);
        // E3B G2: "random" = a scrambled group (random kit, 1 in 3 mounted) for the group-profile tests.
        String[] kit = "random".equals(cfg.role()) ? net.hfstack.rallyguard.debug.sim.SimExtras.randomKit(job.seed(), index) : null;
        String[] mix = cfg.role().startsWith("mix:") ? mixRole(cfg.role(), index) : null; // E3-COORD torneo
        if (mix != null) kit = mix;
        String role = kit != null ? kit[0] : "mixed".equals(cfg.role()) ? (index % 2 == 0 ? "melee" : "archer") : cfg.role();
        ItemStack weapon = weaponFor(role);
        LivingEntity unit;
        if (cfg.guards()) {
            // 2026-11-04: NOT EntityType#spawn. Guard Villagers' finalizeSpawn sets spawnWithArmor and the guard's
            // first aiStep then rolls its loot table (iron sword OR crossbow in the main hand, a random armour set,
            // a shield ~47 % of the time) over whatever kit we give it here - every torneo composition up to now
            // was that random mix ("archers" with no bow at all). Created without finalizeSpawn, the kit stays.
            Guard g = GuardEntityType.GUARD.get().create(level);
            if (g == null) return null;
            g.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            g.setYHeadRot(yaw);
            // 2026-11-10: with Scorched Guns installed, every guard that joins the world is re-armed with a random gun
            // (its data/scguns/entity/gunner_mobs.json: guardvillagers:guard, chance 1.0) - a third of the kits changed
            // silently and the regression fell. Simulation guards keep their kit unless the scenario asks for it.
            if (!scenario.tags().contains("sg:guardGuns")) g.getPersistentData().putBoolean("scguns:GunnerChecked", true);
            else g.getPersistentData().putBoolean("rallyguard:simGuardGuns", true); // measure Scorched Guns arming guards
            if (scenario.tags().contains("probe:attraction")) g.setNoAi(true); // F1: the probe's guards never act
            if (!level.addFreshEntity(g)) return null;
            equip(g, weapon);
            if ("shield".equals(role) || "heavy".equals(role) || "scutum".equals(role)) { // E3B: heavy infantry kit (full iron)
                // torneo 2026-11-04: "heavy" = the same armour WITHOUT the shield, so a duel can tell what the
                // shield itself is worth (before, shield vs melee also changed legs and boots).
                if ("shield".equals(role)) g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
                if ("scutum".equals(role)) // 2026-11-06: the Roman shield (same iron kit)
                    g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(net.hfstack.rallyguard.item.ModItems.SCUTUM.get()));
                g.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
                g.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            }
            if (noRally(side)) { // F75: a plain Guard Villagers guard - no owner, stance, rank, pack or directive of Rally
                g.setPersistenceRequired();
                if (side == 0) { applyTier(g, 0); applyBlueHand(g); } // F244: blueHand after the tier
                if (side == 1) applyTier(g, 1); // F491 (simulation only): redTier:<mat>
                // F139: red keeps a side (Factions.of reads it) without an owner, so only GV's blacklist check changes
                if (side == 1) g.getPersistentData().putUUID(net.hfstack.rallyguard.contract.Factions.SIM_FACTION_KEY, SIM_RED);
                // F205 (tag norally:fight): a plain-GV blue that must fight guards gets a side too (else the blacklist)
                if (side == 0 && noRallyFight()) g.getPersistentData().putUUID(net.hfstack.rallyguard.contract.Factions.SIM_FACTION_KEY, SIM_OWNER);
                unit = g;
            } else {
            g.setOwnerId(side == 0 ? SIM_OWNER : SIM_RED);
            g.setPersistenceRequired();
            StanceRegistry.get(level).setStance(g.getUUID(), Stance.AGGRESSIVE);
            DebugRanks.set(g.getUUID(), cfg.rank());
            if (!"NORMAL".equalsIgnoreCase(cfg.fireMode())) {
                DirectiveRegistry.get(level).setFireMode(g.getUUID(), cfg.fireMode().toUpperCase(Locale.ROOT));
            }
            Item ammo = ammoFor(weapon);
            if (ammo != null) {
                int scarce = side == 0 ? simAmmoItems() : -1; // F120: "ammo:N" = blue carries N items in total
                if (scarce >= 0) {
                    if (scarce > 0) GuardPack.of(level, g.getUUID()).setItem(0, new ItemStack(ammo, Math.min(64, scarce)));
                } else {
                    GuardPack.of(level, g.getUUID()).setItem(0, new ItemStack(ammo, 64));
                    GuardPack.of(level, g.getUUID()).setItem(1, new ItemStack(ammo, 64));
                }
            }
            if (cfg.mounted() || (kit != null && "mounted".equals(kit[1]))) mount(side, g, pos);
            // Torneo, comer y rotar (David 2026-11-04): blue may carry food. "food:offhand" = bread in the off hand,
            // which Guard Villagers' own GuardRunToEatGoal/GuardEatFoodGoal use (step away from the attacker, eat,
            // heal) - only where the off hand is free (no shield); "food:pack" = bread in Rally's pack, eaten in place
            // below 40 % health (GuardPack.consume).
            if (side == 0 && scenario.tags().contains("food:offhand") && g.getOffhandItem().isEmpty()) {
                g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.BREAD, 16));
            }
            if (side == 0) applyTier(g, 0); // 2026-11-08 (David): gigantes - calidad del equipo, no solo número
            if (side == 1) applyTier(g, 1); // F491 (simulation only): redTier:<mat>, same place as blue's tier
            if (side == 0) applyBlueHand(g); // F244: arsenal lab (after the tier, so the tier never replaces it)
            if (side == 0) applyConsecrated(g); // F676 (simulation only): tag consecrated[:ticks]
            // F680: "blueMines:N" = N mines in pack slot 4 (laid by GuardMines when the guard is posted where it stands)
            if (side == 0 && !scenario.tag("blueMines").isEmpty()) {
                try {
                    int n = Math.max(0, Math.min(64, Integer.parseInt(scenario.tag("blueMines").trim())));
                    if (n > 0) GuardPack.of(level, g.getUUID()).setItem(4, new ItemStack(net.hfstack.rallyguard.item.ModItems.MINE.get(), n));
                } catch (NumberFormatException ex) {
                    String note = scenario.id() + ": blueMines no es un numero";
                    if (!NOTES.contains(note)) NOTES.add(note);
                }
            }
            if (side == 0 && scenario.tags().contains("food:pack")) {
                GuardPack.of(level, g.getUUID()).setItem(2, new ItemStack(Items.BREAD, 16));
            }
            // F377: "sidearm:sword" = blue archers carry an iron sword in pack slot 3 (0-1 ammo, 2 food:pack bread), so a
            // dry archer swaps to it through GuardPack#swapForAmmo (counted in weaponSwaps). No tag: nothing changes.
            if (side == 0 && ammo != null && scenario.tags().contains("sidearm:sword")) {
                GuardPack.of(level, g.getUUID()).setItem(3, new ItemStack(Items.IRON_SWORD));
            }
            unit = g;
            }
        } else {
            String id = cfg.kind().contains(":") ? cfg.kind() : "minecraft:" + cfg.kind();
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.tryParse(id));
            Entity e = type.spawn(level, pos, MobSpawnType.COMMAND);
            if (!(e instanceof Mob mob)) {
                if (e != null) e.discard();
                NOTES.add(scenario.id() + ": no se pudo crear " + id);
                return null;
            }
            boolean boss = id.endsWith("iron_golem") || id.endsWith("ravager");
            // E3-COORD torneo: role "native" = the mob exactly as the game spawns it (its own gear, health, damage)
            if (!boss && !"native".equals(role)) {
                equip(mob, weapon);
                matchGuardBase(mob); // E3A F7: same base health, punch and armor as a guard
                mob.setHealth(mob.getMaxHealth());
            }
            if (mob instanceof Zombie zombie) zombie.setBaby(false);
            mob.setPersistenceRequired();
            // 2026-11-08: tag redNbt:<SNBT> merges NBT into each red mob after it spawns, as /data merge does (save,
            // merge, load, keep the UUID) - e.g. an Ice and Fire dragon's age: redNbt:{AgeTicks:1440000}
            String nbt = scenario.tag("redNbt");
            if (side == 1 && !nbt.isEmpty()) {
                try {
                    java.util.UUID uuid = mob.getUUID();
                    net.minecraft.nbt.CompoundTag full = mob.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                    full.merge(net.minecraft.nbt.TagParser.parseTag(nbt));
                    mob.load(full);
                    mob.setUUID(uuid);
                    mob.setHealth(mob.getMaxHealth());
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ex) {
                    NOTES.add(scenario.id() + ": redNbt no se pudo leer: " + ex.getMessage());
                }
            }
            // 2026-11-10: tag redHand:<item> puts that item in each red mob's main hand (e.g. a Scorched Guns gun on a
            // pillager: Scorched Guns reassesses its weapon goal on the equipment change and gives it its gun AI).
            String hand = scenario.tag("redHand");
            if (side == 1 && !hand.isEmpty()) {
                Item it = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(hand));
                if (it == Items.AIR) NOTES.add(scenario.id() + ": redHand desconocido " + hand);
                else mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(it));
            }
            if (cfg.mounted() && index == 0) NOTES.add(scenario.id() + ": los mobs no se montan (solo guardias)");
            unit = mob;
        }
        unit.setYRot(yaw);
        unit.setYHeadRot(yaw);
        UNITS.get(side).add(unit);
        net.hfstack.rallyguard.debug.sim.SimAiLod.track(unit, side); // F127 (F267: with side)
        SimProbe.SIDE.put(unit.getUUID(), side);
        return unit;
    }

    /**
     * E3A F7 (David: 5 zombies killed 5 guards "with the same kit"): the kit was the same but
     * the BASE attributes were not - a zombie hits for 3 + weapon against a guard's 1 +
     * weapon, has 2 natural armor and can call reinforcements. Each non-boss mob now takes
     * the guard's base max health, attack damage, armor, toughness and knockback resistance
     * (from Guard Villagers' default attributes), and zombie reinforcements are off. Speed is
     * left as each mob's own (noted in the summary).
     */
    private static void matchGuardBase(Mob mob) {
        net.minecraft.world.entity.ai.attributes.AttributeSupplier guardBase =
                net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier(GuardEntityType.GUARD.get());
        for (net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a : List.of(
                Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS,
                Attributes.KNOCKBACK_RESISTANCE)) {
            AttributeInstance inst = mob.getAttribute(a);
            if (inst != null && guardBase.hasAttribute(a)) inst.setBaseValue(guardBase.getBaseValue(a));
            else if (inst != null && a != Attributes.MAX_HEALTH) inst.setBaseValue(0.0D);
        }
        AttributeInstance reinforcements = mob.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
        if (reinforcements != null) reinforcements.setBaseValue(0.0D);
    }

    /**
     * E3-COORD torneo: a composition {@code mix:shield=4,archer=4,melee@m=2} (counts are proportions; {@code @m} =
     * mounted). Guard {@code index} gets the entry its position falls in, cycling over the total, so any side size
     * keeps the proportions. Returns {role, "mounted"|"foot"}.
     */
    private static String[] mixRole(String spec, int index) {
        String[] parts = spec.substring(4).split(",");
        int total = 0;
        int[] counts = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String[] kv = parts[i].trim().split("=");
            try {
                counts[i] = kv.length > 1 ? Math.max(1, Integer.parseInt(kv[1].trim())) : 1;
            } catch (NumberFormatException e) {
                counts[i] = 1;
            }
            total += counts[i];
        }
        int k = index % Math.max(1, total);
        for (int i = 0; i < parts.length; i++) {
            if (k < counts[i]) {
                String r = parts[i].trim().split("=")[0].trim();
                boolean mounted = r.endsWith("@m");
                return new String[]{mounted ? r.substring(0, r.length() - 2) : r, mounted ? "mounted" : "foot"};
            }
            k -= counts[i];
        }
        return new String[]{"melee", "foot"};
    }

    private static ItemStack weaponFor(String role) {
        return switch (role) {
            case "archer" -> new ItemStack(Items.BOW);
            case "crossbow" -> new ItemStack(Items.CROSSBOW);
            case "axe" -> new ItemStack(Items.IRON_AXE);
            case "spear" -> new ItemStack(Items.TRIDENT);
            case "fist" -> ItemStack.EMPTY;
            case "gunner" -> {
                // F326: tag gunItem:<id> (e.g. gunItem:scguns:callwell) overrides the config for this scenario
                String tagged = scenario == null ? "" : scenario.tag("gunItem");
                String id = !tagged.isEmpty() ? tagged : RallyConfig.get(RallyConfig.SIM_GUN_ITEM::get, "");
                Item gun = id.isEmpty() ? Items.AIR : BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
                if (gun == Items.AIR) {
                    if (!NOTES.contains(NO_GUN)) NOTES.add(NO_GUN);
                    yield new ItemStack(Items.CROSSBOW);
                }
                yield new ItemStack(gun);
            }
            default -> new ItemStack(Items.IRON_SWORD);
        };
    }

    private static final String NO_GUN = "Rol 'gunner': simulation.gunItem vacío o desconocido; se usó ballesta.";

    private static Item ammoFor(ItemStack weapon) {
        if (weapon.is(Items.BOW) || weapon.is(Items.CROSSBOW)) return Items.ARROW;
        try {
            return GunAmmo.ammoFor(weapon);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Same kit on both sides: the weapon, an iron helmet and chestplate, nothing dropped. */
    /**
     * Equipment tier for blue (2026-11-08, David: against giants the answer can't be "1000 soldiers"). Tag
     * {@code tier:diamond} or {@code tier:netherite} swaps every iron piece and the sword for that material;
     * {@code tier:netherite+} also enchants: Sharpness V on swords, Power V on bows, Protection IV on armour.
     */
    private static void applyTier(Guard g, int side) {
        // F491 (simulation only): side 1 (red) reads redTier:<mat> (same values as tier:); the partial ench:* tags stay
        // blue-only. Without the tag red is unchanged.
        String prefix = side == 0 ? "tier:" : "redTier:";
        String tier = null;
        for (String t : scenario.tags()) if (t.startsWith(prefix)) tier = t.substring(prefix.length());
        // ronda 31: one enchantment at a time (ench:power, ench:sharpness, ench:protection) to see which one carries it
        boolean onlyPower = side == 0 && scenario.tags().contains("ench:power"), onlySharp = side == 0 && scenario.tags().contains("ench:sharpness"),
                onlyProt = side == 0 && scenario.tags().contains("ench:protection");
        boolean onlyPunch = side == 0 && scenario.tags().contains("ench:punch"); // F11 (2026-11-13): suppression - Punch II knocks the advance back
        boolean partial = onlyPower || onlySharp || onlyProt || onlyPunch;
        if (tier == null && !partial) return;
        if (tier == null) tier = "iron";
        boolean ench = tier.endsWith("+") || partial;
        String mat = tier.endsWith("+") ? tier.substring(0, tier.length() - 1) : tier;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack cur = g.getItemBySlot(slot);
            if (cur.isEmpty()) continue;
            String path = BuiltInRegistries.ITEM.getKey(cur.getItem()).getPath();
            if (path.startsWith("iron_") && !"iron".equals(mat)) {
                Item up = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(mat + "_" + path.substring(5)));
                if (up != Items.AIR) {
                    cur = new ItemStack(up);
                    g.setItemSlot(slot, cur);
                }
            }
            if (!ench) continue;
            var reg = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key = null;
            int lvl = 0;
            boolean all = !partial;
            if (cur.is(Items.BOW) && onlyPunch) { key = net.minecraft.world.item.enchantment.Enchantments.PUNCH; lvl = 2; }
            else if (cur.is(Items.BOW) && (all || onlyPower)) { key = net.minecraft.world.item.enchantment.Enchantments.POWER; lvl = 5; }
            else if (slot == EquipmentSlot.MAINHAND && path.endsWith("_sword") && (all || onlySharp)) { key = net.minecraft.world.item.enchantment.Enchantments.SHARPNESS; lvl = 5; }
            else if (slot.isArmor() && (all || onlyProt)) { key = net.minecraft.world.item.enchantment.Enchantments.PROTECTION; lvl = 4; }
            if (key != null) cur.enchant(reg.getOrThrow(key), lvl);
        }
        // F491: the kit:tier:* / kit:redTier:* proof is counted in kitCheck() - here the unit has no side yet
        // (SimProbe.SIDE is filled after spawnUnit's kit), so a count here was always lost (F22 never saw kit:tier).
    }

    /** F491 (simulation only): true when the chestplate (or helmet) is of the tier's material, e.g. "netherite+". */
    private static boolean wearsTier(Guard g, String tier) {
        String mat = tier.endsWith("+") ? tier.substring(0, tier.length() - 1) : tier;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
            ItemStack cur = g.getItemBySlot(slot);
            if (!cur.isEmpty() && BuiltInRegistries.ITEM.getKey(cur.getItem()).getPath().startsWith(mat + "_")) return true;
        }
        return false;
    }

    /**
     * F244 (simulation only): tag {@code blueHand:<item>} puts that item (e.g. an Ice and Fire dragonsteel sword) in
     * the main hand of every blue MELEE guard (not bows, crossbows or guns), mirror of {@code redHand}. An unknown id
     * leaves the kit as it was and is noted once.
     */
    private static void applyBlueHand(Guard g) {
        String hand = scenario.tag("blueHand");
        if (hand.isEmpty()) return;
        ItemStack cur = g.getMainHandItem();
        if (cur.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem || ammoFor(cur) != null) return;
        ResourceLocation id = ResourceLocation.tryParse(hand);
        Item it = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        if (it == Items.AIR) {
            String note = scenario.id() + ": blueHand desconocido " + hand;
            if (!NOTES.contains(note)) NOTES.add(note);
            return;
        }
        g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(it));
    }

    private static void equip(Mob mob, ItemStack weapon) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            mob.setItemSlot(slot, ItemStack.EMPTY);
            mob.setDropChance(slot, 0.0F);
        }
        mob.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
    }

    /**
     * F15 (simulation only): tag {@code relay:N:D} leaves N tame, saddled horses with no rider D blocks behind blue (the
     * side away from red, on the way to the refuge), 2 blocks apart across. Blue guards on foot mount them during a flee
     * ({@code SimExtras.relayTick}). They are cleaned up with the other mounts.
     */
    private static void spawnRelays(int bx, int bz, float blueYaw) {
        String tag = scenario.tag("relay");
        net.hfstack.rallyguard.debug.sim.SimExtras.RELAYS.clear();
        if (tag.isEmpty()) return;
        int n, d;
        try {
            String[] p = tag.split(":");
            n = Integer.parseInt(p[0]);
            d = p.length > 1 ? Integer.parseInt(p[1]) : 20;
        } catch (NumberFormatException e) {
            return;
        }
        Vec3 back = Vec3.directionFromRotation(0, blueYaw + 180.0F).multiply(1, 0, 1).normalize();
        Vec3 across = new Vec3(-back.z, 0, back.x);
        for (int i = 0; i < n; i++) {
            Vec3 at = new Vec3(bx + 0.5, 0, bz + 0.5).add(back.scale(d)).add(across.scale((i - (n - 1) / 2.0D) * 2.0D));
            int x = arena.clampX(at.x), z = arena.clampZ(at.z);
            Horse horse = EntityType.HORSE.spawn(level, new BlockPos(x, arena.standY(x, z), z), MobSpawnType.COMMAND);
            if (horse == null) continue;
            horse.setTamed(true);
            horse.equipSaddle(new ItemStack(Items.SADDLE), null);
            horse.setPersistenceRequired();
            mountKit(horse);
            MOUNTS.add(horse);
            net.hfstack.rallyguard.debug.sim.SimExtras.RELAYS.add(horse);
        }
        net.hfstack.rallyguard.debug.sim.SimExtras.put("relayHorses", net.hfstack.rallyguard.debug.sim.SimExtras.RELAYS.size());
    }

    private static void mount(int side, Guard guard, BlockPos pos) {
        // F581 (O4, sim only): mount:camel spawns a camel instead of a horse; without the tag this is the old horse.
        boolean camel = scenario != null && scenario.tags().contains("mount:camel");
        AbstractHorse horse = camel ? EntityType.CAMEL.spawn(level, pos, MobSpawnType.COMMAND)
                : EntityType.HORSE.spawn(level, pos, MobSpawnType.COMMAND);
        if (horse == null) return;
        if (horse instanceof Camel c && c.isCamelSitting()) c.standUpInstantly(); // F581: a sitting camel can't move
        horse.setTamed(true);
        horse.equipSaddle(new ItemStack(Items.SADDLE), null);
        horse.setPersistenceRequired();
        if (scenario != null && scenario.tags().contains("mount:invulnerable")) horse.setInvulnerable(true); // F2 arm (c)
        if (scenario != null) mountKit(horse); // F2b (David 2026-11-12): what keeps a horse alive
        if (scenario != null) mountSpeed(horse); // F104: mount:speed:<v>, every horse the same base speed
        guard.startRiding(horse, true);
        MOUNTS.add(horse);
        if (side == 0) RIDE_LAST.put(horse, horse.position()); // F581: riding / distance counters (measure only)
        net.hfstack.rallyguard.debug.sim.SimAiLod.track(horse, side); // F127 (F267: with side)
    }

    // ==== F581 (O4): does a guard stay in the saddle? Measure only, blue mounts spawned by mount() ====
    private static final java.util.Map<Entity, Vec3> RIDE_LAST = new java.util.LinkedHashMap<>();
    private static final java.util.Map<Entity, Double> RIDE_DIST = new java.util.HashMap<>();
    private static int camelSitSec;

    /** Share (%) of the blue guards spawned in a saddle that still ride one of those mounts. */
    private static double ridingPct() {
        if (RIDE_LAST.isEmpty()) return 0.0D;
        int n = 0;
        for (Guard g : guardsOf(0)) if (g.getVehicle() != null && RIDE_LAST.containsKey(g.getVehicle())) n++;
        return 100.0D * n / RIDE_LAST.size();
    }

    /** Once a second: horizontal distance walked by each living blue mount; riding10 at 10 s of fight. */
    private static void rideTick() {
        if (RIDE_LAST.isEmpty()) return;
        for (java.util.Map.Entry<Entity, Vec3> e : RIDE_LAST.entrySet()) {
            Entity m = e.getKey();
            if (!m.isAlive()) continue;
            Vec3 now = m.position();
            double dx = now.x - e.getValue().x, dz = now.z - e.getValue().z;
            RIDE_DIST.merge(m, Math.sqrt(dx * dx + dz * dz), Double::sum);
            e.setValue(now);
            if (m instanceof Camel c && c.isVehicle() && c.isCamelSitting()) camelSitSec++;
        }
        if (tick == 200) net.hfstack.rallyguard.debug.sim.SimExtras.put("riding10", ridingPct());
    }

    /** End of run: mountKind (1 = camel, 0 = horse), ridingEnd (%), mountDist (mean blocks per mount). */
    private static void rideEnd() {
        if (RIDE_LAST.isEmpty()) return;
        boolean camel = RIDE_LAST.keySet().iterator().next() instanceof Camel;
        net.hfstack.rallyguard.debug.sim.SimExtras.put("mountKind", camel ? 1.0D : 0.0D);
        net.hfstack.rallyguard.debug.sim.SimExtras.put(camel ? "mountKind:camel" : "mountKind:horse", 1.0D);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("ridingEnd", ridingPct());
        double sum = 0.0D;
        for (Entity m : RIDE_LAST.keySet()) sum += RIDE_DIST.getOrDefault(m, 0.0D);
        net.hfstack.rallyguard.debug.sim.SimExtras.put("mountDist", sum / RIDE_LAST.size());
        if (camel) net.hfstack.rallyguard.debug.sim.SimExtras.put("camelSitSec", camelSitSec);
    }

    /**
     * F104 (O4, sim only): {@code mount:speed:<v>} sets every blue horse's base movement speed to {@code v} (vanilla
     * horses roll 0.1125-0.3375 in finalizeSpawn, which {@code EntityType.spawn} has already run). No tag: untouched.
     */
    private static void mountSpeed(AbstractHorse horse) {
        String v = scenario.tag("mount:speed");
        if (v.isEmpty()) return;
        AttributeInstance inst = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (inst == null) return;
        try {
            inst.setBaseValue(Double.parseDouble(v));
        } catch (NumberFormatException ignored) {
            // a malformed tag leaves the horse's own speed
        }
    }

    /** F104: standard deviation of the blue horses' base speed ({@code extra.mountSpeedSd}; 0 under mount:speed). */
    private static void mountSpeedReport() {
        int n = 0;
        double sum = 0.0D, sq = 0.0D;
        for (Entity m : MOUNTS) {
            if (!(m instanceof Horse h)) continue;
            AttributeInstance inst = h.getAttribute(Attributes.MOVEMENT_SPEED);
            if (inst == null) continue;
            double b = inst.getBaseValue();
            n++;
            sum += b;
            sq += b * b;
        }
        if (n == 0) return;
        double mean = sum / n;
        net.hfstack.rallyguard.debug.sim.SimExtras.put("mountSpeedSd", Math.sqrt(Math.max(0.0D, sq / n - mean * mean)));
        net.hfstack.rallyguard.debug.sim.SimExtras.put("mountSpeedMean", mean);
    }

    /**
     * F2b (David 2026-11-12: "quizá no caballos inmortales, solo armaduras muy buenas, un boost cuando el guardia
     * encuentra conexión con el caballo, una armadura con escudo al frente"). Simulation tags:
     * {@code horseArmor:iron|gold|diamond} (vanilla horse armor), {@code horseArmorPts:N} and {@code horseToughness:N}
     * (extra armour points, a stand-in for a better armour than diamond), {@code horseHealth:P} (+P % max health, the
     * strongest "bond" boost), {@code horse:frontShield} (projectiles from the front 120 degrees do nothing).
     */
    private static void mountKit(AbstractHorse horse) {
        String armor = scenario.tag("horseArmor");
        net.minecraft.world.item.Item it = switch (armor) {
            case "iron" -> Items.IRON_HORSE_ARMOR;
            case "gold" -> Items.GOLDEN_HORSE_ARMOR;
            case "diamond" -> Items.DIAMOND_HORSE_ARMOR;
            case "leather" -> Items.LEATHER_HORSE_ARMOR;
            default -> null;
        };
        if (it != null) horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(it));
        addAttr(horse, Attributes.ARMOR, scenario.tag("horseArmorPts"), false);
        addAttr(horse, Attributes.ARMOR_TOUGHNESS, scenario.tag("horseToughness"), false);
        if (addAttr(horse, Attributes.MAX_HEALTH, scenario.tag("horseHealth"), true)) horse.setHealth(horse.getMaxHealth());
    }

    private static boolean addAttr(AbstractHorse horse, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr,
                                   String value, boolean percent) {
        if (value.isEmpty()) return false;
        AttributeInstance inst = horse.getAttribute(attr);
        if (inst == null) return false;
        try {
            double v = Double.parseDouble(value);
            inst.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    ResourceLocation.fromNamespaceAndPath("rallyguard", "sim_horse_" + attr.unwrapKey().map(k -> k.location().getPath()).orElse("x")),
                    percent ? v / 100.0D : v, percent ? net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    : net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** F2b: a frontal shield on the horse's armour - projectiles from the front 120 degrees are stopped. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGH)
    public void onMountIncoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!SimProbe.active || scenario == null || !scenario.tags().contains("horse:frontShield")) return;
        if (!MOUNTS.contains(event.getEntity()) || !(event.getSource().getDirectEntity() instanceof Projectile pr)) return;
        Vec3 look = event.getEntity().getViewVector(1.0F).multiply(1, 0, 1);
        Vec3 from = pr.position().subtract(event.getEntity().position()).multiply(1, 0, 1);
        if (look.lengthSqr() < 1.0E-4 || from.lengthSqr() < 1.0E-4) return;
        if (look.normalize().dot(from.normalize()) > 0.5D) { // within 60 degrees either side of straight ahead
            event.setCanceled(true);
            net.hfstack.rallyguard.debug.sim.SimCombatStats.horseShieldBlock();
        }
    }

    /** Block 1 on each side: subunits, computed captains (counted as leaders), MUSTER directives; posted where they stand. */
    private static void organize(int side) {
        if (noRally(side)) return; // F75
        List<Guard> guards = guardsOf(side);
        if (guards.isEmpty()) return;
        if (noGroup(side)) { // F79: each guard alone - no captain, no subunits, no MUSTER (so no formation slot)
            for (Guard g : guards) {
                GuardModes.postHere(g);
                net.hfstack.rallyguard.combat.GuardMines.onHold(g, g.getYRot()); // F680: the opening posting is a HOLD
            }
            return;
        }
        long now = level.getGameTime();
        List<CommandStructure.Subunit> units = CommandStructure.partition(guards);
        for (int k = 0; k < units.size(); k++) {
            CommandStructure.Subunit u = units.get(k);
            LEADERS.get(side).add(u.captain().getUUID());
            SquadDirectives.push(u.members(), new SquadDirectives.Directive(SquadDirectives.Kind.MUSTER,
                    u.captain().position(), u.captain().getYRot(), u.captain().getUUID(), now, k, units.size()));
        }
        for (Guard g : guards) {
            GuardModes.postHere(g);
            net.hfstack.rallyguard.combat.GuardMines.onHold(g, g.getYRot()); // F680: the opening posting is a HOLD
        }
    }

    /** F75 (sim only, tag {@code norally}): blue is plain Guard Villagers - Rally's rules, orders and drive never touch it.
     *  F139 (tag {@code norally:red}): the same for red, except that drive() still hands each red guard with no living
     *  target the nearest blue unit, as it does for every red mob: GV's own target goals never pick a guard (blue is not
     *  an Enemy, and its HurtByTargetGoal ignores Guard attackers), so without it red would never fight back. */
    private static boolean noRally(int side) {
        return scenario != null && scenario.tags().contains(side == 0 ? "norally" : "norally:red");
    }

    /** F205 (sim only, tag {@code norally:fight} with {@code norally}): the plain-GV blue is handled like norally:red -
     *  it keeps a side (SIM_FACTION_KEY = SIM_OWNER) and drive() hands it the nearest red unit when it has no living
     *  target, so a GV blue can fight red guards. Without the tag, norally is exactly as before (F75). */
    private static boolean noRallyFight() {
        return scenario != null && scenario.tags().contains("norally") && scenario.tags().contains("norally:fight");
    }

    /**
     * F79 (sim only, tag {@code off:group}): blue keeps every individual rule of Rally (cadence, fire goal, kite,
     * food, shield, stand-off) but loses the group layer: no captains/subunits/MUSTER (organize), no squad ATTACK
     * directive (engage), no force (setupForces), no fire windows (SimExtras.begin) and no shared squad picture or
     * focus fire (Tactics.simNoGroup).
     */
    private static boolean noGroup(int side) { // F81: off:group:form = this piece alone (organization), not fire/target
        if (scenario == null) return false;
        if (side == 1) // F85: red guards (mirror) - off:group:red / off:group:red:form; off:group without suffix stays blue
            return scenario.tags().contains("off:group:red") || scenario.tags().contains("off:group:red:form");
        return side == 0 && (scenario.tags().contains("off:group") || scenario.tags().contains("off:group:form"));
    }

    private static List<Guard> guardsOf(int side) {
        List<Guard> out = new ArrayList<>();
        for (LivingEntity e : UNITS.get(side)) if (e instanceof Guard g && g.isAlive()) out.add(g);
        return out;
    }

    // ==== Fight ====

    /** Share of blue guards within 2.5 blocks of the position of their formation slot. */
    private static double formationKept() {
        FormationRegistry formations = FormationRegistry.get(level);
        int n = 0, kept = 0;
        for (Guard g : guardsOf(0)) {
            FormationRegistry.Slot slot = formations.slotOf(g.getUUID());
            if (slot == null) continue;
            n++;
            List<Vec3> pos = slot.formation().positions(slot.anchor(), slot.facingYaw(), slot.count());
            if (slot.index() < pos.size() && g.position().distanceToSqr(pos.get(slot.index())) <= 2.5 * 2.5) kept++;
        }
        return n == 0 ? 0 : (double) kept / n;
    }

    private static double formationKept = -1;

    // ==== E3A A2: precedence scenario (player order vs force directive) ====
    public static final String SIM_SQUAD = "SimBlue";
    private static final List<Guard> PLAYER_HALF = new ArrayList<>(), FORCE_HALF = new ArrayList<>();
    private static double precedenceOk = -1;

    /**
     * At +2 s of the fight, half of blue gets an explicit player order (Hold); then the force
     * issues one versioned unit directive (Hold at a far point) to the whole unit. At +7 s:
     * the player's half must not have carried out the force directive, the other half must.
     */
    private static void precedenceTick() {
        int start = FORM_TICKS + 40;
        if (tick == start) {
            List<Guard> blue = guardsOf(0);
            SquadRegistry squads = SquadRegistry.get(level);
            ForceRegistry.get(level).create(SIM_OWNER, SIM_SQUAD);
            PLAYER_HALF.clear();
            FORCE_HALF.clear();
            for (int i = 0; i < blue.size(); i++) {
                squads.assign(blue.get(i).getUUID(), SIM_OWNER, SIM_SQUAD);
                (i % 2 == 0 ? PLAYER_HALF : FORCE_HALF).add(blue.get(i));
            }
            // E3-COORD M2: engage() gave the whole side an ATTACK through the player's channel at the start, which
            // muted the force directive for EVERYONE for playerOverrideSeconds - the test then measured that, not
            // precedence. Only PLAYER_HALF may carry a fresh player order here.
            net.hfstack.rallyguard.force.UnitOrders.forgetPlayerOrder(FORCE_HALF);
            SquadDirectives.pushOrder(SquadDirectives.Kind.HOLD, PLAYER_HALF, level.getGameTime());
            Vec3 far = new Vec3(arena.cx + 0.5, arena.y, arena.cz + arena.half() - 6);
            net.hfstack.rallyguard.force.UnitOrders.issue(level, net.hfstack.rallyguard.force.UnitOrders.unitKey(SIM_OWNER, SIM_SQUAD),
                    net.hfstack.rallyguard.force.UnitOrders.Kind.HOLD, net.hfstack.rallyguard.force.UnitOrders.Source.FORCE,
                    far, 180.0F, FormationShape.LINE, null, 0, "sim precedence");
        } else if (tick == start + 140) {
            precedenceCheck(false);
            endRun(false, "");
        }
    }

    /** The +7 s precedence measurement; also run from {@link #endRun} when the fight ends before +7 s (2026-11-08: a
     *  quick win left the check unmeasured and the report silently dropped it). */
    private static void precedenceCheck(boolean early) {
        int wrong = 0, reached = 0;
        for (Guard g : PLAYER_HALF) if (net.hfstack.rallyguard.force.UnitOrders.appliedVersion(g.getUUID()) > 0) wrong++;
        for (Guard g : FORCE_HALF) if (!g.isAlive() || net.hfstack.rallyguard.force.UnitOrders.appliedVersion(g.getUUID()) > 0) reached++;
        precedenceOk = wrong == 0 && reached >= FORCE_HALF.size() * 0.8D ? 1 : 0;
        if (precedenceOk < 1) { // E3-COORD M2: say WHY the directive didn't reach them, guard by guard
            String expected = net.hfstack.rallyguard.force.UnitOrders.unitKey(SIM_OWNER, SIM_SQUAD);
            java.util.Map<String, Integer> why = new java.util.TreeMap<>();
            for (Guard g : FORCE_HALF) {
                if (!g.isAlive()) continue;
                String key = net.hfstack.rallyguard.force.UnitOrders.unitKeyOf(level, g);
                String r;
                if (key == null) r = "sin-unidad(owner=" + (net.hfstack.rallyguard.contract.GuardOwnership.getOwner(g) == null ? "null" : "ok") + ")";
                else if (!key.equals(expected)) r = "otra-unidad:" + key.substring(key.indexOf('#') + 1);
                else if (net.hfstack.rallyguard.force.UnitOrders.current(key) == null) r = "sin-directiva";
                else if (net.hfstack.rallyguard.force.UnitOrders.underPlayerOrder(g)) r = "bajo-orden-del-jugador";
                else r = "aplicada-v" + net.hfstack.rallyguard.force.UnitOrders.appliedVersion(g.getUUID());
                why.merge(r, 1, Integer::sum);
            }
            NOTES.add("Precedencia, por que no llego la directiva al resto: " + why);
        }
        NOTES.add(String.format(Locale.ROOT, "Precedencia: %d/%d con orden del jugador obedecieron la directiva de fuerza (debe ser 0); "
                + "%d/%d del resto la recibieron", wrong, PLAYER_HALF.size(), reached, FORCE_HALF.size()));
        if (early) NOTES.add("Precedencia medida al terminar la pelea, antes de +7 s");
    }

    // ==== E3A A9: force scenarios and the improvisation lab ====
    private static final String SIM_RED_SQUAD = "SimRed";
    /** Provisional names of the lab's off-script actions (never promoted automatically). */
    private static final String[] LAB_ACTIONS = {"flanco-corto", "retirada-fingida", "foco-mas-debil", "dispersarse"};
    private static String improv = "";
    private static int improvCount;

    /**
     * A "force" scenario: each guard side becomes a squad of units of {@code unit:N} guards
     * (default 8) under a real force (ForceRegistry) - doctrine from the tag {@code doctrine:X}
     * (red: {@code rdoctrine:X}), an operation from {@code op:TYPE} (red: {@code rop:TYPE}). The
     * force brain then runs it exactly as in play (roles, rules, operation, captains).
     */
    private static void setupForces(Vec3 blueAt, float blueYaw, Vec3 redAt, float redYaw, int lastSide) { // F609: lastSide 0 = blue only
        int size = 8;
        try {
            if (!scenario.tag("unit").isEmpty()) size = Math.max(2, Integer.parseInt(scenario.tag("unit")));
        } catch (NumberFormatException ignored) {
        }
        SquadRegistry squads = SquadRegistry.get(level);
        ForceRegistry registry = ForceRegistry.get(level);
        for (int side = 0; side <= lastSide; side++) {
            List<Guard> guards = guardsOf(side);
            if (guards.isEmpty()) continue;
            UUID owner = side == 0 ? SIM_OWNER : SIM_RED;
            String squad = side == 0 ? SIM_SQUAD : SIM_RED_SQUAD;
            ForceRegistry.Force force = registry.create(owner, squad);
            String doctrine = scenario.tag(side == 0 ? "doctrine" : "rdoctrine");
            if (!doctrine.isEmpty()) force.doctrine = doctrine.toUpperCase(Locale.ROOT);
            for (int i = 0; i < guards.size(); i++) {
                squads.assign(guards.get(i).getUUID(), owner, squad + SquadRegistry.PATH_SEPARATOR + "U" + (i / size + 1));
            }
            registry.changed();
            String op = scenario.tag(side == 0 ? "op" : "rop");
            if (op.isEmpty()) continue;
            try {
                net.hfstack.rallyguard.force.Operations.start(level, force,
                        net.hfstack.rallyguard.force.Operations.Type.valueOf(op.toUpperCase(Locale.ROOT)),
                        side == 0 ? blueAt : redAt, side == 0 ? blueYaw : redYaw);
            } catch (IllegalArgumentException e) {
                NOTES.add(scenario.id() + ": operación desconocida " + op);
            }
        }
    }

    /** Every 5 s each blue guard tries the run's off-script action with the configured chance. */
    private static void improvise() {
        double chance = RallyConfig.d(RallyConfig.SIM_LAB_CHANCE, 0.1D);
        List<LivingEntity> enemies = new ArrayList<>();
        double ex = 0, ez = 0;
        for (LivingEntity e : UNITS.get(1)) {
            if (!e.isAlive()) continue;
            enemies.add(e);
            ex += e.getX();
            ez += e.getZ();
        }
        if (enemies.isEmpty()) return;
        Vec3 enemy = new Vec3(ex / enemies.size(), arena.y, ez / enemies.size());
        for (Guard g : guardsOf(0)) {
            if (level.getRandom().nextDouble() >= chance) continue;
            Vec3 away = g.position().subtract(enemy).multiply(1, 0, 1);
            if (away.lengthSqr() < 1.0E-4) continue;
            away = away.normalize();
            Vec3 to = null;
            switch (improv) {
                case "flanco-corto" -> to = g.position().add(new Vec3(-away.z, 0, away.x).scale(6));
                case "retirada-fingida" -> to = g.position().add(away.scale(8));
                case "dispersarse" -> to = g.position().add((level.getRandom().nextDouble() - 0.5) * 6, 0,
                        (level.getRandom().nextDouble() - 0.5) * 6);
                case "foco-mas-debil" -> {
                    LivingEntity weakest = null;
                    for (LivingEntity e : enemies) {
                        if (e.distanceToSqr(g) <= 24 * 24 && (weakest == null || e.getHealth() < weakest.getHealth())) weakest = e;
                    }
                    if (weakest != null && (Engagement.isRanged(g) || Engagement.tryEngage(g, weakest))) {
                        CommandTargeting.issue(g, weakest);
                        improvCount++;
                    }
                }
                default -> {
                }
            }
            if (to != null) {
                int x = arena.clampX(to.x), z = arena.clampZ(to.z);
                g.getNavigation().moveTo(x + 0.5, arena.standY(x, z), z + 0.5, 1.1D);
                improvCount++;
            }
        }
    }

    /** F167: the sides engage() gave the ATTACK to (the only ones {@code reorder:N} renews). */
    private static final boolean[] ENGAGED = new boolean[2];

    private static void engage() {
        ENGAGED[0] = ENGAGED[1] = false;
        if (scenario.formationTest()) return;
        long now = level.getGameTime();
        for (int side = 0; side < 2; side++) {
            if (side == 0 && net.hfstack.rallyguard.debug.sim.SimExtras.blueInstructed()) continue; // E3B G3: the instruction decides
            // F632: the same for red - F631's ATTACK push below (pushOrder -> UnitOrders.notePlayerOrder ->
            // InstructionRunner.release) ended the red unit at the first fight tick ("end:released"), and free() unposted it
            if (side == 1 && net.hfstack.rallyguard.debug.sim.SimExtras.redInstructed()) continue;
            if (side == 0 && "defend".equals(escortMode)) continue; // escort: DEFEND decides
            if (side == 0 && startMarch()) continue; // march: the formation decides
            if (noRally(side)) continue; // F75: native AI alone
            List<Guard> guards = guardsOf(side);
            for (Guard g : guards) GuardModes.free(g); // both sides advance on the enemy
            if (!guards.isEmpty() && !noGroup(side)) {
                SquadDirectives.pushOrder(SquadDirectives.Kind.ATTACK, guards, now);
                ENGAGED[side] = true;
            }
        }
        drive();
    }

    /**
     * F167 (O9), tag {@code reorder:N}, simulation only: every N s of fight, each side engage() gave the ATTACK gets it
     * again through the player's channel (so {@code force.playerOverrideSeconds} never runs out), and a guard left
     * posted with no target is freed. Guards in RETREAT / ROUTED are left alone (as drive() does). Off without the tag.
     */
    private static void reorderTick() {
        String v = scenario.tag("reorder");
        if (v.isEmpty()) return;
        int n;
        try {
            n = Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return;
        }
        int fightTicks = tick - FORM_TICKS;
        if (n <= 0 || fightTicks <= 0 || fightTicks % (20 * n) != 0) return;
        long now = level.getGameTime();
        for (int side = 0; side < 2; side++) {
            if (!ENGAGED[side]) continue;
            List<Guard> renew = new ArrayList<>();
            for (Guard g : guardsOf(side)) {
                SquadDirectives.Directive d = SquadDirectives.of(g.getUUID());
                if (d != null && (d.kind() == SquadDirectives.Kind.RETREAT || d.kind() == SquadDirectives.Kind.ROUTED)) continue;
                LivingEntity t = g.getTarget();
                if (g.isPatrolling() && (t == null || !t.isAlive())) {
                    GuardModes.free(g);
                    SimProbe.count(g, "reorderFreed");
                }
                renew.add(g);
            }
            if (!renew.isEmpty()) {
                SquadDirectives.pushOrder(SquadDirectives.Kind.ATTACK, renew, now);
                SimProbe.count(renew.get(0), "reorderPushed");
            }
        }
    }

    /** Hands a living enemy to every unit left without one (never overrides a retreat or a dry gunner). */
    private static void drive() {
        for (int side = 0; side < 2; side++) {
            if (side == 0 && net.hfstack.rallyguard.debug.sim.SimExtras.blueInstructed()) continue; // E3B G3
            if (side == 0 && net.hfstack.rallyguard.debug.sim.SimExtras.blueHornRetreated()) continue; // F677: the retreat stands
            if (side == 0 && "defend".equals(escortMode)) continue; // escort: DEFEND decides
            if (side == 0 && marchShape != null) continue; // march: posted in the formation, they fight from it
            if (side == 0 && noRally(side) && !noRallyFight()) continue; // F75: native AI alone (F139: native red still gets a target below; F205: norally:fight, native blue too)
            if (side == 1 && net.hfstack.rallyguard.debug.sim.SimExtras.redHeld()) continue; // E3B P2: an ambush waits
            if (side == 1 && net.hfstack.rallyguard.debug.sim.SimExtras.redInstructed()) continue; // F631: the instruction decides
            if (side == 1 && net.hfstack.rallyguard.debug.sim.SimExtras.redFleeing()) continue; // F87: redflee is not undone
            if (net.hfstack.rallyguard.debug.sim.AttractionProbe.on) continue; // F1: the probe must see the mob's own choice
            List<LivingEntity> enemies = UNITS.get(1 - side);
            for (LivingEntity u : UNITS.get(side)) {
                if (!u.isAlive() || !(u instanceof Mob mob)) continue;
                if (net.hfstack.rallyguard.debug.sim.SimMoraleConf.skipDrive(u)) continue; // F601 (F87): a broken side is not re-aimed
                LivingEntity current = mob.getTarget();
                if (current != null && current.isAlive() && SimProbe.sideOf(current) == 1 - side) continue;
                if (u instanceof Guard g && !noRally(side)) { // F139: a norally:red guard is handled like a red mob
                    SquadDirectives.Directive d = SquadDirectives.of(g.getUUID());
                    if (d != null && (d.kind() == SquadDirectives.Kind.RETREAT || d.kind() == SquadDirectives.Kind.ROUTED)) continue;
                    if (GuardPack.isOutOfAmmo(g) || net.hfstack.rallyguard.tactics.Tactics.isRetreating(g)) continue;
                    List<LivingEntity> near = nearest(u, enemies, 3);
                    for (LivingEntity c : near) {
                        if (Engagement.isRanged(g) || Engagement.tryEngage(g, c)) {
                            CommandTargeting.issue(g, c);
                            break;
                        }
                    }
                } else if (side == 1 && vip != null && vip.isAlive()) {
                    // escort: red goes for the VIP, unless it is answering a guard that just hit it
                    if (current == vip || (current != null && current.isAlive() && current == mob.getLastHurtByMob())) continue;
                    mob.setTarget(vip);
                } else {
                    List<LivingEntity> near = nearest(u, enemies, 1);
                    if (!near.isEmpty()) mob.setTarget(near.get(0));
                }
            }
        }
    }

    private static List<LivingEntity> nearest(LivingEntity from, List<LivingEntity> pool, int k) {
        List<LivingEntity> alive = new ArrayList<>();
        for (LivingEntity e : pool) if (e.isAlive()) alive.add(e);
        alive.sort((a, b) -> Double.compare(a.distanceToSqr(from), b.distanceToSqr(from)));
        return alive.size() > k ? alive.subList(0, k) : alive;
    }

    /** E3A V9 run state: death tick per unit, first blue hit, pursuit beyond the leash. */
    private static final java.util.Map<UUID, Integer> DEATH_TICK = new java.util.HashMap<>();
    private static int firstBlueDamage = -1;
    private static double pursuitSum;
    private static int pursuitN;

    /**
     * F676 (simulation only): tag {@code consecrated} consecrates each blue guard's main-hand weapon at creation for
     * {@code [items] consecrationDays}; {@code consecrated:<ticks>} for that many ticks (the decay proof). Without the tag
     * nothing changes.
     */
    private static void applyConsecrated(Guard g) {
        String v = null;
        for (String t : scenario.tags()) {
            if (t.equals("consecrated")) v = "";
            else if (t.startsWith("consecrated:")) v = t.substring("consecrated:".length());
        }
        if (v == null) return;
        long ticks = net.hfstack.rallyguard.item.Consecration.duration();
        if (!v.isEmpty()) {
            try {
                ticks = Long.parseLong(v);
            } catch (NumberFormatException ignored) {
            }
        }
        net.hfstack.rallyguard.item.Consecration.consecrate(g.getMainHandItem(), level.getGameTime(), ticks);
    }

    /** 2026-11-04: what each blue guard really carries once the fight starts ("kit:" counters in every run), so a
     *  kit silently replaced by another mod can never again pass for the composition the scenario asked for. */
    private static void kitCheck() {
        for (Guard g : guardsOf(0)) {
            SimProbe.count(g, "kit:" + BuiltInRegistries.ITEM.getKey(g.getMainHandItem().getItem()).getPath());
            if (g.getOffhandItem().is(Items.SHIELD)) SimProbe.count(g, "kit:shield");
            if (net.hfstack.rallyguard.combat.Scutum.is(g.getOffhandItem())) SimProbe.count(g, "kit:scutum");
            if (g.getOffhandItem().is(Items.BREAD)) SimProbe.count(g, "kit:foodOffhand");
            if (net.hfstack.rallyguard.item.Consecration.marked(g.getMainHandItem())) SimProbe.count(g, "kit:consecrated"); // F676
            if (g.getItemBySlot(EquipmentSlot.LEGS).is(Items.IRON_LEGGINGS)) SimProbe.count(g, "kit:ironLegs");
            String bt = scenario.tag("tier"); // F491: guards really wearing the scenario's tier
            if (!bt.isEmpty() && wearsTier(g, bt)) SimProbe.count(g, "kit:tier:" + bt);
        }
        String rt = scenario.tag("redTier"); // F491 (simulation only): same proof for red, exported as kit:redTier:*
        if (!rt.isEmpty()) for (Guard g : guardsOf(1)) if (wearsTier(g, rt)) SimProbe.count(g, "kit:redTier:" + rt);
    }

    private static void sample() {
        if (arena != null) { // F204: living items on the arena, once a second (measure only)
            net.hfstack.rallyguard.debug.sim.SimGround.sample(level, groundBox());
            net.hfstack.rallyguard.debug.sim.SimArrows.sample(level, groundBox()); // F406
        }
        List<LivingEntity> blue = new ArrayList<>();
        for (LivingEntity e : UNITS.get(0)) if (e.isAlive()) blue.add(e);
        if (blue.isEmpty()) return;
        for (LivingEntity e : blue) { // V9: unnecessary pursuit = metres beyond the post leash
            if (!(e instanceof Guard g)) continue;
            BlockPos post = CommandTargeting.postOf(g);
            if (post == null) continue;
            double over = Math.sqrt(g.distanceToSqr(Vec3.atCenterOf(post))) - CommandTargeting.leashFor(g);
            pursuitSum += Math.max(0.0D, over);
            pursuitN++;
        }
        double cx = 0, cz = 0;
        for (LivingEntity e : blue) {
            cx += e.getX();
            cz += e.getZ();
        }
        cx /= blue.size();
        cz /= blue.size();
        double spread = 0;
        for (LivingEntity e : blue) {
            spread += Math.sqrt((e.getX() - cx) * (e.getX() - cx) + (e.getZ() - cz) * (e.getZ() - cz));
            double best = Double.MAX_VALUE;
            for (LivingEntity r : UNITS.get(1)) if (r.isAlive()) best = Math.min(best, e.distanceToSqr(r));
            if (best < Double.MAX_VALUE) {
                distSum += Math.sqrt(best);
                distN++;
            }
        }
        cohesionSum += spread / blue.size();
        cohesionN++;
        net.hfstack.rallyguard.debug.sim.SimExtras.sample(UNITS.get(0), UNITS.get(1)); // E3B block S
        net.hfstack.rallyguard.debug.sim.SimSandbags.sample(UNITS.get(0)); // F685
    }

    /** F92 (O7): seconds since the fight began at which {@code probe:hp} records each side's health and living units. */
    private static final int[] HP_PROBE_SECONDS = {0, 10, 15, 20, 25, 30};

    /**
     * F92 (O7), tag {@code probe:hp}: writes {@code extra.hpBlue@T}, {@code hpRed@T} (health summed over living units,
     * as {@code healthLeft}) and {@code aliveBlue@T}, {@code aliveRed@T} at T = 0, 10, 15, 20, 25, 30 s after the fight
     * starts (the first fight tick is T = 0). At the end of the run, every T not reached gets the final value. Measure
     * only: it changes nothing in the fight.
     */
    private static void hpProbe(boolean atEnd) {
        int fightTicks = tick - FORM_TICKS - 1;
        for (int t : HP_PROBE_SECONDS) {
            if (atEnd ? fightTicks >= t * 20 : fightTicks != t * 20) continue;
            for (int s = 0; s < 2; s++) {
                double h = 0;
                for (LivingEntity e : UNITS.get(s)) if (e.isAlive()) h += e.getHealth();
                String side = s == 0 ? "Blue" : "Red";
                net.hfstack.rallyguard.debug.sim.SimExtras.put("hp" + side + "@" + t, h);
                net.hfstack.rallyguard.debug.sim.SimExtras.put("alive" + side + "@" + t, alive(s));
            }
        }
    }

    private static int alive(int side) {
        int n = 0;
        for (LivingEntity e : UNITS.get(side)) if (e.isAlive() && !e.isRemoved()) n++;
        return n;
    }

    /** F663: alive and not surrendered (equal to alive() unless the surrender rule is on). */
    private static int fighting(int side) {
        if (!net.hfstack.rallyguard.morale.Surrender.enabled()) return alive(side);
        int n = 0;
        for (LivingEntity e : UNITS.get(side)) if (e.isAlive() && !e.isRemoved() && !net.hfstack.rallyguard.morale.Surrender.is(e)) n++;
        return n;
    }

    /** F663: seconds of fight in the current run (after the forming-up ticks). */
    public static double fightSeconds() {
        return Math.max(0, tick - FORM_TICKS) / 20.0D;
    }

    // ==== Ending a run ====

    private static void endRun(boolean stuck, String reason) {
        if (job == null) return; // ended earlier this tick - never record a run twice
        if (scenario != null && scenario.tags().contains("precedence") && precedenceOk < 0 && !PLAYER_HALF.isEmpty()) {
            precedenceCheck(true);
        }
        SimRun r = new SimRun();
        r.batch = batchId;
        r.preset = presetName;
        r.scenario = scenario == null ? job.scenario() : scenario.id();
        r.seed = job.seed();
        r.rep = job.rep();
        r.control = job.control();
        r.retried = job.retry();
        r.tickrate = job.control() ? "normal" : tickrate;
        r.capTicks = capTicks;
        r.ticks = tick;
        r.stuck = stuck;
        r.timeout = tick >= capTicks;
        for (int s = 0; s < 2; s++) {
            r.start[s] = UNITS.get(s).size();
            r.survivors[s] = alive(s);
            double h = 0;
            for (LivingEntity e : UNITS.get(s)) if (e.isAlive()) h += e.getHealth();
            r.healthLeft[s] = h;
            r.damage[s] = SimProbe.damage[s];
            r.shots[s] = SimProbe.shots[s];
            r.hits[s] = SimProbe.hits[s];
            r.ammo[s] = SimProbe.ammoItems[s];
            r.swaps[s] = SimProbe.weaponSwaps[s];
            r.orders[s] = SimProbe.orders[s];
            r.retreats[s] = SimProbe.retreats[s];
            r.drowned[s] = SimProbe.drowned[s];
        }
        r.leaderDeathsBlue = LEADER_DEATHS[0];
        r.leaderDeathsRed = LEADER_DEATHS[1];
        int f0 = fighting(0), f1 = fighting(1); // F663: surrendered guards are survivors, not fighters
        if (net.hfstack.rallyguard.morale.Surrender.enabled()) {
            net.hfstack.rallyguard.debug.sim.SimExtras.put("surrenderedEndRed", r.survivors[1] - f1);
            net.hfstack.rallyguard.debug.sim.SimExtras.put("surrenderedEndBlue", r.survivors[0] - f0);
        }
        r.winner = f0 > 0 && f1 == 0 ? "blue"
                : f1 > 0 && f0 == 0 ? "red" : "draw";
        r.ladder = SimProbe.ladder.clone();
        r.cohesionBlue = cohesionN == 0 ? 0 : cohesionSum / cohesionN;
        r.meanEnemyDist = distN == 0 ? 0 : distSum / distN;
        r.perfMsPerTick = (Perf.allNanos() - perfStart) / 1.0e6 / Math.max(1, tick);
        r.perfPeakMs = perfPeakMs;
        r.formationKept = formationKept;
        r.precedenceOk = precedenceOk;
        precedenceOk = -1;
        PLAYER_HALF.clear(); // a later precedence run that ends before +2 s must not measure this run's guards
        FORCE_HALF.clear();
        r.improv = improv;
        r.improvCount = improvCount;
        double alive = 0;
        for (LivingEntity e : UNITS.get(0)) alive += DEATH_TICK.getOrDefault(e.getUUID(), tick) / 20.0D;
        r.survivalSeconds = UNITS.get(0).isEmpty() ? 0 : alive / UNITS.get(0).size();
        r.pursuitMeters = pursuitN == 0 ? 0 : pursuitSum / pursuitN;
        r.orderSeconds = firstBlueDamage < 0 ? -1 : Math.max(0, firstBlueDamage - FORM_TICKS) / 20.0D;
        r.friendlyFire[0] = SimProbe.friendlyFire[0];
        r.friendlyFire[1] = SimProbe.friendlyFire[1];
        double minutes = Math.max(1, tick) / 1200.0D;
        r.xpPerGuardMinute = r.start[0] == 0 ? 0 : SimProbe.xpGained[0] / r.start[0] / minutes;
        r.commandXp = SimProbe.commandXpGained[0];
        for (java.util.Map.Entry<net.hfstack.rallyguard.tactics.DecisionReason, Long> e
                : net.hfstack.rallyguard.tactics.DecisionTrace.counts().entrySet()) {
            r.reasons.put(e.getKey().name(), e.getValue());
        }
        formationKept = -1;
        if (!reason.isEmpty()) r.notes = reason;
        if (scenario != null && scenario.tags().contains("probe:hp")) hpProbe(true); // F92: unreached T = final value
        net.hfstack.rallyguard.debug.sim.SimExtras.attributesCheck(guardsOf(0)); // E3B S: no stat ever changes
        if (scenario != null && scenario.tags().stream().anyMatch(t -> t.equals("consecrated") || t.startsWith("consecrated:"))) {
            int marked = 0; // F676: blue weapons still carrying the component at the end (raw, no time check: the decay proof)
            for (Guard g : guardsOf(0)) if (net.hfstack.rallyguard.item.Consecration.marked(g.getMainHandItem())) marked++;
            net.hfstack.rallyguard.debug.sim.SimExtras.put("consecratedLeft", marked);
        }
        if (vip != null) escortReport();
        if (arena != null && arena.refugeDoor != null) refugeHouseEnd(); // F50
        if (arena != null && scenario != null && (scenario.tags().contains("struct") || !scenario.tag("place").isEmpty()
                || !scenario.tag("placeTpl").isEmpty() || !scenario.tag("guardians").isEmpty())) structEnd(); // F237/F242
        shieldGridEnd(); // F249
        redWaveEnd(); // F99
        net.hfstack.rallyguard.debug.sim.SimExtras.refugeEnd(UNITS.get(0), UNITS.get(1)); // F5
        net.hfstack.rallyguard.debug.sim.SimCombatStats.mountsEnd(MOUNTS); // F2 (2026-11-11): cavalry diagnosis
        mountSpeedReport(); // F104
        rideEnd(); // F581
        net.hfstack.rallyguard.debug.sim.AttractionProbe.end(UNITS.get(1).isEmpty() || !(UNITS.get(1).get(0) instanceof net.minecraft.world.entity.Mob m0) ? null : m0); // F1
        net.hfstack.rallyguard.debug.sim.SimVillageStats.end(arena, scenario, guardsOf(0), UNITS.get(1)); // F29
        net.hfstack.rallyguard.debug.sim.SimCombatStats.end();
        net.hfstack.rallyguard.debug.sim.SimAiLod.report(); // F127: counters, and the skip off before cleanup
        net.hfstack.rallyguard.debug.sim.SimGround.finish(); // F204: items* keys, drop rules back (before finish copies extra)
        net.hfstack.rallyguard.debug.sim.SimArrows.finish(); // F406: arrows* keys, culling off
        net.hfstack.rallyguard.debug.sim.SimExtras.finish(r); // E3B block S
        net.hfstack.rallyguard.debug.sim.SimGvConfig.restore(); // torneo: GV's own config back as it was

        cleanup();
        Job done = job;
        job = null;
        phase = Phase.SETUP;

        // E3A F7: a run without contact is recorded (it is a finding of its own, never hidden
        // by its retry); the retry, with another seed, is queued once.
        if (stuck) r.notes = (r.notes.isEmpty() ? "" : r.notes + "; ") + "sin enfrentamiento";
        if (stuck && !done.retry()) {
            QUEUE.addFirst(new Job(done.scenario(), done.seed() + 7777L, done.rep(), done.control(), true));
        }
        RUNS.add(r);
        try {
            SimReport.appendRun(dir, r);
            // Rewritten after every run: an aborted or crashed batch still leaves its summary.
            SimReport.writeSummary(dir, batchId, presetName, tickrate, RUNS, matrix, NOTES);
        } catch (IOException e) {
            say("gui.rallyguard.sim.save_failed", e.getMessage());
        }
        say("gui.rallyguard.sim.run", r.scenario, r.seed, r.winner, r.survivors[0], r.start[0], r.survivors[1],
                r.start[1], Math.round(r.ticks / 20.0D), QUEUE.size());
    }

    private static void cleanup() {
        net.hfstack.rallyguard.debug.sim.SimAiLod.reset(); // F127: never outlives its run
        VeterancyRegistry vet = VeterancyRegistry.get(level);
        List<Guard> simGuards = new ArrayList<>(guardsOf(0));
        simGuards.addAll(guardsOf(1));
        net.hfstack.rallyguard.command.InstructionRunner.release(simGuards); // E3B G3
        if (simClean) net.hfstack.rallyguard.command.InstructionRunner.simReset(); // F617 (tag sim:clean)
        simClean = false;
        net.hfstack.rallyguard.force.ForceBrain.forget(SIM_OWNER, SIM_SQUAD); // E3B R4: no state carried between runs
        net.hfstack.rallyguard.force.ForceBrain.forget(SIM_RED, SIM_RED_SQUAD);
        if (ForceRegistry.get(level).dissolve(SIM_OWNER, SIM_SQUAD)) {
            SquadRegistry.get(level).disband(SIM_OWNER, SIM_SQUAD);
        }
        if (ForceRegistry.get(level).dissolve(SIM_RED, SIM_RED_SQUAD)) {
            SquadRegistry.get(level).disband(SIM_RED, SIM_RED_SQUAD);
        }
        if (net.hfstack.rallyguard.debug.sim.SimExtras.unitSquadsUsed()) SquadRegistry.get(level).disband(SIM_OWNER, SIM_SQUAD); // F16
        for (List<LivingEntity> side : UNITS) {
            for (LivingEntity e : side) {
                UUID id = e.getUUID();
                PackRegistry.get(level).remove(id);
                DebugRanks.forget(id);
                StanceRegistry.get(level).remove(id);
                DirectiveRegistry.get(level).remove(id);
                FormationRegistry.get(level).remove(id);
                vet.remove(id);
                SquadDirectives.forget(id);
                GuardModes.forget(id);
                if (!e.isRemoved()) e.discard();
            }
            side.clear();
        }
        for (Entity m : MOUNTS) if (!m.isRemoved()) m.discard();
        MOUNTS.clear();
        if (vip != null && !vip.isRemoved()) vip.discard();
        vip = null;
        escortMode = "";
        marchShape = null;
        SimProbe.end();
        arena.clearTerrain();
        int h = arena.half() + 2;
        AABB box = new AABB(arena.cx - h, arena.y - 3, arena.cz - h, arena.cx + h, arena.y + 16, arena.cz + h);
        for (Entity e : level.getEntitiesOfClass(Entity.class, box,
                e -> e instanceof ItemEntity || e instanceof Projectile || e instanceof ExperienceOrb)) {
            e.discard();
        }
        // E3-COORD M2: the arena is the simulation's alone - any mob left on it that the run did not spawn
        // (a converted victim, a reinforcement, a natural spawn...) would fight the NEXT run as an unseen third
        // side. Long batches showed exactly that (blue killed by mobs of no side). Remove and count them.
        AABB wide = box.inflate(8, 32, 8);
        for (Mob m : level.getEntitiesOfClass(Mob.class, wide, m -> m.isAlive() && (m instanceof net.minecraft.world.entity.monster.Enemy
                || (m instanceof Guard g && (SIM_OWNER.equals(g.getOwnerId()) || SIM_RED.equals(g.getOwnerId())))))) {
            STRAYS.merge(EntityType.getKey(m.getType()).toString(), 1, Integer::sum);
            m.discard();
        }
    }

    /**
     * E3-COORD (David 2026-11-04: a guard killed by a zombie stays a zombie and keeps fighting): a hostile mob on
     * the arena that no side spawned - typically a guard turned into a zombie villager - joins RED for the rest of
     * the run, so the fight doesn't end while it is still alive and the report counts it ("convertedToRed").
     */
    private static void adoptConverted() {
        int h = arena.half() + 2;
        AABB box = new AABB(arena.cx - h, arena.y - 3, arena.cz - h, arena.cx + h, arena.y + 16, arena.cz + h).inflate(8, 32, 8);
        for (Mob m : level.getEntitiesOfClass(Mob.class, box, m -> m.isAlive() && m instanceof net.minecraft.world.entity.monster.Enemy
                && !SimProbe.SIDE.containsKey(m.getUUID()))) {
            m.setPersistenceRequired();
            UNITS.get(1).add(m);
            SimProbe.SIDE.put(m.getUUID(), 1);
            SimProbe.count(m, "converted");
        }
    }

    /** E3-COORD M2: mobs no run spawned, found on the arena after runs (type -> count), reported per batch. */
    private static final java.util.Map<String, Integer> STRAYS = new java.util.TreeMap<>();

    private static void finishBatch() {
        net.hfstack.rallyguard.debug.sim.SimGround.restore(); // F204: drop rules never outlive the batch (stop / error)
        net.hfstack.rallyguard.debug.sim.SimArrows.restore(); // F406: culling never outlives the batch
        net.hfstack.rallyguard.combat.FieldManual.simNoClearance = false; // field manual: back to the real rules
        net.hfstack.rallyguard.debug.sim.SimOracle.reset();
        net.hfstack.rallyguard.combat.WeaponProfile.simGvBow = false; // F371: never leaks into play
        net.hfstack.rallyguard.combat.FireWindows.reset(null);
        net.hfstack.rallyguard.combat.MeleeWindows.simSync = null; // F193/F232: never leaks into play (null = config key)
        net.hfstack.rallyguard.combat.SpearReach.simForce = null; // F679: never leaks into play
        net.hfstack.rallyguard.combat.GuardMines.simForce = null; // F680: never leaks into play
        net.hfstack.rallyguard.block.MineBlock.simSparesOwner = null; // F682: never leaks into play
        net.hfstack.rallyguard.command.SlotQueue.simKeep = null; // F268
        net.hfstack.rallyguard.command.SlotQueue.simNoDelay = false; // F469: the instruction delay tags never leak into play
        net.hfstack.rallyguard.command.SlotQueue.simDelayCap = -1;
        net.hfstack.rallyguard.command.SlotQueue.simStagger = 0;
        net.hfstack.rallyguard.command.SlotQueue.simLeaderWaitOff = false; // F571: back to the [orders] leaderWait key
        net.hfstack.rallyguard.combat.RangedFireGoal.simBowWalk = 0; // F274/F275: never leaks into play
        net.hfstack.rallyguard.tactics.Tactics.simRetreatRepath = null; // F269
        net.hfstack.rallyguard.command.InstructionRunner.simHoldFirm = false; // F310: never leaks into play
        net.hfstack.rallyguard.command.InstructionRunner.simHoldFirmOff = false; // F506: never outlives its run
        net.hfstack.rallyguard.tactics.Tactics.simRetreatDeaf = false; // F506: the tag must not switch the rule on in play
        net.hfstack.rallyguard.tactics.Tactics.simRetreatDeafOff = false; // F506
        net.hfstack.rallyguard.command.InstructionRunner.simHoldNoKite = false; // F310
        net.hfstack.rallyguard.compat.ScorchedGunsCompat.simButt = false; // F326: never leaks into play
        net.hfstack.rallyguard.compat.ScorchedGunsCompat.simOwnGoal = false; // F338: never leaks into play
        net.hfstack.rallyguard.compat.ScorchedGunsCompat.simButtRaw = null; // F344/F569: null = the [combat] gunButt key
        net.hfstack.rallyguard.combat.MeleeWindows.simSpread = false; // F206
        net.hfstack.rallyguard.combat.MeleePairs.begin(false); // F380: never leaks into play
        net.hfstack.rallyguard.tactics.Tactics.simNoGroup = false; // F79: never leaks into play
        net.hfstack.rallyguard.tactics.Tactics.simNoGroupRed = false; // F85
        net.hfstack.rallyguard.tactics.Tactics.simFocusOpen = false; // F103
        net.hfstack.rallyguard.tactics.Tactics.simFocusQuota = 0; // F126
        net.hfstack.rallyguard.tactics.Tactics.simFocusSeed = false; // F126
        net.hfstack.rallyguard.combat.FieldManual.simAdaptive = null;
        net.hfstack.rallyguard.command.InstructionInterpreter.simOldRetreat = false;
        net.hfstack.rallyguard.order.MountDriver.simRider = "";
        net.hfstack.rallyguard.order.MountDriver.simMelee = "";
        net.hfstack.rallyguard.command.InstructionRunner.retreatPoint = null;
        net.hfstack.rallyguard.command.InstructionRunner.SIM_REAL_BOUNDS.clear(); // F16c
        net.hfstack.rallyguard.command.InstructionInterpreter.simFlee = false;
        net.hfstack.rallyguard.command.InstructionInterpreter.simFightRetreat = false; // F651
        net.hfstack.rallyguard.command.InstructionInterpreter.simFleeCompact = false; // F54
        net.hfstack.rallyguard.command.InstructionInterpreter.simArriveHold = false; // F436
        net.hfstack.rallyguard.command.InstructionInterpreter.simArriveHoldLos = false; // F449
        net.hfstack.rallyguard.command.InstructionInterpreter.simRetreatStand = false; // F611
        net.hfstack.rallyguard.command.InstructionInterpreter.simStallCharge = false; // F633: never leaks into play
        net.hfstack.rallyguard.command.InstructionInterpreter.simStallChargeOff = false; // F639: never leaks into play
        net.hfstack.rallyguard.order.CommandTargeting.simWarForeign = false; // F641: never leaks into play
        net.hfstack.rallyguard.order.CommandTargeting.WAR_FOREIGN_SEEN.clear(); // F641
        net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNear = false; // F634: never leaks into play
        net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearFoot = false; // F635: never leaks into play
        net.hfstack.rallyguard.command.InstructionInterpreter.simEngageNearReach = 0.0D; // F636: never leaks into play
        net.hfstack.rallyguard.order.CommandTargeting.simStandLeash = false; // F616: never leaks into play
        net.hfstack.rallyguard.event.GuardStanceHandler.simRoutTarget = false; // F612
        net.hfstack.rallyguard.event.GuardStanceHandler.simRoutGame = false; // F613
        net.hfstack.rallyguard.event.GuardStanceHandler.simRoutOff = false; // F652
        net.hfstack.rallyguard.combat.FieldManual.simNoCreepers = false;
        net.hfstack.rallyguard.combat.FieldManual.simNoShieldUp = false;
        net.hfstack.rallyguard.combat.FieldManual.simRetreatNoShield = false; // F677: never leaks into play
        net.hfstack.rallyguard.combat.FieldManual.simRetreatGate = false; // F691: never leaks into play
        net.hfstack.rallyguard.combat.FieldManual.simNoLeftHand = false;
        net.hfstack.rallyguard.combat.FieldManual.simNoHold = false;
        net.hfstack.rallyguard.combat.FieldManual.simNoDodge = false;
        net.hfstack.rallyguard.combat.FieldManual.simNoRankBand = false; // F94
        net.hfstack.rallyguard.combat.FieldManual.simNoOutnumbered = false; // F94
        net.hfstack.rallyguard.combat.FieldManual.simOutnumHurt = false; // F525
        net.hfstack.rallyguard.combat.FieldManual.simOutnumAlone = false; // F525
        net.hfstack.rallyguard.combat.FieldManual.simNoRankFocus = false; // F106
        net.hfstack.rallyguard.combat.FieldManual.simNoRankPriority = false; // F511
        net.hfstack.rallyguard.tactics.Tactics.simPrioReal = false; // F511: never leaks into play
        net.hfstack.rallyguard.tactics.Tactics.simPrioShield = false; // F554: never leaks into play
        net.hfstack.rallyguard.force.UnitOrders.simFreshAdhoc = false; // F510: never leaks into play
        net.hfstack.rallyguard.force.UnitOrders.simSlotPlan = false; // F546: never leaks into play
        net.hfstack.rallyguard.force.UnitOrders.simSlotNear = false; // F546
        net.hfstack.rallyguard.force.Plans.simPincerHold = false; // F643: never leaks into play
        net.hfstack.rallyguard.force.Plans.simPincerMarch = false; // F644: never leaks into play
        net.hfstack.rallyguard.force.Plans.SIM_MARCH_HELD.clear(); // F644
        net.hfstack.rallyguard.force.Plans.simPincerMarchGuard = false; // F646: never leaks into play
        net.hfstack.rallyguard.force.Plans.SIM_PINCER_WING.clear(); // F646
        net.hfstack.rallyguard.force.UnitOrders.simFreshAdhocOff = false; // F564
        net.hfstack.rallyguard.force.UnitOrders.simSlotPlanOff = false; // F564
        net.hfstack.rallyguard.command.InstructionRunner.simAnchorFitOff = false; // F564
        net.hfstack.rallyguard.combat.FieldManual.simNoScoot = false; // F106
        net.hfstack.rallyguard.combat.FieldManual.simNoLowRetreat = false; // F159
        net.hfstack.rallyguard.morale.Morale.simOff = false;
        net.hfstack.rallyguard.morale.Morale.simOldOdds = false;
        net.hfstack.rallyguard.morale.Surrender.simOn = false; // F663: never leaks into play
        net.hfstack.rallyguard.combat.GuardPack.simNoCalmEat = false;
        net.hfstack.rallyguard.order.Escort.simOld = false;
        net.hfstack.rallyguard.order.Escort.simNoScreen = false;
        net.hfstack.rallyguard.combat.Testudo.simAnyShield = false;
        net.hfstack.rallyguard.combat.Testudo.simOff = false;
        net.hfstack.rallyguard.combat.FieldManual.simNoThreats = false;
        net.hfstack.rallyguard.combat.FieldManual.simNoKite = false;
        net.hfstack.rallyguard.combat.FieldManual.simHostileBig = false; // F117
        net.hfstack.rallyguard.combat.FieldManual.simNoStandOff = false;
        net.hfstack.rallyguard.combat.FieldManual.simNoEnderman = false;
        net.hfstack.rallyguard.debug.sim.SimGvConfig.restore();
        net.hfstack.rallyguard.tactics.DecisionTrace.forced = false;
        SimProbe.allowXp = false;
        if (sprinting) {
            level.getServer().tickRateManager().stopSprinting();
            sprinting = false;
        }
        if (arena != null) arena.forceChunks(false);
        phase = Phase.IDLE;
        if (dir == null) {
            if (level != null) SimAutorun.batchFinished(level.getServer());
            return;
        }
        try {
            if (!STRAYS.isEmpty()) NOTES.add("Mobs ajenos retirados del campo entre corridas (tercer bando oculto): " + STRAYS);
            List<String> findings = SimReport.writeSummary(dir, batchId, presetName, tickrate, RUNS, matrix, NOTES);
            say("gui.rallyguard.sim.batch_done", RUNS.size(), dir.toAbsolutePath().toString());
            for (int i = 0; i < Math.min(5, findings.size()); i++) {
                if (player != null) player.sendSystemMessage(Component.literal("• " + findings.get(i)));
            }
        } catch (IOException e) {
            say("gui.rallyguard.sim.save_failed", e.getMessage());
        }
        if (level != null) SimAutorun.batchFinished(level.getServer()); // CI: headless batch -> stop the server
    }

    // ==== Events (only while a run is live) ====

    /** F234 (sim only, tag downed): a lethal blow on a blue guard leaves it downed at 1 health instead. */
    @SubscribeEvent
    public void onDamagePre(LivingDamageEvent.Pre event) {
        if (!SimProbe.active || !net.hfstack.rallyguard.debug.sim.SimDowned.downed) return;
        if (event.getEntity() instanceof Guard g && SimProbe.sideOf(g) == 0)
            net.hfstack.rallyguard.debug.sim.SimDowned.pre(event, g, tick);
    }

    /** F272 (sim only, tag downed:ignored): a red unit may not pick a downed blue guard as its target. */
    @SubscribeEvent
    public void onRedChangeTarget(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (!SimProbe.active || !net.hfstack.rallyguard.debug.sim.SimDowned.ignored) return;
        if (SimProbe.sideOf(event.getEntity()) != 1) return;
        if (net.hfstack.rallyguard.debug.sim.SimDowned.refuseTarget(event.getEntity(), event.getNewAboutToBeSetTarget()))
            event.setCanceled(true);
    }

    /** F626 (sim only, tag carry): a carrier's non-null targets are counted and, under carry:v4, refused. HIGHEST so
     *  no later handler sees it uncancelled (none uncancels: GuardStanceHandler#onChangeTarget only cancels). */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public void onCarrierChangeTarget(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (!SimProbe.active || !net.hfstack.rallyguard.debug.sim.SimDowned.carry) return;
        if (!(event.getEntity() instanceof Guard g) || SimProbe.sideOf(g) != 0) return;
        if (net.hfstack.rallyguard.debug.sim.SimDowned.carrierTarget(g, event.getNewAboutToBeSetTarget()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public void onDamage(LivingDamageEvent.Post event) {
        if (!SimProbe.active) return;
        if (net.hfstack.rallyguard.debug.sim.SimDowned.carry && event.getEntity() instanceof Guard cg && SimProbe.sideOf(cg) == 0)
            net.hfstack.rallyguard.debug.sim.SimDowned.post(cg); // F234: blows on a carrier
        int v = SimProbe.sideOf(event.getEntity());
        Entity by = event.getSource().getEntity();
        if (by == null && event.getSource().getDirectEntity() instanceof Projectile p) by = p.getOwner();
        int a = SimProbe.sideOf(by);
        if (MOUNTS.contains(event.getEntity())) { // F2: damage the blue side's horses take (not the riders)
            net.hfstack.rallyguard.debug.sim.SimCombatStats.mountHurt(event.getNewDamage());
            return;
        }
        if (vip != null && event.getEntity() == vip) { // escort: who hurt the VIP
            if (a == 1) vipDmgRed += event.getNewDamage();
            else if (a == 0) vipDmgBlue += event.getNewDamage();
            else vipDmgOther += event.getNewDamage();
            lastDamageTick = tick;
            return;
        }
        if (v >= 0 && a >= 0 && v != a) {
            if (event.getEntity().getOffhandItem().canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SHIELD_BLOCK)) { // torneo: what the shield let through
                SimProbe.count(event.getEntity(), event.getEntity().isBlocking() ? "act:hitThroughRaisedShield" : "act:hitShieldDown");
            }
            SimProbe.damage(a, event.getNewDamage());
            Entity direct = event.getSource().getDirectEntity();
            if (a == 1 && direct != null && direct != by && !(direct instanceof Projectile)
                    && "scguns".equals(BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType()).getNamespace())) SimProbe.hits[1]++; // F66.7: SG bullets
            net.hfstack.rallyguard.debug.sim.SimCombatStats.damage(event.getEntity(), by, event.getSource(), event.getNewDamage(), v, a, tick);
            if (v == 0 && !net.hfstack.rallyguard.force.Plans.SIM_PINCER_WING.isEmpty()
                    && net.hfstack.rallyguard.force.Plans.SIM_PINCER_WING.contains(event.getEntity().getUUID())) { // F646: wing hurt in phase 1
                double prev = net.hfstack.rallyguard.debug.sim.SimExtras.get("pincerMarchHurt");
                net.hfstack.rallyguard.debug.sim.SimExtras.put("pincerMarchHurt", Math.max(prev, 0.0D) + event.getNewDamage());
            }
            if (a == 0 && v == 1 && by instanceof Guard g && event.getSource().getDirectEntity() == by) // F244: melee blow
                net.hfstack.rallyguard.debug.sim.SimArsenal.meleeHit(event.getEntity(),
                        event.getSource().is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK) ? g : null, tick); // F270
            if (a == 0 && v == 1 && by instanceof Guard && direct != null && direct != by
                    && "scguns".equals(BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType()).getNamespace())) { // F345: SG bullet hits on red
                SimProbe.count(by, "gun:hits");
                SimProbe.add(by, "gun:hitDmgX10", Math.round(event.getNewDamage() * 10.0D));
            }
            if (a == 0 && v == 1 && by instanceof Guard && event.getSource().getDirectEntity() != null && event.getSource().getDirectEntity() != by) { // F77: blue projectile impacts (Rally or native GV)
                net.hfstack.rallyguard.debug.sim.SimExtras.count("blueProjHit");
                double prev = net.hfstack.rallyguard.debug.sim.SimExtras.get("blueProjDmg");
                net.hfstack.rallyguard.debug.sim.SimExtras.put("blueProjDmg", Math.max(prev, 0.0D) + event.getNewDamage());
            }
            lastDamageTick = tick;
            if (a == 0 && firstBlueDamage < 0) firstBlueDamage = tick;
            net.hfstack.rallyguard.debug.sim.SimExtras.unitDamage(event.getEntity(), by, event.getNewDamage()); // F16
        }
    }

    /** 2026-11-09: every blue attack that reached a red unit, also those the red unit's own rules cancelled. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST, receiveCanceled = true)
    public void onIncoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!SimProbe.active) return;
        int victimSide = SimProbe.sideOf(event.getEntity());
        if (victimSide != 0 && victimSide != 1) return;
        Entity by = event.getSource().getEntity();
        if (by == null && event.getSource().getDirectEntity() instanceof Projectile p) by = p.getOwner();
        if (victimSide == 0) { // F85: red attacks on blue units landing inside blue's i-frames (mirror: red's fire windows)
            if (SimProbe.sideOf(by) == 1 && !event.isCanceled() && event.getAmount() > 0.0F)
                net.hfstack.rallyguard.debug.sim.SimCombatStats.incomingRed(event.getEntity().invulnerableTime > 10);
            return;
        }
        if (SimProbe.sideOf(by) != 0) return;
        if (event.getSource().getDirectEntity() instanceof Projectile pr && pr.getPersistentData().contains("rg:mv")) // F2
            net.hfstack.rallyguard.debug.sim.SimCombatStats.arrowHit(pr.getPersistentData().getBoolean("rg:mv"));
        if (!event.isCanceled()) net.hfstack.rallyguard.debug.sim.SimCombatStats.incomingHp(event.getEntity()); // F186
        net.hfstack.rallyguard.debug.sim.SimCombatStats.incoming(event.getEntity(), by,
                event.isCanceled() || event.getAmount() <= 0.0F, event.getEntity().invulnerableTime > 10, event.getAmount());
        net.hfstack.rallyguard.debug.sim.SimCombatStats.bossIncoming(event.getEntity(), event.getSource(), event.getAmount(),
                event.isCanceled() || event.getAmount() <= 0.0F); // F18: Cataclysm bosses only
    }

    /** F18 (2026-11-15): a blue projectile struck a red Cataclysm boss, before its hurt() (shield and range losses). */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public void onBossProjectile(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!SimProbe.active || event.isCanceled()) return;
        if (!(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity victim) || SimProbe.sideOf(victim) != 1) return;
        Entity owner = event.getProjectile().getOwner();
        if (SimProbe.sideOf(owner) != 0) return;
        net.hfstack.rallyguard.debug.sim.SimCombatStats.bossProjectile(event.getProjectile(), victim, owner);
    }

    /** F685: a projectile that hit a sandbag block (terrain sandbags only). */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public void onSandbagImpact(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!SimProbe.active) return;
        net.hfstack.rallyguard.debug.sim.SimSandbags.impact(event.getProjectile(), event.getRayTraceResult());
    }

    /** Torneo 2026-11-04: every hit a simulation unit's shield stopped, and how much damage it stopped. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public void onShieldBlock(net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent event) {
        if (!SimProbe.active || event.isCanceled() || !event.getBlocked()) return;
        if (SimProbe.sideOf(event.getEntity()) < 0) return;
        SimProbe.count(event.getEntity(), "act:shieldBlocks");
        SimProbe.add(event.getEntity(), "act:shieldBlockedDmg", Math.round(event.getBlockedDamage()));
    }

    /** Torneo, comer y rotar: a blue guard finished eating something from its hand (Guard Villagers' eat goals). */
    @SubscribeEvent
    public void onAte(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish event) {
        if (!SimProbe.active || SimProbe.sideOf(event.getEntity()) != 0) return;
        if (event.getItem().get(net.minecraft.core.component.DataComponents.FOOD) != null) SimProbe.count(event.getEntity(), "act:ateHand");
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!SimProbe.active) return;
        int v = SimProbe.sideOf(event.getEntity());
        if (v < 0) return;
        lastDamageTick = tick;
        DEATH_TICK.put(event.getEntity().getUUID(), tick);
        if (event.getSource().is(DamageTypes.DROWN)) SimProbe.drowned(v);
        if (LEADERS.get(v).contains(event.getEntity().getUUID())) LEADER_DEATHS[v]++;
        // E3-COORD M2: what killed them - an enemy, a friend, or the arena (fall, suffocation, void...)
        Entity killer = event.getSource().getEntity();
        String by = killer == null ? "env" : SimProbe.sideOf(killer) == v ? "friend" : SimProbe.sideOf(killer) >= 0 ? "enemy"
                : "other(" + net.minecraft.world.entity.EntityType.getKey(killer.getType()) + ")";
        SimProbe.count(event.getEntity(), "death:" + by + ":" + event.getSource().getMsgId());
        if (v == 0 && event.getEntity() instanceof Guard g) net.hfstack.rallyguard.debug.sim.SimExtras.deathProbe(g, event.getSource()); // F66
    }

    /**
     * F66.7: red shots and hits read 0 against Scorched Guns pillagers because shots were only counted for owned
     * guards ({@code RangedFireGoal}, {@code RangedFire#onJoin}) and hits only through {@code ProjectileImpactEvent},
     * which an SG bullet (not a vanilla {@link Projectile}) never posts. Here: a red sim unit's projectile (vanilla
     * or SG, owner read by reflection) is a red shot when it joins the level; a red hit that lands through a
     * non-vanilla projectile is counted on damage. Guard shooters stay with their own counters (no double count).
     */
    /** F204/F210: the arena box where items are counted (and, with {@code nodrop}, refused); null without arena. */
    private static AABB groundBox() {
        if (arena == null) return null;
        int ih = arena.half() + 2;
        return new AABB(arena.cx - ih, arena.y - 3, arena.cz - ih, arena.cx + ih, arena.y + 16, arena.cz + ih);
    }

    /** F210: tag {@code nodrop} (sim only) - no new item entity joins the arena box while a run lasts. */
    @SubscribeEvent
    public void onGroundItemJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        net.hfstack.rallyguard.debug.sim.SimGround.onJoin(event, level, groundBox());
    }

    @SubscribeEvent
    public void onRedShot(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!SimProbe.active || event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        Entity e = event.getEntity();
        Entity owner = null;
        if (e instanceof Projectile p) owner = p.getOwner();
        else if ("scguns".equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace())) owner = sgShooter(e);
        if (owner instanceof Guard && SimProbe.sideOf(owner) == 0) { // F76: every blue projectile, whoever fired it (Rally or native GV)
            net.hfstack.rallyguard.debug.sim.SimExtras.count("blueProj");
            if ("scguns".equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace())) { // F345: SG shots, either goal
                SimProbe.count(owner, "gun:shots");
                LivingEntity tgt = owner instanceof Guard sg ? sg.getTarget() : null;
                if (tgt != null) {
                    SimProbe.count(owner, "gun:shotsAimed");
                    SimProbe.add(owner, "gun:shotDist", Math.round(owner.distanceTo(tgt)));
                }
                if (SimProbe.counted("gun:firstShotT", 0) == 0) SimProbe.add(owner, "gun:firstShotT", Math.max(1, tick));
            }
            return;
        }
        if (owner == null || owner instanceof Guard || SimProbe.sideOf(owner) != 1) return;
        SimProbe.shots[1]++;
        net.hfstack.rallyguard.debug.sim.SimSandbags.redShot(); // F685
    }

    private static java.lang.reflect.Method sgShooter;
    private static boolean sgShooterMissing;

    private static Entity sgShooter(Entity bullet) {
        if (sgShooterMissing) return null;
        try {
            if (sgShooter == null || !sgShooter.getDeclaringClass().isInstance(bullet)) sgShooter = bullet.getClass().getMethod("getShooter");
            Object o = sgShooter.invoke(bullet);
            return o instanceof Entity en ? en : null;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            sgShooterMissing = true; // fail soft: red shots stay uncounted, as before
            return null;
        }
    }

    private static void say(String key, Object... args) {
        if (player != null) player.sendSystemMessage(Component.translatable(key, args));
        if (SimAutorun.active()) { // CI: nobody reads the chat, so progress goes to the server log
            com.mojang.logging.LogUtils.getLogger().info("[rallyguard] sim {} {}", key, java.util.Arrays.toString(args));
        }
    }
}
