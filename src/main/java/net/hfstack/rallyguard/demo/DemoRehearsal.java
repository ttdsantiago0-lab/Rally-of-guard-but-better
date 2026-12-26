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
 * <p>
 * F671: step 1 takes every demo item out of the chest into the fake player's inventory; step 4 places mines and
 * sandbags from that inventory with the item's own use (so the placement event records them) and sends, per squad,
 * the same {@code planner_action} "execute" payload the Battle Planner screen sends after painting (the painting itself
 * is client-only: "sin probar a la vista"); step 6 only watches. The summary adds step 6's line.
 * <p>
 * F672: step 7 sends each squad towards the treeline with the ghost's muster (lancers forward, archers behind them,
 * both facing south) and lets the fight run; its cap is past the guide's 120 s, so the guide itself ends the step and
 * the summary says whether the chronicle and the report came out.
 */
public final class DemoRehearsal {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int STEP_CAP = 120 * 20, TABLE_CAP = 180 * 20, ACT_AT = 40, REPEAT_AT = 60, RETREAT_AT = 120,
            ELVES_CAP = 150 * 20;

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
    /** F681 step 6b: ticks since it began (0 = not running), set up, cap hit, seconds it took. */
    private static int sub6bTicks;
    private static boolean armed6b, timedOut6b, offered6b;
    private static double seconds6b;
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
        sub6bTicks = 0;
        armed6b = false;
        timedOut6b = false;
        offered6b = false;
        seconds6b = 0.0D;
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
        for (int dx = -7; dx <= 7; dx++) { // F678: step 6's targets stand up to ~75 b south of the field's middle
            for (int dz = -7; dz <= 7; dz++) {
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
            ARMED[s.step] = DemoGuide.armed(level, s);
        }
        stepTicks++;
        int cx = s.centre.getX(), cz = s.centre.getZ();
        switch (s.step) {
            case 1 -> {
                if (stepTicks == ACT_AT) takeFromChest(level, s);
            }
            case 4 -> {
                if (stepTicks == ACT_AT) table(level, s, cx, cz);
                // F674: every 20 s after the raid came in, where each raider is and who is on it (the notes keep it).
                if (s.raidIn && stepTicks % 400 == 0 && DemoScene.livingCount(level, s.enemies) > 0) {
                    String trace = "Paso 4, " + stepTicks / 20 + " s: " + DemoScene.raidTrace(level, s);
                    LOG.info("[rallyguard] demo {}", trace);
                    NOTES.add(trace);
                }
            }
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
                    musterAt(level, DemoScene.alive(level, s.lancers), cx - 6, cz + 2, 180);
                    musterAt(level, DemoScene.alive(level, s.archers), cx + 6, cz + 2, 180);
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
                // F675: 10 s and 19 s after the horn (step 5 is measured at 20 s), one entry per guard in the notes.
                if (stepTicks == RETREAT_AT + 200 || stepTicks == RETREAT_AT + DemoGuide.REFUGE_TICKS - 20) {
                    String trace = "Paso 5, " + (stepTicks - RETREAT_AT) / 20 + " s tras el cuerno: " + DemoScene.refugeTrace(level, s);
                    LOG.info("[rallyguard] demo {}", trace);
                    NOTES.add(trace);
                }
            }
            case 6 -> { // F681: after the shooting, the Tribute on the altar beside the plain archer
                if (s.sub6b) {
                    if (++sub6bTicks == 1) armed6b = DemoGuide.armed6b(level, s, player);
                    seconds6b = sub6bTicks / 20.0D;
                    // once the plain archer is back beside the altar (within its reach), every 2 s until it takes
                    if (sub6bTicks >= ACT_AT && sub6bTicks % 40 == 0 && !offered6b
                            && DemoScene.plainToAltarDistance(level, s) >= 0.0D
                            && DemoScene.plainToAltarDistance(level, s) <= net.hfstack.rallyguard.block.ConsecrationAltarBlock.REACH - 0.5D) {
                        offerTribute(level, s);
                    }
                    if (sub6bTicks >= STEP_CAP) {
                        timedOut6b = true;
                        NOTES.add("Paso 6b: no se completó en " + STEP_CAP / 20 + " s (arquero normal a "
                                + String.format(Locale.ROOT, "%.1f", DemoScene.plainToAltarDistance(level, s)) + " b del altar)");
                        DemoGuide.skip(player, s);
                    }
                    return; // step 6's own cap does not run during 6b
                }
            }
            case 7 -> {
                if (stepTicks == ACT_AT) {
                    // "Manda tus escuadras": lancers to (-5, +18), archers to (+5, +12), facing the treeline (yaw 0).
                    musterAt(level, DemoScene.alive(level, s.lancers), cx - 5, cz + 18, 0);
                    musterAt(level, DemoScene.alive(level, s.archers), cx + 5, cz + 12, 0);
                    NOTES.add("Paso 7: " + s.elfBand + " elfos en la linde, " + s.treesPlanted + " árboles plantados; escuadras mandadas");
                }
            }
            default -> {
            }
        }
        int cap = s.step == 4 ? TABLE_CAP : s.step == 7 ? ELVES_CAP : STEP_CAP;
        if (stepTicks >= cap && s.step >= 1 && s.step <= DemoState.STEPS) {
            TIMED_OUT[s.step] = true;
            NOTES.add("Paso " + s.step + ": no se completó en " + cap / 20 + " s" + (s.step == 4 ? " (" + tableState(level, s) + ")" : ""));
            DemoGuide.skip(player, s);
        }
    }

    /**
     * F681 step 6b: what a player does - Tribute in the main hand, right-click on the altar's top, through the server's
     * own block-use path ({@code ServerPlayerGameMode#useItemOn}: the interact event, then the block's useItemOn).
     */
    private static void offerTribute(ServerLevel level, DemoState.Scene s) {
        if (player == null || s.altar == null) {
            NOTES.add("Paso 6b: no hay altar");
            return;
        }
        net.minecraft.world.entity.player.Inventory inv = player.getInventory();
        int slot = -1;
        for (int k = 0; k < inv.getContainerSize(); k++) {
            if (k != inv.selected && inv.getItem(k).is(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get())) slot = k;
        }
        if (slot < 0) {
            NOTES.add("Paso 6b: el jugador falso no tiene Tributo");
            return;
        }
        net.minecraft.world.item.ItemStack held = inv.getItem(inv.selected).copy();
        net.minecraft.world.item.ItemStack tribute = inv.removeItem(slot, 1);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, tribute);
        net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(s.altar).add(0, 0.5D, 0), net.minecraft.core.Direction.UP, s.altar, false);
        net.minecraft.world.InteractionResult r = player.gameMode.useItemOn(player, level, tribute,
                net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        net.minecraft.world.item.ItemStack left = player.getMainHandItem();
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        if (!left.isEmpty()) inv.add(left);
        offered6b = DemoScene.plainConsecrated(level, s);
        NOTES.add("Paso 6b: a los " + sub6bTicks / 20 + " s, con el arquero normal a "
                + String.format(Locale.ROOT, "%.1f", DemoScene.plainToAltarDistance(level, s))
                + " b del altar, el jugador falso usó el Tributo (" + r + "), le queda "
                + inv.countItem(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get()) + "; arma del normal consagrada: "
                + yes(DemoScene.plainConsecrated(level, s)));
    }

    /** Step 1: what a player does with the chest's screen - every demo item out of the chest, into the inventory. */
    private static void takeFromChest(ServerLevel level, DemoState.Scene s) {
        if (s.chest == null || !(level.getBlockEntity(s.chest) instanceof net.minecraft.world.Container c) || player == null) {
            NOTES.add("Paso 1: no hay cofre");
            return;
        }
        int taken = 0;
        for (int k = 0; k < c.getContainerSize(); k++) {
            net.minecraft.world.item.ItemStack st = c.getItem(k);
            if (st.isEmpty()) continue;
            c.setItem(k, net.minecraft.world.item.ItemStack.EMPTY);
            taken += st.getCount();
            if (!player.getInventory().add(st)) NOTES.add("Paso 1: no cupo en el inventario " + st);
        }
        c.setChanged();
        NOTES.add("Paso 1: el jugador falso sacó " + taken + " ítems del cofre");
    }

    /**
     * Step 4: the commander stands inside the HQ zone (the table must be), lays four mines and four sandbags in front of
     * the lines it is about to paint, and executes one plan per squad with a painted post for the squad: lancers in a
     * line at (-5, +5), archers at (+5, +2), both facing south (yaw 0), the raid's side.
     */
    private static void table(ServerLevel level, DemoState.Scene s, int cx, int cz) {
        placeCommander(level, cx, cz, 0.0F);
        player.getInventory().selected = 8;
        int mines = 0, bags = 0;
        for (int dx : new int[] {-6, -3, 3, 6}) {
            if (use(level, net.hfstack.rallyguard.item.ModItems.MINE.get(), cx + dx, cz + 9)) mines++;
        }
        for (int dx = 3; dx <= 6; dx++) {
            if (use(level, net.hfstack.rallyguard.item.ModItems.SANDBAG.get(), cx + dx, cz + 5)) bags++;
        }
        NOTES.add("Paso 4: el jugador falso usó " + mines + " minas y " + bags + " sacos desde su inventario");
        execute(s.lancersName, cx - 5, cz + 5);
        execute(s.archersName, cx + 5, cz + 2);
    }

    /** One item from the inventory, used on the ground at (x, z) the way a click does (ItemStack#useOn). */
    private static boolean use(ServerLevel level, net.minecraft.world.item.Item item, int x, int z) {
        net.minecraft.world.entity.player.Inventory inv = player.getInventory();
        int slot = -1;
        for (int k = 0; k < inv.getContainerSize(); k++) if (k != inv.selected && inv.getItem(k).is(item)) slot = k;
        if (slot < 0) return false;
        net.minecraft.world.item.ItemStack one = inv.removeItem(slot, 1);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, one);
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos ground = new BlockPos(x, y - 1, z);
        net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(ground).add(0, 0.5D, 0), net.minecraft.core.Direction.UP, ground, false);
        net.minecraft.world.InteractionResult r = one.useOn(new net.minecraft.world.item.context.UseOnContext(player,
                net.minecraft.world.InteractionHand.MAIN_HAND, hit));
        net.minecraft.world.item.ItemStack left = player.getMainHandItem();
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        if (!left.isEmpty()) inv.add(left);
        return r.consumesAction();
    }

    /** The Battle Planner screen's "execute" for a plan without phases that paints one post: the squad itself. */
    private static void execute(String squad, int x, int z) {
        com.google.gson.JsonObject post = new com.google.gson.JsonObject();
        post.addProperty("path", squad);
        post.addProperty("x", x + 0.5D);
        post.addProperty("z", z + 0.5D);
        post.addProperty("yaw", 0.0D);
        com.google.gson.JsonArray posts = new com.google.gson.JsonArray();
        posts.add(post);
        com.google.gson.JsonObject plan = new com.google.gson.JsonObject();
        plan.addProperty("name", "Demo");
        plan.addProperty("force", squad);
        plan.add("posts", posts);
        com.google.gson.JsonObject args = new com.google.gson.JsonObject();
        args.add("plan", plan);
        net.hfstack.rallyguard.force.PlannerService.handle(
                new net.hfstack.rallyguard.network.payload.PlannerActionC2SPayload("execute", args.toString()), ctx());
    }

    /** Step 4 at its cap: what the guide was still waiting for. */
    private static String tableState(ServerLevel level, DemoState.Scene s) {
        return "plan lanceros " + yes(s.lancersPlanAt != Long.MIN_VALUE) + ", arqueros " + yes(s.archersPlanAt != Long.MIN_VALUE)
                + ", incursión " + (s.raidIn ? s.raidSize + " (quedan " + DemoScene.livingCount(level, s.enemies) + ": "
                + DemoScene.enemiesLeft(level, s) + ")" : "no entró") + ", minas puestas " + s.minesPlaced + ", ya no están "
                + DemoScene.minesGone(level, s) + ", sacos " + s.sandbagsPlaced;
    }

    private static void musterAt(ServerLevel level, List<Guard> squad, int x, int z, int yaw) {
        if (squad.isEmpty() || player == null) return;
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        List<Integer> ids = ids(squad);
        GuardCommandNetworking.handleSetSelection(new SetSelectionC2SPayload(ids), ctx());
        GuardCommandNetworking.handleIssueMusterOrder(new IssueMusterOrderC2SPayload(ids,
                new Destination(x, y, z, yaw), "LINE" + IssueMusterOrderC2SPayload.AT_SUFFIX), ctx());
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
        md.append("# Ensayo de `/rally demo` (F669 + F671 + F672 + F681)\n\n");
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
                    .append(" | ").append(switch (n) {
                        case 1 -> "sí (pantalla del cofre y tooltips: solo cliente)";
                        case 3 -> "sí (vista del águila: solo cliente)";
                        case 4 -> "sí (pintar en la pantalla: solo cliente; mismo payload `planner_action` execute)";
                        default -> "no";
                    })
                    .append(" | ").append(String.format(Locale.ROOT, "%.1f", SECONDS[n]))
                    .append(" | ").append(scene == null || scene.detail[n] == null ? "-" : scene.detail[n]).append(" |\n");
            if (n == 6) { // F681: the optional sub-step
                if (scene == null || scene.result6b == DemoState.Result.NONE) {
                    md.append("| 6b | El Tributo en el altar | ").append(DemoScene.altarOn() ? "no" : "no aparece (clave apagada)")
                            .append(" | - | ").append(yes(clean)).append(" | no | - | - |\n");
                } else {
                    md.append("| 6b | El Tributo en el altar | ").append(yes(armed6b)).append(" | ")
                            .append(scene.result6b == DemoState.Result.DONE ? "sí" : timedOut6b ? "no (tope)" : "no")
                            .append(" | ").append(yes(clean)).append(" | no | ").append(String.format(Locale.ROOT, "%.1f", seconds6b))
                            .append(" | ").append(scene.detail6b == null ? "-" : scene.detail6b).append(" |\n");
                }
            }
        }
        md.append("\n");
        md.append("Paso 6 (rasgo raro, Tirador de élite frente a arquero normal, mismo arco, ").append(DemoScene.RANGE_SHOTS)
                .append(" flechas cada uno, aciertos sobre flechas): ")
                .append(scene == null || scene.detail[6] == null ? "sin dato" : scene.detail[6]).append("\n\n");
        md.append("Paso 7 (banda de elfos de la linde, esqueletos con arco y cuero verde): ")
                .append(scene == null || scene.detail[7] == null ? "sin dato" : scene.detail[7]).append(" · informe ")
                .append(scene != null && scene.reportLines > 0 ? "sí" : "no").append(" · crónica ")
                .append(scene != null && scene.chronicleLines > 0 ? "sí" : "no").append("\n\n");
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
