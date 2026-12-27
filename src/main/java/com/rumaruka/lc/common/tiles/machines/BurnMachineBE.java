package com.rumaruka.lc.common.tiles.machines;

import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Furnace e Crusher do original: um "burn" de {@code burnTime} ticks custa {@code energyUsage} LE
 * e processa dois itens (um a cada burnTime/2 ticks). Slot 0 entrada, slot 1 saída.
 */
public abstract class BurnMachineBE extends LightningMachineBE {
    private static final int[] TOP = {0}, BOTTOM = {1};

    private final MachineLayout layout;
    private final int burnDuration;
    private final double energyUsage;

    protected BurnMachineBE(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineLayout layout, int burnDuration, double energyUsage) {
        super(type, pos, state, 2);
        this.layout = layout;
        this.burnDuration = burnDuration;
        this.energyUsage = energyUsage;
    }

    /** Resultado para a entrada, ou vazio. */
    protected abstract ItemStack resultFor(ItemStack input);

    @Override
    protected boolean work() {
        boolean save = false;
        if (burnTime > 0) burnTime--;
        if (burnTime == 0 && canProcess()) {
            currentBurnTime = burnTime = burnDuration;
            drawCellPower(energyUsage);
            save = true;
        }
        if (isBurning() && canProcess()) {
            cookTime++;
            if (cookTime >= burnDuration / 2) {
                cookTime = 0;
                process();
                save = true;
            }
        } else {
            cookTime = 0;
        }
        return save;
    }

    private boolean canProcess() {
        if (!hasLPCell() || !canDrawCellPower(energyUsage)) return false;
        ItemStack input = inventory.getStackInSlot(0);
        if (input.isEmpty()) return false;
        ItemStack result = resultFor(input);
        return !result.isEmpty() && canOutput(result);
    }

    private void process() {
        ItemStack result = resultFor(inventory.getStackInSlot(0));
        if (result.isEmpty() || !canOutput(result)) return;
        output(result);
        inventory.extractItem(0, 1, false);
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        return slot == 0;
    }

    @Override
    protected int outputSlot() {
        return 1;
    }

    @Override
    protected int[] slotsForFace(@Nullable Direction side) {
        return side == Direction.DOWN ? BOTTOM : TOP;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new LightningMachineMenu(layout, id, inv, this);
    }
}
