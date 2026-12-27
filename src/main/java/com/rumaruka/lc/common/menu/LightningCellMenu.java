package com.rumaruka.lc.common.menu;

import com.rumaruka.lc.common.tiles.LEData;
import com.rumaruka.lc.common.tiles.LightningCellBE;
import com.rumaruka.lc.init.LCMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import org.jetbrains.annotations.Nullable;

/** PORT (DJ3 1.21.1): ContainerLightningCell, só com o inventário do jogador e os números da cell. */
public class LightningCellMenu extends LCMenuBase {
    public LightningCellMenu(int id, Inventory inv, @Nullable LightningCellBE cell, ContainerData data) {
        super(LCMenu.LIGHTNING_CELL.get(), id, cell, data);
        addPlayerInventory(inv, 0);
    }

    public LightningCellMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, null, new SimpleContainerData(5));
    }

    public double storedPower() {
        return LEData.join(data.get(0), data.get(1)) / 10D;
    }

    public int maxPower() {
        return LEData.join(data.get(2), data.get(3));
    }

    public int efficiencyPercent() {
        return data.get(4);
    }
}
