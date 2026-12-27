package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** PORT (DJ3 1.21.1): TileEntityLightningBreaker. A cada 10 ticks quebra o bloco da frente por 0,3 LE; para com redstone. */
public class LightningBreakerBE extends LightningUserBE {
    public static final int BREAK_INTERVAL = 10;
    public static final double BREAK_LE = 0.3;

    public LightningBreakerBE(BlockPos pos, BlockState state) {
        super(LCTiles.LIGHTNING_BREAKER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightningBreakerBE breaker) {
        if (level.getGameTime() % BREAK_INTERVAL != 0 || level.hasNeighborSignal(pos)) return;
        if (!breaker.hasLPCell() || !breaker.canDrawCellPower(BREAK_LE)) return;
        BlockPos target = pos.relative(state.getValue(DirectionalBlock.FACING));
        if (canBreak(level, target) && level.destroyBlock(target, true)) {
            breaker.drawCellPower(BREAK_LE);
            breaker.setChanged();
        }
    }

    /** Não quebra ar, fluidos nem blocos indestrutíveis. */
    public static boolean canBreak(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && state.getDestroySpeed(level, pos) >= 0 && !(state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock);
    }
}
