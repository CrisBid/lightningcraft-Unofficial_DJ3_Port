package com.rumaruka.lc.common.entities;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;

/**
 * PORT (DJ3 1.21.1): EntityUnderworldSkeleton (Skeletal Guard): 30 de vida, machado de ferro ou arco (meio a meio)
 * e armadura de couro vermelha.
 */
public class UnderworldSkeleton extends Skeleton {
    public UnderworldSkeleton(EntityType<? extends Skeleton> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Skeleton.createAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.325).add(Attributes.ATTACK_DAMAGE, 5.0);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(random.nextBoolean() ? Items.BOW : Items.IRON_AXE));
        setItemSlot(EquipmentSlot.HEAD, red(Items.LEATHER_HELMET));
        setItemSlot(EquipmentSlot.CHEST, red(Items.LEATHER_CHESTPLATE));
        setItemSlot(EquipmentSlot.LEGS, red(Items.LEATHER_LEGGINGS));
        setItemSlot(EquipmentSlot.FEET, red(Items.LEATHER_BOOTS));
    }

    private static ItemStack red(Item item) {
        ItemStack s = new ItemStack(item);
        s.set(DataComponents.DYED_COLOR, new DyedItemColor(0xFF0000, true));
        return s;
    }
}
