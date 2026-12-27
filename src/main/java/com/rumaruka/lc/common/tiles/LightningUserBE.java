package com.rumaruka.lc.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningUser do original.
 * Usa a energia de uma Lightning Cell encostada (cubo 3×3×3 em volta) ou, na fase 2b,
 * de um receptor sem fio ligado a um transmissor que tenha uma cell.
 */
public abstract class LightningUserBE extends LCBlockEntity {
    @Nullable
    protected LightningCellBE tileCell;
    /** Cópias para a tela; -1 no máximo quando não há cell. */
    public double cellPower;
    public double maxPower = -1;
    private double efficiency = -1;

    protected LightningUserBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Procura uma cell em volta e atualiza cellPower/maxPower/efficiency. */
    protected boolean hasLPCell() {
        if (level == null) return false;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-1, -1, -1), worldPosition.offset(1, 1, 1))) {
            if (p.equals(worldPosition)) continue;
            BlockEntity tile = level.getBlockEntity(p);
            if (tile instanceof LightningCellBE cell) {
                setCell(cell, 1.0);
                return true;
            }
        }
        LightningCellBE remote = findRemoteCell();
        if (remote != null) return true;
        tileCell = null;
        cellPower = 0;
        maxPower = -1;
        efficiency = -1;
        return false;
    }

    /**
     * Procura um receptor sem fio em volta ligado a um transmissor que tenha cell.
     * A eficiência passa a ser a do link (qualidade do transmissor menos a perda pela distância).
     */
    @Nullable
    protected LightningCellBE findRemoteCell() {
        if (level == null) return null;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-1, -1, -1), worldPosition.offset(1, 1, 1))) {
            if (p.equals(worldPosition)) continue;
            if (level.getBlockEntity(p) instanceof WirelessReceiverBE rx) {
                WirelessTransmitterBE tx = rx.transmitter();
                if (tx != null && rx.efficiency > 0 && tx.hasLPCell()) {
                    setCell(tx.tileCell, rx.efficiency);
                    return tx.tileCell;
                }
            }
        }
        return null;
    }

    protected void setCell(LightningCellBE cell, double efficiency) {
        this.tileCell = cell;
        this.cellPower = cell.getStoredPower();
        this.maxPower = cell.getMaxPower();
        this.efficiency = efficiency;
    }

    public double getEfficiency() {
        return efficiency;
    }

    protected boolean isRemotelyPowered() {
        return efficiency < 1;
    }

    protected boolean canDrawCellPower(double amount) {
        return tileCell != null && efficiency > 0 && cellPower >= amount / efficiency && tileCell.getStoredPower() >= amount / efficiency;
    }

    protected boolean canAddCellPower(double amount) {
        return tileCell != null && efficiency > 0 && cellPower + amount * efficiency <= maxPower
                && tileCell.getStoredPower() + amount * efficiency <= tileCell.getMaxPower();
    }

    public double getActualNeededPower(double amount) {
        return efficiency > 0 ? amount / efficiency : Double.NaN;
    }

    protected boolean drawCellPower(double amount) {
        if (!canDrawCellPower(amount)) return false;
        cellPower -= amount / efficiency;
        tileCell.setStoredPower(tileCell.getStoredPower() - amount / efficiency);
        return true;
    }

    protected boolean addCellPower(double amount) {
        if (!canAddCellPower(amount)) return false;
        cellPower += amount * efficiency;
        tileCell.setStoredPower(tileCell.getStoredPower() + amount * efficiency);
        return true;
    }
}
