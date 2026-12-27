package com.rumaruka.lc.common.items.gear;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * PORT (DJ3 1.21.1): o mysticFortuneIncrease do ToolEvents original. As ferramentas Mystic contam como se
 * tivessem Fortuna +2 (ToolEvents.mysticBonus). Na 1.21 isso entra pelos ganchos de encantamento do NeoForge,
 * que as tabelas de loot consultam; o componente de encantamentos do item não muda.
 */
public final class MysticFortune {
    public static final int BONUS = 2;

    private MysticFortune() {
    }

    public static int level(int base, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.FORTUNE) ? base + BONUS : base;
    }

    public static ItemEnchantments all(ItemEnchantments base, HolderLookup.RegistryLookup<Enchantment> lookup) {
        return lookup.get(Enchantments.FORTUNE).map(fortune -> {
            ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(base);
            m.set(fortune, base.getLevel(fortune) + BONUS);
            return m.toImmutable();
        }).orElse(base);
    }
}
