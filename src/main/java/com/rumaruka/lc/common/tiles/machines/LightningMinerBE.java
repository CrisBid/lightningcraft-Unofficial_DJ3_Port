package com.rumaruka.lc.common.tiles.machines;

import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.common.menu.LightningMachineMenu;
import com.rumaruka.lc.common.menu.MachineLayout;
import com.rumaruka.lc.common.tiles.LightningBreakerBE;
import com.rumaruka.lc.common.tiles.LightningMachineBE;
import com.rumaruka.lc.init.LCTiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * PORT (DJ3 1.21.1): TileEntityLightningMiner. A cada 20 ticks minera um bloco à frente (16 blocos, 24 com
 * upgrade), conforme o modo, e guarda os drops nos 9 slots. Pode tapar o buraco com terra, pedregulho ou areia
 * dos próprios slots. Para com redstone.
 */
public class LightningMinerBE extends LightningMachineBE {
    public static final int RANGE = 16, RANGE_UPGRADED = 24;
    public static final int INTERVAL = LightningBreakerBE.BREAK_INTERVAL * 2;
    private static final int RETRY_FACTOR = 11;
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};
    public static final Set<Block> FILLERS = Set.of(Blocks.COBBLESTONE, Blocks.DIRT, Blocks.SAND);

    public enum Mode {
        NONE(0), SHAFT(0.5), TUNNEL(0.8), ORES(1.5), LOGS(1.3), MATCHING(1.8), ALL(1.2);

        public final double cost;

        Mode(double cost) {
            this.cost = cost;
        }

        public static Mode byId(int id) {
            Mode[] v = values();
            return id >= 0 && id < v.length ? v[id] : NONE;
        }
    }

    public Mode mode = Mode.NONE;
    public boolean replaceBlocks = true;

    public LightningMinerBE(BlockPos pos, BlockState state) {
        super(LCTiles.LIGHTNING_MINER.get(), pos, state, 9);
    }

    public int effectiveRange() {
        return isUpgraded() ? RANGE_UPGRADED : RANGE;
    }

    @Override
    protected boolean upgradeDoublesSpeed() {
        return false;
    }

    @Override
    protected boolean work() {
        if (level == null || level.getGameTime() % INTERVAL != 0) return false;
        return doOperation();
    }

    /** Uma operação: tenta posições ao acaso até minerar uma ou esgotar as tentativas. */
    public boolean doOperation() {
        if (!(level instanceof ServerLevel server) || mode == Mode.NONE) return false;
        if (!hasLPCell() || !canDrawCellPower(mode.cost) || level.hasNeighborSignal(worldPosition)) return false;
        int range = effectiveRange();
        int tries = Math.min(LCConfig.CONFIG.MINER_MAX_RETRIES.get(), range * RETRY_FACTOR);
        Direction face = getBlockState().getValue(DirectionalBlock.FACING);
        for (int i = 0; i < tries; i++) {
            BlockPos target = worldPosition.relative(face, server.random.nextInt(range) + 1);
            if (mode != Mode.SHAFT) {
                int width = mode == Mode.TUNNEL ? 2 : range;
                int rad = width / 2;
                for (Direction.Axis axis : Direction.Axis.values()) {
                    if (axis == face.getAxis()) continue;
                    int off = server.random.nextInt(width + 1) - rad;
                    target = target.relative(Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE), off);
                }
            }
            if (matches(server.getBlockState(target)) && mineBlock(server, target)) return true;
        }
        return false;
    }

    private boolean matches(BlockState state) {
        return switch (mode) {
            case ORES -> state.is(Tags.Blocks.ORES) || BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("ore");
            case LOGS -> state.is(BlockTags.LOGS);
            case MATCHING -> {
                for (int s = 0; s < inventory.getSlots(); s++) {
                    ItemStack stack = inventory.getStackInSlot(s);
                    if (!stack.isEmpty() && stack.is(state.getBlock().asItem())) yield true;
                }
                yield false;
            }
            default -> true;
        };
    }

    private boolean mineBlock(ServerLevel server, BlockPos target) {
        if (target.equals(worldPosition) || !LightningBreakerBE.canBreak(server, target)) return false;
        BlockState state = server.getBlockState(target);
        if (replaceBlocks) {
            if (FILLERS.contains(state.getBlock())) return false;
            int filler = findFiller();
            if (filler < 0) return false;
            List<ItemStack> drops = Block.getDrops(state, server, target, server.getBlockEntity(target));
            Block fillBlock = Block.byItem(inventory.extractItem(filler, 1, false).getItem());
            server.levelEvent(2001, target, Block.getId(state));
            server.setBlock(target, fillBlock.defaultBlockState(), 3);
            finish(server, drops);
        } else {
            List<ItemStack> drops = Block.getDrops(state, server, target, server.getBlockEntity(target));
            server.levelEvent(2001, target, Block.getId(state));
            server.removeBlock(target, false);
            finish(server, drops);
        }
        return true;
    }

    private int findFiller() {
        for (int s = 0; s < inventory.getSlots(); s++) {
            ItemStack stack = inventory.getStackInSlot(s);
            if (!stack.isEmpty() && FILLERS.contains(Block.byItem(stack.getItem()))) return s;
        }
        return -1;
    }

    private void finish(ServerLevel server, List<ItemStack> drops) {
        drawCellPower(mode.cost);
        for (ItemStack drop : drops) {
            ItemStack left = ItemHandlerHelper.insertItemStacked(inventory, drop, false);
            if (!left.isEmpty()) Block.popResource(server, worldPosition, left);
        }
        setChanged();
    }

    @Override
    public boolean handleButton(int id, ServerPlayer player) {
        if (id == 0) mode = Mode.byId((mode.ordinal() + 1) % Mode.values().length);
        else if (id == 1) replaceBlocks = !replaceBlocks;
        else return false;
        setChanged();
        return true;
    }

    @Override
    protected boolean isActive() {
        return false;
    }

    @Override
    protected int extraData(int index) {
        return switch (index) {
            case 0 -> mode.ordinal();
            case 1 -> replaceBlocks ? 1 : 0;
            default -> 0;
        };
    }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }

    @Override
    protected int outputSlot() {
        return -1;
    }

    @Override
    protected boolean canExtractSlot(int slot) {
        return true;
    }

    @Override
    protected int[] slotsForFace(@Nullable Direction side) {
        return SLOTS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("operatingMode", mode.ordinal());
        tag.putBoolean("replaceBlocks", replaceBlocks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = Mode.byId(tag.getInt("operatingMode"));
        replaceBlocks = !tag.contains("replaceBlocks") || tag.getBoolean("replaceBlocks");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new LightningMachineMenu(MachineLayout.MINER, id, inv, this);
    }
}
