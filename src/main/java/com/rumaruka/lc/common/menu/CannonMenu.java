package com.rumaruka.lc.common.menu;

import com.rumaruka.lc.common.tiles.CannonBE;
import com.rumaruka.lc.common.tiles.LEData;
import com.rumaruka.lc.init.LCMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

import javax.annotation.Nullable;

/** PORT (DJ3 1.21.1): ContainerLightningCannon; o botão do modo chega aqui como clickMenuButton(0). */
public class CannonMenu extends LCMenuBase {
    public static final int IMAGE_HEIGHT = 198;
    @Nullable
    private final CannonBE cannon;

    public CannonMenu(int id, Inventory inv, @Nullable CannonBE cannon, ContainerData data) {
        super(LCMenu.CANNON.get(), id, cannon, data);
        this.cannon = cannon;
        addPlayerInventory(inv, IMAGE_HEIGHT - 166);
    }

    public static CannonMenu client(int id, Inventory inv) {
        return new CannonMenu(id, inv, null, new SimpleContainerData(CannonBE.D_COUNT));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0 && cannon != null) {
            cannon.rotateMode();
            return true;
        }
        return false;
    }

    public CannonBE.Mode mode() {
        int m = data.get(CannonBE.D_MODE);
        return CannonBE.Mode.values()[Math.max(0, Math.min(CannonBE.Mode.values().length - 1, m))];
    }

    /** LE necessário por tiro; negativo sem cell. */
    public double needed() {
        return LEData.join(data.get(CannonBE.D_NEED), data.get(CannonBE.D_NEED + 1)) / 10.0;
    }

    public double available() {
        return LEData.join(data.get(CannonBE.D_HAVE), data.get(CannonBE.D_HAVE + 1)) / 10.0;
    }
}
