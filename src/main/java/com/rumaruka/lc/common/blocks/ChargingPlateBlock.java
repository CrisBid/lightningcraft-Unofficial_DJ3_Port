package com.rumaruka.lc.common.blocks;

import com.rumaruka.lc.common.tiles.ChargingPlateBE;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.jetbrains.annotations.Nullable;

/** PORT (DJ3 1.21.1): BlockChargingPlate, uma placa de pressão de ferro (sensível a mobs) com block entity. */
public class ChargingPlateBlock extends PressurePlateBlock implements EntityBlock {
    public ChargingPlateBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChargingPlateBE(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != LCTiles.CHARGING_PLATE.get()) return null;
        return (lvl, pos, st, be) -> ChargingPlateBE.serverTick(lvl, pos, st, (ChargingPlateBE) be);
    }
}
