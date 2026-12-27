package com.rumaruka.lc.common.blocks;

import com.rumaruka.lc.api.ILightningUpgradable;
import com.rumaruka.lc.init.LCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Base dos blocos com tela do LightningCraft: abre o menu e devolve o Lightning Upgrade ao quebrar. */
public abstract class LCEntityBlock extends BaseEntityBlock {
    protected LCEntityBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof MenuProvider provider) {
            sp.openMenu(provider, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) dropExtras(level, pos, be);
            if (be instanceof ILightningUpgradable up && up.isUpgraded()) {
                popResource(level, pos, new ItemStack(LCItems.LIGHTNING_UPGRADE.get()));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** Itens extras ao quebrar (o inventário das máquinas). */
    protected void dropExtras(Level level, BlockPos pos, BlockEntity be) {
    }
}
