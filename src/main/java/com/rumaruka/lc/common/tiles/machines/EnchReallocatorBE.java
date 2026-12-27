package com.rumaruka.lc.common.tiles.machines;

import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * PORT (DJ3 1.21.1): TileEntityEnchReallocator. Move todos os encantamentos do item de cima (ou de um livro
 * encantado) para o de baixo (item encantável ou livro). Custa {@code custo de reparo dos dois + 5} níveis de
 * XP e 50 LE a mais que isso, leva 10 s e aumenta em 5 o custo de reparo dos dois. Começa pelo botão da tela.
 */
public class EnchReallocatorBE extends LightningMachineBE {
    public static final int BURN_TIME = 200;
    private static final int[] TOP = {0}, BOTTOM = {1}, SIDES = {0, 1};

    @Nullable
    private UUID player;
    public int nTopEnchs, lpCost = -1, xpCost = -1;

    public EnchReallocatorBE(BlockPos pos, BlockState state) {
        super(LCTiles.ENCH_REALLOCATOR.get(), pos, state, 2);
    }

    @Nullable
    private ServerPlayer player() {
        return player != null && level != null && level.getPlayerByUUID(player) instanceof ServerPlayer sp ? sp : null;
    }

    @Override
    protected boolean work() {
        boolean save = false;
        if (burnTime > 0) burnTime--;
        if (burnTime == 0 && canReallocate()) {
            currentBurnTime = burnTime = BURN_TIME;
            save = true;
        }
        if (isBurning() && canReallocate()) {
            cookTime++;
            if (cookTime >= BURN_TIME) {
                cookTime = 0;
                reallocate();
                save = true;
            }
        } else {
            cookTime = 0;
        }
        return save;
    }

    /** Atualiza os custos da tela; só devolve true se a operação pode rodar agora. */
    private boolean canReallocate() {
        nTopEnchs = 0;
        lpCost = xpCost = -1;
        if (!hasLPCell()) return false;
        ItemStack top = inventory.getStackInSlot(0), bottom = inventory.getStackInSlot(1);
        ItemEnchantments enchs = EnchantmentHelper.getEnchantmentsForCrafting(top);
        nTopEnchs = enchs.size();
        if (top.isEmpty() || bottom.isEmpty() || enchs.isEmpty() || !(bottom.isEnchantable() || bottom.is(Items.BOOK))) return false;
        xpCost = top.getOrDefault(DataComponents.REPAIR_COST, 0) + bottom.getOrDefault(DataComponents.REPAIR_COST, 0) + 5;
        lpCost = 50 + xpCost;
        ServerPlayer p = player();
        if (!canDrawCellPower(lpCost) || p == null) return false;
        return p.getAbilities().instabuild || p.experienceLevel >= xpCost;
    }

    private void reallocate() {
        if (!canReallocate()) return;
        ServerPlayer p = player();
        drawCellPower(lpCost);
        if (!p.getAbilities().instabuild) p.giveExperienceLevels(-xpCost);
        player = null;
        ItemStack top = inventory.getStackInSlot(0), bottom = inventory.getStackInSlot(1);
        ItemEnchantments enchs = EnchantmentHelper.getEnchantmentsForCrafting(top);
        int topCost = top.getOrDefault(DataComponents.REPAIR_COST, 0), bottomCost = bottom.getOrDefault(DataComponents.REPAIR_COST, 0);
        ItemStack newTop;
        if (top.is(Items.ENCHANTED_BOOK)) {
            newTop = new ItemStack(Items.BOOK);
        } else {
            newTop = top.copy();
            newTop.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
        newTop.set(DataComponents.REPAIR_COST, topCost + 5);
        ItemStack newBottom = bottom.is(Items.BOOK) ? new ItemStack(Items.ENCHANTED_BOOK) : bottom.copy();
        EnchantmentHelper.setEnchantments(newBottom, enchs);
        newBottom.set(DataComponents.REPAIR_COST, bottomCost + 5);
        inventory.setStackInSlot(0, newTop);
        inventory.setStackInSlot(1, newBottom);
    }

    /** 1 começa (em nome de quem clicou), 0 cancela. */
    @Override
    public boolean handleButton(int id, ServerPlayer clicker) {
        if (id == 1) player = clicker.getUUID();
        else if (id == 0) player = null;
        else return false;
        return true;
    }

    @Override
    protected boolean isActive() {
        return burnTime > 0;
    }

    @Override
    protected int extraData(int index) {
        return switch (index) {
            case 0 -> nTopEnchs;
            case 1 -> Math.max(0, lpCost);
            case 2 -> Math.max(0, xpCost);
            default -> 0;
        };
    }

    @Override
    protected int slotLimit(int slot) {
        return 1;
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }

    @Override
    protected int outputSlot() {
        return -1;
    }

    @Override
    protected boolean canExtractSlot(int slot) {
        return true;
    }

    @Override
    protected int[] slotsForFace(@Nullable Direction side) {
        return side == Direction.UP ? TOP : side == Direction.DOWN ? BOTTOM : SIDES;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new LightningMachineMenu(MachineLayout.REALLOCATOR, id, inv, this);
    }
}
