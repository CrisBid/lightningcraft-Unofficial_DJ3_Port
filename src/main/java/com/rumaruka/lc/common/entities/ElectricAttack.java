package com.rumaruka.lc.common.entities;

import com.rumaruka.lc.common.blocks.CannonBlock;
import com.rumaruka.lc.init.LCEntity;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * PORT (DJ3 1.21.1): EntityLCElectricAttack, o tiro dos canhões. 21 de dano ("was blown away"),
 * 2 s de fogo, e põe fogo onde bate num bloco. Ignora o próprio canhão e não pode ser rebatido.
 */
public class ElectricAttack extends AbstractHurtingProjectile {
    public static final ResourceKey<DamageType> CANNON = ResourceKey.create(Registries.DAMAGE_TYPE, LCUtils.rl("cannon"));
    public static final float DAMAGE = 21f;
    private static final DustParticleOptions SPARK = new DustParticleOptions(new Vector3f(192 / 255f, 250 / 255f, 1f), 0.7f);

    public ElectricAttack(EntityType<? extends ElectricAttack> type, Level level) {
        super(type, level);
    }

    /** Mira na posição futura do alvo, como o estimateEntityPosition do original (velocidade 0,75). */
    public static ElectricAttack aimed(Level level, double x, double y, double z, Entity target) {
        double ticks = target.position().distanceTo(new Vec3(x, y, z)) / 0.75;
        Vec3 m = target.getDeltaMovement();
        Vec3 at = new Vec3(m.x * ticks + target.getX(), (m.y + 0.0784) * ticks + target.getY() + 1, m.z * ticks + target.getZ());
        ElectricAttack e = new ElectricAttack(LCEntity.ELECTRIC_ATTACK.get(), level);
        e.setPos(x, y, z);
        e.accelerationPower = 0.125;
        e.setDeltaMovement(at.subtract(x, y, z).normalize().scale(0.125));
        return e;
    }

    public static DamageSource damage(Level level, Entity direct) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(CANNON), direct);
    }

    @Override
    public void tick() {
        super.tick();
        clearFire();
        if (level().isClientSide) {
            for (int i = 0; i < 12; i++) {
                double d = 0.2125;
                level().addParticle(SPARK, getX() + (random.nextGaussian() - 0.5) * d, getY() + (random.nextGaussian() - 0.5) * d,
                        getZ() + (random.nextGaussian() - 0.5) * d, 0, 0, 0);
            }
        } else if (getDeltaMovement().lengthSqr() < 1e-8 || tickCount > 400) {
            discard();
        }
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return SPARK;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        Entity e = hit.getEntity();
        if (!level().isClientSide && e.hurt(damage(level(), this), DAMAGE) && !e.fireImmune()) {
            e.igniteForSeconds(2);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (level().isClientSide) return;
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        if (level().isEmptyBlock(pos)) level().setBlockAndUpdate(pos, BaseFireBlock.getState(level(), pos));
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !(target instanceof ElectricAttack);
    }

    @Override
    protected void onHit(HitResult result) {
        if (result instanceof BlockHitResult bh && level().getBlockState(bh.getBlockPos()).getBlock() instanceof CannonBlock) return;
        super.onHit(result);
        if (!level().isClientSide) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 6.0f, 2.0f);
            discard();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
