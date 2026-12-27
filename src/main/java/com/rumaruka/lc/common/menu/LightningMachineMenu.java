package com.rumaruka.lc.common.menu;

import com.rumaruka.lc.common.tiles.LEData;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import com.rumaruka.lc.init.LCMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

import static com.rumaruka.lc.common.tiles.LightningMachineBE.*;

/** PORT (DJ3 1.21.1): ContainerLightningFurnace/Crusher/Infuser num menu só, escolhido pelo layout. */
public class LightningMachineMenu extends LCMenuBase {
    public final MachineLayout layout;

    public LightningMachineMenu(MachineLayout layout, int id, Inventory inv, @Nullable LightningMachineBE machine,
                                IItemHandler items, ContainerData data) {
        super(typeFor(layout), id, machine, data);
        this.layout = layout;
        this.machineSlots = layout.slotCount();
        for (int i = 0; i < layout.slotCount(); i++) {
            int[] p = layout.slots[i];
            if (i == layout.outputSlot) {
                addSlot(new SlotItemHandler(items, i, p[0], p[1]) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }
                });
            } else {
                addSlot(new SlotItemHandler(items, i, p[0], p[1]));
            }
        }
        addPlayerInventory(inv, layout.playerOffset);
    }

    public LightningMachineMenu(MachineLayout layout, int id, Inventory inv, LightningMachineBE machine) {
        this(layout, id, inv, machine, machine.inventory, machine.data);
    }

    /** Lado do cliente. */
    public static LightningMachineMenu client(MachineLayout layout, int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new LightningMachineMenu(layout, id, inv, null, new ItemStackHandler(layout.slotCount()), new SimpleContainerData(DATA_COUNT));
    }

    private static MenuType<?> typeFor(MachineLayout layout) {
        return switch (layout) {
            case FURNACE -> LCMenu.LIGHTNING_FURNACE.get();
            case CRUSHER -> LCMenu.LIGHTNING_CRUSHER.get();
            case INFUSER -> LCMenu.LIGHTNING_INFUSER.get();
            case STATIC_GENERATOR -> LCMenu.STATIC_GENERATOR.get();
            case MINER -> LCMenu.LIGHTNING_MINER.get();
            case REALLOCATOR -> LCMenu.ENCH_REALLOCATOR.get();
        };
    }

    public int burnTime() {
        return data.get(DATA_BURN);
    }

    public int currentBurnTime() {
        return data.get(DATA_CURRENT_BURN);
    }

    public int cookTime() {
        return data.get(DATA_COOK);
    }

    public double cellPower() {
        return LEData.join(data.get(DATA_POWER_LO), data.get(DATA_POWER_HI)) / 10D;
    }

    /** -1 sem cell. */
    public int maxPower() {
        return LEData.join(data.get(DATA_MAX_LO), data.get(DATA_MAX_HI));
    }

    public int extra() {
        return extra(0);
    }

    /** Extra sem sinal (0 a 65535). */
    public int extra(int index) {
        return data.get(DATA_EXTRA + index) & 0xFFFF;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return tile instanceof LightningMachineBE machine && player instanceof net.minecraft.server.level.ServerPlayer sp
                && machine.handleButton(id, sp);
    }

    /** Eficiência da ligação (1 encostado na cell, menos pelos receptores); negativa sem cell. */
    public double efficiency() {
        return (short) data.get(DATA_EFF) / 1000D;
    }

    @Override
    public boolean stillValid(Player player) {
        return super.stillValid(player);
    }
}
