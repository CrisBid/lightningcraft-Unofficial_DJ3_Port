package com.rumaruka.lc.common.tiles.machines;

import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/** PORT (DJ3 1.21.1): TileEntityLightningFurnace. 1 LE a cada 80 ticks, um item a cada 40, com as receitas da fornalha. */
public class LightningFurnaceBE extends BurnMachineBE {
    public static final int BURN_TIME = 80;
    public static final double ENERGY = 1;

    public LightningFurnaceBE(BlockPos pos, BlockState state) {
        super(LCTiles.LIGHTNING_FURNACE.get(), pos, state, MachineLayout.FURNACE, BURN_TIME, ENERGY);
    }

    @Override
    protected ItemStack resultFor(ItemStack input) {
        if (level == null) return ItemStack.EMPTY;
        SingleRecipeInput in = new SingleRecipeInput(input);
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, in, level)
                .map(r -> r.value().assemble(in, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }
}
