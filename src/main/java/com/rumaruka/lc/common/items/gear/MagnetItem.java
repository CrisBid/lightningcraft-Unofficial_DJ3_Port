package com.rumaruka.lc.common.items.gear;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemMagnet. Enquanto o botão direito está apertado, puxa os itens a até 8, 16, 24 ou 32 blocos,
 * gastando 0,1 LE por item por tick da bateria.
 */
public class MagnetItem extends LEUserItem {
    public static final double LE_PER_ITEM_PER_TICK = 0.1;
    public static final double T1_RANGE = 8;
    private final int tier;

    public MagnetItem(int tier, Properties properties) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public double getRange() {
        return tier * T1_RANGE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide() || !(user instanceof Player player)) return;
        double range = getRange();
        AABB box = player.getBoundingBox().inflate(range);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box, ItemEntity::isAlive)) {
            if (!InventoryLE.drain(player, LE_PER_ITEM_PER_TICK)) break;
            double dx = player.getX() - item.getX();
            double dy = player.getY() - item.getY();
            double dz = player.getZ() - item.getZ();
            double dm = Mth.length(dx, dy, dz);
            if (dm < 1.0E-4) continue;
            double vel = 0.3;
            item.setDeltaMovement(vel * dx / dm, vel * dy / dm, vel * dz / dm);
            item.hurtMarked = true;
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        addLETooltip(tooltip);
        tooltip.add(Component.translatable("lore.lightningcraft.magnet_range", (int) getRange()));
    }
}
