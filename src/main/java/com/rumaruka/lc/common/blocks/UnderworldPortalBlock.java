package com.rumaruka.lc.common.blocks;

import com.mojang.serialization.MapCodec;
import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.common.world.UnderworldPortalForcer;
import com.rumaruka.lc.init.LCBlocks;
import com.rumaruka.lc.init.LCWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): PortalUnderworld do original.
 * <ul>
 *   <li>Moldura de Demonstone (2 a 21 por 2 a 21 por dentro), acesa pela Underworld Charge.</li>
 *   <li>Só jogadores atravessam, na hora (sem a espera do portal do Nether), como no original.</li>
 *   <li>O PortalStatus/cooldown por nome do jogador virou o cooldown de portal do vanilla,
 *       com o tempo da config "Portal Cooldown Time".</li>
 *   <li>Inquebrável, sem item, como no original.</li>
 * </ul>
 */
public class UnderworldPortalBlock extends Block implements Portal {
    public static final MapCodec<UnderworldPortalBlock> CODEC = simpleCodec(UnderworldPortalBlock::new);
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    private static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    public UnderworldPortalBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
    }

    /** Tenta acender um portal a partir desta posição (dentro da moldura). */
    public static boolean ignite(Level level, BlockPos pos) {
        if (!LCConfig.CONFIG.PORTAL_ENABLED.get()) return false;
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            Shape shape = new Shape(level, pos, axis);
            if (shape.isValid() && shape.count == 0) {
                shape.place();
                return true;
            }
        }
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        Shape shape = new Shape(level, pos, state.getValue(AXIS));
        if (!shape.isValid() || shape.count < shape.width * shape.height) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, pos, facingPos);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof Player && entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public int getPortalTransitionTime(ServerLevel level, Entity entity) {
        return 0;
    }

    @Nullable
    @Override
    public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
        var target = level.dimension() == LCWorld.UNDERWORLD ? Level.OVERWORLD : LCWorld.UNDERWORLD;
        ServerLevel dest = level.getServer().getLevel(target);
        if (dest == null) return null;
        return UnderworldPortalForcer.transition(level, dest, entity, pos);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (rand.nextInt(100) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, LCWorld.PORTAL_SOUND.get(),
                    SoundSource.AMBIENT, 0.5f, rand.nextFloat() * 0.4f + 0.8f, false);
        }
        for (int i = 0; i < 4; i++) {
            double x = pos.getX() + rand.nextDouble();
            double y = pos.getY() + rand.nextDouble();
            double z = pos.getZ() + rand.nextDouble();
            double vx = (rand.nextFloat() - 0.5) * 0.5;
            double vy = (rand.nextFloat() - 0.5) * 0.5;
            double vz = (rand.nextFloat() - 0.5) * 0.5;
            int j = rand.nextInt(2) * 2 - 1;
            if (!level.getBlockState(pos.west()).is(this) && !level.getBlockState(pos.east()).is(this)) {
                x = pos.getX() + 0.5 + 0.25 * j;
                vx = rand.nextFloat() * 2.0f * j;
            } else {
                z = pos.getZ() + 0.5 + 0.25 * j;
                vz = rand.nextFloat() * 2.0f * j;
            }
            level.addParticle(LCWorld.UNDER_PORTAL_PARTICLE.get(), x, y, z, vx, vy, vz);
        }
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    public static boolean isFrame(BlockState state) {
        return state.is(LCBlocks.DEMONSTONE.get());
    }

    /** O Size do original: acha a moldura de Demonstone em volta da posição. */
    public static class Shape {
        private final LevelAccessor level;
        private final Direction.Axis axis;
        private final Direction right, left;
        int count;
        @Nullable BlockPos bottomLeft;
        int width, height;

        public Shape(LevelAccessor level, BlockPos pos, Direction.Axis axis) {
            this.level = level;
            this.axis = axis;
            if (axis == Direction.Axis.X) {
                left = Direction.EAST;
                right = Direction.WEST;
            } else {
                left = Direction.NORTH;
                right = Direction.SOUTH;
            }
            BlockPos start = pos;
            while (pos.getY() > start.getY() - 21 && pos.getY() > level.getMinBuildHeight() && isEmpty(level.getBlockState(pos.below()))) {
                pos = pos.below();
            }
            int i = distanceUntilEdge(pos, left) - 1;
            if (i >= 0) {
                bottomLeft = pos.relative(left, i);
                width = distanceUntilEdge(bottomLeft, right);
                if (width < 2 || width > 21) {
                    bottomLeft = null;
                    width = 0;
                }
            }
            if (bottomLeft != null) height = calculateHeight();
        }

        private int distanceUntilEdge(BlockPos pos, Direction dir) {
            int i;
            for (i = 0; i < 22; i++) {
                BlockPos p = pos.relative(dir, i);
                if (!isEmpty(level.getBlockState(p)) || !isFrame(level.getBlockState(p.below()))) break;
            }
            return isFrame(level.getBlockState(pos.relative(dir, i))) ? i : 0;
        }

        private int calculateHeight() {
            outer:
            for (height = 0; height < 21; height++) {
                for (int i = 0; i < width; i++) {
                    BlockPos p = bottomLeft.relative(right, i).above(height);
                    BlockState st = level.getBlockState(p);
                    if (!isEmpty(st)) break outer;
                    if (st.is(LCBlocks.UNDER_PORTAL.get())) count++;
                    if (i == 0 && !isFrame(level.getBlockState(p.relative(left)))) break outer;
                    if (i == width - 1 && !isFrame(level.getBlockState(p.relative(right)))) break outer;
                }
            }
            for (int j = 0; j < width; j++) {
                if (!isFrame(level.getBlockState(bottomLeft.relative(right, j).above(height)))) {
                    height = 0;
                    break;
                }
            }
            if (height >= 2 && height <= 21) return height;
            bottomLeft = null;
            width = 0;
            return 0;
        }

        private static boolean isEmpty(BlockState st) {
            return st.isAir() || st.is(LCBlocks.UNDER_PORTAL.get());
        }

        public boolean isValid() {
            return bottomLeft != null && width >= 2 && width <= 21 && height >= 2 && height <= 21;
        }

        public void place() {
            BlockState portal = LCBlocks.UNDER_PORTAL.get().defaultBlockState().setValue(AXIS, axis);
            for (int i = 0; i < width; i++) {
                BlockPos p = bottomLeft.relative(right, i);
                for (int j = 0; j < height; j++) level.setBlock(p.above(j), portal, 18);
            }
        }
    }
}
