package com.rumaruka.lc.common.blocks;

import com.rumaruka.lc.common.entities.LCPrimedTnt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): BlockUnderTNT (under_tnt:0..2 virou rampart_tnt, lightning_tnt e mystic_tnt).
 * Pavio de 1 s; explodida por outra explosão, de 0,1 a 0,3 s. A Rampart TNT (das muralhas) solta Empowered Underpowder.
 */
public class UnderTntBlock extends TntBlock {
    public enum Kind { RAMPART, LIGHTNING, MYSTIC }

    public final Kind kind;

    public UnderTntBlock(Kind kind, Properties props) {
        super(props);
        this.kind = kind;
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter) {
        if (level.isClientSide) return;
        LCPrimedTnt tnt = LCPrimedTnt.create(level, this, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, igniter);
        level.addFreshEntity(tnt);
        level.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level.isClientSide) return;
        LCPrimedTnt tnt = LCPrimedTnt.create(level, this, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, explosion.getIndirectSourceEntity());
        tnt.setFuse(level.random.nextInt(20 / 4) + 20 / 8);
        level.addFreshEntity(tnt);
    }
}
