package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.api.ILightningUpgradable;
import com.rumaruka.lc.common.blocks.LightningMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningItemHandler.Upgradable do original.
 * Máquina com inventário que usa LE; com Lightning Upgrade roda duas vezes por tick.
 */
public abstract class LightningMachineBE extends LightningUserBE implements MenuProvider, ILightningUpgradable {
    public final ItemStackHandler inventory;
    private boolean upgraded;
    /** Tempo de "queima" restante, progresso e duração total, como na fornalha do original. */
    protected int burnTime;
    protected int cookTime;
    protected int currentBurnTime;

    protected LightningMachineBE(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        this.inventory = new ItemStackHandler(slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return LightningMachineBE.this.isItemValid(slot, stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return LightningMachineBE.this.slotLimit(slot);
            }
        };
    }

    /** Um passo da máquina (só no servidor). Devolve true se precisa salvar. */
    protected abstract boolean work();

    /** Slots que aceitam itens (inclusive de funis). */
    protected abstract boolean isItemValid(int slot, ItemStack stack);

    /** Slot de saída, que só sai; -1 se a máquina não tem saída. */
    protected abstract int outputSlot();

    /** Slots que funis e canos podem esvaziar. */
    protected boolean canExtractSlot(int slot) {
        return slot == outputSlot();
    }

    protected int slotLimit(int slot) {
        return 64;
    }

    /** Se o Lightning Upgrade faz a máquina rodar duas vezes por tick (o Miner usa o upgrade para o alcance). */
    protected boolean upgradeDoublesSpeed() {
        return true;
    }

    /** Botões da tela (clickMenuButton). */
    public boolean handleButton(int id, net.minecraft.server.level.ServerPlayer player) {
        return false;
    }

    /** Slots de entrada vistos por cada lado, para funis e canos. */
    protected abstract int[] slotsForFace(@Nullable Direction side);

    public boolean isBurning() {
        return burnTime > 0;
    }

    /** Valores extras para a tela (por exemplo o custo da infusão), índices 0 a 2. */
    protected int extraData(int index) {
        return 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightningMachineBE machine) {
        boolean save = machine.tickOnce();
        if (machine.upgraded && machine.upgradeDoublesSpeed()) save |= machine.tickOnce();
        if (save) machine.setChanged();
    }

    private boolean tickOnce() {
        boolean wasActive = isActive();
        boolean save = work();
        boolean active = isActive();
        if (wasActive != active && level != null) {
            BlockState state = getBlockState();
            if (state.hasProperty(LightningMachineBlock.ACTIVE)) {
                level.setBlock(worldPosition, state.setValue(LightningMachineBlock.ACTIVE, active), 3);
            }
            save = true;
        }
        return save;
    }

    /** O que aparece aceso no bloco: a fornalha usa o "burn", crusher e infusão o progresso. */
    protected boolean isActive() {
        return isBurning();
    }

    // ---- Upgrade ----
    @Override
    public boolean isUpgraded() {
        return upgraded;
    }

    @Override
    public boolean applyUpgrade() {
        if (upgraded) return false;
        upgraded = true;
        sync();
        return true;
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < inventory.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), inventory.getStackInSlot(i));
        }
    }

    /** Handler por lado: entradas pelos lados/topo, saída por baixo (ISidedInventory do original). */
    public IItemHandler sidedHandler(@Nullable Direction side) {
        if (side == null) return inventory;
        int[] slots = slotsForFace(side);
        int out = outputSlot();
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return slots.length;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return inventory.getStackInSlot(slots[slot]);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (slots[slot] == out || !inventory.isItemValid(slots[slot], stack)) return stack;
                return inventory.insertItem(slots[slot], stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (!canExtractSlot(slots[slot])) return ItemStack.EMPTY;
                return inventory.extractItem(slots[slot], amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return inventory.getSlotLimit(slots[slot]);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slots[slot] != out && inventory.isItemValid(slots[slot], stack);
            }
        };
    }

    /** Coloca o resultado na saída, se couber. */
    protected boolean canOutput(ItemStack result) {
        ItemStack out = inventory.getStackInSlot(outputSlot());
        if (out.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(out, result)) return false;
        int total = out.getCount() + result.getCount();
        return total <= inventory.getSlotLimit(outputSlot()) && total <= out.getMaxStackSize();
    }

    protected void output(ItemStack result) {
        ItemStack out = inventory.getStackInSlot(outputSlot());
        if (out.isEmpty()) {
            inventory.setStackInSlot(outputSlot(), result.copy());
        } else {
            out.grow(result.getCount());
            inventory.setStackInSlot(outputSlot(), out);
        }
    }

    // ---- NBT ----
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inventory.serializeNBT(registries));
        tag.putBoolean("upgraded", upgraded);
        tag.putShort("BurnTime", (short) burnTime);
        tag.putShort("CookTime", (short) cookTime);
        tag.putShort("CurrentBurnTime", (short) currentBurnTime);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("Items"));
        upgraded = tag.getBoolean("upgraded");
        burnTime = tag.getShort("BurnTime");
        cookTime = tag.getShort("CookTime");
        currentBurnTime = tag.getShort("CurrentBurnTime");
    }

    // ---- Tela ----
    public static final int DATA_BURN = 0, DATA_CURRENT_BURN = 1, DATA_COOK = 2, DATA_POWER_LO = 3, DATA_POWER_HI = 4,
            DATA_MAX_LO = 5, DATA_MAX_HI = 6, DATA_EXTRA = 7, DATA_EFF = 10, DATA_COUNT = 11;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_BURN -> burnTime;
                case DATA_CURRENT_BURN -> currentBurnTime;
                case DATA_COOK -> cookTime;
                case DATA_POWER_LO, DATA_POWER_HI -> LEData.half((int) Math.round(cellPower * 10), index - DATA_POWER_LO);
                case DATA_MAX_LO, DATA_MAX_HI -> LEData.half((int) maxPower, index - DATA_MAX_LO);
                case DATA_EXTRA, DATA_EXTRA + 1, DATA_EXTRA + 2 -> extraData(index - DATA_EXTRA);
                case DATA_EFF -> (int) Math.round(getEfficiency() * 1000);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    @Override
    public Component getDisplayName() {
        Component name = getBlockState().getBlock().getName();
        return upgraded ? Component.translatable("gui.lightningcraft.upgraded", name) : name;
    }
}
