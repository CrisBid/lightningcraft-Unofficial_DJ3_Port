package com.rumaruka.lc.init;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.rumaruka.lc.LightningCraft.MODID;

public class LCDataComponent {
    private static final DeferredRegister.DataComponents DATA_COMPONENT = DeferredRegister.createDataComponents(net.minecraft.core.registries.Registries.DATA_COMPONENT_TYPE, MODID);

    /** PORT (DJ3 1.21.1): posição do transmissor marcada no Tx/Rx Link Tag (o hasMark/txX/txY/txZ do original). */
    public static final Supplier<DataComponentType<net.minecraft.core.BlockPos>> LINKED_TRANSMITTER = DATA_COMPONENT.registerComponentType(
            "linked_transmitter", builder -> builder.persistent(net.minecraft.core.BlockPos.CODEC).networkSynchronized(net.minecraft.core.BlockPos.STREAM_CODEC)
    );
    /** PORT (DJ3 1.21.1): o "StoredEnergy" das baterias, em LE. */
    public static final Supplier<DataComponentType<Double>> STORED_LE = DATA_COMPONENT.registerComponentType(
            "stored_le", builder -> builder.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE)
    );
    /**
     * PORT (DJ3 1.21.1): o "availablePower" das ferramentas Kinetic: a maior carga de bateria do inventário,
     * copiada para a ferramenta porque o cliente precisa dela para calcular a velocidade de mineração.
     */
    public static final Supplier<DataComponentType<Double>> AVAILABLE_LE = DATA_COMPONENT.registerComponentType(
            "available_le", builder -> builder.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE)
    );

    public static void setup(IEventBus bus) {
        DATA_COMPONENT.register(bus);
    }
}
