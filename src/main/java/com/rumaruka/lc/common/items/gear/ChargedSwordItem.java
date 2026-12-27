package com.rumaruka.lc.common.items.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemChargedSword, ItemSkySword e ItemMysticSword. Espada "carregada": 15% de chance de
 * chamar um raio no alvo, até 45% com Hand of Thor III (veja {@code GearEvents}). As Skyfather e Mystic atacam
 * mais rápido (+0,3 e +0,6).
 */
public class ChargedSwordItem extends SwordItem implements GearTier.Holder {
    private final GearTier gearTier;

    public ChargedSwordItem(Tier tier, GearTier gearTier, float attackSpeed, Properties properties) {
        super(tier, properties.rarity(gearTier.rarity)
                .attributes(SwordItem.createAttributes(tier, 3, attackSpeed + gearTier.speedBonus)));
        this.gearTier = gearTier;
    }

    public ChargedSwordItem(Tier tier, GearTier gearTier, Properties properties) {
        this(tier, gearTier, -2.4f, properties);
    }

    @Override
    public GearTier gearTier() {
        return gearTier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GearLore.autoRepair(gearTier, tooltip);
        tooltip.add(GearLore.lore("charged", ChatFormatting.AQUA));
    }
}
