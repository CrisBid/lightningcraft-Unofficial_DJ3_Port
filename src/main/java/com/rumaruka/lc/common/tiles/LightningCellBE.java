package com.rumaruka.lc.common.tiles;

import com.rumaruka.lc.api.ILightningUpgradable;
import com.rumaruka.lc.common.blocks.AirTerminalBlock;
import com.rumaruka.lc.common.blocks.LightningCellBlock;
import com.rumaruka.lc.common.menu.LightningCellMenu;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningCell do original.
 * Guarda LE; com um Air Terminal em cima, absorve os raios que caem a até 5 blocos
 * (+100 LE × eficiência do terminal, com 2 s de espera) e de vez em quando atrai um raio,
 * bem mais vezes durante tempestades.
 */
public class LightningCellBE extends LCBlockEntity implements MenuProvider, ILightningUpgradable {
    public static final double STRIKE_POWER = 100;
    public static final int COOLDOWN = 40;

    private double storedPower;
    private double efficiency;
    private int cooldownTime;
    private boolean upgraded;

    public LightningCellBE(BlockPos pos, BlockState state) {
        super(LCTiles.LIGHTNING_CELL.get(), pos, state);
        if (isCreative()) storedPower = getMaxPower();
    }

    public LightningCellBlock.Tier tier() {
        return getBlockState().getBlock() instanceof LightningCellBlock cell ? cell.tier : LightningCellBlock.Tier.BASIC;
    }

    public boolean isCreative() {
        return tier() == LightningCellBlock.Tier.CREATIVE;
    }

    public double getStoredPower() {
        return storedPower;
    }

    public double getMaxPower() {
        return tier().maxPower * (upgraded ? 1.5 : 1);
    }

    public double getEfficiency() {
        return efficiency;
    }

    /** Usado pelas máquinas; já limita entre 0 e o máximo. */
    public void setStoredPower(double power) {
        double max = getMaxPower();
        this.storedPower = isCreative() ? max : Math.max(0, Math.min(max, power));
        setChanged();
    }

    /** Lê o terminal acima e atualiza a eficiência (0 sem terminal). */
    public boolean isAirTerminalPresent() {
        if (level == null) return false;
        if (level.getBlockState(worldPosition.above()).getBlock() instanceof AirTerminalBlock terminal) {
            efficiency = terminal.metal.efficiency;
            return true;
        }
        efficiency = 0;
        return false;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightningCellBE cell) {
        boolean save = false;
        double max = cell.getMaxPower();
        if (cell.storedPower > max) cell.storedPower = max;
        if (cell.storedPower < 0) cell.storedPower = 0;
        if (cell.isCreative()) cell.storedPower = max;
        if (cell.cooldownTime > 0) {
            cell.cooldownTime--;
            save = true;
        }
        if (cell.isAirTerminalPresent()) {
            double gain = STRIKE_POWER * cell.efficiency;
            boolean hasRoom = cell.storedPower < max - gain;
            // chance de atrair um raio por tick, como no original
            double chance = level.isThundering() ? 1D / 1000D : 1D / 100000D;
            if (hasRoom && level.random.nextDouble() <= chance) {
                summonVisualBolt(level, pos.above());
            }
            if (hasRoom && cell.cooldownTime <= 0) {
                List<LightningBolt> bolts = level.getEntitiesOfClass(LightningBolt.class,
                        new AABB(pos.getX() - 5, pos.getY() - 2, pos.getZ() - 5, pos.getX() + 5, pos.getY() + 4, pos.getZ() + 5),
                        LightningBolt::isAlive);
                if (!bolts.isEmpty()) {
                    // o original remove o raio absorvido
                    bolts.forEach(LightningBolt::discard);
                    cell.storedPower += gain;
                    cell.cooldownTime = COOLDOWN;
                    save = true;
                }
            }
        }
        if (save) cell.setChanged();
    }

    /** Raio só visual (o Effect.lightningGen do original): não queima nem fere. */
    public static void summonVisualBolt(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel)) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(Vec3.atBottomCenterOf(pos));
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    // ---- Lightning Upgrade: capacidade × 1,5 ----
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

    // ---- NBT ----
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("storedPower", storedPower);
        tag.putInt("cooldownTime", cooldownTime);
        tag.putBoolean("upgraded", upgraded);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedPower = tag.getDouble("storedPower");
        cooldownTime = tag.getInt("cooldownTime");
        upgraded = tag.getBoolean("upgraded");
    }

    // ---- Tela ----
    /** Valores sincronizados com a tela: LE×10 e máximo em pares de shorts, eficiência em %. */
    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0, 1 -> LEData.half((int) (storedPower * 10), index);
                case 2, 3 -> LEData.half((int) getMaxPower(), index - 2);
                case 4 -> {
                    isAirTerminalPresent();
                    yield (int) Math.round(efficiency * 100);
                }
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    @Override
    public Component getDisplayName() {
        Component name = getBlockState().getBlock().getName();
        return upgraded ? Component.translatable("gui.lightningcraft.upgraded", name) : name;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new LightningCellMenu(id, inventory, this, data);
    }
}
