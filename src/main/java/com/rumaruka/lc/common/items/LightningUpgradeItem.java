package com.rumaruka.lc.common.items;

import com.rumaruka.lc.api.ILightningUpgradable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

/** PORT (DJ3 1.21.1): material:4 do original. Usado numa máquina ou cell, melhora o bloco e é consumido. */
public class LightningUpgradeItem extends Item {
    public LightningUpgradeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ILightningUpgradable up && !up.isUpgraded()) {
            if (!context.getLevel().isClientSide && up.applyUpgrade() && (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild)) {
                context.getItemInHand().shrink(1);
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.lightningcraft.lightning_upgrade.desc").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
