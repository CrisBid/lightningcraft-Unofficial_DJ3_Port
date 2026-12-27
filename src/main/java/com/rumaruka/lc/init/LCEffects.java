package com.rumaruka.lc.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.rumaruka.lc.LightningCraft.MODID;
import static com.rumaruka.lc.misc.LCUtils.rl;

/** PORT (DJ3 1.21.1): LCPotions do original e o efeito da Glacial Sword. */
public class LCEffects {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    private static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, MODID);

    /** Demon Warding: os demônios da Underworld (fase 4) não atacam quem tem o efeito. */
    public static final DeferredHolder<MobEffect, MobEffect> DEMON_WARDING = EFFECTS.register("demon_warding",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xFFFF00) {
            });

    /**
     * Frozen: na 1.12 a Glacial Sword dava Salto 128, que estourava para um valor negativo e tirava o pulo.
     * Na 1.21 o nível não estoura, então o pulo é zerado por este efeito.
     */
    public static final DeferredHolder<MobEffect, MobEffect> FROZEN = EFFECTS.register("frozen",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0x9BD6FF) {
            }.addAttributeModifier(Attributes.JUMP_STRENGTH, rl("effect.frozen"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public static final int DEMON_WARDING_TICKS = 18000, DEMON_WARDING_LONG_TICKS = 30000;

    public static final DeferredHolder<Potion, Potion> DEMON_WARDING_POTION = POTIONS.register("demon_warding",
            () -> new Potion("demon_warding", new MobEffectInstance(DEMON_WARDING, DEMON_WARDING_TICKS)));
    public static final DeferredHolder<Potion, Potion> LONG_DEMON_WARDING_POTION = POTIONS.register("long_demon_warding",
            () -> new Potion("demon_warding", new MobEffectInstance(DEMON_WARDING, DEMON_WARDING_LONG_TICKS)));

    public static void setup(IEventBus bus) {
        EFFECTS.register(bus);
        POTIONS.register(bus);
    }
}
