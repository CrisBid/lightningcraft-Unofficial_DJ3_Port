package com.rumaruka.lc.init;

import com.rumaruka.lc.common.blocks.AirTerminalBlock;
import com.rumaruka.lc.common.blocks.LightningCellBlock;
import com.rumaruka.lc.common.blocks.LightningMachineBlock;
import com.rumaruka.lc.common.tiles.machines.LightningCrusherBE;
import com.rumaruka.lc.common.tiles.machines.LightningFurnaceBE;
import com.rumaruka.lc.common.tiles.machines.LightningInfuserBE;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static com.rumaruka.lc.LightningCraft.MODID;

/**
 * PORT (DJ3 1.21.1): blocos do LightningCraft com IDs "flattened".
 * O original (1.12.2) usava metadata, por exemplo stone_block:3; a tabela de
 * equivalência fica em "Divine Journey 3 - Planejamento/09-lightningcraft.md".
 */
public class LCBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    /** Blocos com item próprio, na ordem da aba criativa. */
    private static final List<DeferredBlock<? extends Block>> WITH_ITEM = new ArrayList<>();

    public static void setup(IEventBus bus) {
        BLOCKS.register(bus);
    }

    public static List<DeferredBlock<? extends Block>> blocksWithItem() {
        return Collections.unmodifiableList(WITH_ITEM);
    }

    private static <T extends Block> DeferredBlock<T> register(String name, Supplier<T> block) {
        DeferredBlock<T> holder = BLOCKS.register(name, block);
        WITH_ITEM.add(holder);
        return holder;
    }

    // As propriedades seguem o original: BlockMeta(Blocks.STONE, ..., 10, 100) para as pedras.
    private static BlockBehaviour.Properties stone(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(10f, 100f);
    }

    private static BlockBehaviour.Properties metal(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                .requiresCorrectToolForDrops().strength(6.5f, 40f).sound(SoundType.METAL);
    }

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASS)
                .strength(2f, 15f).sound(SoundType.WOOD).ignitedByLava();
    }

    private static DeferredBlock<Block> simple(String name, BlockBehaviour.Properties props) {
        return register(name, () -> new Block(props));
    }

    // ---- Metais ----
    public static final DeferredBlock<Block> ELECTRICIUM_BLOCK = simple("electricium_block", metal(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<Block> SKYFATHER_BLOCK = simple("skyfather_block", metal(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredBlock<Block> MYSTIC_BLOCK = simple("mystic_block", metal(MapColor.COLOR_PURPLE));

    // ---- Pedras (stone_block:0..14) ----
    public static final DeferredBlock<Block> THUNDERSTONE = simple("thunderstone", stone(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredBlock<Block> THUNDERSTONE_BRICKS = simple("thunderstone_bricks", stone(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredBlock<Block> CHISELED_THUNDERSTONE_BRICKS = simple("chiseled_thunderstone_bricks", stone(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredBlock<Block> FANCY_THUNDERSTONE_BRICKS = simple("fancy_thunderstone_bricks", stone(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredBlock<Block> THUNDERSTONE_TILES = simple("thunderstone_tiles", stone(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredBlock<Block> DEMONSTONE = simple("demonstone", stone(MapColor.COLOR_RED));
    public static final DeferredBlock<Block> DEMONSTONE_BRICKS = simple("demonstone_bricks", stone(MapColor.COLOR_RED));
    public static final DeferredBlock<Block> CHISELED_DEMONSTONE_BRICKS = simple("chiseled_demonstone_bricks", stone(MapColor.COLOR_RED));
    public static final DeferredBlock<Block> FANCY_DEMONSTONE_BRICKS = simple("fancy_demonstone_bricks", stone(MapColor.COLOR_RED));
    public static final DeferredBlock<Block> DEMONSTONE_TILES = simple("demonstone_tiles", stone(MapColor.COLOR_RED));
    public static final DeferredBlock<Block> UNDERSTONE = simple("understone", stone(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> UNDERSTONE_BRICKS = simple("understone_bricks", stone(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> CHISELED_UNDERSTONE_BRICKS = simple("chiseled_understone_bricks", stone(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> FANCY_UNDERSTONE_BRICKS = simple("fancy_understone_bricks", stone(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> UNDERSTONE_TILES = simple("understone_tiles", stone(MapColor.COLOR_BLACK));

    // ---- Lajes, escadas e muro ----
    public static final DeferredBlock<SlabBlock> THUNDERSTONE_BRICK_SLAB = register("thunderstone_brick_slab", () -> new SlabBlock(stone(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<SlabBlock> DEMONSTONE_BRICK_SLAB = register("demonstone_brick_slab", () -> new SlabBlock(stone(MapColor.COLOR_RED)));
    public static final DeferredBlock<SlabBlock> UNDERSTONE_BRICK_SLAB = register("understone_brick_slab", () -> new SlabBlock(stone(MapColor.COLOR_BLACK)));
    public static final DeferredBlock<StairBlock> THUNDERSTONE_BRICK_STAIRS = register("thunderstone_brick_stairs", () -> new StairBlock(THUNDERSTONE_BRICKS.get().defaultBlockState(), stone(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<StairBlock> DEMONSTONE_BRICK_STAIRS = register("demonstone_brick_stairs", () -> new StairBlock(DEMONSTONE_BRICKS.get().defaultBlockState(), stone(MapColor.COLOR_RED)));
    public static final DeferredBlock<StairBlock> UNDERSTONE_BRICK_STAIRS = register("understone_brick_stairs", () -> new StairBlock(UNDERSTONE_BRICKS.get().defaultBlockState(), stone(MapColor.COLOR_BLACK)));
    public static final DeferredBlock<Block> CORRUPT_STONE = simple("corrupt_stone",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3f, 30f));
    public static final DeferredBlock<WallBlock> CORRUPT_STONE_WALL = register("corrupt_stone_wall", () -> new WallBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3f, 30f).forceSolidOn()));

    // ---- Madeira da Underworld ----
    public static final DeferredBlock<RotatedPillarBlock> UNDERWOOD_LOG = register("underwood_log", () -> new RotatedPillarBlock(wood()));
    public static final DeferredBlock<Block> UNDERWOOD_PLANKS = simple("underwood_planks", wood());
    public static final DeferredBlock<SlabBlock> UNDERWOOD_SLAB = register("underwood_slab", () -> new SlabBlock(wood()));
    public static final DeferredBlock<StairBlock> UNDERWOOD_STAIRS = register("underwood_stairs", () -> new StairBlock(UNDERWOOD_PLANKS.get().defaultBlockState(), wood()));

    // ---- Luzes (light_block:0..4) ----
    private static BlockBehaviour.Properties light() {
        return stone(MapColor.COLOR_BLACK).lightLevel(s -> 15);
    }
    public static final DeferredBlock<Block> UNDERWORLD_LANTERN = simple("underworld_lantern", light());
    public static final DeferredBlock<Block> UNDERLAMP = simple("underlamp", light());
    public static final DeferredBlock<Block> FANCY_UNDERLAMP = simple("fancy_underlamp", light());
    public static final DeferredBlock<Block> FANCY_UNDERLAMP_2 = simple("fancy_underlamp_2", light());
    public static final DeferredBlock<Block> FANCY_UNDERLAMP_3 = simple("fancy_underlamp_3", light());

    // ---- Minérios da Underworld (ore_block:0..3) ----
    public static final DeferredBlock<Block> UNDERWORLD_IRON_ORE = simple("underworld_iron_ore", stone(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> UNDERWORLD_GOLD_ORE = simple("underworld_gold_ore", stone(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> UNDERWORLD_DIAMOND_ORE = simple("underworld_diamond_ore", stone(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> UNDERWORLD_EMERALD_ORE = simple("underworld_emerald_ore", stone(MapColor.COLOR_BLACK));

    public static final DeferredBlock<ColoredFallingBlock> UNDERSAND = register("undersand", () -> new ColoredFallingBlock(
            new ColorRGBA(0x2b1f1f), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1f).sound(SoundType.SAND)));

    // ---- Fase 4: portal da Underworld (sem item, inquebrável como no original) ----
    public static final DeferredBlock<com.rumaruka.lc.common.blocks.UnderworldPortalBlock> UNDER_PORTAL = BLOCKS.register("under_portal",
            () -> new com.rumaruka.lc.common.blocks.UnderworldPortalBlock(BlockBehaviour.Properties.of().noCollission().strength(-1f, 3600000f)
                    .noLootTable().sound(SoundType.GLASS).lightLevel(s -> 11).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));

    // ---- Energia LE (fase 2) ----
    private static BlockBehaviour.Properties machine(int light) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(3.5f, 15f);
        return light > 0 ? p.lightLevel(st -> st.getValue(LightningMachineBlock.ACTIVE) ? light : 0) : p;
    }

    private static BlockBehaviour.Properties machine(boolean glows) {
        return machine(glows ? 13 : 0);
    }

    public static final List<DeferredBlock<LightningCellBlock>> CELLS = new ArrayList<>();
    public static final DeferredBlock<LightningCellBlock> LIGHTNING_CELL = cell("lightning_cell", LightningCellBlock.Tier.BASIC);
    public static final DeferredBlock<LightningCellBlock> ADVANCED_LIGHTNING_CELL = cell("advanced_lightning_cell", LightningCellBlock.Tier.ADVANCED);
    public static final DeferredBlock<LightningCellBlock> MYSTIC_LIGHTNING_CELL = cell("mystic_lightning_cell", LightningCellBlock.Tier.MYSTIC);
    public static final DeferredBlock<LightningCellBlock> CREATIVE_LIGHTNING_CELL = cell("creative_lightning_cell", LightningCellBlock.Tier.CREATIVE);

    private static DeferredBlock<LightningCellBlock> cell(String name, LightningCellBlock.Tier tier) {
        DeferredBlock<LightningCellBlock> b = register(name, () -> new LightningCellBlock(tier,
                metal(MapColor.COLOR_LIGHT_BLUE).strength(tier == LightningCellBlock.Tier.CREATIVE ? -1f : 5f, tier == LightningCellBlock.Tier.CREATIVE ? 3600000f : 30f)));
        CELLS.add(b);
        return b;
    }

    public static final List<DeferredBlock<AirTerminalBlock>> AIR_TERMINALS = new ArrayList<>();
    static {
        for (AirTerminalBlock.Metal metal : AirTerminalBlock.Metal.values()) {
            AIR_TERMINALS.add(register(metal.id + "_air_terminal", () -> new AirTerminalBlock(metal,
                    metal(MapColor.METAL).strength(3f, 15f).noOcclusion())));
        }
    }

    public static final DeferredBlock<LightningMachineBlock> LIGHTNING_FURNACE = register("lightning_furnace", () -> new LightningMachineBlock(
            machine(true), LCTiles.LIGHTNING_FURNACE, LightningFurnaceBE::new));
    public static final DeferredBlock<LightningMachineBlock> LIGHTNING_CRUSHER = register("lightning_crusher", () -> new LightningMachineBlock(
            machine(true), LCTiles.LIGHTNING_CRUSHER, LightningCrusherBE::new));
    public static final DeferredBlock<LightningMachineBlock> LIGHTNING_INFUSER = register("lightning_infuser", () -> new LightningMachineBlock(
            machine(false), LCTiles.LIGHTNING_INFUSER, LightningInfuserBE::new));

    // ---- Fase 2b ----
    public static final DeferredBlock<LightningMachineBlock> STATIC_GENERATOR = register("static_generator", () -> new LightningMachineBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(10f, 100f).lightLevel(st -> st.getValue(LightningMachineBlock.ACTIVE) ? 4 : 0),
            LCTiles.STATIC_GENERATOR, com.rumaruka.lc.common.tiles.machines.StaticGeneratorBE::new));
    public static final DeferredBlock<com.rumaruka.lc.common.blocks.ChargingPlateBlock> CHARGING_PLATE = register("charging_plate",
            () -> new com.rumaruka.lc.common.blocks.ChargingPlateBlock(metal(MapColor.COLOR_YELLOW).strength(0.5f).noCollission().forceSolidOn()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final List<DeferredBlock<com.rumaruka.lc.common.blocks.WirelessBlock>> WIRELESS = new ArrayList<>();
    static {
        String[] ids = {"le_transmitter_1", "le_transmitter_2", "le_transmitter_3", "le_receiver_1", "le_receiver_2", "le_receiver_3"};
        var tiers = com.rumaruka.lc.common.blocks.WirelessBlock.Tier.values();
        for (int i = 0; i < ids.length; i++) {
            var tier = tiers[i];
            WIRELESS.add(register(ids[i], () -> new com.rumaruka.lc.common.blocks.WirelessBlock(tier, metal(MapColor.METAL).strength(5f, 30f).noOcclusion())));
        }
    }

    public static final DeferredBlock<com.rumaruka.lc.common.blocks.LightningDirectionalBlock> LIGHTNING_BREAKER = register("lightning_breaker",
            () -> new com.rumaruka.lc.common.blocks.LightningDirectionalBlock(metal(MapColor.METAL).strength(3f, 30f),
                    LCTiles.LIGHTNING_BREAKER, com.rumaruka.lc.common.tiles.LightningBreakerBE::new));
    public static final DeferredBlock<com.rumaruka.lc.common.blocks.LightningDirectionalBlock> LIGHTNING_MINER = register("lightning_miner",
            () -> new com.rumaruka.lc.common.blocks.LightningDirectionalBlock(metal(MapColor.GOLD).strength(3f, 30f),
                    LCTiles.LIGHTNING_MINER, com.rumaruka.lc.common.tiles.machines.LightningMinerBE::new));
    public static final DeferredBlock<com.rumaruka.lc.common.blocks.EnergyBusBlock> RF_PROVIDER = register("rf_provider",
            () -> new com.rumaruka.lc.common.blocks.EnergyBusBlock(true, metal(MapColor.METAL).strength(5f, 30f)));
    public static final DeferredBlock<com.rumaruka.lc.common.blocks.EnergyBusBlock> RF_RECEIVER = register("rf_receiver",
            () -> new com.rumaruka.lc.common.blocks.EnergyBusBlock(false, metal(MapColor.METAL).strength(5f, 30f)));
    public static final DeferredBlock<LightningMachineBlock> ENCH_REALLOCATOR = register("ench_reallocator", () -> new LightningMachineBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                    .strength(10f, 100f).lightLevel(st -> st.getValue(LightningMachineBlock.ACTIVE) ? 7 : 0),
            LCTiles.ENCH_REALLOCATOR, com.rumaruka.lc.common.tiles.machines.EnchReallocatorBE::new));

    // ---- Fase 4b: TNTs da Underworld e canhões ----
    private static BlockBehaviour.Properties tnt() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(10f, 5f).sound(SoundType.SAND).ignitedByLava();
    }

    public static final DeferredBlock<com.rumaruka.lc.common.blocks.UnderTntBlock> RAMPART_TNT = register("rampart_tnt",
            () -> new com.rumaruka.lc.common.blocks.UnderTntBlock(com.rumaruka.lc.common.blocks.UnderTntBlock.Kind.RAMPART, tnt()));
    public static final DeferredBlock<com.rumaruka.lc.common.blocks.UnderTntBlock> LIGHTNING_TNT = register("lightning_tnt",
            () -> new com.rumaruka.lc.common.blocks.UnderTntBlock(com.rumaruka.lc.common.blocks.UnderTntBlock.Kind.LIGHTNING, tnt()));
    public static final DeferredBlock<com.rumaruka.lc.common.blocks.UnderTntBlock> MYSTIC_TNT = register("mystic_tnt",
            () -> new com.rumaruka.lc.common.blocks.UnderTntBlock(com.rumaruka.lc.common.blocks.UnderTntBlock.Kind.MYSTIC, tnt()));

    public static final List<DeferredBlock<com.rumaruka.lc.common.blocks.CannonBlock>> CANNONS = new ArrayList<>();
    static {
        String[] ids = {"underworld_cannon", "lightning_cannon", "elite_lightning_cannon"};
        for (int i = 0; i < ids.length; i++) {
            int tier = i;
            CANNONS.add(register(ids[i], () -> new com.rumaruka.lc.common.blocks.CannonBlock(tier, metal(MapColor.METAL).strength(5f, 150f).noOcclusion())));
        }
    }
}
