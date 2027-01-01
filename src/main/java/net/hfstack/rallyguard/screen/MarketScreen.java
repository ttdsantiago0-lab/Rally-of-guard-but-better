package net.hfstack.rallyguard.screen;

import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 2026-12-31: the market ({@code campaign/Stall} on the server writes what it says). Cards two abreast with what is on sale and
 * its price in Tribute; the counter above keeps what you have. Buying doesn't close it.
 */
public final class MarketScreen extends Screen {
    private static final int TAB_W = 86, CARD_H = 34, GAP = 4, TOP = 44, BUTTON_H = 13;
    private static final int WOOD = 0xF0241A12, WOOD2 = 0xFF3B2A1B, EDGE = 0xFF8A6A3C, GOLD = 0xFFE8C37A, CLOTH = 0xFF8E2A24, CREAM = 0xFFE9DEC2;

    private record Button(Component label, String run) {
    }

    private record Card(ItemStack item, Component title, Component sub, int price, List<Button> buttons) {
    }

    private record Page(Component name, ItemStack icon, List<Card> cards) {
    }

    private static int lastTab, lastScroll;
    private static String lastMarket = "";
    private final List<Page> pages = new ArrayList<>();
    private final String market;
    private final int reserve, hand;
    private int tab, scroll, x, y, w, h;

    private MarketScreen(CompoundTag data) {
        super(Component.literal(data.getString("Market")));
        market = data.getString("Market");
        reserve = data.getInt("Reserve");
        hand = data.getInt("Hand");
        for (Tag t : data.getList("Tabs", Tag.TAG_COMPOUND)) {
            CompoundTag p = (CompoundTag) t;
            List<Card> cards = new ArrayList<>();
            for (Tag c : p.getList("Cards", Tag.TAG_COMPOUND)) {
                CompoundTag k = (CompoundTag) c;
                List<Button> buttons = new ArrayList<>();
                for (Tag b : k.getList("Buttons", Tag.TAG_COMPOUND)) buttons.add(new Button(text(((CompoundTag) b).getString("Label")), ((CompoundTag) b).getString("Run")));
                cards.add(new Card(stack(k.getCompound("Item")), text(k.getString("Title")), text(k.getString("Sub")), k.getInt("Price"), buttons));
            }
            pages.add(new Page(text(p.getString("Name")), stack(p.getCompound("Icon")), cards));
        }
        boolean same = market.equals(lastMarket);
        tab = Mth.clamp(same ? lastTab : 0, 0, Math.max(0, pages.size() - 1));
        scroll = same ? lastScroll : 0;
        lastMarket = market;
        lastTab = tab;
    }

    public static void show(CompoundTag data) {
        Minecraft.getInstance().setScreen(new MarketScreen(data));
    }

    private static Component text(String json) {
        var level = Minecraft.getInstance().level;
        Component c = level == null || json.isEmpty() ? null : Component.Serializer.fromJson(json, level.registryAccess());
        return c == null ? Component.empty() : c;
    }

    private static ItemStack stack(CompoundTag t) {
        var level = Minecraft.getInstance().level;
        return level == null || t.isEmpty() ? ItemStack.EMPTY : ItemStack.parseOptional(level.registryAccess(), t);
    }

    @Override
    protected void init() {
        w = Math.min(424, width - 12);
        h = Math.min(250, height - 12);
        x = (width - w) / 2;
        y = (height - h) / 2;
        clamp();
    }

    private int left() {
        return x + TAB_W + 8;
    }

    private int right() {
        return x + w - 12;
    }

    private int cols() {
        return right() - left() >= 260 ? 2 : 1;
    }

    private int cardW() {
        return (right() - left() - GAP * (cols() - 1)) / cols();
    }

    private int view() {
        return h - TOP - 8;
    }

    private int height(Card c) {
        return c.buttons.size() > 1 ? CARD_H + BUTTON_H + 2 : CARD_H;
    }

    private record Spot(Card card, int x, int y, int h) {
    }

    private List<Spot> spots() {
        List<Spot> out = new ArrayList<>();
        if (pages.isEmpty()) return out;
        int cy = 0, col = 0, row = 0;
        for (Card c : pages.get(tab).cards) {
            boolean wide = c.item.isEmpty() && c.buttons.isEmpty();
            if (wide && col > 0) {
                cy += row + GAP;
                col = row = 0;
            }
            out.add(new Spot(c, left() + col * (cardW() + GAP), cy, height(c)));
            row = Math.max(row, height(c));
            if (wide || ++col >= cols()) {
                cy += row + GAP;
                col = row = 0;
            }
        }
        return out;
    }

    private int content() {
        int most = 0;
        for (Spot s : spots()) most = Math.max(most, s.y + s.h + GAP);
        return most;
    }

    private void clamp() {
        scroll = Mth.clamp(scroll, 0, Math.max(0, content() - view()));
        lastScroll = scroll;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x70000000);
        g.fill(x, y + 10, x + w, y + h, WOOD);
        for (int i = y + 30; i < y + h; i += 22) g.fill(x + 1, i, x + w - 1, i + 1, 0x18FFFFFF);
        g.renderOutline(x, y + 10, w, h - 10, EDGE);
        // the awning
        int stripes = w / 14;
        for (int i = 0; i <= stripes; i++) {
            int sx = x - 3 + i * 14, ex = Math.min(sx + 14, x + w + 3);
            if (sx >= ex) continue;
            g.fill(sx, y, ex, y + 13, i % 2 == 0 ? CLOTH : CREAM);
            g.fill(sx + 2, y + 13, ex - 2, y + 15, i % 2 == 0 ? CLOTH : CREAM);
            g.fill(sx + 4, y + 15, Math.max(sx + 5, ex - 4), y + 16, i % 2 == 0 ? CLOTH : CREAM);
        }
        g.fill(x - 3, y, x + w + 3, y + 2, 0x50FFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        ItemStack coin = new ItemStack(ModItems.TRIBUTE.get());
        g.drawString(font, Component.literal(market).withStyle(s -> s.withBold(true)), x + 10, y + 24, GOLD, false);
        int bx = right();
        for (Button b : head()) {
            int bw = font.width(b.label) + 8;
            bx -= bw;
            button(g, b, bx, y + 21, bw, over(mouseX, mouseY, bx, y + 21, bw, BUTTON_H));
            bx -= 3;
        }
        String have = String.valueOf(reserve);
        bx -= font.width(have) + 24;
        g.renderItem(coin, bx, y + 19);
        g.drawString(font, have, bx + 18, y + 24, 0xFFFFFF, true);
        for (int i = 0; i < pages.size(); i++) {
            int ty = y + TOP + i * 23;
            boolean on = i == tab, hover = over(mouseX, mouseY, x + 6, ty, TAB_W - 4, 21);
            g.fill(x + 6, ty, x + 2 + TAB_W, ty + 21, on ? WOOD2 : hover ? 0x60FFFFFF & 0x40FFD98A : 0x20FFFFFF);
            if (on) g.fill(x + 6, ty, x + 8, ty + 21, GOLD);
            g.renderItem(pages.get(i).icon, x + 11, ty + 2);
            g.drawString(font, font.plainSubstrByWidth(pages.get(i).name.getString(), TAB_W - 30), x + 31, ty + 7, on ? 0xFFFFFF : 0xCDBB99, false);
        }
        int top = y + TOP;
        g.enableScissor(left() - 1, top, right() + 1, top + view());
        ItemStack tip = ItemStack.EMPTY;
        for (Spot s : spots()) {
            int sy = top + s.y - scroll, cw = s.card.item.isEmpty() && s.card.buttons.isEmpty() ? right() - left() : cardW();
            if (sy + s.h < top || sy > top + view()) continue;
            boolean hover = over(mouseX, mouseY, s.x, sy, cw, s.h) && over(mouseX, mouseY, left(), top, right() - left(), view());
            g.fill(s.x, sy, s.x + cw, sy + s.h, hover ? 0x38FFD98A : 0x24FFFFFF);
            g.renderOutline(s.x, sy, cw, s.h, hover ? 0xB0E8C37A : 0x406A522E);
            int tx = s.x + 6;
            if (!s.card.item.isEmpty()) {
                g.fill(s.x + 4, sy + 6, s.x + 26, sy + 28, 0x50000000);
                g.renderOutline(s.x + 4, sy + 6, 22, 22, 0x608A6A3C);
                g.renderItem(s.card.item, s.x + 7, sy + 9);
                g.renderItemDecorations(font, s.card.item, s.x + 7, sy + 9);
                if (hover && boxes(s, sy, cw).stream().noneMatch(b -> over(mouseX, mouseY, b.x, b.y, b.w, BUTTON_H))) tip = s.card.item;
                tx = s.x + 31;
            }
            int room = s.x + cw - tx - 6, px = s.x + cw - 6;
            if (s.card.price != 0) { // below zero: what one is paid
                String n = s.card.price < 0 ? "+" + -s.card.price : String.valueOf(s.card.price);
                px -= 14 + font.width(n);
                g.pose().pushPose();
                g.pose().translate(px, sy + 4, 0);
                g.pose().scale(0.75F, 0.75F, 1.0F);
                g.renderItem(coin, 0, 0);
                g.pose().popPose();
                g.drawString(font, n, px + 14, sy + 6, s.card.price < 0 ? 0xFFD76A : reserve >= s.card.price ? 0x9BE86A : 0xE0705A, false);
                room = px - tx - 3;
            }
            if (s.card.item.isEmpty() && s.card.buttons.isEmpty()) {
                int ly = sy + 6;
                for (var l : font.split(s.card.title, room)) {
                    g.drawString(font, l, tx, ly, 0xFFFFFF, false);
                    ly += 10;
                }
                continue;
            }
            g.drawString(font, clip(s.card.title, room), tx, sy + 6, 0xFFF3E3BF, false);
            int many = s.card.buttons.size(), bw0 = many == 1 ? font.width(s.card.buttons.getFirst().label) + 10 : 0;
            g.drawString(font, clip(s.card.sub, s.x + cw - tx - 8 - bw0), tx, sy + 19, 0xB8A888, false);
            for (Box b : boxes(s, sy, cw)) button(g, b.button, b.x, b.y, b.w, hover && over(mouseX, mouseY, b.x, b.y, b.w, BUTTON_H));
        }
        g.disableScissor();
        int all = content();
        if (all > view()) {
            int bar = Math.max(14, view() * view() / all), at = top + (view() - bar) * scroll / Math.max(1, all - view());
            g.fill(right() + 4, top, right() + 6, top + view(), 0x30FFFFFF);
            g.fill(right() + 4, at, right() + 6, at + bar, GOLD);
        }
        if (!tip.isEmpty()) g.renderTooltip(font, tip, mouseX, mouseY);
    }

    private net.minecraft.util.FormattedCharSequence clip(Component c, int room) {
        if (font.width(c) <= room) return c.getVisualOrderText();
        return net.minecraft.locale.Language.getInstance().getVisualOrder(net.minecraft.network.chat.FormattedText.composite(font.substrByWidth(c, Math.max(8, room - 6)), net.minecraft.network.chat.FormattedText.of("…")));
    }

    private List<Button> head() {
        List<Button> out = new ArrayList<>();
        if (reserve > 0) out.add(new Button(Component.translatable("message.rallyguard.campaign.stall.withdraw"), "/mercado retirar "));
        if (hand > 0) out.add(new Button(Component.translatable("message.rallyguard.campaign.stall.deposit", hand), "/mercado depositar"));
        return out;
    }

    private record Box(Button button, int x, int y, int w) {
    }

    private List<Box> boxes(Spot s, int sy, int cw) {
        List<Box> out = new ArrayList<>();
        int bx = s.x + cw - 4;
        boolean row = s.card.buttons.size() > 1;
        int by = row ? sy + CARD_H - 2 : sy + CARD_H - BUTTON_H - 3;
        for (int i = s.card.buttons.size() - 1; i >= 0; i--) {
            int bw = font.width(s.card.buttons.get(i).label) + 8;
            bx -= bw;
            out.add(new Box(s.card.buttons.get(i), bx, by, bw));
            bx -= 3;
        }
        return out;
    }

    private void button(GuiGraphics g, Button b, int bx, int by, int bw, boolean over) {
        g.fill(bx, by, bx + bw, by + BUTTON_H, over ? 0xFF7C5B28 : 0xFF4A371F);
        g.renderOutline(bx, by, bw, BUTTON_H, over ? 0xFFFFD98A : EDGE);
        g.drawCenteredString(font, b.label, bx + bw / 2, by + 3, 0xFFF6E8C8);
    }

    private static boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int bx = right();
        for (Button b : head()) {
            int bw = font.width(b.label) + 8;
            bx -= bw;
            if (over(mx, my, bx, y + 21, bw, BUTTON_H)) return press(b);
            bx -= 3;
        }
        for (int i = 0; i < pages.size(); i++) if (over(mx, my, x + 6, y + TOP + i * 23, TAB_W - 4, 21)) {
            click();
            tab = lastTab = i;
            scroll = 0;
            clamp();
            return true;
        }
        if (over(mx, my, left(), y + TOP, right() - left(), view())) for (Spot s : spots()) {
            int sy = y + TOP + s.y - scroll;
            for (Box b : boxes(s, sy, cardW())) if (over(mx, my, b.x, b.y, b.w, BUTTON_H)) return press(b.button);
        }
        return super.mouseClicked(mx, my, button);
    }

    private void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private boolean press(Button b) {
        click();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return true;
        if (b.run.endsWith(" ")) {
            mc.setScreen(new ChatScreen(b.run));
            return true;
        }
        mc.player.connection.sendCommand(b.run.substring(1));
        if (b.run.equals("/prisionero arena") || b.run.startsWith("/recompensa") || b.run.equals("/mercado valorar")) onClose(); // its answer is in the chat, or on the sand
        else mc.player.connection.sendCommand("mercado"); // and the counter again, as it is now
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        scroll -= (int) (dy * 20);
        clamp();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft != null && minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
