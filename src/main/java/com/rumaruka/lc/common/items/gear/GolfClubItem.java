package com.rumaruka.lc.common.items.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

/**
 * PORT (DJ3 1.21.1): ItemGolfClub e ItemGoldenClub. O botão direito com o taco na mão principal chama um raio
 * sobre o jogador, gastando 2 de durabilidade (6 no de ferro, 18 no de ouro). Conserta com a barra do metal.
 * O raio não acerta quem o chamou (veja {@link LCEffect}).
 */
public class GolfClubItem extends Item {
    private final Supplier<? extends Item> repairRod;

    public GolfClubItem(int durability, Supplier<? extends Item> repairRod, Properties properties) {
        super(properties.durability(durability));
        this.repairRod = repairRod;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide()) {
            stack.hurtAndBreak(2, player, EquipmentSlot.MAINHAND);
            LCEffect.lightning(player, false, player);
        }
        player.swing(hand);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(repairRod.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("lore.lightningcraft.summoner").withStyle(ChatFormatting.YELLOW));
    }
}
