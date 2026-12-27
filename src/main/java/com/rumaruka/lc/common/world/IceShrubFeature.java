package com.rumaruka.lc.common.world;

import com.mojang.serialization.Codec;
import com.rumaruka.lc.init.LCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** PORT (DJ3 1.21.1): WorldGenIceShrub do original, um arbusto de gelo compactado sobre understone. */
public class IceShrubFeature extends Feature<NoneFeatureConfiguration> {
    public IceShrubFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos pos = ctx.origin();
        while (pos.getY() > level.getMinBuildHeight()) {
            BlockState st = level.getBlockState(pos);
            if (!st.isAir() && !st.is(BlockTags.LEAVES)) break;
            pos = pos.below();
        }
        if (!level.getBlockState(pos).is(LCBlocks.UNDERSTONE.get())) return false;
        pos = pos.above();
        BlockState ice = Blocks.PACKED_ICE.defaultBlockState();
        setBlock(level, pos, ice);
        for (int y = pos.getY(); y <= pos.getY() + 2; y++) {
            int k = 2 - (y - pos.getY());
            for (int x = pos.getX() - k; x <= pos.getX() + k; x++) {
                for (int z = pos.getZ() - k; z <= pos.getZ() + k; z++) {
                    if (Math.abs(x - pos.getX()) != k || Math.abs(z - pos.getZ()) != k || rand.nextInt(2) != 0) {
                        BlockPos p = new BlockPos(x, y, z);
                        BlockState st = level.getBlockState(p);
                        if (st.isAir() || st.is(BlockTags.LEAVES) || st.canBeReplaced()) setBlock(level, p, ice);
                    }
                }
            }
        }
        return true;
    }
}
