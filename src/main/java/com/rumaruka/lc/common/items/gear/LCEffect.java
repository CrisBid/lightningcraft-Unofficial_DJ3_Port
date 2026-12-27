package com.rumaruka.lc.common.items.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): util/Effect e WorldUtils.getOpenSurface do original.
 * <p>
 * Os raios chamados por itens levam a tag {@link #SUMMONED_TAG} e o jogador como causa; o
 * {@code GearEvents} cancela o raio sobre quem o chamou. No original o raio também acertava o próprio jogador.
 */
public final class LCEffect {
    public static final String SUMMONED_TAG = "lightningcraft.summoned";
    private static final int SWORD_PARTICLES = 24;
    private static final double SWORD_SPREAD = 1.0;

    private LCEffect() {
    }

    /** Raio na posição da entidade ({@code isRandom} = false) ou numa superfície aberta a até {@code range} blocos. */
    public static boolean lightning(Entity at, boolean isRandom, double range, @Nullable Entity cause) {
        if (!(at.level() instanceof ServerLevel level)) return false;
        double x = at.getX(), y = at.getY(), z = at.getZ();
        if (isRandom) {
            RandomSource random = level.getRandom();
            x += random.nextDouble() * range * 2 - range;
            z += random.nextDouble() * range * 2 - range;
            Integer yy = openSurface(level, (int) Math.floor(x), (int) Math.floor(z), (int) Math.floor(y), 10);
            if (yy == null) return false;
            y = yy;
        }
        return lightning(level, x, y, z, cause);
    }

    public static boolean lightning(Entity at, boolean isRandom, @Nullable Entity cause) {
        return lightning(at, isRandom, 16, cause);
    }

    public static boolean lightning(ServerLevel level, double x, double y, double z, @Nullable Entity cause) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return false;
        bolt.moveTo(x, y, z);
        bolt.addTag(SUMMONED_TAG);
        if (cause instanceof ServerPlayer player) bolt.setCause(player);
        if (cause != null) bolt.getPersistentData().putUUID("lightningcraft.summoner", cause.getUUID());
        return level.addFreshEntity(bolt);
    }

    /** Quem chamou o raio, se ele veio de um item do mod. */
    public static boolean isSummoner(LightningBolt bolt, Entity entity) {
        return bolt.getTags().contains(SUMMONED_TAG) && bolt.getPersistentData().hasUUID("lightningcraft.summoner")
                && bolt.getPersistentData().getUUID("lightningcraft.summoner").equals(entity.getUUID());
    }

    /** Partículas dos efeitos das espadas especiais. */
    public static void specialSword(SpecialSwordItem.Kind kind, ServerLevel level, double x, double y, double z) {
        ParticleOptions particle = switch (kind) {
            case SOUL -> ParticleTypes.SOUL;
            case ZOMBIE -> ParticleTypes.SMOKE;
            case FEATHER -> ParticleTypes.CLOUD;
            case ENDER -> ParticleTypes.PORTAL;
            case BLAZE -> ParticleTypes.FLAME;
            case ICE -> ParticleTypes.SNOWFLAKE;
        };
        level.sendParticles(particle, x, y + SWORD_SPREAD / 2, z, SWORD_PARTICLES, SWORD_SPREAD / 2, SWORD_SPREAD / 2, SWORD_SPREAD / 2, 0.02);
    }

    /** Partículas de enderman entre a origem e o destino, com o som de teletransporte nos dois pontos. */
    public static void ender(ServerLevel level, double x, double y, double z, double tx, double ty, double tz) {
        RandomSource random = level.getRandom();
        int n = 64;
        for (int l = 0; l < n; ++l) {
            double d = l / (n - 1.0);
            double px = tx + (x - tx) * d + (random.nextDouble() - 0.5) * 2.0;
            double py = ty + (y - ty) * d + random.nextDouble() * 2.0;
            double pz = tz + (z - tz) * d + (random.nextDouble() - 0.5) * 2.0;
            level.sendParticles(ParticleTypes.PORTAL, px, py, pz, 1, 0, 0, 0, 0);
        }
        float pitch = 0.9F + random.nextFloat() * 0.2F;
        level.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, pitch);
        level.playSound(null, tx, ty, tz, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, pitch);
    }

    /**
     * PORT (DJ3 1.21.1): WorldUtils.getOpenSurface. Procura, de cima para baixo e a até {@code distance} blocos
     * de {@code startY + 2}, um bloco sólido com dois de ar em cima, e devolve a altura logo acima dele.
     */
    @Nullable
    public static Integer openSurface(Level level, int x, int z, int startY, int distance) {
        startY += 2;
        for (int y = startY + distance; y >= startY - distance; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (level.getBlockState(pos.above(2)).isAir() && level.getBlockState(pos.above()).isAir() && !state.isAir()
                    && !state.is(Blocks.BEDROCK) && !state.getFluidState().isSource()) {
                if (y < Math.max(level.getMaxBuildHeight() - 1, startY)) return y + 1;
            }
        }
        return null;
    }
}
