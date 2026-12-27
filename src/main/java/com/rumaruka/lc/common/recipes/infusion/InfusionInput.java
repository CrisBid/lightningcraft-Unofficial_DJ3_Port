package com.rumaruka.lc.common.recipes.infusion;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** PORT (DJ3 1.21.1): o item do centro (slot 0) e os 4 em volta (slots 1 a 4) da Infusion Table. */
public record InfusionInput(ItemStack infuse, ItemStack s1, ItemStack s2, ItemStack s3, ItemStack s4) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return switch (index) {
            case 0 -> infuse;
            case 1 -> s1;
            case 2 -> s2;
            case 3 -> s3;
            case 4 -> s4;
            default -> ItemStack.EMPTY;
        };
    }

    @Override
    public int size() {
        return 5;
    }

    /** Só conta o centro: o RecipeManager ignora entradas vazias, e o centro é obrigatório. */
    @Override
    public boolean isEmpty() {
        return infuse.isEmpty();
    }
}
