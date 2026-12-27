package com.rumaruka.lc.common.screen;

import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.common.tiles.machines.LightningMinerBE;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * PORT (DJ3 1.21.1): GuiLightningFurnace, GuiLightningCrusher, GuiLightningInfuser, GuiStaticGenerator,
 * GuiLightningMiner e GuiEnchReallocator.
 */
public class LightningMachineScreen extends AbstractContainerScreen<LightningMachineMenu> {
    private static final int TEXT = 0x404040, RED = 0xC00000;
    private final ResourceLocation texture;
    private final MachineLayout layout;
    @Nullable
    private Button modeButton, replaceButton, actionButton;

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
        if (layout == MachineLayout.MINER) {
            modeButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(0)).bounds(leftPos + 8, topPos + 54, 77, 20).build());
            replaceButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(1))
                    .bounds(leftPos + imageWidth - 8 - 77, topPos + 54, 77, 20).build());
        } else if (layout == MachineLayout.REALLOCATOR) {
            actionButton = addRenderableWidget(Button.builder(Component.empty(), b -> click(menu.cookTime() > 0 ? 0 : 1))
                    .bounds(leftPos + imageWidth - 64, topPos + 82, 60, 20).build());
        }
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (modeButton != null && replaceButton != null) {
            String mode = LightningMinerBE.Mode.byId(menu.extra(0)).name().toLowerCase(Locale.ROOT);
            modeButton.setMessage(Component.translatable("gui.lightningcraft.miner.mode." + mode));
            replaceButton.setMessage(Component.translatable(menu.extra(1) == 1 ? "gui.yes" : "gui.no"));
        }
        if (actionButton != null) {
            boolean running = menu.cookTime() > 0;
            actionButton.setMessage(Component.translatable(running ? "gui.cancel" : "gui.lightningcraft.reallocator.start"));
            int lp = menu.extra(1), xp = menu.extra(2);
            double eff = menu.efficiency();
            double needed = eff > 0 ? lp / eff : 0;
            boolean hasXp = minecraft != null && minecraft.player != null && (minecraft.player.getAbilities().instabuild || minecraft.player.experienceLevel >= xp);
            actionButton.visible = running || (menu.extra(0) > 0 && lp > 0 && eff > 0 && menu.cellPower() >= needed && hasXp);
        }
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
            case STATIC_GENERATOR -> 10;
            case MINER -> 1;
            case REALLOCATOR -> 200;
        };
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int progress = menu.cookTime() * 24 / cookDuration();
        switch (layout) {
            case INFUSER -> g.blit(texture, leftPos + 75, topPos + 40, 176, 14, progress + 1, 16);
            case FURNACE, CRUSHER, STATIC_GENERATOR -> {
                if (menu.burnTime() > 0) {
                    int current = menu.currentBurnTime() == 0 ? cookDuration() : menu.currentBurnTime();
                    int flame = menu.burnTime() * 12 / current;
                    g.blit(texture, leftPos + 56, topPos + 36 + 12 - flame, 176, 12 - flame, 14, flame + 2);
                }
                g.blit(texture, leftPos + 79, topPos + 34, 176, 14, progress + 1, 16);
            }
            default -> {
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        double power = menu.cellPower();
        int max = menu.maxPower();
        double eff = menu.efficiency();
        switch (layout) {
            case INFUSER -> {
                double needed = menu.extra(0) > 0 && eff > 0 ? menu.extra(0) / eff : 0;
                Component need = needed > 0
                        ? Component.translatable("gui.lightningcraft.infuser.needed", LCScreens.formatLE(needed))
                        : Component.translatable("gui.lightningcraft.infuser.none");
                Component have = Component.translatable("gui.lightningcraft.infuser.available", LCScreens.formatLE(power));
                int color = power < needed || power == 0 ? RED : TEXT;
                g.drawString(font, need, 119 - font.width(need) / 2, 60, color, false);
                g.drawString(font, have, 119 - font.width(have) / 2, 70, color, false);
            }
            case MINER -> {
                g.drawString(font, Component.translatable("gui.lightningcraft.miner.mode"), 8, 45, TEXT, false);
                Component replace = Component.translatable("gui.lightningcraft.miner.replace");
                g.drawString(font, replace, imageWidth - 8 - 77, 45, TEXT, false);
                double cost = LightningMinerBE.Mode.byId(menu.extra(0)).cost;
                double needed = eff > 0 ? cost / eff : 0;
                Component need = eff > 0
                        ? Component.translatable("gui.lightningcraft.infuser.needed", LCScreens.formatLE(needed))
                        : Component.translatable("gui.lightningcraft.no_source");
                Component have = Component.translatable("gui.lightningcraft.infuser.available", LCScreens.formatLE(power));
                int color = power < needed || power == 0 ? RED : TEXT;
                g.drawString(font, need, imageWidth - font.width(need) - 8, 85, color, false);
                g.drawString(font, have, imageWidth - font.width(have) - 8, 95, color, false);
            }
            case REALLOCATOR -> {
                int n = menu.extra(0), lp = menu.extra(1), xp = menu.extra(2);
                double needed = lp > 0 && eff > 0 ? lp / eff : 0;
                if (n > 0) {
                    g.drawString(font, Component.translatable("gui.lightningcraft.reallocator.will"), 60, 20, TEXT, false);
                    g.drawString(font, Component.translatable(n > 1 ? "gui.lightningcraft.reallocator.enchantments" : "gui.lightningcraft.reallocator.enchantment", n), 60, 30, TEXT, false);
                } else {
                    g.drawString(font, Component.translatable("gui.lightningcraft.reallocator.none"), 60, 20, TEXT, false);
                    g.drawString(font, Component.translatable("gui.lightningcraft.reallocator.available"), 60, 30, TEXT, false);
                }
                int colorLP = power < needed || power == 0 ? RED : TEXT;
                boolean hasXp = minecraft != null && minecraft.player != null && (minecraft.player.getAbilities().instabuild || minecraft.player.experienceLevel >= xp);
                if (needed > 0) {
                    g.drawString(font, Component.translatable("gui.lightningcraft.reallocator.xp", xp), 60, 50, hasXp ? TEXT : RED, false);
                    g.drawString(font, Component.translatable("gui.lightningcraft.infuser.needed", LCScreens.formatLE(needed)), 60, 60, colorLP, false);
                } else {
                    g.drawString(font, Component.translatable("gui.lightningcraft.reallocator.no_item"), 60, 60, colorLP, false);
                }
                g.drawString(font, Component.translatable("gui.lightningcraft.infuser.available", LCScreens.formatLE(power)), 60, 70, colorLP, false);
            }
            default -> {
                int width = max > 0 ? (int) (power / max * 34) : 0;
                g.fill(47, 53, 47 + Math.min(34, width), 53 + 6, 0xFFFFFFFF);
                g.drawString(font, LCScreens.formatLE(power) + " LE", 46, 61, TEXT, false);
                if (layout == MachineLayout.STATIC_GENERATOR) {
                    double charge = menu.extra(0) / 10D;
                    g.fill(112, 40, 112 + (int) Math.min(34, charge / 100 * 34), 40 + 6, 0xFFFFFFFF);
                    g.drawString(font, LCScreens.formatLE(charge) + " C", 111, 48, TEXT, false);
                }
            }
        }
    }
}
