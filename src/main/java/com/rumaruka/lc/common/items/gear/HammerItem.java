package com.rumaruka.lc.common.items.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemHammer, ItemSkyHammer e ItemMysticHammer. Ataque lento (-3,5), 50% de chance de raio
 * no alvo (100% com Hand of Thor III). Segurando o botão direito na mão principal, chama raios ao redor
 * (5% por tick, +2% por nível de Hand of Thor), gastando 10 - 2 × nível de durabilidade por raio.
 */
public class HammerItem extends ChargedSwordItem {
    public HammerItem(Tier tier, GearTier gearTier, Properties properties) {
        super(tier, gearTier, -3.5f, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide()) return;
        int j = LCGear.enchantLevel(level, LCGear.HAND_OF_THOR, stack);
        if (level.getRandom().nextDouble() <= 0.05 + j * 0.02) {
            LCEffect.lightning(user, true, user);
            stack.hurtAndBreak(10 - j * 2, user, EquipmentSlot.MAINHAND);
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(GearLore.lore("summoner", ChatFormatting.YELLOW));
    }
}
