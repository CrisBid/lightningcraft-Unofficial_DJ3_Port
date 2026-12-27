package com.rumaruka.lc.common.world;

import com.mojang.serialization.Codec;
import com.rumaruka.lc.init.LCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * PORT (DJ3 1.21.1): WorldGenUnderworldLight do original. Troca o chão (understone, pedra ou grama)
 * embaixo de pontos de ar por Underworld Lanterns, em 64 tentativas num raio de 8.
 * No original a condição tinha um erro de precedência que trocava pedra e grama mesmo sem ar em cima;
 * aqui o bloco de cima precisa ser ar nos três casos.
 */
public class UnderworldLightFeature extends Feature<NoneFeatureConfiguration> {
    public UnderworldLightFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos origin = ctx.origin();
        BlockState light = LCBlocks.UNDERWORLD_LANTERN.get().defaultBlockState();
        boolean placed = false;
        for (int i = 0; i < 64; i++) {
            BlockPos p = origin.offset(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8));
            if (!level.isEmptyBlock(p)) continue;
            BlockState below = level.getBlockState(p.below());
            if (below.is(LCBlocks.UNDERSTONE.get()) || below.is(Blocks.STONE) || below.is(Blocks.GRASS_BLOCK)) {
                level.setBlock(p.below(), light, 2);
                placed = true;
            }
        }
        return placed;
    }
}
