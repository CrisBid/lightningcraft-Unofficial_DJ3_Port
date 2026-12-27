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

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.machines.StaticGeneratorBE>> STATIC_GENERATOR = TILES.register("static_generator",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.machines.StaticGeneratorBE::new, LCBlocks.STATIC_GENERATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.ChargingPlateBE>> CHARGING_PLATE = TILES.register("charging_plate",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.ChargingPlateBE::new, LCBlocks.CHARGING_PLATE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.WirelessTransmitterBE>> WIRELESS_TRANSMITTER = TILES.register("wireless_transmitter",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.WirelessTransmitterBE::new,
                    LCBlocks.WIRELESS.stream().map(b -> (Block) b.get()).filter(b -> ((com.rumaruka.lc.common.blocks.WirelessBlock) b).tier.transmitter).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.WirelessReceiverBE>> WIRELESS_RECEIVER = TILES.register("wireless_receiver",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.WirelessReceiverBE::new,
                    LCBlocks.WIRELESS.stream().map(b -> (Block) b.get()).filter(b -> !((com.rumaruka.lc.common.blocks.WirelessBlock) b).tier.transmitter).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.LightningBreakerBE>> LIGHTNING_BREAKER = TILES.register("lightning_breaker",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.LightningBreakerBE::new, LCBlocks.LIGHTNING_BREAKER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.machines.LightningMinerBE>> LIGHTNING_MINER = TILES.register("lightning_miner",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.machines.LightningMinerBE::new, LCBlocks.LIGHTNING_MINER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.EnergyBusBE>> RF_PROVIDER = TILES.register("rf_provider",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.EnergyBusBE::provider, LCBlocks.RF_PROVIDER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.EnergyBusBE>> RF_RECEIVER = TILES.register("rf_receiver",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.EnergyBusBE::receiver, LCBlocks.RF_RECEIVER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.machines.EnchReallocatorBE>> ENCH_REALLOCATOR = TILES.register("ench_reallocator",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.machines.EnchReallocatorBE::new, LCBlocks.ENCH_REALLOCATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.rumaruka.lc.common.tiles.CannonBE>> CANNON = TILES.register("lightning_cannon",
            () -> BlockEntityType.Builder.of(com.rumaruka.lc.common.tiles.CannonBE::new, LCBlocks.CANNONS.stream().map(b -> (Block) b.get()).toArray(Block[]::new)).build(null));

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHTNING_FURNACE.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHTNING_CRUSHER.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHTNING_INFUSER.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STATIC_GENERATOR.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHTNING_MINER.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENCH_REALLOCATOR.get(), LightningMachineBE::sidedHandler);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, RF_PROVIDER.get(), com.rumaruka.lc.common.tiles.EnergyBusBE::energy);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, RF_RECEIVER.get(), com.rumaruka.lc.common.tiles.EnergyBusBE::energy);
    }
}
