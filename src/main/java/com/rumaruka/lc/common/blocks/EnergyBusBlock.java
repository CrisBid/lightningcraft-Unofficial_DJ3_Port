package com.rumaruka.lc.common.blocks;

import com.mojang.serialization.MapCodec;
import com.rumaruka.lc.common.tiles.EnergyBusBE;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** PORT (DJ3 1.21.1): rf_provider (LE → FE) e rf_receiver (FE → LE). */
public class EnergyBusBlock extends LCEntityBlock {
    public final boolean provider;
    private final MapCodec<EnergyBusBlock> codec;

    public EnergyBusBlock(boolean provider, Properties properties) {
        super(properties);
        this.provider = provider;
        this.codec = simpleCodec(p -> new EnergyBusBlock(provider, p));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return provider ? EnergyBusBE.provider(pos, state) : EnergyBusBE.receiver(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, provider ? LCTiles.RF_PROVIDER.get() : LCTiles.RF_RECEIVER.get(), EnergyBusBE::serverTick);
    }
}
