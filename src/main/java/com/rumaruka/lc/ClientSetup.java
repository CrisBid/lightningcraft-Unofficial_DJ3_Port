package com.rumaruka.lc;

import com.rumaruka.lc.common.blocks.AirTerminalBlock;
import com.rumaruka.lc.common.screen.LightningCellScreen;
import com.rumaruka.lc.common.screen.LightningMachineScreen;
import com.rumaruka.lc.init.LCBlocks;
import com.rumaruka.lc.init.LCMenu;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** PORT (DJ3 1.21.1): telas das máquinas e cores dos Air Terminals. */
@EventBusSubscriber(modid = LightningCraft.MODID, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(LCMenu.LIGHTNING_CELL.get(), LightningCellScreen::new);
        event.register(LCMenu.LIGHTNING_FURNACE.get(), LightningMachineScreen::new);
        event.register(LCMenu.LIGHTNING_CRUSHER.get(), LightningMachineScreen::new);
        event.register(LCMenu.LIGHTNING_INFUSER.get(), LightningMachineScreen::new);
        event.register(LCMenu.STATIC_GENERATOR.get(), LightningMachineScreen::new);
        event.register(LCMenu.LIGHTNING_MINER.get(), LightningMachineScreen::new);
        event.register(LCMenu.ENCH_REALLOCATOR.get(), LightningMachineScreen::new);
        event.register(LCMenu.WIRELESS_RECEIVER.get(), com.rumaruka.lc.common.screen.LCInfoScreen::new);
        event.register(LCMenu.RF_PROVIDER.get(), com.rumaruka.lc.common.screen.LCInfoScreen::new);
        event.register(LCMenu.RF_RECEIVER.get(), com.rumaruka.lc.common.screen.LCInfoScreen::new);
        event.register(LCMenu.CANNON.get(), com.rumaruka.lc.common.screen.CannonScreen::new);
    }

    @SubscribeEvent
    public static void entityRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.rumaruka.lc.init.LCEntity.HELPER_ZOMBIE.get(), net.minecraft.client.renderer.entity.ZombieRenderer::new);
        com.rumaruka.lc.client.UnderworldRenderers.renderers(event);
    }

    @SubscribeEvent
    public static void entityLayers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        com.rumaruka.lc.client.UnderworldRenderers.layers(event);
    }

    /** Fase 5a: metais fundidos com a textura do original (molten_metal_still/flow) pintada com a cor de cada um. */
    @SubscribeEvent
    public static void fluidTextures(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        var still = com.rumaruka.lc.misc.LCUtils.rl("block/molten_metal_still");
        var flow = com.rumaruka.lc.misc.LCUtils.rl("block/molten_metal_flow");
        for (var m : com.rumaruka.lc.init.LCFluids.ALL) {
            event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
                @Override
                public net.minecraft.resources.ResourceLocation getStillTexture() {
                    return still;
                }

                @Override
                public net.minecraft.resources.ResourceLocation getFlowingTexture() {
                    return flow;
                }

                @Override
                public int getTintColor() {
                    return m.color;
                }
            }, m.type.get());
        }
    }

    @SubscribeEvent
    public static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> tint == 0 && state.getBlock() instanceof AirTerminalBlock t ? t.metal.color : -1,
                LCBlocks.AIR_TERMINALS.stream().map(b -> (Block) b.get()).toArray(Block[]::new));
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) {
        for (var m : com.rumaruka.lc.init.LCFluids.ALL) {
            event.register(new net.neoforged.neoforge.client.model.DynamicFluidContainerModel.Colors(), m.bucket.get());
        }
        for (var b : LCBlocks.AIR_TERMINALS) {
            int color = b.get().metal.color;
            event.register((stack, tint) -> tint == 0 ? color : -1, b.get());
        }
    }
}
