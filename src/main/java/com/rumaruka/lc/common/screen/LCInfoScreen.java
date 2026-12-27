package com.rumaruka.lc.common.screen;

import com.rumaruka.lc.common.menu.LCInfoMenu;
import com.rumaruka.lc.common.tiles.EnergyBusBE;
import com.rumaruka.lc.common.tiles.WirelessReceiverBE;
import com.rumaruka.lc.init.LCMenu;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** PORT (DJ3 1.21.1): GuiLightningReceiver, GuiRFProvider e GuiRFReceiver. */
public class LCInfoScreen extends AbstractContainerScreen<LCInfoMenu> {
    private static final int TEXT = 0x404040, RED = 0xC00000;
    private final boolean receiver;
    private final ResourceLocation texture;

    public LCInfoScreen(LCInfoMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.receiver = menu.getType() == LCMenu.WIRELESS_RECEIVER.get();
        this.texture = LCUtils.rl("textures/gui/container/" + (receiver ? "lpreceiver" : "lpcell") + ".png");
        this.imageHeight = menu.imageHeight;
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

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    private void line(GuiGraphics g, Component label, String value, int y, int color) {
        g.drawString(font, label, 24, y, TEXT, false);
        g.drawString(font, value, 151 - font.width(value), y, color, false);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        int y = 36;
        if (receiver) {
            double eff = (short) menu.get(WirelessReceiverBE.D_EFF) / 10000D;
            int state = menu.get(WirelessReceiverBE.D_STATE);
            if (eff > -1 && menu.join(WirelessReceiverBE.D_MAX) > 0) {
                double stored = menu.join(WirelessReceiverBE.D_POWER) / 10D;
                int max = menu.join(WirelessReceiverBE.D_MAX);
                g.fill(25, 17, 25 + (int) Math.min(125, stored / max * 125), 17 + 16, 0xFFFFFFFF);
                int x = menu.join(WirelessReceiverBE.D_X), ty = menu.join(WirelessReceiverBE.D_Y), z = menu.join(WirelessReceiverBE.D_Z);
                double dist = menu.get(WirelessReceiverBE.D_DIST) / 10D;
                line(g, Component.translatable("gui.lightningcraft.receiver.linked"), LCScreens.formatLE(stored) + " LE", y, TEXT);
                line(g, Component.translatable("gui.lightningcraft.cell.capacity"), max + " LE", y + 10, TEXT);
                line(g, Component.translatable("gui.lightningcraft.receiver.efficiency"), LCScreens.formatLE(eff * 100) + "%", y + 20, TEXT);
                line(g, Component.translatable("gui.lightningcraft.receiver.distance"), LCScreens.formatLE(dist) + "m", y + 30, TEXT);
                String pos = "x: " + x + ", y: " + ty + ", z: " + z;
                g.drawString(font, pos, 151 - font.width(pos), y + 40, 0x606060, false);
            } else if ((state & 1) != 0) {
                g.drawString(font, Component.translatable("gui.lightningcraft.receiver.out_of_range"), 24, y, RED, false);
            } else {
                g.drawString(font, Component.translatable("gui.lightningcraft.receiver.none"), 24, y, RED, false);
            }
            return;
        }
        int fe = menu.join(EnergyBusBE.D_FE);
        int le = menu.join(EnergyBusBE.D_LE);
        g.fill(25, 17, 25 + (int) ((float) fe / EnergyBusBE.CAPACITY * 125), 17 + 16, 0xFFFFFFFF);
        boolean ready = menu.getType() == LCMenu.RF_RECEIVER.get() && fe >= EnergyBusBE.fePerLE() * 1000;
        line(g, Component.translatable("gui.lightningcraft.energy.stored"), fe + " FE", y, ready ? 0x00C000 : TEXT);
        line(g, Component.translatable("gui.lightningcraft.cell.capacity"), EnergyBusBE.CAPACITY + " FE", y + 10, TEXT);
        line(g, Component.translatable("gui.lightningcraft.energy.cell"), le + " LE", y + 20, TEXT);
    }
}
