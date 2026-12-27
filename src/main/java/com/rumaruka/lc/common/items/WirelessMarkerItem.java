package com.rumaruka.lc.common.items;

import com.rumaruka.lc.common.tiles.WirelessReceiverBE;
import com.rumaruka.lc.common.tiles.WirelessTransmitterBE;
import com.rumaruka.lc.init.LCDataComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemWirelessMarker ("Tx/Rx Link Tag"). Clique num transmissor para marcá-lo e depois nos
 * receptores para ligá-los a ele. Para apagar a marca, ponha a etiqueta sozinha na mesa de trabalho.
 */
public class WirelessMarkerItem extends Item {
    public WirelessMarkerItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static boolean isMarked(ItemStack stack) {
        return stack.has(LCDataComponent.LINKED_TRANSMITTER.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockEntity be = level.getBlockEntity(context.getClickedPos());
        if (be instanceof WirelessTransmitterBE && !isMarked(stack)) {
            if (!level.isClientSide) {
                stack.set(LCDataComponent.LINKED_TRANSMITTER.get(), context.getClickedPos().immutable());
                if (context.getPlayer() != null) context.getPlayer().displayClientMessage(Component.translatable("item.lightningcraft.wireless_marker.marked"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof WirelessReceiverBE rx && isMarked(stack)) {
            if (!level.isClientSide) {
                rx.link(stack.get(LCDataComponent.LINKED_TRANSMITTER.get()));
                if (context.getPlayer() != null) context.getPlayer().displayClientMessage(Component.translatable("item.lightningcraft.wireless_marker.linked"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isMarked(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockPos pos = stack.get(LCDataComponent.LINKED_TRANSMITTER.get());
        if (pos != null) {
            tooltip.add(Component.translatable("item.lightningcraft.wireless_marker.tooltip.marked").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("x: " + pos.getX() + ", y: " + pos.getY() + ", z: " + pos.getZ()).withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("item.lightningcraft.wireless_marker.tooltip.unmarked").withStyle(ChatFormatting.GRAY));
        }
    }
}
