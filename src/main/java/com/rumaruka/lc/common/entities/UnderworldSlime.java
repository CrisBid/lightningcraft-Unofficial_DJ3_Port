package com.rumaruka.lc.common.entities;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * PORT (DJ3 1.21.1): EntityUnderworldSlime (Underslime): um cubo de magma gelado. Não é imune a fogo,
 * pula duas vezes mais alto e com metade da espera, bate 4 a mais e solta flocos de neve.
 */
public class UnderworldSlime extends MagmaCube {
    public UnderworldSlime(EntityType<? extends MagmaCube> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MagmaCube.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.35);
    }

    @Override
    protected ParticleOptions getParticleType() {
        return ParticleTypes.ITEM_SNOWBALL;
    }

    @Override
    protected int getJumpDelay() {
        return super.getJumpDelay() / 2;
    }

    @Override
    public void jumpFromGround() {
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x, 0.84f + getSize() * 0.1f, v.z);
        hasImpulse = true;
        net.neoforged.neoforge.common.CommonHooks.onLivingJump(this);
    }

    @Override
    protected float getAttackDamage() {
        return super.getAttackDamage() + 4.0f;
    }

    @Override
    public boolean fireImmune() {
        return false;
    }
}
