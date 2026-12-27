package com.rumaruka.lc.common.tiles.machines;

import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.common.recipes.crusher.LightningCrusherRecipe;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** PORT (DJ3 1.21.1): TileEntityLightningCrusher. 5 LE a cada 160 ticks, um item a cada 80. */
public class LightningCrusherBE extends BurnMachineBE {
    public static final int BURN_TIME = 160;
    public static final double ENERGY = 5;

    /** Último resultado calculado, para não procurar receitas e tags todo tick. */
    private ItemStack cachedInput = ItemStack.EMPTY;
    private ItemStack cachedResult = ItemStack.EMPTY;

    public LightningCrusherBE(BlockPos pos, BlockState state) {
        super(LCTiles.LIGHTNING_CRUSHER.get(), pos, state, MachineLayout.CRUSHER, BURN_TIME, ENERGY);
    }

    @Override
    protected boolean isActive() {
        return cookTime > 0;
    }

    @Override
    protected ItemStack resultFor(ItemStack input) {
        if (level == null) return ItemStack.EMPTY;
        if (!ItemStack.isSameItemSameComponents(input, cachedInput)) {
            cachedInput = input.copyWithCount(1);
            cachedResult = LightningCrusherRecipe.getCrushingResult(level, input);
        }
        return cachedResult.copy();
    }
}
