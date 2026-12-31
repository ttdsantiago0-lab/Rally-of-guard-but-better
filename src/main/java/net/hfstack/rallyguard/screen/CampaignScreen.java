package net.hfstack.rallyguard.screen;

import net.hfstack.rallyguard.network.payload.OpenCampaignC2SPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * 2026-12-31: the campaign panel ({@code campaign.Panel} on the server writes what it says). Tabs on the left, rows on the
 * right, each with its buttons. A button closes the panel and runs its command, so its answer is read in the chat and the
 * missions that ask "what are you looking at" still work; one that needs another word opens the chat with the command begun.
 */
public final class CampaignScreen extends Screen {
    private static final int TAB_W = 74, LINE = 10, PAD = 5, BUTTON_H = 14;
    private static final int GOLD = 0xFFB9924A, INK = 0xF0181410, ROW = 0x22FFFFFF, HOVER = 0x33FFD98A;

    private record Button(Component label, String run, int w) {
    }

    private record Row(List<FormattedCharSequence> text, List<Button> buttons, int h) {
    }

    private record Tab(Component name, CompoundTag data) {
    }

    private static int lastTab;
    private final List<Tab> tabs = new ArrayList<>();
    private final List<Row> rows = new ArrayList<>();
    private int tab, x, y, w, h, scroll, content;

    private CampaignScreen(CompoundTag data) {
        super(Component.translatable("gui.rallyguard.campaign.title"));
        read(data);
    }

    /** Asked for by the key; the server answers with {@link #show}. */
    public static void request() {
        PacketDistributor.sendToServer(new OpenCampaignC2SPayload());
    }

    public static void show(CompoundTag data) {
        if (data.contains("Market")) { // the same letter brings both
            MarketScreen.show(data);
            return;
        }
        Minecraft.getInstance().setScreen(new CampaignScreen(data));
    }

    private void read(CompoundTag data) {
        tabs.clear();
        for (Tag t : data.getList("Tabs", Tag.TAG_COMPOUND)) tabs.add(new Tab(text(((CompoundTag) t).getString("Name")), (CompoundTag) t));
        tab = Mth.clamp(lastTab, 0, Math.max(0, tabs.size() - 1));
    }

    private static Component text(String json) {
        var level = Minecraft.getInstance().level;
        Component c = level == null ? null : Component.Serializer.fromJson(json, level.registryAccess());
        return c == null ? Component.empty() : c;
    }

    @Override
    protected void init() {
        w = Math.min(400, width - 16);
        h = Math.min(236, height - 16);
        x = (width - w) / 2;
        y = (height - h) / 2;
        layout();
    }

    private int left() {
        return x + TAB_W + 8;
    }

    private int right() {
        return x + w - 10;
    }

    private void layout() {
        rows.clear();
        content = 0;
        if (tabs.isEmpty()) return;
        for (Tag t : tabs.get(tab).data.getList("Rows", Tag.TAG_COMPOUND)) {
            CompoundTag r = (CompoundTag) t;
            List<Button> buttons = new ArrayList<>();
            int bw = 0;
            for (Tag b : r.getList("Buttons", Tag.TAG_COMPOUND)) {
                Component label = text(((CompoundTag) b).getString("Label"));
                int n = font.width(label) + 10;
                buttons.add(new Button(label, ((CompoundTag) b).getString("Run"), n));
                bw += n + 3;
            }
            List<FormattedCharSequence> lines = font.split(text(r.getString("Text")), Math.max(60, right() - left() - 2 * PAD - bw));
            int rh = Math.max(lines.size() * LINE, buttons.isEmpty() ? 0 : BUTTON_H - 2) + 6;
            rows.add(new Row(lines, buttons, rh));
            content += rh + 2;
        }
        scroll = Mth.clamp(scroll, 0, Math.max(0, content - view()));
    }

    private int top() {
        return y + 22;
    }

    private int view() {
        return h - 28;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x60000000);
        g.fill(x, y, x + w, y + h, INK);
        g.renderOutline(x, y, w, h, GOLD);
        g.renderOutline(x + 2, y + 2, w - 4, h - 4, 0x40B9924A);
        g.fill(x + TAB_W + 3, y + 20, x + TAB_W + 4, y + h - 5, 0x60B9924A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, x + w / 2, y + 7, 0xFFE8C37A);
        for (int i = 0; i < tabs.size(); i++) {
            int ty = y + 24 + i * 19;
            boolean over = in(mouseX, mouseY, x + 6, ty, TAB_W - 6, 16);
            g.fill(x + 6, ty, x + TAB_W, ty + 16, i == tab ? 0x70B9924A : over ? HOVER : ROW);
            g.drawString(font, tabs.get(i).name, x + 11, ty + 4, i == tab ? 0xFFFFFF : 0xC8B89A, false);
        }
        g.enableScissor(left(), top(), right() + 4, top() + view());
        int ry = top() - scroll;
        for (Row r : rows) {
            if (ry + r.h >= top() && ry <= top() + view()) {
                g.fill(left(), ry, right(), ry + r.h, ROW);
                int ly = ry + (r.h - r.text.size() * LINE) / 2 + 1;
                for (FormattedCharSequence s : r.text) {
                    g.drawString(font, s, left() + PAD, ly, 0xFFFFFF, false);
                    ly += LINE;
                }
                int bx = right() - 3;
                for (int i = r.buttons.size() - 1; i >= 0; i--) {
                    Button b = r.buttons.get(i);
                    bx -= b.w;
                    int by = ry + (r.h - BUTTON_H) / 2;
                    boolean over = in(mouseX, mouseY, bx, by, b.w, BUTTON_H) && in(mouseX, mouseY, left(), top(), right() - left(), view());
                    g.fill(bx, by, bx + b.w, by + BUTTON_H, over ? 0xFF6E5427 : 0xFF3A2F1E);
                    g.renderOutline(bx, by, b.w, BUTTON_H, over ? 0xFFFFD98A : 0xFF7A6236);
                    g.drawCenteredString(font, b.label, bx + b.w / 2, by + 3, 0xFFF3E3BF);
                    bx -= 3;
                }
            }
            ry += r.h + 2;
        }
        g.disableScissor();
        if (content > view()) {
            int bar = Math.max(12, view() * view() / content), at = top() + (view() - bar) * scroll / Math.max(1, content - view());
            g.fill(right() + 2, top(), right() + 4, top() + view(), 0x30FFFFFF);
            g.fill(right() + 2, at, right() + 4, at + bar, GOLD);
        }
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < tabs.size(); i++) {
            if (!in(mx, my, x + 6, y + 24 + i * 19, TAB_W - 6, 16)) continue;
            select(i);
            return true;
        }
        if (in(mx, my, left(), top(), right() - left(), view())) {
            int ry = top() - scroll;
            for (Row r : rows) {
                int bx = right() - 3;
                for (int i = r.buttons.size() - 1; i >= 0; i--) {
                    Button b = r.buttons.get(i);
                    bx -= b.w;
                    if (in(mx, my, bx, ry + (r.h - BUTTON_H) / 2, b.w, BUTTON_H)) {
                        press(b);
                        return true;
                    }
                    bx -= 3;
                }
                ry += r.h + 2;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void select(int i) {
        click();
        tab = lastTab = i;
        scroll = 0;
        layout();
    }

    private void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private void press(Button b) {
        click();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (b.run.endsWith(" ")) {
            mc.setScreen(new ChatScreen(b.run));
            return;
        }
        onClose();
        mc.player.connection.sendCommand(b.run.substring(1));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        scroll = Mth.clamp(scroll - (int) (dy * 18), 0, Math.max(0, content - view()));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (net.hfstack.rallyguard.client.CommanderKeys.CAMPAIGN.matches(key, scan)) {
            onClose();
            return true;
        }
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN || key == org.lwjgl.glfw.GLFW.GLFW_KEY_UP) {
            if (!tabs.isEmpty()) select(Math.floorMod(tab + (key == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN ? 1 : -1), tabs.size()));
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
