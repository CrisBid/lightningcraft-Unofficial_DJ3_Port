package com.rumaruka.lc.common.screen;

import com.rumaruka.lc.common.menu.CannonMenu;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** PORT (DJ3 1.21.1): GuiLightningCannon. */
public class CannonScreen extends AbstractContainerScreen<CannonMenu> {
    private static final ResourceLocation TEXTURE = LCUtils.rl("textures/gui/container/lpcannon.png");
    private static final int TEXT = 0x404040, RED = 0xC00000;
    private Button modeButton;

    public CannonScreen(CannonMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageHeight = CannonMenu.IMAGE_HEIGHT;
        this.inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        modeButton = addRenderableWidget(Button.builder(menu.mode().label(), b -> {
            if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
        }).bounds(leftPos + 10, topPos + 34, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        modeButton.setMessage(menu.mode().label());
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
        g.drawString(font, Component.translatable("gui.lightningcraft.cannon.operating_mode"), 10, 24, TEXT, false);
        double need = menu.needed(), have = menu.available();
        int color = have < need || need < 0 ? RED : TEXT;
        if (need >= 0) g.drawString(font, Component.translatable("gui.lightningcraft.cannon.needed", LCScreens.formatLE(need)), 10, 70, color, false);
        g.drawString(font, Component.translatable("gui.lightningcraft.cannon.available", LCScreens.formatLE(have)), 10, 80, color, false);
    }
}
