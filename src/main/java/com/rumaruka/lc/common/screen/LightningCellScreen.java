package com.rumaruka.lc.common.screen;

import com.rumaruka.lc.common.menu.LightningCellMenu;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** PORT (DJ3 1.21.1): GuiLightningCell. */
public class LightningCellScreen extends AbstractContainerScreen<LightningCellMenu> {
    private static final ResourceLocation TEXTURE = LCUtils.rl("textures/gui/container/lpcell.png");
    private static final int TEXT = 0x404040;

    public LightningCellScreen(LightningCellMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        double stored = menu.storedPower();
        int max = menu.maxPower();
        int width = max > 0 ? (int) (stored / max * 125) : 0;
        g.fill(25, 17, 25 + Math.min(125, width), 17 + 16, 0xFFFFFFFF);
        int y = 36;
        line(g, Component.translatable("gui.lightningcraft.cell.stored"), LCScreens.formatLE(stored) + " LE", y);
        line(g, Component.translatable("gui.lightningcraft.cell.capacity"), max + " LE", y + 10);
        line(g, Component.translatable("gui.lightningcraft.cell.efficiency"), menu.efficiencyPercent() + "%", y + 20);
    }

    private void line(GuiGraphics g, Component label, String value, int y) {
        g.drawString(font, label, 24, y, TEXT, false);
        g.drawString(font, value, 151 - font.width(value), y, TEXT, false);
    }
}
