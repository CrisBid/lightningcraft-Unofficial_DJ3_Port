package com.rumaruka.lc.common.items.gear;

import com.rumaruka.lc.client.ClientLE;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;

import java.text.DecimalFormat;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): base dos itens que gastam LE do inventário (IInventoryLEUser do original): nome dourado
 * (a raridade "LE User"), linha "Requires LE" e a carga disponível no tooltip. Os métodos estáticos servem também
 * para as ferramentas Kinetic, que estendem as classes de ferramenta do jogo.
 */
public class LEUserItem extends Item {
    public static final DecimalFormat DF = new DecimalFormat("0.0");

    public LEUserItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return goldName(super.getName(stack));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    public static Component goldName(Component name) {
        return name.copy().withStyle(ChatFormatting.GOLD);
    }

    /**
     * Linhas "Requires LE" e "x LE available" (ou "No LE Source Found"). Devolve a carga disponível,
     * ou -1 se não houver bateria no inventário.
     */
    public static double addLETooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("lore.lightningcraft.inventoryleuser").withStyle(ChatFormatting.YELLOW));
        double charge = FMLEnvironment.dist.isClient() ? ClientLE.availablePower() : -1;
        if (charge < 0) {
            tooltip.add(Component.translatable("lore.lightningcraft.no_le_source").withStyle(ChatFormatting.RED));
        } else if (charge > 0) {
            tooltip.add(Component.translatable("lore.lightningcraft.le_available", DF.format(charge)).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("lore.lightningcraft.no_le_available").withStyle(ChatFormatting.RED));
        }
        return charge;
    }
}
