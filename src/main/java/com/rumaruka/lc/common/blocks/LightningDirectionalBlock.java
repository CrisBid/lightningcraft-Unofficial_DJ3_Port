package com.rumaruka.lc.common.blocks;

import com.mojang.serialization.MapCodec;
import com.rumaruka.lc.common.tiles.LightningBreakerBE;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/** PORT (DJ3 1.21.1): BlockLightningBreaker e BlockLightningMiner, que apontam para os 6 lados (a frente olha para o jogador). */
public class LightningDirectionalBlock extends LCEntityBlock {
    public static final DirectionProperty FACING = DirectionalBlock.FACING;

    private final Supplier<? extends BlockEntityType<?>> type;
    private final BiFunction<BlockPos, BlockState, ? extends BlockEntity> factory;
    private final MapCodec<LightningDirectionalBlock> codec;

    public LightningDirectionalBlock(Properties properties, Supplier<? extends BlockEntityType<?>> type,
                                     BiFunction<BlockPos, BlockState, ? extends BlockEntity> factory) {
        super(properties);
        this.type = type;
        this.factory = factory;
        this.codec = simpleCodec(p -> new LightningDirectionalBlock(p, type, factory));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof MenuProvider ? super.useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide || blockEntityType != type.get()) return null;
        return (lvl, pos, st, be) -> {
            if (be instanceof LightningMachineBE machine) LightningMachineBE.serverTick(lvl, pos, st, machine);
            else if (be instanceof LightningBreakerBE breaker) LightningBreakerBE.serverTick(lvl, pos, st, breaker);
        };
    }

    @Override
    protected void dropExtras(Level level, BlockPos pos, BlockEntity be) {
        if (be instanceof LightningMachineBE machine) machine.dropContents();
    }
}
