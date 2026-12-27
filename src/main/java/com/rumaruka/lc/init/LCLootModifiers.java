package com.rumaruka.lc.init;

import com.mojang.serialization.MapCodec;
import com.rumaruka.lc.common.loot.AutoSmeltModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import static com.rumaruka.lc.LightningCraft.MODID;

/** PORT (DJ3 1.21.1): global loot modifiers (data/lightningcraft/loot_modifiers). */
public class LCLootModifiers {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AutoSmeltModifier>> AUTO_SMELT =
            SERIALIZERS.register("auto_smelt", () -> AutoSmeltModifier.CODEC);

    public static void setup(IEventBus bus) {
        SERIALIZERS.register(bus);
    }
}
