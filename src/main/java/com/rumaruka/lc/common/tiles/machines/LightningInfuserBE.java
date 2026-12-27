package com.rumaruka.lc.common.tiles.machines;

import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.common.recipes.infusion.InfusionInput;
import com.rumaruka.lc.common.recipes.infusion.LightningInfusionRecipe;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import com.rumaruka.lc.init.LCRecipes;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningInfuser. Centro (0), quatro em volta (1..4), saída (5).
 * Cada infusão leva 600 ticks e o custo em LE é cobrado no fim.
 */
public class LightningInfuserBE extends LightningMachineBE {
    public static final int BURN_TIME = 600;
    private static final int OUTPUT = 5;
    private static final int[] TOP = {0}, BOTTOM = {OUTPUT}, SIDES = {1, 2, 3, 4};

    public int infusionCost;

    public LightningInfuserBE(BlockPos pos, BlockState state) {
        super(LCTiles.LIGHTNING_INFUSER.get(), pos, state, 6);
    }

    private InfusionInput input() {
        return new InfusionInput(inventory.getStackInSlot(0), inventory.getStackInSlot(1), inventory.getStackInSlot(2),
                inventory.getStackInSlot(3), inventory.getStackInSlot(4));
    }

    private Optional<RecipeHolder<LightningInfusionRecipe>> findRecipe(InfusionInput in) {
        if (level == null || in.isEmpty()) return Optional.empty();
        return level.getRecipeManager().getRecipeFor(LCRecipes.INFUSION_TYPE.get(), in, level);
    }

    @Override
    protected boolean work() {
        boolean save = false;
        if (burnTime > 0) burnTime--;
        if (burnTime == 0 && canInfuse()) {
            currentBurnTime = burnTime = BURN_TIME;
            save = true;
        }
        if (isBurning() && canInfuse()) {
            cookTime++;
            if (cookTime >= BURN_TIME) {
                cookTime = 0;
                infuse();
                save = true;
            }
        } else {
            cookTime = 0;
        }
        return save;
    }

    private boolean canInfuse() {
        infusionCost = 0;
        if (!hasLPCell()) return false;
        InfusionInput in = input();
        var recipe = findRecipe(in);
        if (recipe.isEmpty()) return false;
        infusionCost = recipe.get().value().cost();
        if (infusionCost <= 0 || !canDrawCellPower(infusionCost)) return false;
        return canOutput(recipe.get().value().assemble(in, level.registryAccess()));
    }

    private void infuse() {
        InfusionInput in = input();
        var recipe = findRecipe(in);
        if (recipe.isEmpty()) return;
        ItemStack result = recipe.get().value().assemble(in, level.registryAccess());
        if (!canOutput(result) || !drawCellPower(recipe.get().value().cost())) return;
        output(result);
        for (int i = 0; i < OUTPUT; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) inventory.extractItem(i, 1, false);
        }
    }

    @Override
    protected boolean isActive() {
        return cookTime > 0;
    }

    @Override
    protected int extraData(int index) {
        return index == 0 ? infusionCost : 0;
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        return slot != OUTPUT;
    }

    @Override
    protected int outputSlot() {
        return OUTPUT;
    }

    @Override
    protected int[] slotsForFace(@Nullable Direction side) {
        return side == Direction.UP ? TOP : side == Direction.DOWN ? BOTTOM : SIDES;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new LightningMachineMenu(MachineLayout.INFUSER, id, inv, this);
    }
}
