package com.rumaruka.lc.common.compat.tconstruct;

import com.rumaruka.lc.common.config.LCConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): TraitRepair. Com a ferramenta no inventário de um jogador, conserta 1 ponto a cada
 * {@code interval} ticks — o mesmo ritmo do auto-reparo dos equipamentos Mystic (100 ticks), e desligado junto
 * com a config "Enable Mystic Auto-repair".
 */
public record SelfRepairModule(int interval) implements ModifierModule, InventoryTickModifierHook {
    private static final List<ModuleHook<?>> HOOKS = HookProvider.<SelfRepairModule>defaultHooks(ModifierHooks.INVENTORY_TICK);
    public static final RecordLoadable<SelfRepairModule> LOADER = RecordLoadable.create(
            IntLoadable.FROM_ONE.defaultField("interval", 100, true, SelfRepairModule::interval), SelfRepairModule::new);

    @Override
    public RecordLoadable<SelfRepairModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return HOOKS;
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot,
                                boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide || !(holder instanceof Player) || !LCConfig.CONFIG.AUTO_REPAIR.get()) return;
        if (tool.getDamage() > 0 && holder.tickCount % interval == 0) ToolDamageUtil.repair(tool, 1);
    }
}
