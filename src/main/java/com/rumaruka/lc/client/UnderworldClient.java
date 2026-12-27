package com.rumaruka.lc.client;

import com.rumaruka.lc.init.LCWorld;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.PortalParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * PORT (DJ3 1.21.1): o lado cliente do LCWorldProviderUnderworld (céu e névoa escuros, sem nuvens,
 * névoa grossa) e a ParticleUnderPortal (a partícula do portal do vanilla, escura).
 */
@EventBusSubscriber(modid = com.rumaruka.lc.LightningCraft.MODID, value = Dist.CLIENT)
public class UnderworldClient {
    /** skyFogColor do original. */
    public static final Vec3 FOG = new Vec3(0.085, 0.085, 0.085);

    @SubscribeEvent
    public static void effects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(LCWorld.UNDERWORLD_TYPE.location(), new DimensionSpecialEffects(Float.NaN, false, DimensionSpecialEffects.SkyType.NONE, false, false) {
            @Override
            public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
                return FOG;
            }

            @Override
            public boolean isFoggyAt(int x, int y) {
                return true;
            }
        });
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(LCWorld.UNDER_PORTAL_PARTICLE.get(), UnderPortalProvider::new);
    }

    public static class UnderPortalParticle extends PortalParticle {
        protected UnderPortalParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            super(level, x, y, z, vx, vy, vz);
            setColor(0.1f, 0.1f, 0.1f);
        }
    }

    public record UnderPortalProvider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public net.minecraft.client.particle.Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            UnderPortalParticle p = new UnderPortalParticle(level, x, y, z, vx, vy, vz);
            p.pickSprite(sprites);
            return p;
        }
    }
}
