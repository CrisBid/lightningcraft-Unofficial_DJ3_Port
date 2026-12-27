package com.rumaruka.lc.common.compat.tconstruct;

import com.rumaruka.lc.common.items.gear.LCEffect;
import slimeknights.mantle.data.loadable.primitive.FloatLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): TraitLightning. Ao acertar (sem estar agachado), chance de {@code chance} + {@code crit_bonus}
 * no crítico + {@code per_level} por nível de cair um raio no alvo, gastando {@code tool_damage} de durabilidade.
 * No original: 25%, +10% no crítico, +10% por nível e 2 de dano na ferramenta. Diferente do Channeling do Tinkers,
 * não depende do tempo nem de céu aberto.
 */
public record LightningStrikeModule(float chance, float critBonus, float perLevel, int toolDamage) implements ModifierModule, MeleeHitModifierHook {
    private static final List<ModuleHook<?>> HOOKS = HookProvider.<LightningStrikeModule>defaultHooks(ModifierHooks.MELEE_HIT);
    public static final RecordLoadable<LightningStrikeModule> LOADER = RecordLoadable.create(
            FloatLoadable.PERCENT.defaultField("chance", 0.25f, true, LightningStrikeModule::chance),
            FloatLoadable.PERCENT.defaultField("crit_bonus", 0.1f, true, LightningStrikeModule::critBonus),
            FloatLoadable.PERCENT.defaultField("per_level", 0.1f, true, LightningStrikeModule::perLevel),
            IntLoadable.FROM_ZERO.defaultField("tool_damage", 2, true, LightningStrikeModule::toolDamage),
            LightningStrikeModule::new);

    @Override
    public RecordLoadable<LightningStrikeModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return HOOKS;
    }

    /** A chance de raio para um acerto, como no afterHit do original. */
    public float strikeChance(int level, boolean critical) {
        return chance + (critical ? critBonus : 0) + perLevel * level;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var target = context.getLivingTarget();
        var attacker = context.getAttacker();
        if (target == null || attacker.isShiftKeyDown() || context.getLevel().isClientSide) return;
        if (attacker.getRandom().nextFloat() < strikeChance(modifier.getLevel(), context.isCritical())) {
            LCEffect.lightning(target, false, attacker);
            if (toolDamage > 0) ToolDamageUtil.damageAnimated(tool, toolDamage, attacker, context.getSlotType());
        }
    }
}
