package com.rumaruka.lc.common.items.gear;

import com.rumaruka.lc.common.config.LCConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.List;

/** PORT (DJ3 1.21.1): as linhas de LCText usadas nos tooltips das ferramentas, armas e armaduras. */
public final class GearLore {
    private GearLore() {
    }

    public static Component lore(String key, ChatFormatting color) {
        return Component.translatable("lore.lightningcraft." + key).withStyle(color);
    }

    /** "Auto-Repair I" dos itens Mystic. */
    public static void autoRepair(GearTier tier, List<Component> tooltip) {
        if (tier != null && tier.isMystic()) tooltip.add(lore("autorepair_1", ChatFormatting.GREEN));
    }

    /** Autofundição e Fortuna extra das picaretas, machados e pás Skyfather e Mystic (sem Toque Suave). */
    public static void autoSmelt(ItemStack stack, GearTier tier, List<Component> tooltip) {
        if (tier == null || !tier.isSky() || hasSilkTouch(stack)) return;
        if (LCConfig.CONFIG.AUTO_SMELT.get()) tooltip.add(lore("autosmelt", ChatFormatting.RED));
        if (tier.isMystic()) tooltip.add(lore("fortunebonus", ChatFormatting.BLUE));
    }

    public static boolean hasSilkTouch(ItemStack stack) {
        ItemEnchantments ench = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        return ench.keySet().stream().anyMatch(h -> h.is(Enchantments.SILK_TOUCH));
    }
}
