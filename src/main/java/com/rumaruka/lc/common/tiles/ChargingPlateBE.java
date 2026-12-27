package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.api.ILEChargeable;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * PORT (DJ3 1.21.1): TileEntityChargingPlate. Enquanto pressionada, carrega 0,25 LE por tick a primeira
 * bateria ({@link ILEChargeable}) não cheia do jogador que está em cima.
 */
public class ChargingPlateBE extends LightningUserBE {
    public static final double CHARGE_RATE = 0.25;

    public ChargingPlateBE(BlockPos pos, BlockState state) {
        super(LCTiles.CHARGING_PLATE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChargingPlateBE plate) {
        if (!state.getValue(PressurePlateBlock.POWERED) || !plate.hasLPCell()) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.5, false);
        if (player == null || plate.tileCell.getStoredPower() <= 0) return;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof ILEChargeable battery && battery.getStoredLE(stack) < battery.getMaxLE(stack)) {
                if (plate.drawCellPower(CHARGE_RATE)) {
                    battery.setStoredLE(stack, Math.min(battery.getMaxLE(stack), battery.getStoredLE(stack) + CHARGE_RATE));
                }
                return;
            }
        }
    }
}
