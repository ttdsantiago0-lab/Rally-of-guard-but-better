package net.hfstack.rallyguard.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * Ported from the Forge 1.20.1 {@code HireGuardScreen}. Pure client-side vanilla GUI code -
 * no ownership/networking logic lives here, only the {@link #renderBackground} override
 * signature changed between MC 1.20.1 and 1.21.1 (see below); everything else is unchanged.
 */
public class HireGuardScreen extends AbstractContainerScreen<HireGuardMenu> {

    private Button hireButton;

    public HireGuardScreen(HireGuardMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 320;
        this.imageHeight = 110;
    }

    @Override
    protected void init() {
        super.init();

        // hide default labels
        this.inventoryLabelX = Integer.MAX_VALUE / 2;
        this.inventoryLabelY = -1000;
        this.titleLabelX = Integer.MAX_VALUE / 2;

        int y = (this.height - this.imageHeight) / 2;

        this.hireButton = Button.builder(
                Component.translatable("gui.rallyguard.hire.button"),
                b -> {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
                    }
                }
        ).bounds(this.width / 2 - 50, y + 66, 100, 20).build();

        this.addRenderableWidget(this.hireButton);
    }

    /**
     * Don't darken the world behind the screen.
     * <p>
     * Forge -&gt; NeoForge/MC 1.21.1: {@code Screen.renderBackground} gained two extra
     * parameters (mouseX, mouseY) between MC 1.20.1 and 1.21.1 - verified against the real
     * 1.21.1 {@code AbstractContainerScreen} API. The overridden behavior (do nothing) is
     * unchanged; only the signature needed updating.
     */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // 1.21.1 draws a container's panel from here: with nothing in it nobody ever saw the price (found 2026-12-31)
        this.renderBg(g, partialTick, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        this.renderTooltip(g, mouseX, mouseY);
    }

    /**
     * Simple panel + centered wrapped text.
     */
    @Override
    protected void renderBg(GuiGraphics g, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        int bg = 0xF0101010;
        g.fill(x, y, x + this.imageWidth, y + this.imageHeight, bg);

        int border = 0xFFFFFFFF;
        g.fill(x, y, x + this.imageWidth, y + 1, border);
        g.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, border);
        g.fill(x, y, x + 1, y + this.imageHeight, border);
        g.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, border);

        // Title
        String title = Component.translatable("gui.rallyguard.hire.title").getString();
        int tw = this.font.width(title);
        g.drawString(this.font, title, (this.width - tw) / 2, y + 10, 0xFFFFFF, true);

        // Body with wrap (respects \n)
        Component body = Component.translatable("gui.rallyguard.hire.body");
        int maxTextWidth = this.imageWidth - 24;
        List<FormattedCharSequence> lines = this.font.split(body, maxTextWidth);

        int lineY = y + 36;
        for (FormattedCharSequence seq : lines) {
            int w = this.font.width(seq);
            int lineX = this.width / 2 - (w / 2);
            g.drawString(this.font, seq, lineX, lineY, 0xFFFFFF, true);
            lineY += this.font.lineHeight + 2;
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // intentionally empty
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
