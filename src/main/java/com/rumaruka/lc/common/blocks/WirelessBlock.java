package com.rumaruka.lc.common.blocks;

import com.mojang.serialization.MapCodec;
import com.rumaruka.lc.common.tiles.WirelessReceiverBE;
import com.rumaruka.lc.common.tiles.WirelessTransmitterBE;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** PORT (DJ3 1.21.1): BlockWireless do original (wireless_block:0..5), um bloco por tier. */
public class WirelessBlock extends LCEntityBlock {
    public enum Tier {
        TX_1(true, 32, 0.45, 0), TX_2(true, 48, 0.65, 0), TX_3(true, 64, 0.95, 0),
        RX_1(false, 0, 0, 0.00025), RX_2(false, 0, 0, 0.00015), RX_3(false, 0, 0, 0.000075);

        public final boolean transmitter;
        /** Alcance em blocos e qualidade (eficiência máxima) do transmissor. */
        public final double range, quality;
        /** Perda de eficiência por bloco² de distância no receptor. */
        public final double rolloff;

        Tier(boolean transmitter, double range, double quality, double rolloff) {
            this.transmitter = transmitter;
            this.range = range;
            this.quality = quality;
            this.rolloff = rolloff;
        }
    }

    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 10, 16), Block.box(4, 10, 4, 12, 11, 12),
            Block.box(7, 11, 7, 9, 16, 9));

    public final Tier tier;
    private final MapCodec<WirelessBlock> codec;

    public WirelessBlock(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        this.codec = simpleCodec(p -> new WirelessBlock(tier, p));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // só o receptor tem tela
        return tier.transmitter ? InteractionResult.PASS : super.useWithoutItem(state, level, pos, player, hit);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return tier.transmitter ? new WirelessTransmitterBE(pos, state) : new WirelessReceiverBE(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || tier.transmitter) return null;
        return createTickerHelper(type, LCTiles.WIRELESS_RECEIVER.get(), WirelessReceiverBE::serverTick);
    }
}
