package com.rumaruka.lc.common.entities;

import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.init.LCWorld;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * PORT (DJ3 1.21.1): EntityUnderworldGhast (Underghast): menor (3×3), 20 de vida, alcance de 150,
 * bola de fogo com o dobro da força e sons próprios (ou os do vanilla, pela config).
 */
public class UnderworldGhast extends Ghast {
    public UnderworldGhast(EntityType<? extends Ghast> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Ghast.createAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.FOLLOW_RANGE, 150.0).add(Attributes.MOVEMENT_SPEED, 1.4);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(g -> g.getClass().getSimpleName().equals("GhastShootFireballGoal"));
        goalSelector.addGoal(7, new ShootFireballGoal(this));
    }

    @Override
    public int getExplosionPower() {
        return super.getExplosionPower() * 2;
    }

    private static boolean vanillaSounds() {
        return LCConfig.CONFIG.VANILLA_GHAST_SOUNDS.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return vanillaSounds() ? super.getAmbientSound() : LCWorld.GHAST_MOAN.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return vanillaSounds() ? super.getHurtSound(source) : LCWorld.GHAST_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return vanillaSounds() ? super.getDeathSound() : LCWorld.GHAST_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return super.getSoundVolume() * 0.75f;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (vanillaSounds() ? 1.25f : 1.125f);
    }

    /** O GhastShootFireballGoal do vanilla, com o som de aviso próprio. */
    static class ShootFireballGoal extends Goal {
        private final UnderworldGhast ghast;
        int chargeTime;

        ShootFireballGoal(UnderworldGhast ghast) {
            this.ghast = ghast;
        }

        @Override
        public boolean canUse() {
            return ghast.getTarget() != null;
        }

        @Override
        public void start() {
            chargeTime = 0;
        }

        @Override
        public void stop() {
            ghast.setCharging(false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = ghast.getTarget();
            if (target == null) return;
            if (target.distanceToSqr(ghast) < 4096.0 && ghast.hasLineOfSight(target)) {
                Level level = ghast.level();
                chargeTime++;
                if (chargeTime == 10 && !ghast.isSilent()) {
                    if (vanillaSounds()) level.levelEvent(null, 1015, ghast.blockPosition(), 0);
                    else level.playSound(null, ghast.blockPosition(), LCWorld.GHAST_WARN.get(), SoundSource.HOSTILE, 10.0f,
                            (level.random.nextFloat() - level.random.nextFloat()) * 0.2f + 1.0f);
                }
                if (chargeTime == 20) {
                    Vec3 view = ghast.getViewVector(1.0f);
                    double dx = target.getX() - (ghast.getX() + view.x * 4.0);
                    double dy = target.getY(0.5) - (0.5 + ghast.getY(0.5));
                    double dz = target.getZ() - (ghast.getZ() + view.z * 4.0);
                    if (!ghast.isSilent()) level.levelEvent(null, 1016, ghast.blockPosition(), 0);
                    LargeFireball ball = new LargeFireball(level, ghast, new Vec3(dx, dy, dz).normalize(), ghast.getExplosionPower());
                    ball.setPos(ghast.getX() + view.x * 4.0, ghast.getY(0.5) + 0.5, ghast.getZ() + view.z * 4.0);
                    level.addFreshEntity(ball);
                    chargeTime = -30; // o original esperava 30 ticks; o vanilla da 1.21 espera 40
                }
            } else if (chargeTime > 0) {
                chargeTime--;
            }
            ghast.setCharging(chargeTime > 10);
        }
    }
}
