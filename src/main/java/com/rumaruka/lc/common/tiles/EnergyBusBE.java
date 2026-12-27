package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.common.menu.LCInfoMenu;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * PORT (DJ3 1.21.1): TileEntityEnergyProvider e TileEntityEnergyReceiver, com Forge Energy (FE = RF).
 * <ul>
 *   <li>Provider ("LE to RF Export Bus"): gasta 1 LE da cell para ganhar {@code FE_PER_LE} FE e empurra até 1024 FE/t para os vizinhos.</li>
 *   <li>Receiver ("RF Lightning Generator"): recebe até 512 FE/t; a cada 5 s, com 100 LE × 10 × {@code FE_PER_LE} FE guardados
 *   (50.000 FE no padrão), chama um raio na cell, que precisa de Air Terminal para absorvê-lo.</li>
 * </ul>
 * Os dois param com sinal de redstone.
 */
public class EnergyBusBE extends LightningUserBE implements MenuProvider {
    public static final int CAPACITY = 100_000;
    public static final int PROVIDER_RATE = 1024, RECEIVER_RATE = 512;

    public final boolean provider;
    private final Storage storage;

    public EnergyBusBE(BlockPos pos, BlockState state, boolean provider) {
        super(provider ? LCTiles.RF_PROVIDER.get() : LCTiles.RF_RECEIVER.get(), pos, state);
        this.provider = provider;
        this.storage = new Storage(provider ? 0 : RECEIVER_RATE, provider ? PROVIDER_RATE : 0);
    }

    public static EnergyBusBE provider(BlockPos pos, BlockState state) {
        return new EnergyBusBE(pos, state, true);
    }

    public static EnergyBusBE receiver(BlockPos pos, BlockState state) {
        return new EnergyBusBE(pos, state, false);
    }

    public IEnergyStorage energy(@Nullable Direction side) {
        return storage;
    }

    public int getEnergyStored() {
        return storage.getEnergyStored();
    }

    public void setEnergyStored(int value) {
        storage.set(value);
    }

    public static int fePerLE() {
        return LCConfig.CONFIG.FE_PER_LE.get();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EnergyBusBE bus) {
        boolean powered = level.hasNeighborSignal(pos);
        if (bus.provider) {
            int fe = fePerLE();
            if (bus.hasLPCell() && !powered && bus.storage.getEnergyStored() <= CAPACITY - fe && bus.canDrawCellPower(1)) {
                bus.drawCellPower(1);
                bus.storage.set(bus.storage.getEnergyStored() + fe);
                bus.setChanged();
            }
            bus.pushEnergy(level, pos);
        } else if (level.getGameTime() % 100 == 0 && bus.hasLPCell() && !bus.isRemotelyPowered() && !powered) {
            int cost = fePerLE() * 10 * 100;
            LightningCellBE cell = bus.tileCell;
            if (bus.storage.getEnergyStored() >= cost && bus.cellPower < bus.maxPower - LightningCellBE.STRIKE_POWER * cell.getEfficiency()) {
                LightningCellBE.summonVisualBolt(level, cell.getBlockPos().above());
                bus.storage.set(bus.storage.getEnergyStored() - cost);
                bus.setChanged();
            }
        }
    }

    private void pushEnergy(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            if (storage.getEnergyStored() <= 0) return;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
            if (target == null || !target.canReceive()) continue;
            int offer = storage.extractEnergy(PROVIDER_RATE, true);
            int accepted = target.receiveEnergy(offer, false);
            if (accepted > 0) {
                storage.extractEnergy(accepted, false);
                setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", storage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storage.set(tag.getInt("Energy"));
    }

    // ---- Tela: FE guardado e LE da cell ----
    public static final int D_FE = 0, D_LE = 2, D_COUNT = 4;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case D_FE, D_FE + 1 -> LEData.half(storage.getEnergyStored(), i - D_FE);
                case D_LE, D_LE + 1 -> LEData.half((int) cellPower, i - D_LE);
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
        return LCInfoMenu.energy(provider, id, inv, this, data);
    }

    private class Storage extends EnergyStorage {
        Storage(int maxReceive, int maxExtract) {
            super(CAPACITY, maxReceive, maxExtract);
        }

        void set(int value) {
            energy = Math.max(0, Math.min(CAPACITY, value));
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int r = super.receiveEnergy(toReceive, simulate);
            if (r > 0 && !simulate) setChanged();
            return r;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int r = super.extractEnergy(toExtract, simulate);
            if (r > 0 && !simulate) setChanged();
            return r;
        }
    }
}
