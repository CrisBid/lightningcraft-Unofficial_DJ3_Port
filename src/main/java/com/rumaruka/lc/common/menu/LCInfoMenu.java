package com.rumaruka.lc.common.menu;

import com.rumaruka.lc.common.tiles.EnergyBusBE;
import com.rumaruka.lc.common.tiles.LCBlockEntity;
import com.rumaruka.lc.common.tiles.LEData;
import com.rumaruka.lc.common.tiles.WirelessReceiverBE;
import com.rumaruka.lc.init.LCMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import org.jetbrains.annotations.Nullable;

/** Menus só de informação (sem slots da máquina): receptor sem fio e os conversores LE↔FE. */
public class LCInfoMenu extends LCMenuBase {
    public final int imageHeight;

    public LCInfoMenu(MenuType<?> type, int id, Inventory inv, @Nullable LCBlockEntity tile, ContainerData data, int playerOffset) {
        super(type, id, tile, data);
        this.imageHeight = 166 + playerOffset;
        addPlayerInventory(inv, playerOffset);
    }

    public static LCInfoMenu receiver(int id, Inventory inv, @Nullable WirelessReceiverBE rx, ContainerData data) {
        return new LCInfoMenu(LCMenu.WIRELESS_RECEIVER.get(), id, inv, rx, data, 32);
    }

    public static LCInfoMenu receiverClient(int id, Inventory inv) {
        return receiver(id, inv, null, new SimpleContainerData(WirelessReceiverBE.D_COUNT));
    }

    public static LCInfoMenu energy(boolean provider, int id, Inventory inv, @Nullable EnergyBusBE bus, ContainerData data) {
        return new LCInfoMenu(provider ? LCMenu.RF_PROVIDER.get() : LCMenu.RF_RECEIVER.get(), id, inv, bus, data, 0);
    }

    public static LCInfoMenu energyClient(boolean provider, int id, Inventory inv) {
        return energy(provider, id, inv, null, new SimpleContainerData(EnergyBusBE.D_COUNT));
    }

    /** Inteiro de 32 bits guardado em dois valores a partir de {@code index}. */
    public int join(int index) {
        return LEData.join(data.get(index), data.get(index + 1));
    }

    public int get(int index) {
        return data.get(index);
    }
}
