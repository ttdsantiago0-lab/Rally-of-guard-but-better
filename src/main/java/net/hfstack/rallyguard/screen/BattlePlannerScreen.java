package net.hfstack.rallyguard.screen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.hfstack.rallyguard.formation.Formation;
import net.hfstack.rallyguard.formation.FormationLayout;
import net.hfstack.rallyguard.formation.FormationShape;
import net.hfstack.rallyguard.network.payload.PlannerActionC2SPayload;
import net.hfstack.rallyguard.network.payload.PlannerStateS2CPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * E3A A4 / E3B P3 - the Battle Planner (client), drawn as a battle TABLE: dark wood frame,
 * parchment panels, the map in the middle. It only DRAWS the state the server sends
 * ({@link PlannerStateS2CPayload}) and SENDS actions ({@link PlannerActionC2SPayload});
 * authority, validation and execution are server side ({@code force.PlannerService}).
 * <ul>
 *     <li><b>Map</b>: top-down, drawn by code from the CLIENT's loaded chunks only, built
 *     {@link #COLUMNS_PER_FRAME} columns per frame into a 128×128 texture (cached; rebuilt only
 *     on zoom). Each unit is a TOKEN: its members drawn as dots in the rows of its real
 *     formation and density ({@link Formation#localOffsets}, cached per state), an identity
 *     badge (archetype colour + initial), count, health and morale bars, and the captain's
 *     command MEDALLION (click = the unit's card). Known enemies with their composition, HQs,
 *     plan points A (left click) / B (right click), and the plan's links as coloured arrows.</li>
 *     <li><b>Drag and drop</b>: drag a token onto another = a link of the selected type (the
 *     dropped-on unit is "from", the dragged one acts); drag a token onto empty ground = point A
 *     there, and the dragged unit's AMBUSH wait point / RENDEZVOUS point moves there.</li>
 *     <li><b>Left panel</b> (tabs): Units (role per unit, the selected unit's group card),
 *     Scenarios (on/off and priority of each response), Importance / Fill (importance and
 *     first substitute per unit).</li>
 *     <li><b>Right panel</b>: the plan - phases (objective, trigger, tempo, instruction) as a
 *     timeline with the running phase marked, links (all v2 types), signals, retreat line,
 *     Execute / Cancel / Save / Load / Delete.</li>
 * </ul>
 * Widgets are rebuilt only when the server state or the plan changes; token geometry is cached
 * per state, so a frame only blits the map and fills small rectangles.
 */
public class BattlePlannerScreen extends Screen {

    private static final int MAP_PX = 128;
    private static final int COLUMNS_PER_FRAME = 1024;
    private static final ResourceLocation MAP_ID = ResourceLocation.fromNamespaceAndPath("rallyguard", "planner_map");
    private static final String[] OBJECTIVES = {"HOLD", "ATTACK_ZONE", "ATTACK_GROUP", "ESCORT", "PATROL", "RETREAT", "RALLY",
            "INSTRUCTION"};
    private static final String[] TRIGGERS = {"NONE", "TIME", "CASUALTIES", "ENEMY_SEEN", "CONTACT", "SIGNAL"};
    private static final String[] LINKS = {"RELIEF", "COVER", "REINFORCE", "RENDEZVOUS", "SCREEN", "ESCORT",
            "HOLD_UNTIL_RELIEVED", "STAGGERED_RETREAT", "AMBUSH", "OPEN_LANE", "COUNTERATTACK", "DELAY", "PINCER",
            "MOVING_SCREEN", "SIGNAL_RESERVE"};
    private static final String[] DOCTRINES = {"STANDARD", "HARASS", "AVOID_CASUALTIES", "DISTRACT", "ALL_OUT",
            "HOLD_POSITION", "AMBUSH"};
    private static final String[] ROLES = {"", "ANVIL", "HAMMER", "SCREEN", "SUPPORT", "FLANK", "RESERVE"};
    private static final String[] OPS = {"HOLD_LINE", "FALLBACK_FIGHTING", "ADVANCE_BY_TURNS", "FLANK", "ORDERLY_RETREAT", "STOP"};
    private static final String[] TEMPOS = {"NORMAL", "LENTO", "RAPIDO", "ASALTO"};
    private static final String[] INSTRUCTIONS = {"HOSTIGAR", "MANTENER_LINEA", "AVANZAR", "RETIRARSE", "FLANQUEAR"}; // F651: HUIR = RETIRARSE
    private static final int[] IMPORTANCE = {-1, 0, 25, 50, 75, 100};
    private static final double[] RETREAT_AT = {0, 0.25, 0.4, 0.6};

    // Table colours (wood frame, parchment panels, ink).
    private static final int WOOD_DARK = 0xFF2E1E10, WOOD = 0xFF5A3A1E, WOOD_LIGHT = 0xFF7A5230;
    private static final int PARCHMENT = 0xFFE6D3A3, PARCHMENT_DARK = 0xFFC9B27E, INK = 0x3A2A18, INK_SOFT = 0x6A5236;

    private enum Tab { UNITS, SCENARIOS, FILL }

    // 2026-12-31: the short way - six plans that need nothing but a point; everything else is one button away.
    private static final String[] EASY = {"DEFEND", "ADVANCE", "FLANK", "BAIT", "RING", "RETREAT"};
    private static final int CARD_H = 27;
    private static boolean easy = true;
    /** 2027-01-01: the Works page of the easy planner: what to build, turned which way, and the points of a wall. */
    private static boolean works;
    private static int draft, turned, high = 6, doors = 4;
    private final List<double[]> trace = new ArrayList<>();
    private static int easyPlan;

    private JsonObject state = new JsonObject();
    private String selectedForce = "";
    private String selectedUnit = "";
    private String message = "";
    private Tab tab = Tab.UNITS;

    // Plan being edited
    private final List<JsonObject> phases = new ArrayList<>();
    private final List<JsonObject> links = new ArrayList<>();
    private final Map<String, Integer> importance = new LinkedHashMap<>();
    private final Map<String, String> fillSub = new LinkedHashMap<>();
    private final Map<String, JsonObject> scenarioEdits = new LinkedHashMap<>();
    // F614: painted posts, unit path -> {x, z, yaw} (where that unit forms in a HOLD phase / a plan without phases).
    private final Map<String, double[]> posts = new LinkedHashMap<>();
    private static final int MAX_POSTS = 16;
    private int objective, trigger, linkType, linkTrigger, linkFrom, linkTo, retreatAt, loadIndex, tempo, instruction;
    private double value = 30, linkValue = 0.4;
    private double ax = Double.NaN, az, bx = Double.NaN, bz;
    private EditBox nameBox;
    private String nameDraft = "plan";

    // Map
    private DynamicTexture texture;
    private NativeImage image;
    private double centreX, centreZ;
    private int scale = easy ? 1 : 2;
    private int cursor;
    private int[] lastHeight = new int[MAP_PX];
    // F586: the table moves (middle-drag / arrows), "⌖" recentres on the player, "▢" hides both panels.
    // Client only: the plan stores world coordinates, so the centre never travels to the server.
    private double playerX, playerZ;
    private boolean panning;
    private boolean bigTable;

    // Tokens: cached local offsets (blocks, already rotated) per unit path; rebuilt on each state.
    private final Map<String, List<double[]>> tokenDots = new HashMap<>();
    // F614: the same dots before rotation (blocks, x = right, z = forward), to draw them at a painted post's facing.
    private final Map<String, List<double[]>> tokenLocal = new HashMap<>();
    // F614: a Shift + left-drag stroke in progress (world start), NaN = none.
    private double paintX = Double.NaN, paintZ;
    // Drag and drop
    @Nullable
    private String dragFrom;
    private double dragStartX, dragStartY;
    private int mouseNowX, mouseNowY;

    public BattlePlannerScreen() {
        super(Component.translatable("gui.rallyguard.planner.title"));
    }

    // ==== State from the server ====

    public static void onState(PlannerStateS2CPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        JsonObject s;
        try {
            s = JsonParser.parseString(payload.json()).getAsJsonObject();
        } catch (RuntimeException e) {
            return;
        }
        if (mc.screen instanceof BattlePlannerScreen open) {
            open.accept(s);
        } else if (payload.open()) {
            BattlePlannerScreen screen = new BattlePlannerScreen();
            screen.accept(s);
            screen.centreX = screen.playerX;
            screen.centreZ = screen.playerZ;
            if (s.has("pointX")) { // opened from a war map, at the place that was touched
                screen.ax = s.get("pointX").getAsDouble();
                screen.az = s.get("pointZ").getAsDouble();
                screen.centreX = (screen.playerX + screen.ax) / 2.0D;
                screen.centreZ = (screen.playerZ + screen.az) / 2.0D;
                if (Math.max(Math.abs(screen.ax - screen.playerX), Math.abs(screen.az - screen.playerZ)) > 110.0D) screen.scale = 4;
            }
            mc.setScreen(screen);
        }
    }

    private void accept(JsonObject s) {
        state = s;
        // F586: a new state updates where the player is, never the table's centre (moved or not).
        if (s.has("px")) playerX = s.get("px").getAsDouble();
        if (s.has("pz")) playerZ = s.get("pz").getAsDouble();
        if (s.has("message")) message = s.get("message").getAsString().startsWith("work_") ? Component.translatable("gui.rallyguard.works." + s.get("message").getAsString()).getString() : s.get("message").getAsString();
        if (selectedForce.isEmpty() && s.has("active")) selectedForce = s.get("active").getAsString();
        if (selectedForce.isEmpty() && !forces().isEmpty()) selectedForce = forces().get(0).get("squad").getAsString();
        if (s.has("loaded")) loadPlan(s.getAsJsonObject("loaded"));
        cacheTokens();
        if (this.minecraft != null) rebuild();
    }

    /** Each unit's dots: the rows of its formation and density, rotated by its facing (blocks). */
    private void cacheTokens() {
        tokenDots.clear();
        tokenLocal.clear();
        for (JsonObject u : units()) {
            int count = Math.min(64, intOf(u, "count", 0));
            if (count <= 0) continue;
            FormationShape shape;
            try {
                shape = FormationShape.valueOf(strOf(u, "shape", "LINE"));
            } catch (IllegalArgumentException e) {
                shape = FormationShape.LINE;
            }
            FormationLayout layout = FormationLayout.parse(strOf(u, "layout", ""));
            List<double[]> local;
            try {
                local = new Formation(shape, Formation.DEFAULT_SPACING, layout).localOffsets(count);
            } catch (RuntimeException e) {
                local = List.of(new double[]{0, 0});
            }
            double yaw = Math.toRadians(u.has("yaw") ? u.get("yaw").getAsDouble() : 0);
            double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -fz, rz = fx;
            List<double[]> world = new ArrayList<>(local.size());
            for (double[] o : local) world.add(new double[]{rx * o[0] + fx * o[1], rz * o[0] + fz * o[1]});
            tokenDots.put(strOf(u, "path", ""), world);
            tokenLocal.put(strOf(u, "path", ""), local);
        }
    }

    private List<JsonObject> forces() {
        List<JsonObject> out = new ArrayList<>();
        if (state.has("forces")) for (JsonElement e : state.getAsJsonArray("forces")) out.add(e.getAsJsonObject());
        return out;
    }

    @Nullable
    private JsonObject force() {
        for (JsonObject f : forces()) if (f.get("squad").getAsString().equalsIgnoreCase(selectedForce)) return f;
        return null;
    }

    private List<JsonObject> units() {
        List<JsonObject> out = new ArrayList<>();
        JsonObject f = force();
        if (f != null && f.has("units")) for (JsonElement e : f.getAsJsonArray("units")) out.add(e.getAsJsonObject());
        return out;
    }

    @Nullable
    private JsonObject unit(String path) {
        for (JsonObject u : units()) if (strOf(u, "path", "").equalsIgnoreCase(path)) return u;
        return null;
    }

    private List<JsonObject> scenarioLib() {
        List<JsonObject> out = new ArrayList<>();
        if (state.has("scenarioLib")) for (JsonElement e : state.getAsJsonArray("scenarioLib")) out.add(e.getAsJsonObject());
        return out;
    }

    private static void send(String action, JsonObject args) {
        PacketDistributor.sendToServer(new PlannerActionC2SPayload(action, args.toString()));
    }

    private JsonObject forceArgs() {
        JsonObject o = new JsonObject();
        o.addProperty("force", selectedForce);
        return o;
    }

    private static String strOf(JsonObject o, String key, String fallback) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : fallback;
    }

    private static int intOf(JsonObject o, String key, int fallback) {
        try {
            return o.has(key) ? o.get(key).getAsInt() : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    // ==== Layout ====

    private int left() {
        return 8;
    }

    private int mapSize() {
        if (bigTable) return Math.max(96, Math.min(this.width - 16, this.height - 64));
        return Math.max(96, Math.min(this.width - 2 * 166 - 16, this.height - 64));
    }

    private int mapX() {
        if (bigTable) return (this.width - mapSize()) / 2;
        return 170 + (this.width - 2 * 170 - mapSize()) / 2;
    }

    private int mapY() {
        return 24;
    }

    private int right() {
        return this.width - 164;
    }

    @Override
    protected void init() {
        if (texture == null) {
            image = new NativeImage(MAP_PX, MAP_PX, false);
            image.fillRect(0, 0, MAP_PX, MAP_PX, 0xFF202020);
            texture = new DynamicTexture(image);
            Minecraft.getInstance().getTextureManager().register(MAP_ID, texture);
        }
        rebuild();
    }

    private void rebuild() {
        if (nameBox != null) nameDraft = nameBox.getValue();
        this.clearWidgets();
        buildMapButtons();
        addRenderableWidget(Button.builder(Component.translatable(easy ? "gui.rallyguard.planner.advanced" : "gui.rallyguard.planner.easy"), b -> {
            easy = !easy;
            rebuild();
        }).bounds(right() + 76, 4, 80, 14).build());
        if (easy) addRenderableWidget(Button.builder(Component.translatable(works ? "gui.rallyguard.planner.plans" : "gui.rallyguard.planner.works"), b -> {
            works = !works;
            rebuild();
        }).bounds(right(), 4, 72, 14).build());
        if (bigTable) return; // F586: big table - no side panels (the plan being edited is kept as is)
        if (easy) {
            if (works) buildWorks();
            else buildEasy();
            return;
        }
        int y = 24;
        // Forces
        for (JsonObject f : forces()) {
            String squad = f.get("squad").getAsString();
            boolean sel = squad.equalsIgnoreCase(selectedForce);
            addRenderableWidget(Button.builder(Component.literal((sel ? "▶ " : "") + squad + " (" + f.getAsJsonArray("units").size() + ")"), b -> {
                selectedForce = squad;
                selectedUnit = "";
                send("select", forceArgs());
                cacheTokens();
                rebuild();
            }).bounds(left(), y, 154, 14).build());
            y += 16;
            if (y > 80) break;
        }
        JsonObject f = force();
        if (f != null) {
            String doctrine = f.get("doctrine").getAsString();
            addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.style.doctrine",
                    Component.translatable("gui.rallyguard.doctrine." + doctrine.toLowerCase(Locale.ROOT))), b -> {
                JsonObject a = forceArgs();
                a.addProperty("doctrine", next(DOCTRINES, doctrine));
                send("doctrine", a);
            }).bounds(left(), y + 2, 154, 14).build());
            y += 18;
            for (int i = 0; i < OPS.length; i++) {
                String op = OPS[i];
                addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.op." + op.toLowerCase(Locale.ROOT)), b -> {
                    JsonObject a = forceArgs();
                    a.addProperty("op", op);
                    if (!Double.isNaN(ax)) {
                        a.addProperty("x", ax);
                        a.addProperty("z", az);
                        if (!Double.isNaN(bx)) a.addProperty("yaw", yaw(ax, az, bx, bz));
                    }
                    send("op", a);
                }).bounds(left() + (i % 2) * 78, y + (i / 2) * 16, 76, 14).build());
            }
            y += 50;
            // Tabs
            Tab[] tabs = Tab.values();
            for (int i = 0; i < tabs.length; i++) {
                Tab t = tabs[i];
                addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.tab." + t.name().toLowerCase(Locale.ROOT))
                        .withStyle(t == tab ? net.minecraft.ChatFormatting.UNDERLINE : net.minecraft.ChatFormatting.RESET), b -> {
                    tab = t;
                    rebuild();
                }).bounds(left() + i * 52, y, 50, 14).build());
            }
            y += 18;
            switch (tab) {
                case UNITS -> buildUnitsTab(y);
                case SCENARIOS -> buildScenariosTab(y);
                case FILL -> buildFillTab(y);
            }
        }
        buildPlanPanel();
    }

    private int easyBottom() {
        return 38 + EASY.length * (CARD_H + 3) + 4;
    }

    /** Whether the plan chosen needs a point that isn't there yet. */
    private boolean needsPoint() {
        return !EASY[easyPlan].equals("RETREAT") && Double.isNaN(ax);
    }

    private void buildWorks() {
        var all = net.hfstack.rallyguard.campaign.Drafts.values();
        for (int i = 0; i < all.length; i++) {
            int k = i;
            addRenderableWidget(Button.builder(Component.literal(k == draft ? "▶ " : "").append(Component.translatable("gui.rallyguard.works." + all[i].name().toLowerCase(Locale.ROOT))), b -> {
                draft = k;
                rebuild();
            }).tooltip(Tooltip.create(Component.translatable("gui.rallyguard.works." + all[i].name().toLowerCase(Locale.ROOT) + ".tip"))).bounds(right() + i % 2 * 79, 36 + i / 2 * 15, 77, 14).build());
        }
        int y = 36 + (all.length + 1) / 2 * 15 + 4;
        boolean wall = all[draft] == net.hfstack.rallyguard.campaign.Drafts.MURALLA;
        if (wall) {
            addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.works.high", high), b -> {
                high = high >= 10 ? 4 : high + 2;
                rebuild();
            }).bounds(right(), y, 77, 14).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.works.doors", doors), b -> {
                doors = doors % 4 + 1;
                rebuild();
            }).bounds(right() + 79, y, 77, 14).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.works.clear"), b -> {
                trace.clear();
                rebuild();
            }).bounds(right(), y + 16, 156, 14).build());
        } else addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.works.turn"), b -> {
            turned = (turned + 1) % 4;
            rebuild();
        }).bounds(right(), y, 156, 14).build());
        Button go = Button.builder(Component.translatable("gui.rallyguard.works.go"), b -> {
            JsonObject a = new JsonObject();
            a.addProperty("work", all[draft].name());
            if (wall) {
                JsonArray l = new JsonArray();
                for (double[] q : trace) {
                    l.add(q[0]);
                    l.add(q[1]);
                }
                a.add("points", l);
                a.addProperty("high", high);
                a.addProperty("gates", doors);
            } else {
                a.addProperty("x", ax);
                a.addProperty("z", az);
                a.addProperty("face", turned);
            }
            send("work", a);
        }).bounds(right(), Math.min(y + 34, this.height - 24), 156, 18).build();
        go.active = wall ? trace.size() >= 3 : !Double.isNaN(ax);
        addRenderableWidget(go);
    }

    private void drawWorks(GuiGraphics g) {
        var d = net.hfstack.rallyguard.campaign.Drafts.values()[draft];
        boolean wall = d == net.hfstack.rallyguard.campaign.Drafts.MURALLA;
        g.drawString(this.font, Component.translatable("gui.rallyguard.works.title"), left(), 25, INK, false);
        int y = 40;
        for (var l : this.font.split(Component.translatable("gui.rallyguard.works." + d.name().toLowerCase(Locale.ROOT) + ".tip"), 152)) {
            g.drawString(this.font, l, left(), y, INK_SOFT, false);
            y += 10;
        }
        y += 6;
        for (var l : this.font.split(Component.translatable(wall ? "gui.rallyguard.works.how_wall" : "gui.rallyguard.works.how"), 152)) {
            g.drawString(this.font, l, left(), y, INK, false);
            y += 10;
        }
        y += 6;
        if (!message.isEmpty()) for (var l : this.font.split(Component.literal(message), 152)) {
            g.drawString(this.font, l, left(), y, 0x8A1F1A, false);
            y += 10;
        }
        int c = 0xFF1F4E96; // the blue of a plan; red is for the enemy
        if (wall) {
            for (int i = 0; i < trace.size(); i++) {
                double[] a = trace.get(i), b = trace.get((i + 1) % trace.size());
                line(g, toScreenX(a[0]), toScreenZ(a[1]), toScreenX(b[0]), toScreenZ(b[1]), c);
                g.fill((int) toScreenX(a[0]) - 2, (int) toScreenZ(a[1]) - 2, (int) toScreenX(a[0]) + 2, (int) toScreenZ(a[1]) + 2, 0xFFFFE27A);
            }
            return;
        }
        if (Double.isNaN(ax)) return;
        boolean side = turned % 2 == 1;
        double rx = side ? d.rz : d.rx, rz = side ? d.rx : d.rz;
        g.fill(Math.max(mapX(), toScreenX(ax - rx)), Math.max(mapY(), toScreenZ(az - rz)), Math.min(mapX() + mapSize(), toScreenX(ax + rx)), Math.min(mapY() + mapSize(), toScreenZ(az + rz)), 0x403A7BD5);
        double[][] q = {{ax - rx, az - rz}, {ax + rx, az - rz}, {ax + rx, az + rz}, {ax - rx, az + rz}};
        for (int i = 0; i < 4; i++) line(g, toScreenX(q[i][0]), toScreenZ(q[i][1]), toScreenX(q[(i + 1) % 4][0]), toScreenZ(q[(i + 1) % 4][1]), c);
        int[][] way = {{0, 1}, {-1, 0}, {0, -1}, {1, 0}}; // south, west, north, east: where the door looks
        arrow(g, ax, az, ax + way[turned][0] * (rx + 4), az + way[turned][1] * (rz + 4), 0xFFE0A82A);
    }

    private void buildEasy() {
        int y = 36;
        for (JsonObject f : forces()) {
            String squad = f.get("squad").getAsString();
            addRenderableWidget(Button.builder(Component.literal((squad.equalsIgnoreCase(selectedForce) ? "▶ " : "") + unitName(squad)), b -> {
                selectedForce = squad;
                selectedUnit = "";
                send("select", forceArgs());
                cacheTokens();
                rebuild();
            }).bounds(left(), y, 154, 14).build());
            y += 16;
            if (y > 90) break;
        }
        addRenderableWidget(Button.builder(Component.translatable(forces().isEmpty() ? "gui.rallyguard.planner.organize" : "gui.rallyguard.planner.reorganize"), b -> {
            selectedForce = "";
            send("organize", new JsonObject());
        }).tooltip(Tooltip.create(Component.translatable("gui.rallyguard.planner.organize_tip"))).bounds(left(), y + 2, 154, forces().isEmpty() ? 22 : 14).build());
        y = Math.min(easyBottom(), this.height - 44);
        Button go = Button.builder(Component.translatable("gui.rallyguard.planner.go"), b -> {
            JsonObject a = forceArgs();
            a.addProperty("plan", EASY[easyPlan]);
            if (!Double.isNaN(ax)) {
                a.addProperty("x", ax);
                a.addProperty("z", az);
            }
            send("easy", a);
        }).bounds(right(), y, 156, 18).build();
        go.active = force() != null && !needsPoint();
        addRenderableWidget(go);
        addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.stop"), b -> {
            JsonObject a = forceArgs();
            a.addProperty("op", "STOP");
            send("cancel", forceArgs());
            send("op", a);
        }).bounds(right(), y + 20, 156, 14).build());
    }

    /** What the easy panels say, and the chosen plan drawn over the map. */
    private void drawEasy(GuiGraphics g, @Nullable JsonObject f) {
        if (works) {
            drawWorks(g);
            return;
        }
        if (state.has("lesson")) {
            Component l = Component.Serializer.fromJson(state.get("lesson").getAsString(), Minecraft.getInstance().level.registryAccess());
            if (l != null) {
                int ly = this.height - 34;
                for (var row : this.font.split(l, 152)) {
                    g.drawString(this.font, row, left(), ly, 0x2A5A2A, false);
                    ly += 10;
                }
            }
        }
        g.drawString(this.font, Component.translatable("gui.rallyguard.planner.my_army"), left(), 25, INK, false);
        g.drawString(this.font, Component.translatable("gui.rallyguard.planner.pick"), right(), 25, INK, false);
        for (int i = 0; i < EASY.length; i++) {
            int y = 38 + i * (CARD_H + 3);
            boolean on = i == easyPlan, over = mouseNowX >= right() && mouseNowX < right() + 156 && mouseNowY >= y && mouseNowY < y + CARD_H;
            g.fill(right(), y, right() + 156, y + CARD_H, on ? 0xFF8A1F1A : over ? 0xFFD8C08A : 0xFFDCC796);
            g.renderOutline(right(), y, 156, CARD_H, on ? 0xFF4A0E0B : PARCHMENT_DARK);
            String key = "gui.rallyguard.planner.easy." + EASY[i].toLowerCase(Locale.ROOT);
            g.drawString(this.font, Component.translatable(key), right() + 30, y + 4, on ? 0xFFF3D0 : INK, false);
            g.drawString(this.font, fit(Component.translatable(key + ".sub").getString(), 122), right() + 30, y + 15, on ? 0xE8C8A0 : INK_SOFT, false);
            glyph(g, EASY[i], right() + 4, y + 3, on ? 0xFFFFE9B0 : 0xFF5A3A1E);
        }
        if (f == null) {
            int y = 80;
            for (var l : this.font.split(Component.translatable("gui.rallyguard.planner.no_army"), 152)) {
                g.drawString(this.font, l, left(), y, INK_SOFT, false);
                y += 10;
            }
        } else {
            int y = 36 + 16 * Math.min(4, forces().size()) + 24;
            for (JsonObject u : units()) {
                if (y > this.height - 30) break;
                String arch = strOf(u, "arch", "");
                g.fill(left(), y, left() + 4, y + 20, arch.isEmpty() ? 0xFF808080 : GuardCommandScreen.archetypeColor(arch));
                g.drawString(this.font, fit(unitName(strOf(u, "path", "")), 100) + "  x" + intOf(u, "count", 0), left() + 8, y + 1, INK, false);
                int health = intOf(u, "health", 100);
                g.fill(left() + 8, y + 12, left() + 108, y + 15, 0xFF8A7A5A);
                g.fill(left() + 8, y + 12, left() + 8 + Math.min(100, Math.max(0, health)), y + 15, 0xFFB03030);
                y += 24;
            }
        }
        // the three steps, the next one lit
        int step = f == null ? 0 : needsPoint() ? 1 : 2, x = mapX() + 78;
        for (int i = 0; i < 3; i++) {
            Component c = Component.translatable("gui.rallyguard.planner.step" + i);
            g.drawString(this.font, c, x, mapY() + mapSize() + 7, i == step ? 0xFFFFE27A : i < step ? 0xFF9BD07A : 0xFFB8A888, true);
            x += this.font.width(c) + 7;
        }
        preview(g);
    }

    /** The units the button makes have a proper name in each language; any other keeps its own. */
    private String unitName(String path) {
        String own = shortPath(path);
        return Component.translatableWithFallback("gui.rallyguard.planner.unit." + own.toLowerCase(Locale.ROOT), own).getString();
    }

    /** A little drawing of what each plan does. */
    private void glyph(GuiGraphics g, String plan, int x, int y, int c) {
        int red = 0xFFD0382C;
        g.fill(x + 8, y + 1, x + 14, y + 4, plan.equals("RETREAT") ? c : red); // them, at the top
        switch (plan) {
            case "DEFEND" -> {
                g.fill(x + 1, y + 14, x + 21, y + 17, c);
                for (int i = 0; i < 3; i++) g.fill(x + 10, y + 6 + i * 2, x + 12, y + 7 + i * 2, red);
            }
            case "ADVANCE" -> {
                g.fill(x + 3, y + 17, x + 9, y + 20, c);
                g.fill(x + 13, y + 13, x + 19, y + 16, c);
                g.fill(x + 10, y + 7, x + 12, y + 12, c);
                g.fill(x + 9, y + 8, x + 13, y + 9, c);
            }
            case "FLANK" -> {
                g.fill(x + 6, y + 15, x + 16, y + 18, c);
                g.fill(x + 19, y + 4, x + 21, y + 17, c);
                g.fill(x + 16, y + 2, x + 21, y + 4, c);
            }
            case "BAIT" -> {
                g.fill(x + 1, y + 17, x + 21, y + 20, c);
                g.fill(x + 6, y + 6, x + 8, y + 15, c);
                g.fill(x + 14, y + 6, x + 16, y + 15, c);
                g.fill(x + 13, y + 13, x + 17, y + 14, c);
            }
            case "RING" -> {
                g.fill(x + 8, y + 1, x + 14, y + 4, c);
                g.fill(x + 8, y + 17, x + 14, y + 20, c);
                g.fill(x + 1, y + 8, x + 4, y + 14, c);
                g.fill(x + 18, y + 8, x + 21, y + 14, c);
                g.fill(x + 9, y + 9, x + 13, y + 13, red);
            }
            default -> {
                for (int i = 0; i < 4; i++) g.fill(x + 10, y + 5 + i * 3, x + 12, y + 7 + i * 3, c);
                g.fill(x + 6, y + 17, x + 16, y + 20, 0xFFE0A82A);
            }
        }
    }

    private void preview(GuiGraphics g) {
        double sx = 0, sz = 0;
        int n = 0;
        for (JsonObject u : units()) if (u.has("x")) {
            int c = Math.max(1, intOf(u, "count", 1));
            sx += u.get("x").getAsDouble() * c;
            sz += u.get("z").getAsDouble() * c;
            n += c;
        }
        if (n == 0) return;
        sx /= n;
        sz /= n;
        String plan = EASY[easyPlan];
        int c = 0xFFB02018;
        if (plan.equals("RETREAT")) {
            if (state.has("hqs") && !state.getAsJsonArray("hqs").isEmpty()) {
                JsonObject h = state.getAsJsonArray("hqs").get(0).getAsJsonObject();
                arrow(g, sx, sz, h.get("x").getAsDouble(), h.get("z").getAsDouble(), 0xFFE0A82A);
            }
            return;
        }
        if (Double.isNaN(ax)) return;
        double dx = ax - sx, dz = az - sz, len = Math.max(0.01, Math.sqrt(dx * dx + dz * dz)), ux = dx / len, uz = dz / len;
        switch (plan) {
            case "DEFEND" -> {
                line(g, toScreenX(ax - uz * 10), toScreenZ(az + ux * 10), toScreenX(ax + uz * 10), toScreenZ(az - ux * 10), c);
                arrow(g, sx, sz, ax, az, 0xFF5A3A1E);
            }
            case "ADVANCE" -> arrow(g, sx, sz, ax, az, c);
            case "FLANK" -> {
                arrow(g, sx, sz, ax, az, 0xFF5A3A1E);
                double mx = sx + dx * 0.6 - uz * 16, mz = sz + dz * 0.6 + ux * 16;
                line(g, toScreenX(sx), toScreenZ(sz), toScreenX(mx), toScreenZ(mz), c);
                arrow(g, mx, mz, ax, az, c);
            }
            case "BAIT" -> {
                arrow(g, sx, sz, ax, az, 0xFF5A3A1E);
                dashed(g, toScreenX(ax - uz * 4), toScreenZ(az + ux * 4), toScreenX(sx - uz * 4), toScreenZ(sz + ux * 4), c);
                line(g, toScreenX(sx - uz * 10), toScreenZ(sz + ux * 10), toScreenX(sx + uz * 10), toScreenZ(sz - ux * 10), c);
            }
            default -> {
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI * i / 2.0 + Math.atan2(-dz, -dx);
                    arrow(g, ax + Math.cos(a) * 15, az + Math.sin(a) * 15, ax + Math.cos(a) * 4, az + Math.sin(a) * 4, c);
                }
            }
        }
    }

    private void arrow(GuiGraphics g, double x1, double z1, double x2, double z2, int color) {
        line(g, toScreenX(x1), toScreenZ(z1), toScreenX(x2), toScreenZ(z2), color);
        line(g, toScreenX(x1) + 1, toScreenZ(z1), toScreenX(x2) + 1, toScreenZ(z2), color);
        arrowHead(g, toScreenX(x1), toScreenZ(z1), toScreenX(x2), toScreenZ(z2), color);
    }

    /** Under the map: zoom +/-, recentre on the player (⌖), big table on/off (▢). */
    private void buildMapButtons() {
        int y = mapY() + mapSize() + 4;
        addRenderableWidget(Button.builder(Component.literal("+"), b -> zoom(-1)).bounds(mapX(), y, 16, 14).build());
        addRenderableWidget(Button.builder(Component.literal("-"), b -> zoom(1)).bounds(mapX() + 18, y, 16, 14).build());
        addRenderableWidget(Button.builder(Component.literal("⌖"), b -> recentre())
                .tooltip(Tooltip.create(Component.translatable("gui.rallyguard.planner.recentre")))
                .bounds(mapX() + 36, y, 16, 14).build());
        addRenderableWidget(Button.builder(Component.literal("▢"), b -> {
                    bigTable = !bigTable;
                    setFocused(null); // a stale name box must not swallow the arrow keys
                    rebuild();
                })
                .tooltip(Tooltip.create(Component.translatable(bigTable ? "gui.rallyguard.planner.small_table"
                        : "gui.rallyguard.planner.big_table")))
                .bounds(mapX() + 54, y, 16, 14).build());
    }

    private void recentre() {
        moveTable(playerX - centreX, playerZ - centreZ);
    }

    /** Shifts the table's centre by (dx, dz) blocks; the map repaints from the top at the usual per-frame cost. */
    private void moveTable(double dx, double dz) {
        if (dx == 0 && dz == 0) return;
        centreX += dx;
        centreZ += dz;
        cursor = 0;
    }

    /** Units tab: one row per unit (click cycles its declared role); the selected unit's card is drawn below. */
    private void buildUnitsTab(int y0) {
        int y = y0;
        for (JsonObject u : units()) {
            if (y > this.height - 96) break;
            String path = strOf(u, "path", "");
            String declared = strOf(u, "declared", "");
            String label = shortPath(path) + " · " + strOf(u, "role", "").toLowerCase(Locale.ROOT);
            addRenderableWidget(Button.builder(Component.literal((path.equalsIgnoreCase(selectedUnit) ? "● " : "") + label), b -> {
                if (!path.equalsIgnoreCase(selectedUnit)) {
                    selectedUnit = path; // first click selects (card), the next cycles the role
                    rebuild();
                    return;
                }
                JsonObject a = forceArgs();
                a.addProperty("unit", path);
                a.addProperty("role", next(ROLES, declared));
                send("role", a);
            }).bounds(left() + 18, y, 136, 13).build());
            y += 14;
        }
    }

    /** Scenarios tab: each response on/off and its priority (the edit is saved with the plan). */
    private void buildScenariosTab(int y0) {
        int y = y0;
        for (JsonObject def : scenarioLib()) {
            if (y > this.height - 30) break;
            String kind = strOf(def, "kind", "");
            JsonObject edit = scenarioEdits.get(kind);
            boolean active = edit != null && edit.has("active") ? edit.get("active").getAsBoolean() : def.get("active").getAsBoolean();
            int priority = edit != null && edit.has("priority") ? edit.get("priority").getAsInt() : def.get("priority").getAsInt();
            Component name = Component.translatable("gui.rallyguard.scenario." + kind.toLowerCase(Locale.ROOT));
            addRenderableWidget(Button.builder(Component.literal((active ? "✓ " : "✗ ") + fit(name.getString(), 92) + " " + priority), b -> {
                scenarioEdit(kind).addProperty("active", !active);
                rebuild();
            }).bounds(left(), y, 122, 13).build());
            addRenderableWidget(Button.builder(Component.literal("-"), b -> {
                scenarioEdit(kind).addProperty("priority", Math.max(0, priority - 5));
                rebuild();
            }).bounds(left() + 124, y, 14, 13).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> {
                scenarioEdit(kind).addProperty("priority", Math.min(100, priority + 5));
                rebuild();
            }).bounds(left() + 140, y, 14, 13).build());
            y += 14;
        }
    }

    private JsonObject scenarioEdit(String kind) {
        return scenarioEdits.computeIfAbsent(kind, k -> {
            JsonObject o = new JsonObject();
            o.addProperty("kind", k);
            return o;
        });
    }

    /** Importance / Fill tab: per unit, its importance (auto = by role) and its first substitute. */
    private void buildFillTab(int y0) {
        int y = y0;
        List<JsonObject> us = units();
        for (JsonObject u : us) {
            if (y > this.height - 30) break;
            String path = strOf(u, "path", "");
            int imp = importance.getOrDefault(path, -1);
            String sub = fillSub.getOrDefault(path, "");
            addRenderableWidget(Button.builder(Component.literal(fit(shortPath(path), 34) + " " + (imp < 0
                    ? Component.translatable("gui.rallyguard.planner.auto").getString() : String.valueOf(imp))), b -> {
                int i = 0;
                while (i < IMPORTANCE.length && IMPORTANCE[i] != imp) i++;
                int nextImp = IMPORTANCE[(i + 1) % IMPORTANCE.length];
                if (nextImp < 0) importance.remove(path);
                else importance.put(path, nextImp);
                rebuild();
            }).bounds(left(), y, 70, 13).build());
            Component subLabel = sub.isEmpty() ? Component.translatable("gui.rallyguard.planner.fill_none")
                    : Component.literal("→ " + shortPath(sub));
            addRenderableWidget(Button.builder(subLabel, b -> {
                List<String> options = new ArrayList<>();
                options.add("");
                for (JsonObject o : us) if (!strOf(o, "path", "").equalsIgnoreCase(path)) options.add(strOf(o, "path", ""));
                int i = options.indexOf(sub);
                String nextSub = options.get((i + 1) % options.size());
                if (nextSub.isEmpty()) fillSub.remove(path);
                else fillSub.put(path, nextSub);
                rebuild();
            }).bounds(left() + 72, y, 82, 13).build());
            y += 14;
        }
    }

    /** Right panel: phases (timeline), links, signals, retreat, execute / save / load. */
    private void buildPlanPanel() {
        int x = right();
        int y = 24;
        nameBox = new EditBox(this.font, x, y, 156, 14, Component.literal("name"));
        nameBox.setMaxLength(40);
        nameBox.setValue(nameDraft);
        addRenderableWidget(nameBox);
        y += 17;
        addRenderableWidget(cycle(x, y, 156, "gui.rallyguard.planner.objective", OBJECTIVES[objective], b -> {
            objective = (objective + 1) % OBJECTIVES.length;
            rebuild();
        }));
        y += 16;
        if (OBJECTIVES[objective].equals("INSTRUCTION")) {
            addRenderableWidget(cycle(x, y, 156, "gui.rallyguard.planner.instruction", INSTRUCTIONS[instruction], b -> {
                instruction = (instruction + 1) % INSTRUCTIONS.length;
                rebuild();
            }));
            y += 16;
        }
        addRenderableWidget(cycle(x, y, 100, "gui.rallyguard.planner.trigger", TRIGGERS[trigger], b -> {
            trigger = (trigger + 1) % TRIGGERS.length;
            rebuild();
        }));
        addRenderableWidget(Button.builder(Component.literal("-"), b -> {
            value = Math.max(0, value - step(TRIGGERS[trigger]));
            rebuild();
        }).bounds(x + 102, y, 14, 14).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            value += step(TRIGGERS[trigger]);
            rebuild();
        }).bounds(x + 142, y, 14, 14).build());
        y += 16;
        addRenderableWidget(cycle(x, y, 156, "gui.rallyguard.planner.tempo", TEMPOS[tempo], b -> {
            tempo = (tempo + 1) % TEMPOS.length;
            rebuild();
        }));
        y += 16;
        addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.add_phase"), b -> {
            if (phases.size() >= 8) return;
            JsonObject p = new JsonObject();
            p.addProperty("objective", OBJECTIVES[objective]);
            p.addProperty("x", Double.isNaN(ax) ? centreX : ax);
            p.addProperty("z", Double.isNaN(ax) ? centreZ : az);
            p.addProperty("x2", Double.isNaN(bx) ? centreX : bx);
            p.addProperty("z2", Double.isNaN(bx) ? centreZ : bz);
            p.addProperty("radius", 16);
            p.addProperty("yaw", Double.isNaN(ax) || Double.isNaN(bx) ? 0 : yaw(ax, az, bx, bz));
            p.addProperty("trigger", TRIGGERS[trigger]);
            p.addProperty("value", TRIGGERS[trigger].equals("CASUALTIES") ? Math.min(1, value / 100.0) : value);
            if (!TEMPOS[tempo].equals("NORMAL")) p.addProperty("tempo", TEMPOS[tempo]);
            if (OBJECTIVES[objective].equals("INSTRUCTION")) p.addProperty("instruction", INSTRUCTIONS[instruction]);
            phases.add(p);
            rebuild();
        }).bounds(x, y, 156, 14).build());
        y += 16;
        for (int i = 0; i < phases.size(); i++) {
            int idx = i;
            addRenderableWidget(Button.builder(Component.literal("x"), b -> {
                phases.remove(idx);
                rebuild();
            }).bounds(x + 146, y + i * 11, 10, 10).build());
        }
        y += Math.max(1, phases.size()) * 11 + 4;
        List<JsonObject> us = units();
        addRenderableWidget(cycle(x, y, 156, "gui.rallyguard.planner.link", LINKS[linkType], b -> {
            linkType = (linkType + 1) % LINKS.length;
            rebuild();
        }));
        y += 16;
        String from = us.isEmpty() ? "-" : shortPath(strOf(us.get(linkFrom % us.size()), "path", "-"));
        String to = us.isEmpty() ? "-" : shortPath(strOf(us.get(linkTo % us.size()), "path", "-"));
        addRenderableWidget(Button.builder(Component.literal(fit(from, 60) + " →"), b -> {
            linkFrom++;
            rebuild();
        }).bounds(x, y, 77, 14).build());
        addRenderableWidget(Button.builder(Component.literal("→ " + fit(to, 60)), b -> {
            linkTo++;
            rebuild();
        }).bounds(x + 79, y, 77, 14).build());
        y += 16;
        addRenderableWidget(cycle(x, y, 100, "gui.rallyguard.planner.trigger", TRIGGERS[linkTrigger], b -> {
            linkTrigger = (linkTrigger + 1) % TRIGGERS.length;
            rebuild();
        }));
        addRenderableWidget(Button.builder(Component.literal("-"), b -> {
            linkValue = Math.max(0, linkValue - linkStep());
            rebuild();
        }).bounds(x + 102, y, 14, 14).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            linkValue += linkStep();
            rebuild();
        }).bounds(x + 142, y, 14, 14).build());
        y += 16;
        addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.add_link"), b -> {
            if (us.isEmpty()) return;
            addLink(strOf(us.get(linkFrom % us.size()), "path", ""), strOf(us.get(linkTo % us.size()), "path", ""));
            rebuild();
        }).bounds(x, y, 156, 14).build());
        y += 16;
        for (int i = 0; i < links.size(); i++) {
            int idx = i;
            addRenderableWidget(Button.builder(Component.literal("x"), b -> {
                links.remove(idx);
                rebuild();
            }).bounds(x + 146, y + i * 11, 10, 10).build());
        }
        y += Math.max(1, links.size()) * 11 + 4;
        // Signals (only meaningful with a running plan; the server answers if none)
        for (int i = 1; i <= 3; i++) {
            int id = i;
            addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.signal", id), b -> {
                JsonObject a = forceArgs();
                a.addProperty("id", id);
                send("signal", a);
            }).bounds(x + (i - 1) * 53, y, 50, 14).build());
        }
        y += 16;
        addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.retreat_at",
                (int) (RETREAT_AT[retreatAt] * 100)), b -> {
            retreatAt = (retreatAt + 1) % RETREAT_AT.length;
            rebuild();
        }).bounds(x, y, 156, 14).build());
        y += 18;
        addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.execute"), b -> {
            JsonObject a = new JsonObject();
            a.add("plan", buildPlan());
            send("execute", a);
        }).bounds(x, y, 77, 14).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.cancel"), b -> send("cancel", forceArgs()))
                .bounds(x + 79, y, 77, 14).build());
        y += 16;
        addRenderableWidget(Button.builder(Component.translatable("gui.rallyguard.planner.save"), b -> {
            JsonObject a = new JsonObject();
            a.add("plan", buildPlan());
            send("save", a);
        }).bounds(x, y, 50, 14).build());
        List<String> saved = new ArrayList<>();
        if (state.has("plans")) for (JsonElement e : state.getAsJsonArray("plans")) saved.add(e.getAsString());
        String shown = saved.isEmpty() ? "-" : saved.get(loadIndex % saved.size());
        addRenderableWidget(Button.builder(Component.literal("⟲ " + fit(shown, 52)), b -> {
            if (saved.isEmpty()) return;
            JsonObject a = new JsonObject();
            a.addProperty("name", saved.get(loadIndex % saved.size()));
            send("load", a);
            loadIndex++;
        }).bounds(x + 52, y, 70, 14).build());
        addRenderableWidget(Button.builder(Component.literal("✕"), b -> {
            if (saved.isEmpty()) return;
            JsonObject a = new JsonObject();
            a.addProperty("name", saved.get(loadIndex % saved.size()));
            send("delete", a);
        }).bounds(x + 124, y, 32, 14).build());
    }

    private double linkStep() {
        return switch (TRIGGERS[linkTrigger]) {
            case "CASUALTIES" -> 0.05;
            case "SIGNAL" -> 1;
            default -> 5;
        };
    }

    /** A link of the selected type: {@code from} is the reference unit, {@code to} the one that acts. */
    private void addLink(String from, String to) {
        if (links.size() >= 16 || from.isEmpty() || to.isEmpty()) return;
        JsonObject l = new JsonObject();
        l.addProperty("type", LINKS[linkType]);
        l.addProperty("from", from);
        l.addProperty("to", to);
        l.addProperty("trigger", TRIGGERS[linkTrigger]);
        l.addProperty("value", linkValue);
        l.addProperty("x", Double.isNaN(ax) ? centreX : ax);
        l.addProperty("z", Double.isNaN(ax) ? centreZ : az);
        links.add(l);
    }

    private Button cycle(int x, int y, int w, String key, String value, Button.OnPress press) {
        return Button.builder(Component.translatable(key, Component.translatable("gui.rallyguard.planner.v." + value.toLowerCase(Locale.ROOT))),
                press).bounds(x, y, w, 14).build();
    }

    private static double step(String trigger) {
        return trigger.equals("SIGNAL") ? 1 : 5;
    }

    private static String next(String[] values, String current) {
        for (int i = 0; i < values.length; i++) if (values[i].equalsIgnoreCase(current)) return values[(i + 1) % values.length];
        return values[0];
    }

    private static String shortPath(String path) {
        int slash = path.indexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    private static float yaw(double fromX, double fromZ, double toX, double toZ) {
        double dx = toX - fromX, dz = toZ - fromZ;
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    /** Cuts {@code text} to {@code maxWidth} pixels with an ellipsis (no font helper assumed). */
    private String fit(String text, int maxWidth) {
        if (this.font == null || this.font.width(text) <= maxWidth) return text;
        String t = text;
        while (!t.isEmpty() && this.font.width(t + "…") > maxWidth) t = t.substring(0, t.length() - 1);
        return t + "…";
    }

    private JsonObject buildPlan() {
        JsonObject p = new JsonObject();
        p.addProperty("name", nameBox == null || nameBox.getValue().isBlank() ? "plan" : nameBox.getValue().trim());
        p.addProperty("force", selectedForce);
        JsonObject f = force();
        p.addProperty("doctrine", f == null ? "STANDARD" : f.get("doctrine").getAsString());
        p.addProperty("retreatAt", RETREAT_AT[retreatAt]);
        JsonObject roles = new JsonObject();
        for (JsonObject u : units()) {
            if (!strOf(u, "declared", "").isEmpty()) roles.addProperty(strOf(u, "path", ""), strOf(u, "declared", ""));
        }
        p.add("roles", roles);
        JsonArray ph = new JsonArray();
        phases.forEach(ph::add);
        p.add("phases", ph);
        JsonArray ln = new JsonArray();
        links.forEach(ln::add);
        p.add("links", ln);
        JsonObject imp = new JsonObject();
        importance.forEach(imp::addProperty);
        p.add("importance", imp);
        JsonObject fill = new JsonObject();
        for (Map.Entry<String, String> e : fillSub.entrySet()) {
            JsonArray chain = new JsonArray();
            chain.add(e.getValue());
            fill.add(e.getKey(), chain);
        }
        p.add("fill", fill);
        JsonArray scn = new JsonArray();
        scenarioEdits.values().forEach(scn::add);
        p.add("scenarios", scn);
        JsonArray ps = new JsonArray(); // F614
        for (Map.Entry<String, double[]> e : posts.entrySet()) {
            JsonObject q = new JsonObject();
            q.addProperty("path", e.getKey());
            q.addProperty("x", Math.round(e.getValue()[0] * 10) / 10.0);
            q.addProperty("z", Math.round(e.getValue()[1] * 10) / 10.0);
            q.addProperty("yaw", Math.round(e.getValue()[2] * 10) / 10.0);
            ps.add(q);
        }
        if (!ps.isEmpty()) p.add("posts", ps);
        return p;
    }

    private void loadPlan(JsonObject p) {
        nameDraft = p.has("name") ? p.get("name").getAsString() : "plan";
        if (p.has("force")) selectedForce = p.get("force").getAsString();
        phases.clear();
        links.clear();
        importance.clear();
        fillSub.clear();
        scenarioEdits.clear();
        posts.clear();
        if (p.has("posts")) { // F614 (an old plan has none)
            for (JsonElement e : p.getAsJsonArray("posts")) {
                JsonObject q = e.getAsJsonObject();
                if (posts.size() >= MAX_POSTS || !q.has("path")) continue;
                posts.put(q.get("path").getAsString(), new double[]{q.has("x") ? q.get("x").getAsDouble() : 0,
                        q.has("z") ? q.get("z").getAsDouble() : 0, q.has("yaw") ? q.get("yaw").getAsDouble() : 0});
            }
        }
        if (p.has("phases")) for (JsonElement e : p.getAsJsonArray("phases")) phases.add(e.getAsJsonObject());
        if (p.has("links")) for (JsonElement e : p.getAsJsonArray("links")) links.add(e.getAsJsonObject());
        if (p.has("importance")) {
            for (Map.Entry<String, JsonElement> e : p.getAsJsonObject("importance").entrySet()) importance.put(e.getKey(), e.getValue().getAsInt());
        }
        if (p.has("fill")) {
            for (Map.Entry<String, JsonElement> e : p.getAsJsonObject("fill").entrySet()) {
                JsonArray chain = e.getValue().getAsJsonArray();
                if (!chain.isEmpty()) fillSub.put(e.getKey(), chain.get(0).getAsString());
            }
        }
        if (p.has("scenarios")) {
            for (JsonElement e : p.getAsJsonArray("scenarios")) {
                JsonObject o = e.getAsJsonObject();
                JsonObject edit = new JsonObject();
                edit.addProperty("kind", strOf(o, "kind", ""));
                if (o.has("active")) edit.add("active", o.get("active"));
                if (o.has("priority")) edit.add("priority", o.get("priority"));
                scenarioEdits.put(strOf(o, "kind", ""), edit);
            }
        }
        double r = p.has("retreatAt") ? p.get("retreatAt").getAsDouble() : 0;
        for (int i = 0; i < RETREAT_AT.length; i++) if (Math.abs(RETREAT_AT[i] - r) < 0.01) retreatAt = i;
    }

    private void zoom(int dir) {
        int[] scales = {1, 2, 4, 8};
        int i = 0;
        while (i < scales.length && scales[i] != scale) i++;
        scale = scales[Math.max(0, Math.min(scales.length - 1, i + dir))];
        cursor = 0;
        image.fillRect(0, 0, MAP_PX, MAP_PX, 0xFF202020);
        texture.upload();
    }

    // ==== Map ====

    /** Builds the next batch of map columns from the client's loaded chunks (nothing once complete). */
    private void buildMap() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || cursor >= MAP_PX * MAP_PX) return;
        int end = Math.min(MAP_PX * MAP_PX, cursor + COLUMNS_PER_FRAME);
        double x0 = centreX - MAP_PX * scale / 2.0, z0 = centreZ - MAP_PX * scale / 2.0;
        for (; cursor < end; cursor++) {
            int px = cursor % MAP_PX, pz = cursor / MAP_PX;
            int wx = (int) Math.floor(x0 + px * scale), wz = (int) Math.floor(z0 + pz * scale);
            int abgr = 0xFF202020;
            if (level.getChunkSource().getChunk(wx >> 4, wz >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) != null) { // hasChunk says yes to anything on a client
                int h = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
                BlockPos pos = new BlockPos(wx, h - 1, wz);
                BlockState bs = level.getBlockState(pos);
                MapColor mc = bs.getMapColor(level, pos);
                int rgb = mc == MapColor.NONE ? 0x707070 : mc.col;
                int north = pz == 0 ? h : lastHeight[px];
                double shade = h > north ? 1.1 : h < north ? 0.82 : 1.0;
                // Parchment wash: a little of the table's colour over the terrain.
                int r = Math.min(255, (int) ((((rgb >> 16) & 0xFF) * shade) * 0.8 + 0xE6 * 0.2));
                int g = Math.min(255, (int) ((((rgb >> 8) & 0xFF) * shade) * 0.8 + 0xD3 * 0.2));
                int b = Math.min(255, (int) (((rgb & 0xFF) * shade) * 0.8 + 0xA3 * 0.2));
                abgr = 0xFF000000 | (b << 16) | (g << 8) | r;
                lastHeight[px] = h;
            }
            image.setPixelRGBA(px, pz, abgr);
        }
        texture.upload();
    }

    private double pxPerBlock() {
        return mapSize() / (double) (MAP_PX * scale);
    }

    private int toScreenX(double wx) {
        return mapX() + (int) ((wx - (centreX - MAP_PX * scale / 2.0)) * pxPerBlock());
    }

    private int toScreenZ(double wz) {
        return mapY() + (int) ((wz - (centreZ - MAP_PX * scale / 2.0)) * pxPerBlock());
    }

    private double toWorldX(double sx) {
        return centreX - MAP_PX * scale / 2.0 + (sx - mapX()) / pxPerBlock();
    }

    private double toWorldZ(double sy) {
        return centreZ - MAP_PX * scale / 2.0 + (sy - mapY()) / pxPerBlock();
    }

    /** The unit whose token is under the mouse (within 7 px of its centre), or null. */
    @Nullable
    private String tokenAt(double mx, double my) {
        String best = null;
        double bestD = 49;
        for (JsonObject u : units()) {
            if (!u.has("x")) continue;
            double dx = toScreenX(u.get("x").getAsDouble()) - mx, dz = toScreenZ(u.get("z").getAsDouble()) - my;
            double d = dx * dx + dz * dz;
            if (d < bestD) {
                bestD = d;
                best = strOf(u, "path", "");
            }
        }
        return best;
    }

    private boolean overMap(double mx, double my) {
        return mx >= mapX() && mx < mapX() + mapSize() && my >= mapY() && my < mapY() + mapSize();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (easy && works && overMap(mx, my) && button <= 1 && net.hfstack.rallyguard.campaign.Drafts.values()[draft] == net.hfstack.rallyguard.campaign.Drafts.MURALLA) {
            if (button == 0 && trace.size() < 16) trace.add(new double[]{toWorldX(mx), toWorldZ(my)});
            else if (button == 1 && !trace.isEmpty()) trace.removeLast();
            rebuild();
            return true;
        }
        if (easy && !works && !bigTable) for (int i = 0; i < EASY.length; i++) {
            int y = 38 + i * (CARD_H + 3);
            if (mx < right() || mx >= right() + 156 || my < y || my >= y + CARD_H) continue;
            easyPlan = i;
            Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
            rebuild();
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE && overMap(mx, my)) {
            panning = true; // F586: middle-drag moves the table
            return true;
        }
        if (overMap(mx, my) && hasShiftDown()) { // F614: Shift = painting where the selected unit forms
            if (button == 0 && unit(selectedUnit) != null) {
                paintX = toWorldX(mx);
                paintZ = toWorldZ(my);
                return true;
            }
            if (button == 1) {
                String painted = postAt(mx, my);
                if (painted != null) {
                    posts.remove(painted);
                    message = Component.translatable("gui.rallyguard.planner.post_cleared", shortPath(painted)).getString();
                    rebuild();
                    return true;
                }
            }
        }
        if (overMap(mx, my)) {
            String token = button == 0 ? tokenAt(mx, my) : null;
            if (token != null) {
                dragFrom = token;
                dragStartX = mx;
                dragStartY = my;
                return true;
            }
            if (button == 0) {
                ax = toWorldX(mx);
                az = toWorldZ(my);
                if (easy) rebuild();
            } else if (button == 1) {
                bx = toWorldX(mx);
                bz = toWorldZ(my);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dragX, double dragY) {
        if (panning && button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            double ppb = pxPerBlock();
            moveTable(-dragX / ppb, -dragY / ppb); // the ground follows the mouse
            return true;
        }
        if (!Double.isNaN(paintX) && button == 0) return true; // F614: the stroke is drawn from the mouse position
        return super.mouseDragged(mx, my, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (overMap(mx, my) && scrollY != 0) {
            zoom(scrollY > 0 ? -1 : 1); // wheel up = closer (same scales as +/-)
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // F586: arrows move the table 8 blocks x scale, unless a text box is being typed in.
        if (!(getFocused() instanceof EditBox)) {
            double step = 8.0 * scale;
            switch (keyCode) {
                case GLFW.GLFW_KEY_LEFT -> { moveTable(-step, 0); return true; }
                case GLFW.GLFW_KEY_RIGHT -> { moveTable(step, 0); return true; }
                case GLFW.GLFW_KEY_UP -> { moveTable(0, -step); return true; }
                case GLFW.GLFW_KEY_DOWN -> { moveTable(0, step); return true; }
                default -> { }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE && panning) {
            panning = false;
            return true;
        }
        if (!Double.isNaN(paintX) && button == 0) { // F614: the stroke ends - store the selected unit's post
            double x0 = paintX, z0 = paintZ;
            paintX = Double.NaN;
            JsonObject u = unit(selectedUnit);
            if (u == null) return true;
            String path = strOf(u, "path", selectedUnit);
            double[] post = stroke(path, x0, z0, toWorldX(mx), toWorldZ(my));
            if (!posts.containsKey(path) && posts.size() >= MAX_POSTS) {
                message = Component.translatable("gui.rallyguard.planner.post_full", MAX_POSTS).getString();
            } else {
                posts.put(path, post);
                message = Component.translatable("gui.rallyguard.planner.post_set", shortPath(path)).getString();
            }
            rebuild();
            return true;
        }
        if (dragFrom != null && button == 0) {
            String dragged = dragFrom;
            dragFrom = null;
            boolean moved = Math.abs(mx - dragStartX) + Math.abs(my - dragStartY) > 4;
            if (!moved) {
                selectedUnit = dragged; // a click on a token (its medallion) opens its card
                tab = Tab.UNITS;
                rebuild();
                return true;
            }
            if (!overMap(mx, my)) return true;
            String target = tokenAt(mx, my);
            if (target != null && !target.equalsIgnoreCase(dragged)) {
                addLink(target, dragged); // dropped on a unit: "from" = that unit, the dragged one acts
                message = Component.translatable("gui.rallyguard.planner.link_made",
                        Component.translatable("gui.rallyguard.planner.v." + LINKS[linkType].toLowerCase(Locale.ROOT)),
                        shortPath(target), shortPath(dragged)).getString();
            } else {
                ax = toWorldX(mx);
                az = toWorldZ(my);
                int moved2 = 0;
                for (JsonObject l : links) {
                    if (!strOf(l, "to", "").equalsIgnoreCase(dragged)) continue;
                    String type = strOf(l, "type", "");
                    if (type.equals("AMBUSH")) {
                        JsonObject params = l.has("params") ? l.getAsJsonObject("params") : new JsonObject();
                        params.addProperty("wx", String.format(Locale.ROOT, "%.1f", ax));
                        params.addProperty("wz", String.format(Locale.ROOT, "%.1f", az));
                        l.add("params", params);
                        moved2++;
                    } else if (type.equals("RENDEZVOUS") || type.equals("PINCER") || type.equals("SIGNAL_RESERVE")) {
                        l.addProperty("x", ax);
                        l.addProperty("z", az);
                        moved2++;
                    }
                }
                message = Component.translatable("gui.rallyguard.planner.point_set", shortPath(dragged), moved2).getString();
            }
            rebuild();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // The table: dark wood, a lighter rim, parchment side panels.
        g.fill(0, 0, this.width, this.height, WOOD_DARK);
        g.fill(2, 2, this.width - 2, this.height - 2, WOOD);
        for (int y = 6; y < this.height; y += 9) g.fill(2, y, this.width - 2, y + 1, WOOD_LIGHT); // grain
        if (!bigTable) drawPanelBackgrounds(g);
        int ms = mapSize();
        g.fill(mapX() - 4, mapY() - 4, mapX() + ms + 4, mapY() + ms + 4, WOOD_DARK);
        g.fill(mapX() - 2, mapY() - 2, mapX() + ms + 2, mapY() + ms + 2, PARCHMENT_DARK);
    }

    private void drawPanelBackgrounds(GuiGraphics g) {
        g.fill(left() - 3, 20, left() + 157, this.height - 6, PARCHMENT_DARK);
        g.fill(left() - 2, 21, left() + 156, this.height - 7, PARCHMENT);
        g.fill(right() - 3, 20, right() + 159, this.height - 6, PARCHMENT_DARK);
        g.fill(right() - 2, 21, right() + 158, this.height - 7, PARCHMENT);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        fogRefresh();
        buildMap();
        mouseNowX = mouseX;
        mouseNowY = mouseY;
        super.render(g, mouseX, mouseY, delta);
        int ms = mapSize();
        g.blit(MAP_ID, mapX(), mapY(), 0, 0, ms, ms, ms, ms);
        g.drawString(this.font, this.title, mapX(), 8, 0xF0E0C0, true);
        JsonObject f = force();
        if (f != null) {
            drawLinks(g);
            for (JsonElement e : f.getAsJsonArray("units")) drawToken(g, e.getAsJsonObject());
            for (JsonElement e : f.getAsJsonArray("enemies")) drawEnemy(g, e.getAsJsonObject());
            String scn = strOf(f, "scenario", "");
            Component status = Component.translatable("gui.rallyguard.planner.status", strOf(f, "general", ""),
                    strOf(f, "operation", ""), strOf(f, "plan", ""), intOf(f, "phase", -1) + 1);
            if (!easy) g.drawString(this.font, status, mapX() + 74, mapY() + ms + 7, 0xF0E0C0, true);
            if (!scn.isEmpty()) {
                g.drawString(this.font, Component.translatable("gui.rallyguard.planner.scenario_running",
                        Component.translatable("gui.rallyguard.scenario." + scn.toLowerCase(Locale.ROOT))),
                        mapX() + 4, mapY() + 4, 0xFFFF6040, true);
            }
        }
        if (state.has("hqs")) {
            for (JsonElement e : state.getAsJsonArray("hqs")) {
                JsonObject h = e.getAsJsonObject();
                int sx = toScreenX(h.get("x").getAsDouble()), sz = toScreenZ(h.get("z").getAsDouble());
                if (!inMap(sx, sz)) continue;
                g.fill(sx - 3, sz - 3, sx + 4, sz + 4, 0xFF8A1A1A);
                g.fill(sx - 2, sz - 2, sx + 3, sz + 3, 0xFFFFD700);
                g.drawString(this.font, h.get("name").getAsString(), sx + 5, sz - 4, 0xFFD700, true);
            }
        }
        drawYou(g);
        drawPosts(g);
        if (!Double.isNaN(ax)) drawPoint(g, ax, az, "A", 0xFFFFFFFF);
        if (!Double.isNaN(bx)) drawPoint(g, bx, bz, "B", 0xFFFFFF55);
        if (dragFrom != null) {
            JsonObject u = unit(dragFrom);
            if (u != null && u.has("x")) {
                line(g, toScreenX(u.get("x").getAsDouble()), toScreenZ(u.get("z").getAsDouble()), mouseNowX, mouseNowY,
                        linkColor(LINKS[linkType]));
            }
        }
        drawPanels(g, f);
    }

    /** A unit token: its rows of dots, the identity badge, count, health and morale bars, the captain's medallion. */
    private void drawToken(GuiGraphics g, JsonObject u) {
        if (!u.has("x")) return;
        double ux = u.get("x").getAsDouble(), uz = u.get("z").getAsDouble();
        int sx = toScreenX(ux), sz = toScreenZ(uz);
        if (!inMap(sx, sz)) return;
        String path = strOf(u, "path", "");
        String arch = strOf(u, "arch", "");
        long age = longOf(u, "age");
        int color = age > 0 ? FOG_GREY : arch.isEmpty() ? 0xFF5599FF : GuardCommandScreen.archetypeColor(arch);
        boolean selected = path.equalsIgnoreCase(selectedUnit);
        List<double[]> dots = tokenDots.get(path);
        double ppb = pxPerBlock();
        if (dots != null) {
            for (double[] d : dots) {
                int px = sx + (int) Math.round(d[0] * ppb), pz = sz + (int) Math.round(d[1] * ppb);
                if (!inMap(px, pz)) continue;
                g.fill(px - 1, pz - 1, px + 1, pz + 1, selected ? 0xFFFFFFFF : color);
            }
        }
        // Identity badge (archetype initial; a mixed group gets a "?" corner).
        int bx = sx + 6, by = sz - 10;
        g.fill(bx - 1, by - 1, bx + 10, by + 10, selected ? 0xFFFFFFFF : 0xFF1A120A);
        g.fill(bx, by, bx + 9, by + 9, color);
        String initial = arch.isEmpty() ? "?" : arch.substring(0, 1);
        g.drawString(this.font, initial, bx + 5 - this.font.width(initial) / 2, by + 1, 0xFFFFFF, false);
        if (u.has("identity") && !u.get("identity").getAsBoolean()) g.fill(bx + 7, by, bx + 9, by + 2, 0xFFFFFF55);
        // Count, health and morale.
        g.drawString(this.font, String.valueOf(intOf(u, "count", 0)), bx + 12, by + 1, 0xFFFFFF, true);
        int health = intOf(u, "health", -1), morale = intOf(u, "morale", -1);
        if (health >= 0) {
            g.fill(bx, by + 11, bx + 20, by + 13, 0xFF301010);
            g.fill(bx, by + 11, bx + 20 * Math.min(100, health) / 100, by + 13, 0xFFCC3333);
        }
        if (morale >= 0) {
            g.fill(bx, by + 14, bx + 20, by + 16, 0xFF202020);
            g.fill(bx, by + 14, bx + 20 * Math.min(100, morale) / 100, by + 16, GuardCommandScreen.moraleColor(morale));
        }
        // Command medallion (the captain): click opens the card.
        if (!strOf(u, "captain", "").isEmpty()) {
            g.fill(sx - 3, sz - 3, sx + 4, sz + 4, 0xFF6A4A10);
            g.fill(sx - 2, sz - 2, sx + 3, sz + 3, 0xFFE8C04A);
        } else {
            g.fill(sx - 2, sz - 2, sx + 3, sz + 3, 0xFF8A7A6A);
        }
        if (!easy) g.drawString(this.font, fit(shortPath(path), 60), sx + 6, sz + 8, selected ? 0xFFFFFF : age > 0 ? 0xA0A0A0 : 0xF0E6D0, true);
        if (age > 0) g.drawString(this.font, ageLabel(age, longOf(u, "lost")), sx + 6, sz + 17, 0xA0A0A0, true); // F618/F650
    }

    /** F618: fog - the grey of a token known only by an old report. */
    private static final int FOG_GREY = 0xFF8A8A8A;
    private long lastFogRefresh;

    private static long longOf(JsonObject o, String key) {
        try {
            return o.has(key) ? o.get(key).getAsLong() : 0L;
        } catch (RuntimeException e) {
            return 0L;
        }
    }

    /** F618: "N s ago" / "N min ago"; F650: "· report lost" / "· N reports lost" when couriers were intercepted. */
    private static Component ageLabel(long seconds, long lost) {
        net.minecraft.network.chat.MutableComponent c = seconds < 60
                ? Component.translatable("gui.rallyguard.planner.fog_age_s", seconds)
                : Component.translatable("gui.rallyguard.planner.fog_age_min", seconds / 60);
        if (lost == 1) c.append(Component.translatable("gui.rallyguard.planner.fog_lost"));
        else if (lost > 1) c.append(Component.translatable("gui.rallyguard.planner.fog_lost_n", lost));
        return c;
    }

    /**
     * F618: while the fog hides something, ask the server for the state every 5 s so a courier's arrival shows
     * (never while typing in a text box: the refresh rebuilds the widgets).
     */
    private void fogRefresh() {
        if (easy && force() != null && !(getFocused() instanceof EditBox) && System.currentTimeMillis() - lastFogRefresh > 1500L) { // the plan is watched as it unfolds
            lastFogRefresh = System.currentTimeMillis();
            send("refresh", new JsonObject());
            return;
        }
        if (!state.has("fog") || !state.get("fog").getAsBoolean() || getFocused() instanceof EditBox) return;
        long t = System.currentTimeMillis();
        if (t - lastFogRefresh < 5000L) return;
        boolean fogged = false;
        for (JsonObject f : forces()) {
            for (String list : new String[]{"units", "enemies"}) {
                if (!f.has(list)) continue;
                for (JsonElement e : f.getAsJsonArray(list)) if (longOf(e.getAsJsonObject(), "age") > 0) fogged = true;
            }
        }
        if (!fogged) return;
        lastFogRefresh = t;
        send("refresh", new JsonObject());
    }

    private void drawEnemy(GuiGraphics g, JsonObject en) {
        int sx = toScreenX(en.get("x").getAsDouble()), sz = toScreenZ(en.get("z").getAsDouble());
        if (!inMap(sx, sz)) return;
        long age = longOf(en, "age");
        g.fill(sx - 3, sz - 3, sx + 4, sz + 4, age > 0 ? 0xFF303030 : 0xFF400000);
        g.fill(sx - 2, sz - 2, sx + 3, sz + 3, age > 0 ? FOG_GREY : 0xFFFF3333);
        StringBuilder label = new StringBuilder(String.valueOf(intOf(en, "count", 0)));
        int ranged = intOf(en, "ranged", 0), flyers = intOf(en, "flyers", 0), bosses = intOf(en, "bosses", 0);
        if (ranged > 0) label.append(" ➶").append(ranged);
        if (flyers > 0) label.append(" ✈").append(flyers);
        if (bosses > 0) label.append(" ☠").append(bosses);
        if (en.has("fleeing") && en.get("fleeing").getAsBoolean()) label.append(" ⇢");
        g.drawString(this.font, label.toString(), sx + 5, sz - 4, age > 0 ? 0xA0A0A0 : 0xFF7070, true);
        if (age > 0) g.drawString(this.font, ageLabel(age, longOf(en, "lost")), sx + 5, sz + 5, 0xA0A0A0, true); // F618/F650
    }

    /** The plan's links as arrows from the reference unit to the acting one (AMBUSH: to its wait point). */
    private void drawLinks(GuiGraphics g) {
        for (JsonObject l : links) {
            JsonObject from = unit(strOf(l, "from", "")), to = unit(strOf(l, "to", ""));
            if (from == null || to == null || !from.has("x") || !to.has("x")) continue;
            int x1 = toScreenX(from.get("x").getAsDouble()), z1 = toScreenZ(from.get("z").getAsDouble());
            int x2 = toScreenX(to.get("x").getAsDouble()), z2 = toScreenZ(to.get("z").getAsDouble());
            String type = strOf(l, "type", "");
            int color = linkColor(type);
            line(g, x2, z2, x1, z1, color);
            arrowHead(g, x2, z2, x1, z1, color);
            if (type.equals("AMBUSH") && l.has("params") && l.getAsJsonObject("params").has("wx")) {
                JsonObject p = l.getAsJsonObject("params");
                try {
                    int wx = toScreenX(Double.parseDouble(p.get("wx").getAsString()));
                    int wz = toScreenZ(Double.parseDouble(p.get("wz").getAsString()));
                    dashed(g, x2, z2, wx, wz, color);
                    g.fill(wx - 2, wz - 2, wx + 3, wz + 3, color);
                } catch (RuntimeException ignored) {
                    // a hand-edited plan with a bad point: no arrow
                }
            }
        }
    }

    private static int linkColor(String type) {
        return switch (type) {
            case "AMBUSH", "PINCER" -> 0xFFB03030;
            case "OPEN_LANE" -> 0xFF30A0B0;
            case "COUNTERATTACK", "REINFORCE", "SIGNAL_RESERVE" -> 0xFFD07020;
            case "DELAY", "STAGGERED_RETREAT", "COVER" -> 0xFF6A8A30;
            case "RELIEF", "HOLD_UNTIL_RELIEVED" -> 0xFF4060C0;
            default -> 0xFF3A2A18;
        };
    }

    private void line(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i += 1) {
            int x = x1 + (x2 - x1) * i / steps, y = y1 + (y2 - y1) * i / steps;
            if (inMap(x, y)) g.fill(x, y, x + 1, y + 1, color);
        }
    }

    private void dashed(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i++) {
            if ((i / 3) % 2 == 1) continue;
            int x = x1 + (x2 - x1) * i / steps, y = y1 + (y2 - y1) * i / steps;
            if (inMap(x, y)) g.fill(x, y, x + 1, y + 1, color);
        }
    }

    /** Two short strokes at (x2, y2) pointing back along the line. */
    private void arrowHead(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        double dx = x2 - x1, dy = y2 - y1, len = Math.sqrt(dx * dx + dy * dy);
        if (len < 8) return;
        double ux = dx / len, uy = dy / len;
        int bx = (int) (x2 - ux * 9), by = (int) (y2 - uy * 9);
        line(g, x2 - (int) (ux * 4), y2 - (int) (uy * 4), bx + (int) (-uy * 4), by + (int) (ux * 4), color);
        line(g, x2 - (int) (ux * 4), y2 - (int) (uy * 4), bx - (int) (-uy * 4), by - (int) (ux * 4), color);
    }

    /** Text on the parchment panels: the selected unit's card, the phases timeline, links, messages. */
    private void drawPanels(GuiGraphics g, @Nullable JsonObject f) {
        if (easy) {
            if (!bigTable) drawEasy(g, f);
            drawMessages(g, f);
            return;
        }
        if (bigTable) {
            drawMessages(g, f);
            return;
        }
        if (f != null && tab == Tab.UNITS) {
            int y = 24 + 16 * Math.min(4, forces().size()) + 18 + 50 + 18;
            for (JsonObject u : units()) {
                if (y > this.height - 96) break;
                String arch = strOf(u, "arch", "");
                int color = arch.isEmpty() ? 0xFF808080 : GuardCommandScreen.archetypeColor(arch);
                g.fill(left(), y + 1, left() + 14, y + 12, color);
                int morale = intOf(u, "morale", -1);
                g.fill(left() + 15, y + 1, left() + 17, y + 12, GuardCommandScreen.moraleColor(morale));
                y += 14;
            }
            JsonObject sel = selectedUnit.isEmpty() ? null : unit(selectedUnit);
            if (sel != null) drawCard(g, sel, this.height - 92);
        }
        if (f != null && tab == Tab.SCENARIOS) {
            String running = strOf(f, "scenario", "");
            if (!running.isEmpty()) {
                g.drawString(this.font, Component.translatable("gui.rallyguard.planner.scenario_running",
                        Component.translatable("gui.rallyguard.scenario." + running.toLowerCase(Locale.ROOT))),
                        left(), this.height - 20, 0xB03020, false);
            }
        }
        // Phases timeline (the running phase in red ink) and links.
        int px = right();
        int py = phaseListY();
        int current = f != null && strOf(f, "plan", "").equalsIgnoreCase(nameBox == null ? "" : nameBox.getValue().trim())
                ? intOf(f, "phase", -1) : -1;
        for (int i = 0; i < phases.size(); i++) {
            JsonObject p = phases.get(i);
            String obj = strOf(p, "objective", "").toLowerCase(Locale.ROOT);
            String extra = p.has("tempo") ? " · " + strOf(p, "tempo", "").toLowerCase(Locale.ROOT) : "";
            if (p.has("instruction") && !strOf(p, "instruction", "").isEmpty()) extra += " · " + strOf(p, "instruction", "").toLowerCase(Locale.ROOT);
            String text = fit((i + 1) + ". " + obj + " ⟶ " + strOf(p, "trigger", "").toLowerCase(Locale.ROOT) + extra, 142);
            g.drawString(this.font, text, px, py + i * 11, i == current ? 0xB03020 : INK, false);
            if (i < phases.size() - 1) g.fill(px + 2, py + i * 11 + 9, px + 3, py + i * 11 + 11, INK_SOFT | 0xFF000000);
        }
        int ly = linkListY();
        for (int i = 0; i < links.size(); i++) {
            JsonObject l = links.get(i);
            int color = linkColor(strOf(l, "type", ""));
            g.fill(px, ly + i * 11 + 2, px + 4, ly + i * 11 + 6, color);
            g.drawString(this.font, fit(strOf(l, "type", "").toLowerCase(Locale.ROOT) + " " + shortPath(strOf(l, "from", ""))
                    + "→" + shortPath(strOf(l, "to", "")), 136), px + 6, ly + i * 11, INK, false);
        }
        g.drawString(this.font, Component.translatable("gui.rallyguard.planner.value", fmt(TRIGGERS[trigger], value)),
                right() + 118, valueY(), INK, false);
        drawMessages(g, f);
    }

    /** Over and under the map (kept with the big table): fills made by the running plan, messages, warnings. */
    private void drawMessages(GuiGraphics g, @Nullable JsonObject f) {
        // Fills made by the running plan
        if (f != null && f.has("fills") && !f.getAsJsonObject("fills").entrySet().isEmpty()) {
            int fy = mapY() + mapSize() - 10;
            for (Map.Entry<String, JsonElement> e : f.getAsJsonObject("fills").entrySet()) {
                g.drawString(this.font, "⇄ " + shortPath(e.getKey()) + " → " + shortPath(e.getValue().getAsString()),
                        mapX() + 4, fy, 0xFFE0C060, true);
                fy -= 10;
                if (fy < mapY() + 16) break;
            }
        }
        // Warnings and messages
        int wy = this.height - 14;
        if (!message.isEmpty()) {
            String said = net.minecraft.client.resources.language.I18n.exists("gui.rallyguard.planner.said." + message) ? Component.translatable("gui.rallyguard.planner.said." + message).getString() : message;
            g.drawString(this.font, fit(said, mapSize()), mapX(), wy, 0xFFFF55, true);
            wy -= 10;
        }
        if (state.has("warnings")) {
            for (JsonElement e : state.getAsJsonArray("warnings")) {
                if (wy < mapY() + mapSize() + 20) break;
                g.drawString(this.font, fit(e.getAsString(), mapSize()), mapX(), wy, 0xFF8855, true);
                wy -= 10;
            }
        }
    }

    /** The selected unit's group card on the parchment: identity, count, consistency, health, morale, cohesion, layout. */
    private void drawCard(GuiGraphics g, JsonObject u, int y) {
        int x = left();
        String arch = strOf(u, "arch", "");
        int color = arch.isEmpty() ? 0xFF808080 : GuardCommandScreen.archetypeColor(arch);
        g.fill(x, y, x + 152, y + 1, INK_SOFT | 0xFF000000);
        g.fill(x, y + 4, x + 14, y + 18, color);
        Component name = arch.isEmpty() ? Component.literal("?")
                : Component.translatable("gui.rallyguard.archetype." + arch.toLowerCase(Locale.ROOT));
        g.drawString(this.font, fit(name.getString() + " · " + intOf(u, "count", 0), 134), x + 18, y + 4, INK, false);
        g.drawString(this.font, fit(shortPath(strOf(u, "path", "")) + " · " + strOf(u, "captain", "-"), 134), x + 18, y + 14, INK_SOFT, false);
        int row = y + 26;
        row = bar(g, x, row, "gui.rallyguard.planner.card.consistency", intOf(u, "consistency", -1), 0xFF6A8A30);
        row = bar(g, x, row, "gui.rallyguard.planner.card.health", intOf(u, "health", -1), 0xFFB03030);
        int morale = intOf(u, "morale", -1);
        row = bar(g, x, row, "gui.rallyguard.planner.card.morale", morale, GuardCommandScreen.moraleColor(morale));
        row = bar(g, x, row, "gui.rallyguard.planner.card.cohesion", intOf(u, "cohesion", -1), 0xFF4060C0);
        String layout = strOf(u, "layout", "");
        g.drawString(this.font, fit(Component.translatable("gui.rallyguard.planner.card.layout",
                strOf(u, "shape", "LINE").toLowerCase(Locale.ROOT), layout.toLowerCase(Locale.ROOT)).getString(), 152), x, row, INK_SOFT, false);
        // E3B C1: what the unit can do (RECON for scouts), as the planner's links and scenarios need it.
        if (u.has("caps")) {
            StringBuilder caps = new StringBuilder();
            for (JsonElement c : u.getAsJsonArray("caps")) {
                if (caps.length() > 0) caps.append(", ");
                caps.append(Component.translatableWithFallback("gui.rallyguard.capability." + c.getAsString().toLowerCase(Locale.ROOT),
                        c.getAsString()).getString());
            }
            g.drawString(this.font, fit(caps.toString(), 152), x, row + 10, INK_SOFT, false);
        }
        // F614: how to paint where this unit forms.
        g.drawString(this.font, fit(Component.translatable("gui.rallyguard.planner.post_help").getString(), 152), x, row + 20,
                INK_SOFT, false);
    }

    private int bar(GuiGraphics g, int x, int y, String key, int value, int color) {
        g.drawString(this.font, Component.translatable(key), x, y, INK, false);
        g.fill(x + 70, y + 2, x + 150, y + 7, 0xFF8A7A5A);
        if (value >= 0) g.fill(x + 70, y + 2, x + 70 + 80 * Math.min(100, value) / 100, y + 7, color);
        else g.drawString(this.font, "-", x + 106, y, INK_SOFT, false);
        return y + 10;
    }

    private int valueY() {
        return 24 + 17 + 16 + (OBJECTIVES[objective].equals("INSTRUCTION") ? 16 : 0) + 3;
    }

    private int phaseListY() {
        return 24 + 17 + 16 * 4 + (OBJECTIVES[objective].equals("INSTRUCTION") ? 16 : 0);
    }

    private int linkListY() {
        return phaseListY() + Math.max(1, phases.size()) * 11 + 4 + 16 * 4;
    }

    private static String fmt(String trigger, double v) {
        return switch (trigger) {
            case "CASUALTIES" -> (int) v + " %";
            case "TIME", "CONTACT" -> (int) v + " s";
            case "SIGNAL" -> "#" + (int) v;
            default -> "-";
        };
    }

    private boolean inMap(int sx, int sz) {
        return sx >= mapX() && sx < mapX() + mapSize() && sz >= mapY() && sz < mapY() + mapSize();
    }

    /**
     * F614: a stroke from (x0, z0) to (x1, z1) -> {centre x, centre z, yaw}. Centre = the stroke's middle; the unit faces
     * perpendicular to it, to the LEFT of the drawing direction (left to right on screen = facing up the map, north).
     * A stroke under 2 blocks is just a point: it keeps the facing the post (or else the unit) had.
     */
    private double[] stroke(String path, double x0, double z0, double x1, double z1) {
        double dx = x1 - x0, dz = z1 - z0;
        if (dx * dx + dz * dz < 4.0) {
            double[] old = posts.get(path);
            JsonObject u = unit(path);
            double keep = old != null ? old[2] : u != null && u.has("yaw") ? u.get("yaw").getAsDouble() : 0;
            return new double[]{x1, z1, keep};
        }
        // Screen x = world +X, screen y = world +Z; the left of direction (dx, dz) there is (dz, -dx).
        return new double[]{(x0 + x1) / 2.0, (z0 + z1) / 2.0, yaw(0, 0, dz, -dx)};
    }

    /** F614: the painted post under the mouse (within 7 px of its centre), or null. */
    @Nullable
    private String postAt(double mx, double my) {
        String best = null;
        double bestD = 49;
        for (Map.Entry<String, double[]> e : posts.entrySet()) {
            double dx = toScreenX(e.getValue()[0]) - mx, dz = toScreenZ(e.getValue()[1]) - my;
            double d = dx * dx + dz * dz;
            if (d < bestD) {
                bestD = d;
                best = e.getKey();
            }
        }
        return best;
    }

    /** F614: every painted post (hollow dots in the unit's formation, a facing tick) and the stroke being drawn. */
    private void drawPosts(GuiGraphics g) {
        for (Map.Entry<String, double[]> e : posts.entrySet()) {
            boolean sel = e.getKey().equalsIgnoreCase(selectedUnit);
            drawGhost(g, e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2], sel ? 0xFFFFFFFF : 0xFFE8C04A,
                    shortPath(e.getKey()));
        }
        if (!Double.isNaN(paintX)) {
            JsonObject u = unit(selectedUnit);
            if (u == null) return;
            String path = strOf(u, "path", selectedUnit);
            double x1 = toWorldX(mouseNowX), z1 = toWorldZ(mouseNowY);
            line(g, toScreenX(paintX), toScreenZ(paintZ), mouseNowX, mouseNowY, 0xFFFFFFFF);
            double[] p = stroke(path, paintX, paintZ, x1, z1);
            drawGhost(g, path, p[0], p[1], p[2], 0xFFAAFFAA, "");
        }
    }

    /** F614: a unit's dots at (wx, wz) facing {@code yawDeg}, drawn as small hollow squares (no transparency needed). */
    private void drawGhost(GuiGraphics g, String path, double wx, double wz, double yawDeg, int color, String label) {
        int sx = toScreenX(wx), sz = toScreenZ(wz);
        double yaw = Math.toRadians(yawDeg);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -fz, rz = fx;
        double ppb = pxPerBlock();
        List<double[]> local = tokenLocal.getOrDefault(path, List.of(new double[]{0, 0}));
        for (double[] o : local) {
            double ox = rx * o[0] + fx * o[1], oz = rz * o[0] + fz * o[1];
            int px = sx + (int) Math.round(ox * ppb), pz = sz + (int) Math.round(oz * ppb);
            if (!inMap(px, pz)) continue;
            g.fill(px - 1, pz - 1, px + 2, pz, color);       // top edge
            g.fill(px - 1, pz + 1, px + 2, pz + 2, color);   // bottom edge
            g.fill(px - 1, pz, px, pz + 1, color);           // left
            g.fill(px + 1, pz, px + 2, pz + 1, color);       // right
        }
        if (!inMap(sx, sz)) return;
        line(g, sx, sz, sx + (int) Math.round(fx * 8), sz + (int) Math.round(fz * 8), color); // facing tick
        if (!label.isEmpty()) g.drawString(this.font, fit(label, 60), sx + 4, sz - 10, color, true);
    }

    /** Where the player stands and looks: a white arrowhead. */
    private void drawYou(GuiGraphics g) {
        var me = Minecraft.getInstance().player;
        if (me == null) return;
        int sx = toScreenX(me.getX()), sz = toScreenZ(me.getZ());
        if (!inMap(sx, sz)) return;
        g.pose().pushPose();
        g.pose().translate(sx + 0.5F, sz + 0.5F, 0.0F);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(me.getYRot() + 180.0F));
        for (int i = 0; i < 7; i++) g.fill(-i / 2 - 1, i - 5, i / 2 + 2, i - 4, 0xFF1A120A);
        g.fill(-4, 2, 5, 3, 0xFF1A120A);
        for (int i = 1; i < 6; i++) g.fill(-i / 2, i - 4, i / 2 + 1, i - 3, 0xFFFFFFFF);
        g.pose().popPose();
    }

    private void drawPoint(GuiGraphics g, double wx, double wz, String label, int color) {
        int sx = toScreenX(wx), sz = toScreenZ(wz);
        if (!inMap(sx, sz)) return;
        g.fill(sx - 3, sz, sx + 4, sz + 1, color);
        g.fill(sx, sz - 3, sx + 1, sz + 4, color);
        g.drawString(this.font, label, sx + 4, sz + 2, color, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(MAP_ID);
            texture = null;
            image = null;
        }
    }
}
