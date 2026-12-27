package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.common.blocks.WirelessBlock;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningTransmitter. Fica encostado numa cell e é a ponta "de cá" do link sem fio.
 * Alcance e qualidade vêm do tier do bloco.
 */
public class WirelessTransmitterBE extends LightningUserBE {
    public WirelessTransmitterBE(BlockPos pos, BlockState state) {
        super(LCTiles.WIRELESS_TRANSMITTER.get(), pos, state);
    }

    public WirelessBlock.Tier tier() {
        return getBlockState().getBlock() instanceof WirelessBlock w ? w.tier : WirelessBlock.Tier.TX_1;
    }

    /** Um transmissor só usa cell encostada, nunca outro receptor. */
    @Nullable
    @Override
    protected LightningCellBE findRemoteCell() {
        return null;
    }

    @Override
    protected boolean hasLPCell() {
        return super.hasLPCell();
    }
}
