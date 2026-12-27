package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.common.blocks.WirelessBlock;
import com.rumaruka.lc.common.menu.LCInfoMenu;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningReceiver. Ligado a um transmissor pelo Tx/Rx Link Tag; as máquinas
 * encostadas nele usam a cell do transmissor com eficiência {@code qualidade - distância² × perda}.
 */
public class WirelessReceiverBE extends LCBlockEntity implements MenuProvider {
    @Nullable
    private BlockPos txPos;
    @Nullable
    private WirelessTransmitterBE tx;
    public double efficiency = -1;
    public double storedPower;
    public double maxPower = -1;
    public boolean outOfRange;

    public WirelessReceiverBE(BlockPos pos, BlockState state) {
        super(LCTiles.WIRELESS_RECEIVER.get(), pos, state);
    }

    public WirelessBlock.Tier tier() {
        return getBlockState().getBlock() instanceof WirelessBlock w ? w.tier : WirelessBlock.Tier.RX_1;
    }

    @Nullable
    public BlockPos txPos() {
        return txPos;
    }

    public void link(BlockPos pos) {
        this.txPos = pos.immutable();
        setChanged();
    }

    @Nullable
    WirelessTransmitterBE transmitter() {
        return tx;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WirelessReceiverBE rx) {
        rx.outOfRange = false;
        rx.tx = null;
        boolean ok = false;
        if (rx.txPos != null && level.isLoaded(rx.txPos) && level.getBlockEntity(rx.txPos) instanceof WirelessTransmitterBE t) {
            double range = t.tier().range;
            double distSq = rx.txPos.distSqr(pos);
            if (distSq <= range * range) {
                if (t.hasLPCell()) {
                    rx.tx = t;
                    rx.storedPower = t.cellPower;
                    rx.maxPower = t.maxPower;
                    rx.efficiency = t.tier().quality - distSq * rx.tier().rolloff;
                    ok = true;
                }
            } else {
                rx.outOfRange = true;
            }
        }
        if (!ok) {
            rx.storedPower = 0;
            rx.maxPower = -1;
            rx.efficiency = -1;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (txPos != null) tag.put("Transmitter", NbtUtils.writeBlockPos(txPos));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        txPos = NbtUtils.readBlockPos(tag, "Transmitter").orElse(null);
    }

    // ---- Tela: LE×10, máximo, eficiência ×10000, fora de alcance, link e posição do transmissor ----
    public static final int D_POWER = 0, D_MAX = 2, D_EFF = 4, D_STATE = 5, D_X = 6, D_Y = 8, D_Z = 10, D_DIST = 12, D_COUNT = 13;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            BlockPos p = txPos == null ? BlockPos.ZERO : txPos;
            return switch (i) {
                case D_POWER, D_POWER + 1 -> LEData.half((int) Math.round(storedPower * 10), i - D_POWER);
                case D_MAX, D_MAX + 1 -> LEData.half((int) maxPower, i - D_MAX);
                case D_EFF -> (int) Math.round(Math.max(-1, efficiency) * 10000) & 0xFFFF;
                case D_STATE -> (outOfRange ? 1 : 0) | (txPos != null ? 2 : 0);
                case D_X, D_X + 1 -> LEData.half(p.getX(), i - D_X);
                case D_Y, D_Y + 1 -> LEData.half(p.getY(), i - D_Y);
                case D_Z, D_Z + 1 -> LEData.half(p.getZ(), i - D_Z);
                case D_DIST -> txPos == null ? 0 : (int) Math.round(Math.sqrt(txPos.distSqr(worldPosition)) * 10);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return D_COUNT;
        }
    };

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return LCInfoMenu.receiver(id, inv, this, data);
    }
}
