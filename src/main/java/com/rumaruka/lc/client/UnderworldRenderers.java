package com.rumaruka.lc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rumaruka.lc.common.entities.DemonSoldier;
import com.rumaruka.lc.init.LCEntity;
import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.level.LightLayer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** PORT (DJ3 1.21.1): RenderDemonSoldier, RenderUnderworld*, RenderLCTNTPrimed e RenderLCElectricAttack. */
public final class UnderworldRenderers {
    private UnderworldRenderers() {
    }

    public static final ModelLayerLocation DEMON_SOLDIER = new ModelLayerLocation(LCUtils.rl("demon_soldier"), "main");

    private static ResourceLocation tex(String name) {
        return LCUtils.rl("textures/entity/" + name + ".png");
    }

    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        // As texturas do original são de 64x32 (o modelo bípede antigo, sem a camada de cima).
        event.registerLayerDefinition(DEMON_SOLDIER, () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0), 64, 32));
    }

    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LCEntity.DEMON_SOLDIER.get(), Demon::new);
        event.registerEntityRenderer(LCEntity.UNDERWORLD_CREEPER.get(), UnderCreeper::new);
        event.registerEntityRenderer(LCEntity.UNDERWORLD_SKELETON.get(), UnderSkeleton::new);
        event.registerEntityRenderer(LCEntity.UNDERWORLD_SILVERFISH.get(), UnderSilverfish::new);
        event.registerEntityRenderer(LCEntity.UNDERWORLD_SLIME.get(), UnderSlime::new);
        event.registerEntityRenderer(LCEntity.UNDERWORLD_GHAST.get(), UnderGhast::new);
        event.registerEntityRenderer(LCEntity.LC_TNT.get(), TntRenderer::new);
        event.registerEntityRenderer(LCEntity.ELECTRIC_ATTACK.get(), NoopRenderer::new);
    }

    static class Demon extends HumanoidMobRenderer<DemonSoldier, HumanoidModel<DemonSoldier>> {
        private static final ResourceLocation TEX = tex("demon_soldier");

        Demon(EntityRendererProvider.Context ctx) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(DEMON_SOLDIER)), 0.5f);
            addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager()));
        }

        @Override
        public ResourceLocation getTextureLocation(DemonSoldier entity) {
            return TEX;
        }
    }

    static class UnderCreeper extends CreeperRenderer {
        private static final ResourceLocation TEX = tex("underworld_creeper");

        UnderCreeper(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public ResourceLocation getTextureLocation(Creeper entity) {
            return TEX;
        }
    }

    static class UnderSkeleton extends SkeletonRenderer<AbstractSkeleton> {
        private static final ResourceLocation TEX = tex("underworld_skeleton");

        UnderSkeleton(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
            return TEX;
        }
    }

    static class UnderSilverfish extends SilverfishRenderer {
        private static final ResourceLocation TEX = tex("underworld_silverfish");

        UnderSilverfish(EntityRendererProvider.Context ctx) {
            super(ctx);
            shadowRadius = 0.6f;
        }

        @Override
        protected void scale(Silverfish entity, PoseStack pose, float partialTick) {
            pose.scale(2f, 2f, 2f);
        }

        @Override
        public ResourceLocation getTextureLocation(Silverfish entity) {
            return TEX;
        }
    }

    static class UnderSlime extends MagmaCubeRenderer {
        private static final ResourceLocation TEX = tex("underworld_slime");

        UnderSlime(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        /** O Underslime é de gelo: não brilha como o cubo de magma. */
        @Override
        protected int getBlockLightLevel(MagmaCube entity, BlockPos pos) {
            return entity.isOnFire() ? 15 : entity.level().getBrightness(LightLayer.BLOCK, pos);
        }

        @Override
        public ResourceLocation getTextureLocation(MagmaCube entity) {
            return TEX;
        }
    }

    static class UnderGhast extends GhastRenderer {
        private static final ResourceLocation TEX = tex("underworld_ghast"), SHOOTING = tex("underworld_ghast_shooting");

        UnderGhast(EntityRendererProvider.Context ctx) {
            super(ctx);
            shadowRadius = 1.0f;
        }

        @Override
        protected void scale(Ghast entity, PoseStack pose, float partialTick) {
            pose.scale(3f, 3f, 3f);
        }

        @Override
        public ResourceLocation getTextureLocation(Ghast entity) {
            return entity.isCharging() ? SHOOTING : TEX;
        }
    }
}
