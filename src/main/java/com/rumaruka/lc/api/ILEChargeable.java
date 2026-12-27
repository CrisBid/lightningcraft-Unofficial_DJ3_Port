package com.rumaruka.lc.api;

import net.minecraft.world.item.ItemStack;

/** Itens que a Lightning Charging Plate carrega (as baterias, na fase 3). Valores em LE. */
public interface ILEChargeable {
    double getStoredLE(ItemStack stack);

    double getMaxLE(ItemStack stack);

    void setStoredLE(ItemStack stack, double value);
}
