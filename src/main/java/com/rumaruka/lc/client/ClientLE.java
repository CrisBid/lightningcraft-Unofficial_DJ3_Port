package com.rumaruka.lc.client;

import com.rumaruka.lc.common.items.gear.InventoryLE;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

/** PORT (DJ3 1.21.1): acesso ao jogador local para os tooltips de LE. Só é chamado no cliente. */
public final class ClientLE {
    private ClientLE() {
    }

    /** Carga disponível no inventário do jogador local, ou -1 se não houver bateria. */
    public static double availablePower() {
        Player player = Minecraft.getInstance().player;
        if (!InventoryLE.hasLESource(player)) return -1;
        return InventoryLE.getAvailablePower(player);
    }

    public static boolean shiftDown() {
        return Screen.hasShiftDown();
    }
}
