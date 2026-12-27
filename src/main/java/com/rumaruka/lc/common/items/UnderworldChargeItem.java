package com.rumaruka.lc.common.items;

import com.rumaruka.lc.common.blocks.UnderworldPortalBlock;
import com.rumaruka.lc.common.items.gear.LCEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

/** PORT (DJ3 1.21.1): o caso UNDER_CHARGE do ItemMaterial original, que acende o portal da Underworld. */
public class UnderworldChargeItem extends Item {
    public UnderworldChargeItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getLevel() instanceof ServerLevel level) {
            var pos = ctx.getClickedPos();
            if (UnderworldPortalBlock.ignite(level, pos.above())) {
                if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
                LCEffect.lightning(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, ctx.getPlayer());
            }
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(net.minecraft.ChatFormatting.DARK_AQUA, net.minecraft.ChatFormatting.ITALIC));
    }
}
