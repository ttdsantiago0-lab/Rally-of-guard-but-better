package net.hfstack.rallyguard.demo;

import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.contract.ForceRegistry;
import net.hfstack.rallyguard.force.Plans;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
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
 * F671 adds:
 * <ul>
 *     <li><b>1</b> - the chest holds mine x8, sandbag x16, spear x2, retreat horn x1 (those whose {@code [items]} key is
 *     on; the guide names the ones that are off); it completes when fewer of each are left in the chest than were put
 *     in (the player took at least one of each);</li>
 *     <li><b>4</b> - the squads become forces and the table's scroll a laid planner sheet; it completes when (a) both
 *     squads have a painted post in a plan the table started, (b) 80 % of each (rounded up) reached a post given after
 *     its plan, then (c) the raid (four pillagers, three vindicators from the south) came in and (d) none of it is left.
 *     Mines placed, mines gone off and sandbags placed are counted and said, never required;</li>
 *     <li><b>6</b> - an Elite Marksman and a plain archer, same bow, against three still husks each side by side at
 *     {@code DemoScene.rangeDistance} blocks (F678); each looses {@code DemoScene.RANGE_SHOTS} arrows and stands down;
 *     one chat line gives each one's hits over arrows (and mean hit distance), as it is (an edge under 1.5 times = it
 *     says so).</li>
 * </ul>
 * F672 adds <b>7</b> - a band of seven "elves of the treeline" (skeletons with bows in green leather) in front of a strip
 * of oaks 31-33 blocks south; it completes when none is left or at 120 s (then it says how many are left). At its end
 * the chat shows one chronicle line per squad and the battle report, in the F576 / F630 format and keys, from the
 * guide's own count of this fight (kills per guard, fallen, who is back) - so it also shows in the rehearsal, where
 * the real chronicle never runs. If every demo guard is dead, the squads
 * come back and the step starts over. At the end: a summary and two chat buttons per step that write
 * {@code rallyguard-demo-notas.txt} in the game folder.
 */
public final class DemoGuide {
    public static final int[] BUILT = {1, 2, 3, 4, 5, 6, 7};
    /** F671 step 6: how long the shooting lasts at most, in ticks. */
    public static final int RANGE_TICKS = 60 * 20;
    /** F671 step 6: the two archers being measured (a cheap first filter for every damage event). */
    private static final Set<UUID> SHOOTERS = ConcurrentHashMap.newKeySet();
    /** F672 step 7: how long the fight lasts at most, in ticks; owners whose scene is in step 7 (a cheap event filter). */
    public static final int ELVES_TICKS = 120 * 20;
    /** F673: step 5 counts who is inside the refuge this long after the horn. */
    public static final int REFUGE_TICKS = 20 * 20;
    private static final Set<UUID> ELVES_ON = ConcurrentHashMap.newKeySet();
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
        leave(level, s);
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

    /** What a step leaves behind when the demo moves on: its enemies, step 4's plans, step 6's archers. */
    private static void leave(ServerLevel level, DemoState.Scene s) {
        if (!s.enemies.isEmpty()) DemoScene.disarmEnemy(level, s);
        if (s.step == 4) DemoScene.endPlans(level, s);
        if (s.step == 6) {
            SHOOTERS.clear();
            DemoScene.disarmRange(level, s);
            s.sub6b = false;
        }
        if (s.step == 7) ELVES_ON.remove(s.owner);
    }

    /** Starts (or starts over) the current step: its enemy, its clock, its chat line. */
    public static void begin(ServerPlayer p, DemoState.Scene s) {
        ServerLevel level = p.serverLevel();
        s.stepStart = level.getGameTime();
        s.lineAt = Long.MIN_VALUE;
        s.retreatAt = Long.MIN_VALUE;
        s.insideAtRetreat.clear();
        s.startPos.clear();
        s.sub6b = false;
        s.sub6bAt = Long.MIN_VALUE;
        for (Guard g : DemoScene.aliveGuards(level, s)) s.startPos.put(g.getUUID(), g.position());
        if (!s.enemies.isEmpty()) DemoScene.disarmEnemy(level, s);
        int n = s.step;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.header", n, DemoState.STEPS, title(n))
                .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.do", todo(n, s)));
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.expect",
                Component.translatable("gui.rallyguard.demo.step." + n + ".expect")).withStyle(ChatFormatting.GRAY));
        switch (n) {
            case 1 -> { // F671: the chest
                DemoScene.fillChest(level, s);
                boolean any = false;
                for (int i = 0; i < s.chestStart.length; i++) {
                    if (s.chestStart[i] >= 0) any = true;
                    else p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.item_off",
                            DemoScene.chestItem(i).getDescription()).withStyle(ChatFormatting.GRAY));
                }
                if (!any) p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.chest_none").withStyle(ChatFormatting.GRAY));
                if (s.chestStart[4] >= 0 && s.chestStart[5] >= 0) { // F681: what the Tribute and the altar are for
                    p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.altar_hint").withStyle(ChatFormatting.GRAY));
                }
            }
            case 4 -> { // F671: the table
                DemoScene.endPlans(level, s);
                DemoScene.armTable(level, s);
                s.lancersPlan = null;
                s.archersPlan = null;
                s.lancersPlanAt = Long.MIN_VALUE;
                s.archersPlanAt = Long.MIN_VALUE;
                s.raidIn = false;
                s.raidSize = 0;
            }
            case 5 -> DemoScene.armEnemy(level, s);
            case 6 -> { // F671: the rare trait
                SHOOTERS.clear();
                s.result6b = DemoState.Result.NONE;
                s.detail6b = null;
                DemoScene.armRange(level, s);
                if (s.elite != null) SHOOTERS.add(s.elite);
                if (s.plain != null) SHOOTERS.add(s.plain);
                if (!net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.RARE_TRAITS)) {
                    p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.marksman_off").withStyle(ChatFormatting.GRAY));
                }
            }
            case 7 -> { // F672: the band of the treeline
                s.elfKills.clear();
                s.elfNames.clear();
                s.elfFallen.clear();
                s.elfDeaths.clear();
                s.reportLines = 0;
                s.chronicleLines = 0;
                s.lancersAtStart = DemoScene.alive(level, s.lancers).size();
                s.archersAtStart = DemoScene.alive(level, s.archers).size();
                DemoScene.armElves(level, s);
                ELVES_ON.add(s.owner);
            }
            default -> {
            }
        }
        bar(p, s);
    }

    /** {@code /rally demo siguiente}. */
    public static void skip(ServerPlayer p, DemoState.Scene s) {
        if (s.step < 1 || s.step > DemoState.STEPS) return;
        if (s.step == 6 && s.sub6b) { // F681: 6b is optional - skipping it leaves step 6 done
            s.result6b = DemoState.Result.SKIPPED;
            s.detail6b = "saltado con siguiente";
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.sub6b.skipped").withStyle(ChatFormatting.GRAY));
            advance(p, s);
            return;
        }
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
        if (s.step == 4) {
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.table_count", s.minesPlaced,
                    DemoScene.minesGone(p.serverLevel(), s), s.sandbagsPlaced).withStyle(ChatFormatting.GRAY));
        }
        if (s.step == 6) {
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.marksman_line", s.hits[0], s.shots[0], rate(s, 0),
                    s.hits[1], s.shots[1], rate(s, 1), DemoScene.rangeDistance).withStyle(ChatFormatting.AQUA));
            if (!visibleEdge(s)) {
                p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.marksman_no_edge").withStyle(ChatFormatting.GRAY));
            }
            if (DemoScene.altarOn() && DemoScene.altarReady(p.serverLevel(), s)) { // F681: the optional sub-step 6b
                begin6b(p, s);
                return;
            }
        }
        if (s.step == 7) battleEnd(p, p.serverLevel(), s);
        advance(p, s);
    }

    /** F681: step 6b - the Tribute on the altar beside the plain archer; completes on its weapon's consecration. */
    private static void begin6b(ServerPlayer p, DemoState.Scene s) {
        s.sub6b = true;
        s.sub6bAt = p.serverLevel().getGameTime();
        DemoScene.plainToAltar(p.serverLevel(), s);
        int days = net.hfstack.rallyguard.config.RallyConfig.i(net.hfstack.rallyguard.config.RallyConfig.CONSECRATION_DAYS, 3);
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.sub6b.header", DemoState.STEPS)
                .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.do", Component.translatable("gui.rallyguard.demo.sub6b.todo",
                Component.literal("/rally demo siguiente").withStyle(ChatFormatting.AQUA))));
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.expect",
                Component.translatable("gui.rallyguard.demo.sub6b.expect", days)).withStyle(ChatFormatting.GRAY));
        DemoState.get(p.serverLevel()).setDirty();
    }

    private static void finish(ServerPlayer p, DemoState.Scene s) {
        s.step = DemoState.STEPS + 1;
        p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.summary").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        for (int n = 1; n <= DemoState.STEPS; n++) {
            MutableComponent line = Component.translatable("gui.rallyguard.demo.summary_line", n, title(n),
                    Component.translatable("gui.rallyguard.demo.result." + s.result[n].name().toLowerCase(java.util.Locale.ROOT)));
            line.append(" ").append(vote(n, "bien", ChatFormatting.GREEN)).append(" ").append(vote(n, "mal", ChatFormatting.RED));
            p.sendSystemMessage(line);
            if (n == 6 && s.result6b != DemoState.Result.NONE) { // F681: the optional sub-step, no vote of its own
                p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.summary_line", "6b",
                        Component.translatable("gui.rallyguard.demo.sub6b.title"),
                        Component.translatable("gui.rallyguard.demo.result." + s.result6b.name().toLowerCase(java.util.Locale.ROOT))));
            }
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

    /** Step 6: mean hit distance of archer {@code k} (0 = elite), one decimal, "-" without hits. */
    public static String mean(DemoState.Scene s, int k) {
        return s.hits[k] == 0 ? "-" : String.format(java.util.Locale.ROOT, "%.1f", s.hitDistance[k] / s.hits[k]);
    }

    /** What to do, with the player's real key bindings (resolved on the client by {@code Component.keybind}). */
    private static Component todo(int step, DemoState.Scene s) {
        String key = "gui.rallyguard.demo.step." + step + ".todo";
        return switch (step) {
            case 4 -> Component.translatable(key, s.lancersName, s.archersName);
            case 2 -> Component.translatable(key, keyOf("key.rallyguard.ledger"));
            case 3 -> Component.translatable(key, keyOf("key.rallyguard.general_mode"), keyOf("key.rallyguard.general.eagle"),
                    keyOf("key.rallyguard.command"));
            case 5 -> Component.translatable(key, keyOf("key.sneak"), keyOf("key.rallyguard.fire"));
            case 7 -> Component.translatable(key, keyOf("key.rallyguard.command"), keyOf("key.rallyguard.ledger"));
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

    /** F671: a mine or sandbag the scene's owner placed in it is recorded (limpiar puts back what was there). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer p)) return;
        BlockState placed = event.getPlacedBlock();
        if (!placed.is(ModBlocks.MINE.get()) && !placed.is(ModBlocks.SANDBAG.get())) return;
        DemoState.Scene s = DemoState.get(level).scene(p.getUUID());
        if (s != null) DemoScene.recordPlaced(level, s, event.getPos(), event.getBlockSnapshot().getState(), placed);
    }

    /** F678: persistent-data mark on the arrows a step-6 archer looses within its count. */
    private static final String COUNTED_ARROW = "rallyguard:demo6";

    /** F678 step 6: an arrow loosed by one of the two archers - counted (and marked) up to DemoScene.RANGE_SHOTS. */
    @SubscribeEvent
    public void onArrow(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (SHOOTERS.isEmpty() || event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow)) return;
        if (!(arrow.getOwner() instanceof Guard g) || !SHOOTERS.contains(g.getUUID())) return;
        for (DemoState.Scene s : DemoState.get(level).scenes()) {
            if (s.step != 6) continue;
            int k = g.getUUID().equals(s.elite) ? 0 : g.getUUID().equals(s.plain) ? 1 : -1;
            if (k < 0 || s.shots[k] >= DemoScene.RANGE_SHOTS) continue;
            s.shots[k]++;
            s.lastShotAt[k] = level.getGameTime();
            arrow.getPersistentData().putBoolean(COUNTED_ARROW, true);
        }
    }

    /** F671 step 6: a hit by one of the two archers on one of its own targets (F678: only with a counted arrow). */
    @SubscribeEvent
    public void onDamage(LivingDamageEvent.Post event) {
        if (SHOOTERS.isEmpty() || !(event.getEntity().level() instanceof ServerLevel level)) return;
        if (!(event.getSource().getEntity() instanceof Guard g) || !SHOOTERS.contains(g.getUUID())) return;
        if (event.getSource().getDirectEntity() == null
                || !event.getSource().getDirectEntity().getPersistentData().getBoolean(COUNTED_ARROW)) return;
        for (DemoState.Scene s : DemoState.get(level).scenes()) {
            if (s.step != 6 || !s.enemies.contains(event.getEntity().getUUID())) continue;
            int k = g.getUUID().equals(s.elite) ? 0 : g.getUUID().equals(s.plain) ? 1 : -1;
            if (k < 0 || ownColumn(s, event.getEntity()) != k) continue; // a stray on the other's targets is not a hit
            s.hits[k]++;
            s.hitDistance[k] += g.distanceTo(event.getEntity());
        }
    }

    /** F678: whose targets {@code e} stands among - 0 the elite's (west of the middle), 1 the plain archer's. */
    private static int ownColumn(DemoState.Scene s, net.minecraft.world.entity.Entity e) {
        return e.getX() < s.centre.getX() + 0.5D ? 0 : 1;
    }

    /** F678: archer {@code k}'s hit rate in percent, no decimals ("-" before it shot). */
    public static String rate(DemoState.Scene s, int k) {
        return s.shots[k] == 0 ? "-" : String.format(java.util.Locale.ROOT, "%.0f", 100.0D * s.hits[k] / s.shots[k]);
    }

    /** F678: the elite's edge is visible when its hit rate is at least 1.5 times the plain archer's. */
    public static boolean visibleEdge(DemoState.Scene s) {
        if (s.shots[0] == 0 || s.shots[1] == 0 || s.hits[0] == 0) return false;
        return (double) s.hits[0] / s.shots[0] >= 1.5D * s.hits[1] / s.shots[1];
    }

    /** F672 step 7: an elf killed by a demo guard (counted for it), or a demo guard fallen in the fight. */
    @SubscribeEvent
    public void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (ELVES_ON.isEmpty() || !(event.getEntity().level() instanceof ServerLevel level)) return;
        UUID dead = event.getEntity().getUUID();
        for (DemoState.Scene s : DemoState.get(level).scenes()) {
            if (s.step != 7) continue;
            if (s.enemies.contains(dead)) {
                net.minecraft.world.entity.Entity by = event.getSource().getEntity();
                s.elfDeaths.merge(event.getSource().getMsgId() + "/" + (by == null ? "-" : by.getType().toShortString()), 1, Integer::sum);
                if (event.getSource().getEntity() instanceof Guard g && s.guards.contains(g.getUUID())) {
                    s.elfKills.merge(g.getUUID(), 1, Integer::sum);
                    s.elfNames.put(g.getUUID(), g.getName().getString());
                }
            } else if (s.guards.contains(dead)) {
                s.elfFallen.put(dead, event.getEntity().getName().getString());
            }
        }
    }

    /** F672 step 7: the elves drop nothing (no bones or arrows left in the scene after limpiar). */
    @SubscribeEvent
    public void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (ELVES_ON.isEmpty() || !(event.getEntity().level() instanceof ServerLevel level)) return;
        for (DemoState.Scene s : DemoState.get(level).scenes()) {
            if (s.step == 7 && s.enemies.contains(event.getEntity().getUUID())) event.setCanceled(true);
        }
    }

    /**
     * F672, end of step 7: what is left of the band (as it is), one F576 chronicle line per squad, then the F630
     * battle report - same translation keys and layout, filled from this fight's own count.
     */
    private static void battleEnd(ServerPlayer p, ServerLevel level, DemoState.Scene s) {
        long seconds = Math.max(1L, (level.getGameTime() - s.stepStart) / 20L);
        int left = DemoScene.livingCount(level, s.enemies);
        if (left > 0) {
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.elves_left", left, s.elfBand).withStyle(ChatFormatting.RED));
        }
        String outcome = left == 0 ? "clear" : "contact";
        String[] names = {s.lancersName, s.archersName};
        List<Set<UUID>> squads = List.of(s.lancers, s.archers);
        int[] size = {s.lancersAtStart, s.archersAtStart}, back = new int[2];
        for (int k = 0; k < 2; k++) {
            back[k] = DemoScene.alive(level, squads.get(k)).size();
            if (size[k] < 1) continue;
            p.sendSystemMessage(Component.translatable("rallyguard.chronicle.line", names[k], seconds, back[k], size[k],
                    Component.translatable("rallyguard.chronicle." + outcome), standout(level, s, squads.get(k), "rallyguard.chronicle.standout"))
                    .withStyle(ChatFormatting.GRAY));
            s.chronicleLines++;
        }
        int kills = 0;
        for (int k : s.elfKills.values()) kills += k;
        p.sendSystemMessage(Component.translatable("rallyguard.report.title", seconds, 2, back[0] + back[1], size[0] + size[1], kills)
                .withStyle(ChatFormatting.GOLD));
        s.reportLines = 1;
        // Hardest hit first (lowest share back), as F630 orders them.
        int first = (double) back[0] / Math.max(1, size[0]) <= (double) back[1] / Math.max(1, size[1]) ? 0 : 1;
        for (int k : new int[] {first, 1 - first}) {
            p.sendSystemMessage(Component.translatable("rallyguard.report.squad", names[k], back[k], size[k],
                    Component.translatable("rallyguard.chronicle." + outcome), Component.empty()).withStyle(ChatFormatting.GRAY));
            s.reportLines++;
        }
        Component best = standout(level, s, null, "rallyguard.report.standout");
        Component last;
        if (s.elfFallen.isEmpty()) {
            last = Component.translatable("rallyguard.report.no_fallen", best);
        } else {
            List<String> fallen = new java.util.ArrayList<>(s.elfFallen.values());
            Component more = fallen.size() > 5 ? Component.translatable("rallyguard.report.more", fallen.size() - 5) : Component.empty();
            last = Component.translatable("rallyguard.report.fallen", String.join(", ", fallen.subList(0, Math.min(5, fallen.size()))), more, best);
        }
        p.sendSystemMessage(last.copy().withStyle(ChatFormatting.GRAY));
        s.reportLines++;
        if (s.detail[7] != null) {
            s.detail[7] += "; crónica " + s.chronicleLines + " líneas, informe " + s.reportLines + " líneas, "
                    + kills + " elfos caídos a manos de los azules; muertes de elfos (tipo/autor) " + s.elfDeaths;
        }
    }

    /** Most kills (>= 1) among {@code squad} (null = everyone); tie -> more health now - the F576 / F630 rule. */
    private static Component standout(ServerLevel level, DemoState.Scene s, @Nullable Set<UUID> squad, String key) {
        UUID best = null;
        int bestKills = 0;
        float bestHealth = -1.0F;
        for (Map.Entry<UUID, Integer> e : s.elfKills.entrySet()) {
            if (squad != null && !squad.contains(e.getKey())) continue;
            int k = e.getValue();
            float hp = level.getEntity(e.getKey()) instanceof net.minecraft.world.entity.LivingEntity le && le.isAlive() ? le.getHealth() : 0.0F;
            if (k > bestKills || (k == bestKills && k > 0 && hp > bestHealth)) {
                best = e.getKey();
                bestKills = k;
                bestHealth = hp;
            }
        }
        return best == null || bestKills < 1 ? Component.empty() : Component.translatable(key, s.elfNames.getOrDefault(best, "?"), bestKills);
    }

    /** F681: step 6b is set up - the altar stands by a living plain archer with a weapon, and {@code p} holds a Tribute. */
    public static boolean armed6b(ServerLevel level, DemoState.Scene s, ServerPlayer p) {
        return s.sub6b && DemoScene.altarReady(level, s) && p.getInventory().countItem(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get()) > 0;
    }

    /** Whether the current step is set up (the CI rehearsal's "armado" column). */
    public static boolean armed(ServerLevel level, DemoState.Scene s) {
        int alive = DemoScene.aliveGuards(level, s).size();
        return switch (s.step) {
            case 1 -> {
                boolean any = false, off = true;
                for (int i = 0; i < s.chestStart.length; i++) {
                    if (s.chestStart[i] >= 0) any = true;
                    if (DemoScene.chestOn(i)) off = false;
                }
                yield s.chest != null && (any || off);
            }
            case 4 -> {
                ForceRegistry forces = ForceRegistry.get(level);
                boolean sheet = false;
                for (UUID id : s.others) {
                    if (level.getEntity(id) instanceof net.minecraft.world.entity.decoration.ItemFrame f
                            && net.hfstack.rallyguard.item.ScrollOfRallyingItem.isPlannerFrame(f)) sheet = true;
                }
                yield alive >= 4 && sheet && forces.find(s.owner, s.lancersName) != null && forces.find(s.owner, s.archersName) != null;
            }
            case 5 -> alive >= 4 && !s.enemies.isEmpty();
            case 7 -> alive >= 4 && s.elfBand >= 6 && DemoScene.livingCount(level, s.enemies) >= 6;
            case 6 -> s.elite != null && s.plain != null && level.getEntity(s.elite) instanceof Guard
                    && level.getEntity(s.plain) instanceof Guard && !s.enemies.isEmpty();
            default -> alive >= 4;
        };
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
        if (s.stepStart == 0L) { // F671: the step's clock is not saved - after a restart the step starts over
            begin(p, s);
            return;
        }
        List<Guard> alive = DemoScene.aliveGuards(level, s);
        if (alive.isEmpty() && level.isLoaded(s.centre) && p.distanceToSqr(Vec3.atCenterOf(s.centre)) < 96.0D * 96.0D) {
            // Every demo guard fell: the squads come back and the step starts over.
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.rearmed").withStyle(ChatFormatting.RED));
            DemoScene.spawnSquads(level, s);
            begin(p, s);
            return;
        }
        if (now - s.lastBar >= BAR_EVERY) bar(p, s);
        if (s.step == 4 && s.raidIn) DemoScene.keepRaidOn(level, s, alive);
        if (s.step == 6) aimRange(level, s);
        if (s.step == 6 && s.sub6b) { // F681: waiting for the Tribute on the altar (the shooting is done)
            if (DemoScene.plainConsecrated(level, s)) {
                s.result6b = DemoState.Result.DONE;
                s.detail6b = "arma del arquero normal consagrada (" + net.minecraft.core.registries.BuiltInRegistries.ITEM
                        .getKey(((Guard) level.getEntity(s.plain)).getMainHandItem().getItem()).getPath() + ") "
                        + (now - s.sub6bAt) / 20 + " s después de empezar 6b";
                int days = net.hfstack.rallyguard.config.RallyConfig.i(net.hfstack.rallyguard.config.RallyConfig.CONSECRATION_DAYS, 3);
                p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.sub6b.done", days).withStyle(ChatFormatting.GOLD));
                advance(p, s);
            }
            return;
        }
        if (s.step == 7) DemoScene.keepRaidOn(level, s, alive); // an elf without a target turns to the nearest guard
        boolean done = switch (s.step) {
            case 1 -> chestTaken(level, s);
            case 4 -> table(p, level, s, now);
            // F678: both loosed their arrows and the last ones had 3 s to land (or the 60 s cap)
            case 6 -> now - s.stepStart >= RANGE_TICKS || (!s.enemies.isEmpty() && DemoScene.livingCount(level, s.enemies) == 0)
                    || (s.shots[0] >= DemoScene.RANGE_SHOTS && s.shots[1] >= DemoScene.RANGE_SHOTS
                    && now - Math.max(s.lastShotAt[0], s.lastShotAt[1]) >= 60);
            case 7 -> now - s.stepStart >= ELVES_TICKS || DemoScene.livingCount(level, s.enemies) == 0;
            case 2 -> s.lineAt >= s.stepStart && arrived(alive, s.lineAt, null) >= 4;
            case 3 -> squadMoved(level, s, s.lancers) && squadMoved(level, s, s.archers);
            // F673: measured 20 s after the horn (or when every guard is in), not the moment the first one enters.
            case 5 -> s.retreatAt >= s.stepStart && inRefuge(alive, s) >= 1
                    && (inRefuge(alive, s) + insideAlready(alive, s) >= alive.size() || now - s.retreatAt >= REFUGE_TICKS);
            default -> false;
        };
        if (done) {
            s.detail[s.step] = switch (s.step) {
                case 1 -> {
                    StringBuilder b = new StringBuilder("sacados del cofre:");
                    for (int i = 0; i < s.chestStart.length; i++) {
                        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(DemoScene.chestItem(i)).getPath();
                        b.append(' ').append(id).append(' ').append(s.chestStart[i] < 0 ? "apagado"
                                : (s.chestStart[i] - DemoScene.inChest(level, s, i)) + "/" + s.chestStart[i]);
                    }
                    yield b.toString();
                }
                case 4 -> (s.detail[4] == null ? "" : s.detail[4] + "; ") + "incursión " + s.raidSize
                        + " (saqueadores y vindicadores), quedan " + DemoScene.livingCount(level, s.enemies)
                        + "; minas puestas " + s.minesPlaced + ", ya no están " + DemoScene.minesGone(level, s)
                        + "; sacos puestos " + s.sandbagsPlaced;
                case 6 -> "blancos a " + DemoScene.rangeDistance + " b; élite " + s.hits[0] + "/" + s.shots[0] + " aciertos ("
                        + rate(s, 0) + " %, distancia media " + mean(s, 0) + " b); normal " + s.hits[1] + "/" + s.shots[1]
                        + " (" + rate(s, 1) + " %, " + mean(s, 1) + " b); en " + (now - s.stepStart) / 20 + " s"
                        + (visibleEdge(s) ? " (ventaja visible: 1,5 veces o más)" : " (el de élite no sacó ventaja visible: menos de 1,5 veces)");
                case 7 -> {
                    int left = DemoScene.livingCount(level, s.enemies);
                    yield "elfos " + s.elfBand + ", muertos " + (s.elfBand - left) + ", quedan " + left + "; azules vivos: lanceros "
                            + DemoScene.alive(level, s.lancers).size() + "/" + s.lancersAtStart + ", arqueros "
                            + DemoScene.alive(level, s.archers).size() + "/" + s.archersAtStart + "; árboles plantados "
                            + s.treesPlanted + "; en " + (now - s.stepStart) / 20 + " s" + (left > 0 ? " (tope de 120 s)" : "");
                }
                case 2 -> arrived(alive, s.lineAt, null) + "/" + alive.size() + " en su hueco de la LÍNEA";
                case 3 -> "lanceros " + arrived(DemoScene.alive(level, s.lancers), s.stepStart, s.startPos) + "/"
                        + DemoScene.alive(level, s.lancers).size() + ", arqueros "
                        + arrived(DemoScene.alive(level, s.archers), s.stepStart, s.startPos) + "/"
                        + DemoScene.alive(level, s.archers).size() + " llegaron a un puesto nuevo a 4+ bloques";
                case 5 -> "dentro " + (inRefuge(alive, s) + insideAlready(alive, s)) + "/" + alive.size() + "; "
                        + inRefuge(alive, s) + "/" + alive.size() + " entraron al refugio (" + s.insideAtRetreat.size()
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

    /** Step 1: fewer of each demo item that is on are left in the chest than were put in. */
    private static boolean chestTaken(ServerLevel level, DemoState.Scene s) {
        for (int i = 0; i < s.chestStart.length; i++) {
            if (s.chestStart[i] >= 0 && DemoScene.inChest(level, s, i) >= s.chestStart[i]) return false;
        }
        return true;
    }

    /** Step 4: plans seen, squads at their painted posts, then the raid in, then none of it left. */
    private static boolean table(ServerPlayer p, ServerLevel level, DemoState.Scene s, long now) {
        ForceRegistry forces = ForceRegistry.get(level);
        Plans.Plan lp = plan(forces.find(s.owner, s.lancersName), s.lancersName);
        if (lp != null && lp != s.lancersPlan) {
            s.lancersPlan = lp;
            s.lancersPlanAt = now;
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.painted", s.lancersName).withStyle(ChatFormatting.GREEN));
        }
        Plans.Plan ap = plan(forces.find(s.owner, s.archersName), s.archersName);
        if (ap != null && ap != s.archersPlan) {
            s.archersPlan = ap;
            s.archersPlanAt = now;
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.painted", s.archersName).withStyle(ChatFormatting.GREEN));
        }
        if (!s.raidIn) {
            if (s.lancersPlanAt == Long.MIN_VALUE || s.archersPlanAt == Long.MIN_VALUE) return false;
            List<Guard> lancers = DemoScene.alive(level, s.lancers), archers = DemoScene.alive(level, s.archers);
            // A post may be given up to one check before the plan was seen (the force steps once a second).
            int l = arrived(lancers, Math.max(s.stepStart, s.lancersPlanAt - CHECK_EVERY), null);
            int a = arrived(archers, Math.max(s.stepStart, s.archersPlanAt - CHECK_EVERY), null);
            if (lancers.isEmpty() || archers.isEmpty() || l < need(lancers.size()) || a < need(archers.size())) return false;
            s.detail[4] = "planes de las dos escuadras recibidos; en su hueco al entrar la incursión: lanceros " + l + "/"
                    + lancers.size() + ", arqueros " + a + "/" + archers.size() + " (" + (now - Math.max(s.lancersPlanAt, s.archersPlanAt)) / 20
                    + " s después del último plan)";
            DemoScene.armRaid(level, s);
            p.sendSystemMessage(Component.translatable("gui.rallyguard.demo.raid", s.raidSize).withStyle(ChatFormatting.RED));
            return false;
        }
        return DemoScene.livingCount(level, s.enemies) == 0;
    }

    /**
     * Step 6: the targets stand beyond the distance a guard picks a target by itself, so each archer gets the nearest
     * standing one as an explicit commander order (the Ledger's Attack path), again whenever its target falls.
     */
    private static void aimRange(ServerLevel level, DemoState.Scene s) {
        for (UUID id : new UUID[] {s.elite, s.plain}) {
            if (id == null || !(level.getEntity(id) instanceof Guard g) || !g.isAlive()) continue;
            net.minecraft.world.entity.LivingEntity t = g.getTarget();
            int k = id.equals(s.elite) ? 0 : 1;
            if (s.shots[k] >= DemoScene.RANGE_SHOTS) { // F678: its arrows are loosed - it stands down
                if (t != null && s.enemies.contains(t.getUUID())) net.hfstack.rallyguard.order.CommandTargeting.disengage(g);
                continue;
            }
            if (t != null && t.isAlive() && s.enemies.contains(t.getUUID())) continue;
            net.minecraft.world.entity.LivingEntity best = null;
            for (UUID e : s.enemies) {
                if (level.getEntity(e) instanceof net.minecraft.world.entity.LivingEntity le && le.isAlive()
                        && ownColumn(s, le) == k // F678: each shoots its own three
                        && net.hfstack.rallyguard.order.CommandTargeting.wouldAccept(g, le)
                        && (best == null || g.distanceToSqr(le) < g.distanceToSqr(best))) best = le;
            }
            if (best != null) net.hfstack.rallyguard.order.CommandTargeting.issue(g, best);
        }
    }

    /** 80 % of {@code n}, rounded up. */
    private static int need(int n) {
        return (int) Math.ceil(n * 0.8D - 1e-9);
    }

    /** The force's running plan, if it paints a post for the squad itself ({@code path} = the squad's name). */
    @Nullable
    private static Plans.Plan plan(@Nullable ForceRegistry.Force f, String squad) {
        Plans.Plan plan = f == null ? null : Plans.active(f);
        if (plan == null) return null;
        for (Plans.Post q : plan.posts()) if (q.path().equalsIgnoreCase(squad)) return plan;
        return null;
    }

    private static boolean squadMoved(ServerLevel level, DemoState.Scene s, Set<UUID> squad) {
        List<Guard> members = DemoScene.alive(level, squad);
        if (members.isEmpty()) return false;
        return arrived(members, s.stepStart, s.startPos) >= Math.min(3, members.size());
    }

    private static int insideAlready(List<Guard> guards, DemoState.Scene s) {
        int n = 0;
        for (Guard g : guards) if (s.insideAtRetreat.contains(g.getUUID())) n++;
        return n;
    }

    private static int inRefuge(List<Guard> guards, DemoState.Scene s) {
        int n = 0;
        for (Guard g : guards) {
            if (!s.insideAtRetreat.contains(g.getUUID()) && s.inRefuge(g.getX(), g.getY(), g.getZ())) n++;
        }
        return n;
    }
}
