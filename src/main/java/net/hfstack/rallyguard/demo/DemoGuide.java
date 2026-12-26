package net.hfstack.rallyguard.demo;

import net.hfstack.rallyguard.formation.FormationShape;
import net.hfstack.rallyguard.order.GuardPosts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F669: the demo's guide - step N of 7 on the action bar and one chat line when each step starts (what to do, with
 * the player's real keys through {@code Component.keybind}, and what should happen). A step completes only when the
 * server sees it happen:
 * <ul>
 *     <li><b>2</b> - the server got a LINE muster from this player ({@link #onMuster}, called from the Ledger's
 *     muster handler) and at least 4 demo guards reached a post given after it;</li>
 *     <li><b>3</b> - both squads have at least 3 guards (or all left) that reached a post given after the step
 *     started, 4+ blocks from where they stood. The eagle's view is client-only, so the server cannot see it: the
 *     step completes on the movement and says "not tested in view";</li>
 *     <li><b>5</b> - three pillagers come; it completes when this player orders the retreat (any path that sounds
 *     the horn: Shift+H, the Ledger, general mode, the retreat horn item - {@link #onRetreat}, called from
 *     {@code RetreatHorn.blow}) and at least one demo guard is inside the refuge.</li>
 * </ul>
 * Steps 1, 4, 6 and 7 are pending (later fichas) and are skipped with a line. If every demo guard is dead, the squads
 * come back and the step starts over. At the end: a summary and two chat buttons per step that write
 * {@code rallyguard-demo-notas.txt} in the game folder.
 */
public final class DemoGuide {
    public static final int[] BUILT = {2, 3, 5};
    private static final int CHECK_EVERY = 10, BAR_EVERY = 40;
    /** Fake players of the CI rehearsal (not in the player list), by id. */
    private static final Map<UUID, ServerPlayer> FAKE = new ConcurrentHashMap<>();

    public static boolean built(int step) {
        for (int b : BUILT) if (b == step) return true;
        return false;
    }

    public static void registerFake(ServerPlayer p) {
        FAKE.put(p.getUUID(), p);
    }

    public static void unregisterFake(UUID id) {
        FAKE.remove(id);
    }

    // ==== Flow ====

    public static void start(ServerPlayer p, DemoState.Scene s) {
        BlockPos c = s.centre;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.started", c.getX(), c.getY(), c.getZ(),
                s.lancersName, s.archersName).withStyle(ChatFormatting.GOLD));
        s.step = 0;
        advance(p, s);
    }

    /** Moves to the next built step (pending ones are listed and skipped); past step 7 the demo ends. */
    public static void advance(ServerPlayer p, DemoState.Scene s) {
        ServerLevel level = p.serverLevel();
        if (s.step == 5) DemoScene.disarmEnemy(level, s);
        s.step++;
        while (s.step <= DemoState.STEPS && !built(s.step)) {
            s.result[s.step] = DemoState.Result.PENDING;
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.pending", s.step, DemoState.STEPS, title(s.step))
                    .withStyle(ChatFormatting.DARK_GRAY));
            s.step++;
        }
        DemoState.get(level).setDirty();
        if (s.step > DemoState.STEPS) {
            finish(p, s);
            return;
        }
        begin(p, s);
    }

    /** Starts (or starts over) the current step: its enemy, its clock, its chat line. */
    public static void begin(ServerPlayer p, DemoState.Scene s) {
        ServerLevel level = p.serverLevel();
        s.stepStart = level.getGameTime();
        s.lineAt = Long.MIN_VALUE;
        s.retreatAt = Long.MIN_VALUE;
        s.insideAtRetreat.clear();
        s.startPos.clear();
        for (Guard g : DemoScene.aliveGuards(level, s)) s.startPos.put(g.getUUID(), g.position());
        if (s.step == 5) {
            DemoScene.disarmEnemy(level, s);
            DemoScene.armEnemy(level, s);
        }
        int n = s.step;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.header", n, DemoState.STEPS, title(n))
                .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.do", todo(n)));
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.expect",
                Component.translatable("gui.rallyguard.demo.step." + n + ".expect")).withStyle(ChatFormatting.GRAY));
        bar(p, s);
    }

    /** {@code /rally demo siguiente}. */
    public static void skip(ServerPlayer p, DemoState.Scene s) {
        if (s.step < 1 || s.step > DemoState.STEPS) return;
        s.result[s.step] = DemoState.Result.SKIPPED;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.skipped", s.step).withStyle(ChatFormatting.GRAY));
        advance(p, s);
    }

    /** {@code /rally demo repetir}: the step's enemy is taken away and set up again, its clock starts over. */
    public static void repeat(ServerPlayer p, DemoState.Scene s) {
        if (s.step < 1 || s.step > DemoState.STEPS) return;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.repeated", s.step).withStyle(ChatFormatting.GRAY));
        begin(p, s);
    }

    private static void complete(ServerPlayer p, DemoState.Scene s) {
        s.result[s.step] = DemoState.Result.DONE;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.done", s.step).withStyle(ChatFormatting.GREEN));
        if (s.step == 3) p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.untested_view").withStyle(ChatFormatting.DARK_GRAY));
        advance(p, s);
    }

    private static void finish(ServerPlayer p, DemoState.Scene s) {
        s.step = DemoState.STEPS + 1;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.summary").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        for (int n = 1; n <= DemoState.STEPS; n++) {
            MutableComponent line = Component.translatable("gui.rallyguard.demo.summary_line", n, title(n),
                    Component.translatable("gui.rallyguard.demo.result." + s.result[n].name().toLowerCase(java.util.Locale.ROOT)));
            line.append(" ").append(vote(n, "bien", ChatFormatting.GREEN)).append(" ").append(vote(n, "mal", ChatFormatting.RED));
            p.sendSystemMessage(line);
        }
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.clean_hint").withStyle(ChatFormatting.GRAY));
        DemoState.get(p.serverLevel()).setDirty();
    }

    private static Component vote(int step, String value, ChatFormatting colour) {
        String cmd = "/rally demo nota " + step + " " + value;
        return Component.translatable("gui.rallyguard.demo.vote." + value).withStyle(st -> st.withColor(colour)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("gui.rallyguard.demo.vote_hover"))));
    }

    /** {@code /rally demo nota <step> bien|mal}: one line in {@code <game folder>/rallyguard-demo-notas.txt}. */
    public static Path note(int step, String value) throws IOException {
        Path file = FMLPaths.GAMEDIR.get().resolve("rallyguard-demo-notas.txt");
        String version = ModList.get().getModContainerById("rallyguard")
                .map(c -> c.getModInfo().getVersion().toString()).orElse("?");
        String line = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "\tpaso " + step + "\t" + value
                + "\trallyguard " + version + System.lineSeparator();
        Files.writeString(file, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        return file;
    }

    // ==== Texts ====

    public static Component title(int step) {
        return Component.translatable("gui.rallyguard.demo.step." + step + ".title");
    }

    /** What to do, with the player's real key bindings (resolved on the client by {@code Component.keybind}). */
    private static Component todo(int step) {
        String key = "gui.rallyguard.demo.step." + step + ".todo";
        return switch (step) {
            case 2 -> Component.translatable(key, keyOf("key.rallyguard.ledger"));
            case 3 -> Component.translatable(key, keyOf("key.rallyguard.general_mode"), keyOf("key.rallyguard.general.eagle"),
                    keyOf("key.rallyguard.command"));
            case 5 -> Component.translatable(key, keyOf("key.sneak"), keyOf("key.rallyguard.fire"));
            default -> Component.translatable(key);
        };
    }

    private static Component keyOf(String mapping) {
        return Component.literal("[").append(Component.keybind(mapping)).append("]").withStyle(ChatFormatting.AQUA);
    }

    private static void bar(ServerPlayer p, DemoState.Scene s) {
        s.lastBar = p.serverLevel().getGameTime();
        p.displayClientMessage(Component.translatable("gui.rallyguard.demo.bar", s.step, DemoState.STEPS, title(s.step)), true);
    }

    // ==== Hooks (called from the order paths) ====

    /** The server got a muster from {@code player} (Ledger / ghost path). */
    public static void onMuster(ServerPlayer player, FormationShape shape) {
        DemoState.Scene s = DemoState.get(player.serverLevel()).scene(player.getUUID());
        if (s != null && s.step == 2 && shape == FormationShape.LINE) s.lineAt = player.serverLevel().getGameTime();
    }

    /** {@code player} ordered a retreat that sounds the horn. */
    public static void onRetreat(ServerPlayer player) {
        DemoState.Scene s = DemoState.get(player.serverLevel()).scene(player.getUUID());
        if (s == null || s.step != 5) return;
        s.retreatAt = player.serverLevel().getGameTime();
        s.insideAtRetreat.clear();
        for (Guard g : DemoScene.aliveGuards(player.serverLevel(), s)) {
            if (s.inRefuge(g.getX(), g.getY(), g.getZ())) s.insideAtRetreat.add(g.getUUID());
        }
    }

    // ==== The loop ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % CHECK_EVERY != 0) return;
        for (ServerLevel level : server.getAllLevels()) {
            DemoState state = DemoState.get(level);
            for (DemoState.Scene s : state.scenes()) {
                if (s.step < 1 || s.step > DemoState.STEPS) continue;
                ServerPlayer p = playerOf(server, s.owner);
                if (p == null || p.serverLevel() != level) continue;
                try {
                    tick(p, level, s);
                } catch (RuntimeException e) {
                    com.mojang.logging.LogUtils.getLogger().error("[rallyguard] demo step {} failed", s.step, e);
                }
            }
        }
    }

    @Nullable
    public static ServerPlayer playerOf(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        return p != null ? p : FAKE.get(id);
    }

    private static void tick(ServerPlayer p, ServerLevel level, DemoState.Scene s) {
        long now = level.getGameTime();
        List<Guard> alive = DemoScene.aliveGuards(level, s);
        if (alive.isEmpty() && level.isLoaded(s.centre) && p.distanceToSqr(Vec3.atCenterOf(s.centre)) < 96.0D * 96.0D) {
            // Every demo guard fell: the squads come back and the step starts over.
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.rearmed").withStyle(ChatFormatting.RED));
            DemoScene.spawnSquads(level, s);
            begin(p, s);
            return;
        }
        if (now - s.lastBar >= BAR_EVERY) bar(p, s);
        boolean done = switch (s.step) {
            case 2 -> s.lineAt >= s.stepStart && arrived(alive, s.lineAt, null) >= 4;
            case 3 -> squadMoved(level, s, s.lancers) && squadMoved(level, s, s.archers);
            case 5 -> s.retreatAt >= s.stepStart && inRefuge(alive, s) >= 1;
            default -> false;
        };
        if (done) {
            s.detail[s.step] = switch (s.step) {
                case 2 -> arrived(alive, s.lineAt, null) + "/" + alive.size() + " en su hueco de la LÍNEA";
                case 3 -> "lanceros " + arrived(DemoScene.alive(level, s.lancers), s.stepStart, s.startPos) + "/"
                        + DemoScene.alive(level, s.lancers).size() + ", arqueros "
                        + arrived(DemoScene.alive(level, s.archers), s.stepStart, s.startPos) + "/"
                        + DemoScene.alive(level, s.archers).size() + " llegaron a un puesto nuevo a 4+ bloques";
                case 5 -> inRefuge(alive, s) + "/" + alive.size() + " entraron al refugio (" + s.insideAtRetreat.size()
                        + " ya estaban dentro), "
                        + (now - s.retreatAt) / 20 + " s después de la retirada; enemigos vivos "
                        + DemoScene.livingCount(level, s.enemies);
                default -> "";
            };
            complete(p, s);
        }
    }

    /** Guards that reached a post given at or after {@code since} (and, with {@code from}, 4+ blocks from there). */
    private static int arrived(List<Guard> guards, long since, @Nullable Map<UUID, Vec3> from) {
        int n = 0;
        for (Guard g : guards) {
            BlockPos post = g.getPatrolPos();
            if (!g.isPatrolling() || post == null || GuardPosts.postedAt(g) < since) continue;
            Vec3 at = Vec3.atBottomCenterOf(post);
            double dx = g.getX() - at.x, dz = g.getZ() - at.z;
            if (dx * dx + dz * dz > 1.6D * 1.6D) continue;
            if (from != null) {
                Vec3 was = from.get(g.getUUID());
                if (was == null || was.distanceToSqr(at.x, was.y, at.z) < 16.0D) continue;
            }
            n++;
        }
        return n;
    }

    private static boolean squadMoved(ServerLevel level, DemoState.Scene s, Set<UUID> squad) {
        List<Guard> members = DemoScene.alive(level, squad);
        if (members.isEmpty()) return false;
        return arrived(members, s.stepStart, s.startPos) >= Math.min(3, members.size());
    }

    private static int inRefuge(List<Guard> guards, DemoState.Scene s) {
        int n = 0;
        for (Guard g : guards) {
            if (!s.insideAtRetreat.contains(g.getUUID()) && s.inRefuge(g.getX(), g.getY(), g.getZ())) n++;
        }
        return n;
    }
}
