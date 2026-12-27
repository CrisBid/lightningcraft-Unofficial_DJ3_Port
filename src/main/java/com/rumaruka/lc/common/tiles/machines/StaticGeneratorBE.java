package com.rumaruka.lc.common.tiles.machines;

import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.common.tiles.LightningCellBE;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * PORT (DJ3 1.21.1): TileEntityStaticGenerator ("Electrostatic Generator"). Consome um bloco a cada 10 ticks,
 * gastando 0,5 LE (25% das vezes) ou 0,01 LE, e acumula 0,8 de carga. Com 100 de carga chama um raio
 * sobre a cell encostada, que o absorve se tiver Air Terminal. Não funciona por receptor sem fio.
 */
public class StaticGeneratorBE extends LightningMachineBE {
    public static final int BURN_TIME = 10;
    public static final double CHARGE_PER_BLOCK = 0.8;
    public static final double CHANCE_OF_DRAIN = 0.25;
    private static final int[] SLOTS = {0};

    public double storedCharge;

    public StaticGeneratorBE(BlockPos pos, BlockState state) {
        super(LCTiles.STATIC_GENERATOR.get(), pos, state, 1);
    }

    @Override
    protected boolean work() {
        boolean save = false;
        if (burnTime > 0) burnTime--;
        if (burnTime == 0 && canGenerate()) {
            currentBurnTime = burnTime = BURN_TIME;
            save = true;
        }
        if (isBurning() && canGenerate()) {
            cookTime++;
            if (cookTime >= BURN_TIME) {
                cookTime = 0;
                generate();
                save = true;
            }
        } else {
            cookTime = 0;
        }
        return save;
    }

    private boolean canGenerate() {
        if (!hasLPCell() || isRemotelyPowered()) return false;
        ItemStack stack = inventory.getStackInSlot(0);
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem && tileCell.getStoredPower() >= 0.5;
    }

    private void generate() {
        if (!canGenerate() || level == null) return;
        drawCellPower(level.random.nextDouble() <= CHANCE_OF_DRAIN ? 0.5 : 0.01);
        storedCharge += CHARGE_PER_BLOCK;
        if (storedCharge >= 100 && cellPower < maxPower - LightningCellBE.STRIKE_POWER * tileCell.getEfficiency()) {
            LightningCellBE.summonVisualBolt(level, tileCell.getBlockPos().above());
            storedCharge = 0;
        }
        inventory.extractItem(0, 1, false);
    }

    @Override
    protected boolean isActive() {
        return cookTime > 0;
    }

    @Override
    protected int extraData(int index) {
        return index == 0 ? (int) Math.round(storedCharge * 10) : 0;
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        return stack.getItem() instanceof BlockItem;
    }

    @Override
    protected int outputSlot() {
        return -1;
    }

    @Override
    protected boolean canExtractSlot(int slot) {
        return false;
    }

    @Override
    protected int[] slotsForFace(@Nullable Direction side) {
        return SLOTS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("StoredCharge", storedCharge);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedCharge = tag.getDouble("StoredCharge");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new LightningMachineMenu(MachineLayout.STATIC_GENERATOR, id, inv, this);
    }
}
