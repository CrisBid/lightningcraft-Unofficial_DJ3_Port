package com.rumaruka.lc.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * PORT (DJ3 1.21.1): BlockAirTerminal do original, um bloco por metal.
 * Em cima de uma Lightning Cell, define quanto de cada raio absorvido vira LE.
 */
public class AirTerminalBlock extends Block {
    public enum Metal {
        IRON("iron", 0.30, 197, 197, 197),
        STEEL("steel", 0.35, 133, 133, 133),
        LEAD("lead", 0.40, 98, 111, 119),
        TIN("tin", 0.50, 216, 213, 203),
        ALUMINUM("aluminum", 0.60, 227, 227, 227),
        GOLD("gold", 0.70, 232, 206, 95),
        COPPER("copper", 0.75, 234, 134, 46),
        ELECTRICIUM("electricium", 0.90, 179, 255, 255),
        SKYFATHER("skyfather", 1.00, 44, 44, 44),
        MYSTIC("mystic", 1.10, 174, 43, 30);

        public final String id;
        public final double efficiency;
        /** Cor ARGB usada no tint do modelo. */
        public final int color;

        Metal(String id, double efficiency, int r, int g, int b) {
            this.id = id;
            this.efficiency = efficiency;
            this.color = 0xFF000000 | (r << 16) | (g << 8) | b;
        }
    }

    private static final VoxelShape SHAPE = Block.box(3.2, 0, 3.2, 12.8, 15, 12.8);

    public final Metal metal;

    public AirTerminalBlock(Metal metal, Properties properties) {
        super(properties);
        this.metal = metal;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
