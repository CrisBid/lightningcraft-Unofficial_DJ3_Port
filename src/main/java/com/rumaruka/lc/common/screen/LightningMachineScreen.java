package com.rumaruka.lc.common.screen;

import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** PORT (DJ3 1.21.1): GuiLightningFurnace, GuiLightningCrusher e GuiLightningInfuser. */
public class LightningMachineScreen extends AbstractContainerScreen<LightningMachineMenu> {
    private static final int TEXT = 0x404040;
    private final ResourceLocation texture;
    private final MachineLayout layout;

    public LightningMachineScreen(LightningMachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.layout = menu.layout;
        this.texture = LCUtils.rl("textures/gui/container/" + layout.texture + ".png");
        this.imageHeight = layout.imageHeight;
        this.inventoryLabelY = imageHeight - 94;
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

    private int cookDuration() {
        return switch (layout) {
            case FURNACE -> 40;
            case CRUSHER -> 80;
            case INFUSER -> 600;
        };
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int progress = menu.cookTime() * 24 / cookDuration();
        if (layout == MachineLayout.INFUSER) {
            g.blit(texture, leftPos + 75, topPos + 40, 176, 14, progress + 1, 16);
            return;
        }
        if (menu.burnTime() > 0) {
            int current = menu.currentBurnTime() == 0 ? cookDuration() : menu.currentBurnTime();
            int flame = menu.burnTime() * 12 / current;
            g.blit(texture, leftPos + 56, topPos + 36 + 12 - flame, 176, 12 - flame, 14, flame + 2);
        }
        g.blit(texture, leftPos + 79, topPos + 34, 176, 14, progress + 1, 16);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        double power = menu.cellPower();
        int max = menu.maxPower();
        if (layout == MachineLayout.INFUSER) {
            double eff = menu.efficiency();
            double needed = menu.extra() > 0 && eff > 0 ? menu.extra() / eff : 0;
            Component need = needed > 0
                    ? Component.translatable("gui.lightningcraft.infuser.needed", LCScreens.formatLE(needed))
                    : Component.translatable("gui.lightningcraft.infuser.none");
            Component have = Component.translatable("gui.lightningcraft.infuser.available", LCScreens.formatLE(power));
            int color = power < needed || power == 0 ? 0xC00000 : TEXT;
            g.drawString(font, need, 119 - font.width(need) / 2, 60, color, false);
            g.drawString(font, have, 119 - font.width(have) / 2, 70, color, false);
            return;
        }
        int width = max > 0 ? (int) (power / max * 34) : 0;
        g.fill(47, 53, 47 + Math.min(34, width), 53 + 6, 0xFFFFFFFF);
        g.drawString(font, LCScreens.formatLE(power) + " LE", 46, 61, TEXT, false);
    }
}
