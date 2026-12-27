package com.rumaruka.lc.common.blocks;

import com.mojang.serialization.MapCodec;
import com.rumaruka.lc.common.tiles.LightningCellBE;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** PORT (DJ3 1.21.1): BlockLightningCell do original, um bloco por tier. */
public class LightningCellBlock extends LCEntityBlock {
    public enum Tier {
        BASIC(1000), ADVANCED(5000), MYSTIC(20000), CREATIVE(100000);

        public final double maxPower;

        Tier(double maxPower) {
            this.maxPower = maxPower;
        }
    }

    public final Tier tier;
    private final MapCodec<LightningCellBlock> codec;

    public LightningCellBlock(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        this.codec = simpleCodec(p -> new LightningCellBlock(tier, p));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LightningCellBE(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, LCTiles.LIGHTNING_CELL.get(), LightningCellBE::serverTick);
    }
}
