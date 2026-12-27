package com.rumaruka.lc.common.items.gear;

import com.rumaruka.lc.api.ILEChargeable;
import com.rumaruka.lc.init.LCDataComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): ItemBattery. Três níveis com 50, 100 e 150 LE. A carga fica no componente
 * {@code lightningcraft:stored_le}; carrega na Lightning Charging Plate.
 */
public class BatteryItem extends LEUserItem implements ILEChargeable {
    private final double capacity;

    public BatteryItem(int tier, Properties properties) {
        super(properties.stacksTo(1));
        this.capacity = 50.0 * tier;
    }

    public static double getStored(ItemStack stack) {
        return stack.getOrDefault(LCDataComponent.STORED_LE.get(), 0.0);
    }

    public static void setStored(ItemStack stack, double value) {
        stack.set(LCDataComponent.STORED_LE.get(), Math.max(0, value));
    }

    public static void addStored(ItemStack stack, double add) {
        if (!stack.isEmpty()) setStored(stack, getStored(stack) + add);
    }

    public double getCapacity() {
        return capacity;
    }

    /** Uma bateria carregada (aba criativa). */
    public ItemStack charged() {
        ItemStack stack = new ItemStack(this);
        setStored(stack, capacity);
        return stack;
    }

    @Override
    public double getStoredLE(ItemStack stack) {
        return getStored(stack);
    }

    @Override
    public double getMaxLE(ItemStack stack) {
        return capacity;
    }

    @Override
    public void setStoredLE(ItemStack stack, double value) {
        setStored(stack, Math.min(capacity, value));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) Math.round(13.0 * Math.min(1.0, getStored(stack) / capacity));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55FFFF;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        double power = getStored(stack);
        int pct = (int) (100.0 * power / capacity);
        tooltip.add(Component.translatable("lore.lightningcraft.stored_energy", LEUserItem.DF.format(power), LEUserItem.DF.format(capacity), pct));
    }
}
