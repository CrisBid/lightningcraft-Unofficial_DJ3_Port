package com.rumaruka.lc.gametest;

import com.rumaruka.lc.LightningCraft;
import com.rumaruka.lc.init.LCBlocks;
import com.rumaruka.lc.common.blocks.AirTerminalBlock;
import com.rumaruka.lc.common.blocks.LightningDirectionalBlock;
import com.rumaruka.lc.common.items.WirelessMarkerItem;
import com.rumaruka.lc.common.tiles.EnergyBusBE;
import com.rumaruka.lc.common.tiles.LightningCellBE;
import com.rumaruka.lc.common.tiles.WirelessReceiverBE;
import com.rumaruka.lc.common.tiles.machines.EnchReallocatorBE;
import com.rumaruka.lc.common.tiles.machines.LightningMinerBE;
import com.rumaruka.lc.common.tiles.machines.StaticGeneratorBE;
import com.rumaruka.lc.common.tiles.machines.LightningCrusherBE;
import com.rumaruka.lc.common.tiles.machines.LightningFurnaceBE;
import com.rumaruka.lc.common.tiles.machines.LightningInfuserBE;
import com.rumaruka.lc.init.LCItems;
import com.rumaruka.lc.init.LCRecipes;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/** PORT (DJ3 1.21.1): testes automáticos do port, rodados com {@code gradlew runGameTestServer}. */
@GameTestHolder(LightningCraft.MODID)
@PrefixGameTestTemplate(false)
public class LCGameTest {

    /** Todo bloco tem item, loot table e modelo de item declarados; nada some do registro. */
    @GameTest(template = "dj3_empty")
    public static void registry(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        var server = helper.getLevel().getServer();
        int blocks = 0;
        for (var holder : LCBlocks.blocksWithItem()) {
            Block block = holder.get();
            blocks++;
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (block.asItem() == Items.AIR) problems.add("sem item: " + id);
            ResourceKey<LootTable> loot = block.getLootTable();
            if (server.reloadableRegistries().getLootTable(loot) == LootTable.EMPTY) problems.add("sem loot table: " + id);
        }
        long items = BuiltInRegistries.ITEM.keySet().stream().filter(k -> k.getNamespace().equals(LightningCraft.MODID)).count();
        LightningCraft.logger.info("[DJ3 port] {} blocos com item, {} itens no namespace {}", blocks, items, LightningCraft.MODID);
        helper.assertTrue(problems.isEmpty(), String.join("; ", problems));
        helper.succeed();
    }

    /** As receitas geradas na fase 1 carregam (inclusive as de lingotes de outros mods, se houver). */
    @GameTest(template = "dj3_empty")
    public static void recipes(GameTestHelper helper) {
        RecipeManager manager = helper.getLevel().getRecipeManager();
        long ours = manager.getRecipes().stream().filter(r -> r.id().getNamespace().equals(LightningCraft.MODID)).count();
        LightningCraft.logger.info("[DJ3 port] {} receitas do namespace {}", ours, LightningCraft.MODID);
        List<String> missing = new ArrayList<>();
        for (String id : List.of("electricium_block", "electricium_ingot_from_block", "skyfather_ingot_from_nuggets", "mystic_ingot_from_dust",
                "iron_rod", "copper_plate", "electricium_rod", "thunderstone", "chiseled_demonstone_bricks", "understone_brick_stairs",
                "fancy_underlamp_from_fancy_underlamp_3", "corrupt_stone_wall", "underwood_planks", "diamond_from_underworld_ore",
                "lightning_upgrade", "lightning_infuser", "transform/electricium_ingot")) {
            if (manager.byKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, id)).isEmpty()) missing.add(id);
        }
        helper.assertTrue(missing.isEmpty(), "receitas ausentes: " + missing);
        helper.succeed();
    }

    /** Ferro + ouro + diamante atingidos por um raio viram Electricium (LightningTransformRecipes do original). */
    @GameTest(template = "dj3_box", timeoutTicks = 100)
    public static void lightningTransform(GameTestHelper helper) {
        // chão de pedra 5x5 para os itens não caírem para fora da estrutura
        for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) helper.setBlock(x, 0, z, net.minecraft.world.level.block.Blocks.STONE);
        BlockPos pos = new BlockPos(3, 1, 3);
        Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(pos));
        for (ItemStack stack : List.of(new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.DIAMOND))) {
            ItemEntity entity = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, stack);
            entity.setDeltaMovement(Vec3.ZERO);
            helper.getLevel().addFreshEntity(entity);
        }
        helper.runAfterDelay(10, () -> {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(helper.getLevel());
            bolt.moveTo(at);
            helper.getLevel().addFreshEntity(bolt);
        });
        // o resultado tem que sobreviver ao raio e ao fogo
        helper.runAfterDelay(60, () -> {
            helper.assertItemEntityPresent(LCItems.ELECTRICIUM_INGOT.get(), pos, 3);
            helper.assertItemEntityNotPresent(Items.IRON_INGOT, pos, 3);
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ fase 2a

    /** Receitas de crafting da fase 2 e os tipos crusher e infusion carregam por completo. */
    @GameTest(template = "dj3_empty")
    public static void phase2Recipes(GameTestHelper helper) {
        RecipeManager manager = helper.getLevel().getRecipeManager();
        List<String> missing = new ArrayList<>();
        for (String id : List.of("lightning_cell", "advanced_lightning_cell", "mystic_lightning_cell", "iron_air_terminal",
                "electricium_air_terminal", "lightning_furnace", "lightning_crusher", "crusher/diamond_dust", "infusion/skyfather_ingot")) {
            if (manager.byKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, id)).isEmpty()) missing.add(id);
        }
        int crusher = manager.getAllRecipesFor(LCRecipes.CRUSHER_TYPE.get()).size();
        int infusion = manager.getAllRecipesFor(LCRecipes.INFUSION_TYPE.get()).size();
        LightningCraft.logger.info("[DJ3 port] {} receitas de crusher, {} de infusion", crusher, infusion);
        helper.assertTrue(missing.isEmpty(), "receitas ausentes: " + missing);
        helper.assertTrue(crusher == 38, "esperava 38 receitas de crusher, veio " + crusher);
        helper.assertTrue(infusion == 41, "esperava 41 receitas de infusion (23 da fase 2 + 18 da fase 3), veio " + infusion);
        helper.succeed();
    }

    /** Uma cell com Air Terminal de Electricium absorve um raio próximo: +100 LE × 0,9. */
    @GameTest(template = "dj3_box", timeoutTicks = 60)
    public static void cellAbsorbsLightning(GameTestHelper helper) {
        BlockPos cellPos = new BlockPos(2, 1, 2);
        helper.setBlock(cellPos, LCBlocks.LIGHTNING_CELL.get());
        helper.setBlock(cellPos.above(), LCBlocks.AIR_TERMINALS.get(AirTerminalBlock.Metal.ELECTRICIUM.ordinal()).get());
        helper.runAfterDelay(2, () -> {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(helper.getLevel());
            bolt.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 1, 4))));
            bolt.setVisualOnly(true);
            helper.getLevel().addFreshEntity(bolt);
        });
        helper.succeedWhen(() -> {
            LightningCellBE cell = helper.getBlockEntity(cellPos);
            helper.assertTrue(Math.abs(cell.getStoredPower() - 90) < 1e-6, "LE na cell: " + cell.getStoredPower());
            helper.assertTrue(cell.getEfficiency() == 0.9, "eficiência: " + cell.getEfficiency());
        });
    }

    private static LightningCellBE chargedCell(GameTestHelper helper, BlockPos pos, double power) {
        helper.setBlock(pos, LCBlocks.LIGHTNING_CELL.get());
        LightningCellBE cell = helper.getBlockEntity(pos);
        cell.setStoredPower(power);
        return cell;
    }

    /** Furnace encostada na cell: 2 itens por 1 LE. */
    @GameTest(template = "dj3_box", timeoutTicks = 200)
    public static void furnaceSmelts(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.LIGHTNING_FURNACE.get());
        LightningFurnaceBE furnace = helper.getBlockEntity(pos);
        furnace.inventory.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 2));
        helper.succeedWhen(() -> {
            helper.assertTrue(furnace.inventory.getStackInSlot(1).is(Items.IRON_INGOT) && furnace.inventory.getStackInSlot(1).getCount() == 2,
                    "saída: " + furnace.inventory.getStackInSlot(1));
            helper.assertTrue(Math.abs(cell.getStoredPower() - 99) < 1e-6, "LE na cell: " + cell.getStoredPower());
        });
    }

    /** Sem cell, a furnace não funciona. */
    @GameTest(template = "dj3_box", timeoutTicks = 100)
    public static void furnaceNeedsCell(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.LIGHTNING_FURNACE.get());
        LightningFurnaceBE furnace = helper.getBlockEntity(pos);
        furnace.inventory.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 2));
        helper.runAfterDelay(90, () -> {
            helper.assertTrue(furnace.inventory.getStackInSlot(1).isEmpty(), "produziu sem energia");
            helper.succeed();
        });
    }

    /** Crusher: minério de diamante vira 3 Diamond Dust por receita JSON, gastando 5 LE. */
    @GameTest(template = "dj3_box", timeoutTicks = 200)
    public static void crusherCrushes(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(2, 2, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.LIGHTNING_CRUSHER.get());
        LightningCrusherBE crusher = helper.getBlockEntity(pos);
        crusher.inventory.setStackInSlot(0, new ItemStack(Items.DIAMOND_ORE));
        helper.succeedWhen(() -> {
            ItemStack out = crusher.inventory.getStackInSlot(1);
            helper.assertTrue(out.is(LCItems.DIAMOND_DUST.get()) && out.getCount() == 3, "saída: " + out);
            helper.assertTrue(Math.abs(cell.getStoredPower() - 95) < 1e-6, "LE na cell: " + cell.getStoredPower());
        });
    }

    /**
     * Infusion Table com Lightning Upgrade: ferro + ouro + diamante viram Electricium, custo 30 LE.
     * Sem upgrade leva 600 ticks; o limite de 400 só passa se o upgrade dobrar a velocidade.
     */
    @GameTest(template = "dj3_box", timeoutTicks = 400)
    public static void upgradedInfuser(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(3, 1, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.LIGHTNING_INFUSER.get());
        LightningInfuserBE infuser = helper.getBlockEntity(pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack upgrade = new ItemStack(LCItems.LIGHTNING_UPGRADE.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, upgrade);
        BlockPos abs = helper.absolutePos(pos);
        upgrade.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false)));
        helper.assertTrue(infuser.isUpgraded() && upgrade.getCount() == 1, "upgrade não aplicado");
        upgrade.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false)));
        helper.assertTrue(upgrade.getCount() == 1, "upgrade aplicado duas vezes");
        infuser.inventory.setStackInSlot(0, new ItemStack(Items.IRON_INGOT));
        infuser.inventory.setStackInSlot(2, new ItemStack(Items.DIAMOND));
        infuser.inventory.setStackInSlot(4, new ItemStack(Items.GOLD_INGOT));
        helper.succeedWhen(() -> {
            ItemStack out = infuser.inventory.getStackInSlot(5);
            helper.assertTrue(out.is(LCItems.ELECTRICIUM_INGOT.get()), "saída: " + out);
            helper.assertTrue(infuser.inventory.getStackInSlot(0).isEmpty() && infuser.inventory.getStackInSlot(2).isEmpty(), "entrada não consumida");
            helper.assertTrue(Math.abs(cell.getStoredPower() - 70) < 1e-6, "LE na cell: " + cell.getStoredPower());
        });
    }

    /** Lightning Upgrade numa cell: capacidade × 1,5; ao quebrar, o upgrade volta como item. */
    @GameTest(template = "dj3_box", timeoutTicks = 40)
    public static void upgradedCell(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        LightningCellBE cell = chargedCell(helper, pos, 0);
        helper.assertTrue(cell.applyUpgrade(), "upgrade recusado");
        helper.assertTrue(cell.getMaxPower() == 1500, "capacidade: " + cell.getMaxPower());
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.succeedWhen(() -> {
            helper.assertItemEntityPresent(LCItems.LIGHTNING_UPGRADE.get(), pos, 2);
            helper.assertItemEntityPresent(LCBlocks.LIGHTNING_CELL.get().asItem(), pos, 2);
        });
    }

    // ------------------------------------------------------------------ fase 2b

    @GameTest(template = "dj3_empty")
    public static void phase2bRecipes(GameTestHelper helper) {
        RecipeManager manager = helper.getLevel().getRecipeManager();
        List<String> missing = new ArrayList<>();
        for (String id : List.of("lightning_breaker", "lightning_miner", "static_generator", "ench_reallocator", "le_transmitter_1",
                "le_transmitter_3", "le_receiver_1", "le_receiver_3", "rf_provider", "rf_receiver", "wireless_marker",
                "wireless_marker_reset", "charging_plate")) {
            if (manager.byKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, id)).isEmpty()) missing.add(id);
        }
        helper.assertTrue(missing.isEmpty(), "receitas ausentes: " + missing);
        helper.succeed();
    }

    private static void useItem(GameTestHelper helper, Player player, ItemStack stack, BlockPos rel) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos abs = helper.absolutePos(rel);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false)));
    }

    /**
     * Cell + transmissor tier 1 de um lado, receptor + furnace do outro, ligados com o Tx/Rx Link Tag.
     * A furnace gasta 1 LE / eficiência do link, com eficiência 0,45 − distância² × 0,00025.
     */
    @GameTest(template = "dj3_box", timeoutTicks = 200)
    public static void wirelessLink(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 1), 100);
        BlockPos txPos = new BlockPos(1, 1, 2), rxPos = new BlockPos(4, 1, 4), furnacePos = new BlockPos(4, 1, 5);
        helper.setBlock(txPos, LCBlocks.WIRELESS.get(0).get());
        helper.setBlock(rxPos, LCBlocks.WIRELESS.get(3).get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack marker = new ItemStack(LCItems.WIRELESS_MARKER.get());
        useItem(helper, player, marker, txPos);
        helper.assertTrue(WirelessMarkerItem.isMarked(marker), "transmissor não marcado");
        useItem(helper, player, marker, rxPos);
        WirelessReceiverBE rx = helper.getBlockEntity(rxPos);
        helper.assertTrue(helper.absolutePos(txPos).equals(rx.txPos()), "receptor não ligado: " + rx.txPos());
        helper.setBlock(furnacePos, LCBlocks.LIGHTNING_FURNACE.get());
        LightningFurnaceBE furnace = helper.getBlockEntity(furnacePos);
        furnace.inventory.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 2));
        double eff = 0.45 - helper.absolutePos(txPos).distSqr(helper.absolutePos(rxPos)) * 0.00025;
        helper.succeedWhen(() -> {
            helper.assertTrue(Math.abs(rx.efficiency - eff) < 1e-9, "eficiência do link: " + rx.efficiency);
            helper.assertTrue(furnace.inventory.getStackInSlot(1).getCount() == 2, "saída: " + furnace.inventory.getStackInSlot(1));
            helper.assertTrue(Math.abs(cell.getStoredPower() - (100 - 1 / eff)) < 1e-6, "LE na cell: " + cell.getStoredPower());
        });
    }

    /** Electrostatic Generator: com a carga quase em 100, um bloco a mais chama o raio que a cell (com terminal) absorve. */
    @GameTest(template = "dj3_box", timeoutTicks = 100)
    public static void staticGenerator(GameTestHelper helper) {
        BlockPos cellPos = new BlockPos(2, 1, 2);
        LightningCellBE cell = chargedCell(helper, cellPos, 100);
        helper.setBlock(cellPos.above(), LCBlocks.AIR_TERMINALS.get(AirTerminalBlock.Metal.SKYFATHER.ordinal()).get());
        BlockPos genPos = new BlockPos(3, 1, 2);
        helper.setBlock(genPos, LCBlocks.STATIC_GENERATOR.get());
        StaticGeneratorBE gen = helper.getBlockEntity(genPos);
        gen.storedCharge = 99.5;
        gen.inventory.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 4));
        helper.succeedWhen(() -> {
            helper.assertTrue(cell.getStoredPower() > 199, "LE na cell: " + cell.getStoredPower());
            helper.assertTrue(gen.storedCharge < 1, "carga: " + gen.storedCharge);
        });
    }

    /** Breaker virado para cima quebra a pedra por 0,3 LE. */
    @GameTest(template = "dj3_box", timeoutTicks = 60)
    public static void breakerBreaks(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.LIGHTNING_BREAKER.get().defaultBlockState().setValue(LightningDirectionalBlock.FACING, Direction.UP));
        helper.setBlock(pos.above(), net.minecraft.world.level.block.Blocks.STONE);
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.AIR, pos.above());
            helper.assertTrue(Math.abs(cell.getStoredPower() - 99.7) < 1e-6, "LE na cell: " + cell.getStoredPower());
        });
    }

    /** Miner em túnel 1x1 para cima: tira a pedra, guarda o pedregulho e tapa o buraco com terra dos slots. */
    @GameTest(template = "dj3_box", timeoutTicks = 200)
    public static void minerMines(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.LIGHTNING_MINER.get().defaultBlockState().setValue(LightningDirectionalBlock.FACING, Direction.UP));
        helper.setBlock(pos.above(), net.minecraft.world.level.block.Blocks.STONE);
        LightningMinerBE miner = helper.getBlockEntity(pos);
        miner.mode = LightningMinerBE.Mode.SHAFT;
        miner.inventory.setStackInSlot(0, new ItemStack(Items.DIRT, 4));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.DIRT, pos.above());
            helper.assertTrue(miner.inventory.getStackInSlot(0).getCount() == 3, "terra: " + miner.inventory.getStackInSlot(0));
            helper.assertTrue(miner.inventory.getStackInSlot(1).is(Items.COBBLESTONE), "drop: " + miner.inventory.getStackInSlot(1));
            helper.assertTrue(Math.abs(cell.getStoredPower() - 99.5) < 1e-6, "LE na cell: " + cell.getStoredPower());
        });
    }

    /** LE to RF Export Bus: cada LE da cell vira 50 FE. */
    @GameTest(template = "dj3_box", timeoutTicks = 40)
    public static void rfProvider(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.RF_PROVIDER.get());
        EnergyBusBE bus = helper.getBlockEntity(pos);
        helper.runAfterDelay(10, () -> {
            int fe = bus.getEnergyStored();
            helper.assertTrue(fe > 0 && fe % 50 == 0, "FE: " + fe);
            helper.assertTrue(Math.abs(cell.getStoredPower() + fe / 50D - 100) < 1e-6, "LE " + cell.getStoredPower() + " e FE " + fe);
            helper.assertTrue(helper.getLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                    helper.absolutePos(pos), Direction.NORTH) != null, "sem capability de energia");
            helper.succeed();
        });
    }

    /** RF Lightning Generator: 50.000 FE viram um raio sobre a cell, que absorve 100 LE × eficiência. */
    @GameTest(template = "dj3_box", timeoutTicks = 150)
    public static void rfReceiver(GameTestHelper helper) {
        BlockPos cellPos = new BlockPos(2, 1, 2);
        LightningCellBE cell = chargedCell(helper, cellPos, 0);
        helper.setBlock(cellPos.above(), LCBlocks.AIR_TERMINALS.get(AirTerminalBlock.Metal.SKYFATHER.ordinal()).get());
        BlockPos pos = new BlockPos(3, 1, 2);
        helper.setBlock(pos, LCBlocks.RF_RECEIVER.get());
        EnergyBusBE bus = helper.getBlockEntity(pos);
        bus.setEnergyStored(50_000);
        helper.succeedWhen(() -> {
            helper.assertTrue(Math.abs(cell.getStoredPower() - 100) < 1e-6, "LE na cell: " + cell.getStoredPower());
            helper.assertTrue(bus.getEnergyStored() == 0, "FE: " + bus.getEnergyStored());
        });
    }

    /** Enchantment Reallocator: passa Sharpness de um livro encantado para um livro comum, cobrando 5 níveis e 55 LE. */
    @GameTest(template = "dj3_box", timeoutTicks = 260)
    public static void enchReallocator(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.ENCH_REALLOCATOR.get());
        EnchReallocatorBE realloc = helper.getBlockEntity(pos);
        var sharpness = helper.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        realloc.inventory.setStackInSlot(0, net.minecraft.world.item.EnchantedBookItem.createForEnchantment(
                new net.minecraft.world.item.enchantment.EnchantmentInstance(sharpness, 3)));
        realloc.inventory.setStackInSlot(1, new ItemStack(Items.BOOK));
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.giveExperienceLevels(10);
        helper.assertTrue(realloc.handleButton(1, player), "botão recusado");
        helper.succeedWhen(() -> {
            ItemStack bottom = realloc.inventory.getStackInSlot(1);
            helper.assertTrue(bottom.is(Items.ENCHANTED_BOOK), "baixo: " + bottom);
            helper.assertTrue(net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentsForCrafting(bottom).getLevel(sharpness) == 3, "sem Sharpness III");
            helper.assertTrue(realloc.inventory.getStackInSlot(0).is(Items.BOOK), "cima: " + realloc.inventory.getStackInSlot(0));
            helper.assertTrue(player.experienceLevel == 5, "níveis: " + player.experienceLevel);
            helper.assertTrue(Math.abs(cell.getStoredPower() - 45) < 1e-6, "LE na cell: " + cell.getStoredPower());
        });
    }

    // ------------------------------------------------------------------ fase 3

    private static ItemStack gear(java.util.function.Supplier<? extends net.minecraft.world.item.Item> item) {
        return new ItemStack(item.get());
    }

    /** Receitas, encantamentos e poções da fase 3. */
    @GameTest(template = "dj3_empty")
    public static void phase3Registry(GameTestHelper helper) {
        RecipeManager manager = helper.getLevel().getRecipeManager();
        List<String> missing = new ArrayList<>();
        for (String id : List.of("golf_club", "golden_golf_club", "electricium_hammer", "electricium_sword", "electricium_pickaxe",
                "electricium_boots", "skyfather_hammer", "skyfather_hoe", "skyfather_chestplate", "kinetic_sword", "kinetic_boots",
                "battery_1", "battery_2", "battery_3", "item_magnet_1", "item_magnet_4", "infusion/soul_sword", "infusion/ice_sword",
                "infusion/mystic_hammer", "infusion/mystic_boots", "infusion/demon_warding_potion", "infusion/long_demon_warding_potion")) {
            if (manager.byKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, id)).isEmpty()) missing.add(id);
        }
        helper.assertTrue(missing.isEmpty(), "receitas ausentes: " + missing);
        var enchants = helper.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        helper.assertTrue(enchants.getHolder(com.rumaruka.lc.common.items.gear.LCGear.HAND_OF_THOR).isPresent(), "sem Hand of Thor");
        helper.assertTrue(enchants.getHolder(com.rumaruka.lc.common.items.gear.LCGear.ELECTROSTATIC_AURA).isPresent(), "sem Electrostatic Aura");
        helper.assertTrue(BuiltInRegistries.POTION.containsKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, "long_demon_warding")), "sem poção");
        long ours = manager.getRecipes().stream().filter(r -> r.id().getNamespace().equals(LightningCraft.MODID)).count();
        LightningCraft.logger.info("[DJ3 port] fase 3: {} receitas no namespace", ours);
        helper.succeed();
    }

    /** A poção de Demon Warding sai da Infusion Table a partir de uma poção mundana (ingrediente por componente). */
    @GameTest(template = "dj3_empty")
    public static void demonWardingInfusion(GameTestHelper helper) {
        var mundane = net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.MUNDANE);
        var blood = new ItemStack(LCItems.DEMON_BLOOD.get());
        var carrot = new ItemStack(Items.GOLDEN_CARROT);
        var input = new com.rumaruka.lc.common.recipes.infusion.InfusionInput(mundane, blood, carrot, blood.copy(), carrot.copy());
        var recipe = helper.getLevel().getRecipeManager().getRecipeFor(LCRecipes.INFUSION_TYPE.get(), input, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "a poção mundana não casou com nenhuma receita");
        ItemStack out = recipe.get().value().assemble(input, helper.getLevel().registryAccess());
        var contents = out.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
        helper.assertTrue(contents != null && contents.is(com.rumaruka.lc.init.LCEffects.DEMON_WARDING_POTION), "resultado: " + out);
        var water = net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.WATER);
        var wrong = new com.rumaruka.lc.common.recipes.infusion.InfusionInput(water, blood, carrot, blood.copy(), carrot.copy());
        helper.assertTrue(helper.getLevel().getRecipeManager().getRecipeFor(LCRecipes.INFUSION_TYPE.get(), wrong, helper.getLevel()).isEmpty(),
                "a água casou com a receita da poção mundana");
        helper.succeed();
    }

    /** Picareta Skyfather funde o minério; agachado ou com Electricium, não. Mystic conta Fortuna +2. */
    @GameTest(template = "dj3_box")
    public static void autoSmeltAndFortune(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        var ore = net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState();
        ItemStack sky = gear(LCItems.SKYFATHER.pickaxe);
        player.setItemInHand(InteractionHand.MAIN_HAND, sky);
        var drops = Block.getDrops(ore, level, pos, null, player, sky);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(Items.IRON_INGOT)) && drops.stream().noneMatch(s -> s.is(Items.RAW_IRON)), "Skyfather: " + drops);
        helper.assertTrue(sky.getDamageValue() > 0, "a autofundição não gastou a picareta");
        player.setShiftKeyDown(true);
        drops = Block.getDrops(ore, level, pos, null, player, sky);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(Items.RAW_IRON)), "agachado: " + drops);
        player.setShiftKeyDown(false);
        ItemStack elec = gear(LCItems.ELECTRICIUM.pickaxe);
        player.setItemInHand(InteractionHand.MAIN_HAND, elec);
        drops = Block.getDrops(ore, level, pos, null, player, elec);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(Items.RAW_IRON)), "Electricium: " + drops);
        var fortune = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE);
        int mystic = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(fortune, gear(LCItems.MYSTIC.pickaxe));
        int skyF = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(fortune, sky);
        helper.assertTrue(mystic == 2 && skyF == 0, "Fortuna: Mystic " + mystic + ", Skyfather " + skyF);
        helper.succeed();
    }

    /** Blazing Sword põe fogo, Glacial Sword congela e Soul Sword rouba vida. */
    @GameTest(template = "dj3_box", timeoutTicks = 40)
    public static void specialSwords(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        var blazeTarget = helper.spawn(EntityType.IRON_GOLEM, new BlockPos(1, 1, 1));
        var iceTarget = helper.spawn(EntityType.IRON_GOLEM, new BlockPos(3, 1, 1));
        var soulTarget = helper.spawn(EntityType.IRON_GOLEM, new BlockPos(5, 1, 1));
        player.setItemInHand(InteractionHand.MAIN_HAND, gear(LCItems.BLAZE_SWORD));
        blazeTarget.hurt(player.damageSources().playerAttack(player), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, gear(LCItems.ICE_SWORD));
        iceTarget.hurt(player.damageSources().playerAttack(player), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, gear(LCItems.SOUL_SWORD));
        float before = soulTarget.getHealth();
        soulTarget.hurt(player.damageSources().playerAttack(player), 1);
        helper.assertTrue(blazeTarget.getRemainingFireTicks() > 20 * 60, "sem fogo: " + blazeTarget.getRemainingFireTicks());
        helper.assertTrue(iceTarget.hasEffect(com.rumaruka.lc.init.LCEffects.FROZEN), "sem Frozen");
        // 15% de 100 de vida + 1 de dano
        helper.assertTrue(before - soulTarget.getHealth() > 15, "Soul Sword tirou só " + (before - soulTarget.getHealth()));
        helper.succeed();
    }

    /** Kinetic: o golpe tira dano da bateria e a armadura completa bloqueia o dano com LE. */
    @GameTest(template = "dj3_box", timeoutTicks = 40)
    public static void kineticGear(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack battery = LCItems.BATTERIES.get(0).get().charged();
        player.getInventory().setItem(9, battery);
        var golem = helper.spawn(EntityType.IRON_GOLEM, new BlockPos(2, 1, 2));
        float before = golem.getHealth();
        com.rumaruka.lc.common.items.gear.InventoryLE.hitEntity(golem, player, com.rumaruka.lc.common.items.gear.KineticGear.Sword.ATTACK_DAMAGE, true);
        helper.assertTrue(Math.abs(before - golem.getHealth() - 10) < 1e-3, "dano: " + (before - golem.getHealth()));
        helper.assertTrue(Math.abs(com.rumaruka.lc.common.items.gear.BatteryItem.getStored(battery) - 48) < 1e-9, "bateria: " + com.rumaruka.lc.common.items.gear.BatteryItem.getStored(battery));
        var slots = new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) player.setItemSlot(slots[i], gear(LCItems.KINETIC_ARMOR.get(i)));
        boolean hurt = player.hurt(player.damageSources().generic(), 5);
        helper.assertTrue(!hurt && player.getHealth() == player.getMaxHealth(), "a armadura Kinetic não bloqueou");
        helper.assertTrue(Math.abs(com.rumaruka.lc.common.items.gear.BatteryItem.getStored(battery) - 46.5) < 1e-9, "bateria depois do bloqueio: " + com.rumaruka.lc.common.items.gear.BatteryItem.getStored(battery));
        helper.succeed();
    }

    /** Capacete Skyfather dá Visão Noturna; botas Skyfather têm passo e velocidade. */
    @GameTest(template = "dj3_box", timeoutTicks = 60)
    public static void skyArmor(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack helmet = gear(LCItems.SKYFATHER.helmet);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, helmet);
        ItemStack boots = gear(LCItems.MYSTIC.boots);
        double[] step = {0};
        boots.forEachModifier(net.minecraft.world.entity.EquipmentSlot.FEET, (attr, mod) -> {
            if (attr.is(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT)) step[0] += mod.amount();
        });
        helper.assertTrue(Math.abs(step[0] - (2.03578 - 0.6)) < 1e-4, "passo das botas Mystic: " + step[0]);
        helper.onEachTick(() -> helmet.inventoryTick(helper.getLevel(), player, 39, false));
        helper.succeedWhen(() -> helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION), "sem Visão Noturna"));
    }

    /** Mystic conserta 1 ponto a cada 5 s; Kinetic a cada 44 ticks, por 1/50 LE. */
    @GameTest(template = "dj3_empty")
    public static void autoRepair(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack mystic = gear(LCItems.MYSTIC.pickaxe);
        mystic.setDamageValue(5);
        ItemStack kinetic = gear(LCItems.KINETIC_PICKAXE);
        kinetic.setDamageValue(5);
        ItemStack battery = LCItems.BATTERIES.get(0).get().charged();
        player.getInventory().setItem(0, mystic);
        player.getInventory().setItem(1, kinetic);
        player.getInventory().setItem(2, battery);
        player.tickCount = 100;
        com.rumaruka.lc.common.events.GearEvents.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        helper.assertTrue(mystic.getDamageValue() == 4, "Mystic: " + mystic.getDamageValue());
        helper.assertTrue(kinetic.getDamageValue() == 5, "Kinetic consertou fora do tempo");
        player.tickCount = 44 * 5;
        com.rumaruka.lc.common.events.GearEvents.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        helper.assertTrue(kinetic.getDamageValue() == 4, "Kinetic: " + kinetic.getDamageValue());
        helper.assertTrue(Math.abs(com.rumaruka.lc.common.items.gear.BatteryItem.getStored(battery) - 49.98) < 1e-9, "bateria: " + com.rumaruka.lc.common.items.gear.BatteryItem.getStored(battery));
        helper.succeed();
    }

    /** O taco de golfe chama um raio sobre o jogador e gasta 2 de durabilidade. */
    @GameTest(template = "dj3_box", timeoutTicks = 40)
    public static void golfClub(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2)));
        player.moveTo(at.x, at.y, at.z);
        ItemStack club = gear(LCItems.GOLF_CLUB);
        player.setItemInHand(InteractionHand.MAIN_HAND, club);
        club.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        var bolts = helper.getLevel().getEntitiesOfClass(LightningBolt.class, new net.minecraft.world.phys.AABB(at, at).inflate(2));
        helper.assertTrue(bolts.size() == 1, "raios: " + bolts.size());
        helper.assertTrue(com.rumaruka.lc.common.items.gear.LCEffect.isSummoner(bolts.get(0), player), "o raio não marcou quem o chamou");
        helper.assertTrue(club.getDamageValue() == 2, "durabilidade: " + club.getDamageValue());
        helper.succeed();
    }
}
