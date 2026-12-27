package com.rumaruka.lc.common.compat.tconstruct;

import com.rumaruka.lc.misc.LCUtils;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;

/**
 * PORT (DJ3 1.21.1): ToolIntegration/SmelteryIntegration do original, para o port do Tinkers do DJ3.
 * Só é carregada com o Tinkers presente ({@code ModList.isLoaded("tconstruct")}). Os materiais, as receitas
 * da smeltery e os modificadores estão em JSON (data/lightningcraft/tinkering e recipe/tconstruct); aqui ficam
 * só os dois módulos que o Tinkers não tem: o raio do trait "Lightning" e o conserto do trait "Repair".
 */
public final class LCTinkers {
    private LCTinkers() {
    }

    public static void setup(IEventBus bus) {
        bus.addListener(LCTinkers::register);
    }

    private static void register(RegisterEvent event) {
        // O Tinkers registra os módulos dele no mesmo evento; os loaders só são lidos ao carregar os dados.
        if (event.getRegistryKey() == Registries.ITEM) {
            ModifierModule.LOADER.register(LCUtils.rl("lightning_strike"), LightningStrikeModule.LOADER);
            ModifierModule.LOADER.register(LCUtils.rl("self_repair"), SelfRepairModule.LOADER);
        }
    }
}
