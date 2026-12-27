package com.rumaruka.lc.common.menu;

import com.rumaruka.lc.common.tiles.LCBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Base dos menus: inventário do jogador, dados sincronizados e shift-click. */
public abstract class LCMenuBase extends AbstractContainerMenu {
    @Nullable
    protected final LCBlockEntity tile;
    public final ContainerData data;
    /** Quantos slots no começo são da máquina. */
    protected int machineSlots;

    protected LCMenuBase(MenuType<?> type, int id, @Nullable LCBlockEntity tile, ContainerData data) {
        super(type, id);
        this.tile = tile;
        this.data = data;
        addDataSlots(data);
    }

    protected void addPlayerInventory(Inventory inv, int yOffset) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + yOffset + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, 8 + col * 18, 142 + yOffset));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int total = slots.size();
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, total, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
        } else {
            boolean moved = false;
            for (int i = 0; i < machineSlots && !stack.isEmpty(); i++) {
                if (slots.get(i).mayPlace(stack) && moveItemStackTo(stack, i, i + 1, false)) moved = true;
            }
            if (!moved) {
                int hotbarStart = total - 9;
                if (index < hotbarStart) {
                    if (!moveItemStackTo(stack, hotbarStart, total, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(stack, machineSlots, hotbarStart, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return tile == null || tile.stillValid(player);
    }
}
