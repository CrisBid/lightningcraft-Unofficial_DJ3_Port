package com.rumaruka.lc.init;

import com.rumaruka.lc.common.tiles.LightningCellBE;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import com.rumaruka.lc.common.tiles.machines.LightningCrusherBE;
import com.rumaruka.lc.common.tiles.machines.LightningFurnaceBE;
import com.rumaruka.lc.common.tiles.machines.LightningInfuserBE;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.rumaruka.lc.LightningCraft.MODID;

public class LCTiles {

    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MODID);

    public static void setup(IEventBus bus) {
        TILES.register(bus);
        bus.addListener(LCTiles::registerCapabilities);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LightningCellBE>> LIGHTNING_CELL = TILES.register("lightning_cell",
            () -> BlockEntityType.Builder.of(LightningCellBE::new, LCBlocks.CELLS.stream().map(b -> (Block) b.get()).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LightningFurnaceBE>> LIGHTNING_FURNACE = TILES.register("lightning_furnace",
            () -> BlockEntityType.Builder.of(LightningFurnaceBE::new, LCBlocks.LIGHTNING_FURNACE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LightningCrusherBE>> LIGHTNING_CRUSHER = TILES.register("lightning_crusher",
            () -> BlockEntityType.Builder.of(LightningCrusherBE::new, LCBlocks.LIGHTNING_CRUSHER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LightningInfuserBE>> LIGHTNING_INFUSER = TILES.register("lightning_infuser",
            () -> BlockEntityType.Builder.of(LightningInfuserBE::new, LCBlocks.LIGHTNING_INFUSER.get()).build(null));

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHTNING_FURNACE.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHTNING_CRUSHER.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHTNING_INFUSER.get(), LightningMachineBE::sidedHandler);
    }
}
