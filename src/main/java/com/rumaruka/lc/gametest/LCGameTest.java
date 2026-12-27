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
        var player = mockPlayer(helper);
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

    // ------------------------------------------------------------ fase 4a: Underworld

    /**
     * O tipo de dimensão, o bioma, os noise settings e as features da Underworld carregam do datapack.
     * O GameTestServer cria o mundo só com o preset flat (sem dimensões de datapack), então a dimensão em si
     * não existe aqui; o terreno é testado em underworldTerrain.
     */
    @GameTest(template = "dj3_empty")
    public static void underworldRegistry(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var type = access.registryOrThrow(Registries.DIMENSION_TYPE).get(com.rumaruka.lc.init.LCWorld.UNDERWORLD_TYPE);
        helper.assertTrue(type != null, "sem tipo de dimensão");
        helper.assertTrue(!type.hasSkyLight() && type.hasCeiling() && type.height() == 256 && !type.bedWorks() && type.coordinateScale() == 1.0,
                "tipo de dimensão errado");
        helper.assertTrue(access.registryOrThrow(Registries.BIOME).containsKey(com.rumaruka.lc.init.LCWorld.UNDERWORLD_BIOME), "sem bioma");
        helper.assertTrue(access.registryOrThrow(Registries.NOISE_SETTINGS).containsKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, "underworld")), "sem noise settings");
        List<String> missing = new ArrayList<>();
        for (String f : List.of("underworld_iron_ore", "underworld_gold_ore", "underworld_diamond_ore", "underworld_emerald_ore",
                "underworld_light", "underworld_tree", "ice_shrub", "underworld_spring")) {
            if (!access.registryOrThrow(Registries.PLACED_FEATURE).containsKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, f))) missing.add(f);
        }
        helper.assertTrue(missing.isEmpty(), "features ausentes: " + missing);
        helper.assertTrue(com.rumaruka.lc.init.LCWorld.UNDERWORLD_PORTAL_POI.get().is(LCBlocks.UNDER_PORTAL.get().defaultBlockState()), "POI do portal");
        helper.succeed();
    }

    /** Gera ruído e superfície de chunks com os noise settings da Underworld, sem precisar da dimensão. */
    @GameTest(template = "dj3_empty", timeoutTicks = 200)
    public static void underworldTerrain(GameTestHelper helper) {
        var level = helper.getLevel();
        var access = level.registryAccess();
        var settings = access.registryOrThrow(Registries.NOISE_SETTINGS)
                .getHolderOrThrow(ResourceKey.create(Registries.NOISE_SETTINGS, ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, "underworld")));
        var biomes = access.registryOrThrow(Registries.BIOME);
        var gen = new net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator(
                new net.minecraft.world.level.biome.FixedBiomeSource(biomes.getHolderOrThrow(com.rumaruka.lc.init.LCWorld.UNDERWORLD_BIOME)), settings);
        var random = net.minecraft.world.level.levelgen.RandomState.create(settings.value(), access.lookupOrThrow(Registries.NOISE), 12345L);
        var height = net.minecraft.world.level.LevelHeightAccessor.create(0, 256);
        var water = new net.minecraft.world.level.levelgen.Aquifer.FluidStatus(32, settings.value().defaultFluid());
        java.util.Map<Block, Integer> counts = new java.util.HashMap<>();
        for (int c = 0; c < 4; c++) {
            var pos = new net.minecraft.world.level.ChunkPos(c * 7, c * 3);
            var chunk = new net.minecraft.world.level.chunk.ProtoChunk(pos, net.minecraft.world.level.chunk.UpgradeData.EMPTY, height, biomes, null);
            var blender = net.minecraft.world.level.levelgen.blending.Blender.empty();
            chunk.getOrCreateNoiseChunk(ch -> net.minecraft.world.level.levelgen.NoiseChunk.forChunk(ch, random,
                    new net.minecraft.world.level.levelgen.Beardifier(new it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.level.levelgen.Beardifier.Rigid>().iterator(),
                            new it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.level.levelgen.structure.pools.JigsawJunction>().iterator()),
                    settings.value(), (x, y, z) -> water, blender));
            var biomeHolder = biomes.getHolderOrThrow(com.rumaruka.lc.init.LCWorld.UNDERWORLD_BIOME);
            chunk.fillBiomesFromNoise((bx, by, bz, sampler) -> biomeHolder, random.sampler());
            chunk.setPersistedStatus(net.minecraft.world.level.chunk.status.ChunkStatus.BIOMES);
            gen.fillFromNoise(blender, random, level.structureManager(), chunk).join();
            chunk.setPersistedStatus(net.minecraft.world.level.chunk.status.ChunkStatus.NOISE);
            gen.buildSurface(chunk, new net.minecraft.world.level.levelgen.WorldGenerationContext(gen, height), random, level.structureManager(),
                    new net.minecraft.world.level.biome.BiomeManager(chunk, 0L), biomes, blender);
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = 0; y < 256; y++) {
                counts.merge(chunk.getBlockState(m.set(x, y, z)).getBlock(), 1, Integer::sum);
            }
            helper.assertTrue(chunk.getBlockState(new BlockPos(3, 0, 3)).is(net.minecraft.world.level.block.Blocks.BEDROCK), "sem bedrock no chão");
            helper.assertTrue(chunk.getBlockState(new BlockPos(3, 255, 3)).is(net.minecraft.world.level.block.Blocks.BEDROCK), "sem bedrock no teto");
        }
        StringBuilder sb = new StringBuilder();
        counts.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue())
                .forEach(e -> sb.append(BuiltInRegistries.BLOCK.getKey(e.getKey()).getPath()).append('=').append(e.getValue()).append(' '));
        LightningCraft.logger.info("[DJ3 port] Underworld, 4 chunks: {}", sb);
        int understone = counts.getOrDefault(LCBlocks.UNDERSTONE.get(), 0);
        int air = counts.getOrDefault(net.minecraft.world.level.block.Blocks.AIR, 0);
        helper.assertTrue(understone > 4 * 16 * 16 * 60, "pouca understone: " + understone);
        helper.assertTrue(air > 4 * 16 * 16 * 30, "pouco espaço aberto: " + air);
        helper.assertTrue(counts.getOrDefault(net.minecraft.world.level.block.Blocks.NETHERRACK, 0) == 0, "netherrack na Underworld");
        helper.succeed();
    }

    /** As features da Underworld (lanterna, arbusto de gelo, árvore, minério e fonte) põem os blocos certos. */
    @GameTest(template = "dj3_box", timeoutTicks = 40)
    public static void underworldFeatures(GameTestHelper helper) {
        var level = helper.getLevel();
        var features = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        var generator = level.getChunkSource().getGenerator();
        var rand = net.minecraft.util.RandomSource.create(7L);
        java.util.function.Function<String, net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> cf =
                id -> features.get(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, id));
        var understone = LCBlocks.UNDERSTONE.get().defaultBlockState();
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        java.util.function.Consumer<net.minecraft.world.level.block.state.BlockState> floor = st -> {
            for (int x = 0; x < 6; x++) for (int z = 0; z < 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), st);
                for (int y = 2; y < 5; y++) helper.setBlock(new BlockPos(x, y, z), air);
            }
        };
        java.util.function.Function<Block, Integer> count = b -> {
            int n = 0;
            for (BlockPos p : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 0, 0)), helper.absolutePos(new BlockPos(5, 12, 5)))) {
                if (level.getBlockState(p).is(b)) n++;
            }
            return n;
        };

        floor.accept(understone);
        cf.apply("underworld_light").place(level, generator, rand, helper.absolutePos(new BlockPos(3, 2, 3)));
        helper.assertTrue(count.apply(LCBlocks.UNDERWORLD_LANTERN.get()) > 0, "a lanterna não apareceu");

        floor.accept(understone);
        helper.assertTrue(cf.apply("ice_shrub").place(level, generator, rand, helper.absolutePos(new BlockPos(3, 4, 3))), "arbusto de gelo falhou");
        helper.assertTrue(count.apply(net.minecraft.world.level.block.Blocks.PACKED_ICE) >= 6, "pouco gelo");

        // A caixa de teste tem teto de barreira em y=6; a árvore (7 a 9 de altura) nasce longe dela.
        BlockPos treeAt = helper.absolutePos(new BlockPos(3, 1, 3)).offset(2000, 0, -2000);
        for (BlockPos p : BlockPos.betweenClosed(treeAt.offset(-3, 0, -3), treeAt.offset(3, 0, 3))) {
            level.setBlock(p, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
        helper.assertTrue(cf.apply("underworld_tree").place(level, generator, rand, treeAt.above()), "a árvore não nasceu");
        int logs = 0, leaves = 0;
        for (BlockPos p : BlockPos.betweenClosed(treeAt.offset(-3, 1, -3), treeAt.offset(3, 12, 3))) {
            if (level.getBlockState(p).is(LCBlocks.UNDERWOOD_LOG.get())) logs++;
            if (level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.OAK_LEAVES)) leaves++;
        }
        helper.assertTrue(logs >= 6 && leaves > 10, "árvore incompleta: " + logs + " troncos, " + leaves + " folhas");

        for (int x = 0; x < 6; x++) for (int y = 1; y < 5; y++) for (int z = 0; z < 6; z++) helper.setBlock(new BlockPos(x, y, z), understone);
        cf.apply("underworld_iron_ore").place(level, generator, rand, helper.absolutePos(new BlockPos(3, 2, 3)));
        helper.assertTrue(count.apply(LCBlocks.UNDERWORLD_IRON_ORE.get()) > 0, "sem minério");

        for (int x = 0; x < 6; x++) for (int y = 1; y < 5; y++) for (int z = 0; z < 6; z++) helper.setBlock(new BlockPos(x, y, z), understone);
        BlockPos spring = new BlockPos(2, 3, 2);
        helper.setBlock(spring, air);
        helper.setBlock(spring.below(), air);
        helper.assertTrue(cf.apply("underworld_spring").place(level, generator, rand, helper.absolutePos(spring)), "a fonte não apareceu");
        helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.WATER, spring);
        helper.succeed();
    }

    /**
     * A Underworld Charge acende uma moldura de Demonstone 4x4 (o portal entra no POI), o forcer cria um portal
     * novo com moldura de Demonstone e o reencontra, e quebrar a moldura apaga o portal aceso.
     */
    @GameTest(template = "dj3_box", timeoutTicks = 100)
    public static void portalIgnite(GameTestHelper helper) {
        var demon = LCBlocks.DEMONSTONE.get().defaultBlockState();
        for (int x = 1; x <= 4; x++) {
            for (int y = 1; y <= 4; y++) {
                if (x == 1 || x == 4 || y == 1 || y == 4) helper.setBlock(new BlockPos(x, y, 2), demon);
            }
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack charge = new ItemStack(LCItems.UNDERWORLD_CHARGE.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, charge);
        BlockPos bottom = helper.absolutePos(new BlockPos(2, 1, 2));
        var hit = new BlockHitResult(Vec3.atCenterOf(bottom).add(0, 0.5, 0), Direction.UP, bottom, false);
        charge.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        for (int x = 2; x <= 3; x++) for (int y = 2; y <= 3; y++) helper.assertBlockPresent(LCBlocks.UNDER_PORTAL.get(), new BlockPos(x, y, 2));
        helper.assertTrue(charge.getCount() == 1, "a carga não foi gasta");

        var level = helper.getLevel();
        var inside = helper.absolutePos(new BlockPos(2, 2, 2));
        var found = com.rumaruka.lc.common.world.UnderworldPortalForcer.findClosest(level, inside);
        helper.assertTrue(found.isPresent() && found.get().distManhattan(inside) <= 2, "o portal aceso não entrou no POI: " + found);

        BlockPos far = inside.offset(3000, 0, 3000);
        var made = com.rumaruka.lc.common.world.UnderworldPortalForcer.createPortal(level, far, Direction.Axis.X);
        helper.assertTrue(made.isPresent(), "o forcer não criou o portal");
        BlockPos corner = made.get().minCorner;
        helper.assertTrue(level.getBlockState(corner).is(LCBlocks.UNDER_PORTAL.get()), "portal criado sem bloco de portal");
        helper.assertTrue(level.getBlockState(corner.below()).is(LCBlocks.DEMONSTONE.get()), "moldura criada não é de Demonstone");
        var refound = com.rumaruka.lc.common.world.UnderworldPortalForcer.findClosest(level, far);
        helper.assertTrue(refound.isPresent() && refound.get().distManhattan(corner) <= 4, "não reencontrou o portal criado: " + refound);

        helper.setBlock(new BlockPos(1, 2, 2), net.minecraft.world.level.block.Blocks.AIR);
        helper.succeedWhen(() -> {
            for (int x = 2; x <= 3; x++) for (int y = 2; y <= 3; y++) helper.assertBlockNotPresent(LCBlocks.UNDER_PORTAL.get(), new BlockPos(x, y, 2));
        });
    }

    // ---------------------------------------------------------------- Fase 4b

    /** Mobs, atributos, ovos, TNTs, canhões, damage type e os spawns do bioma. */
    @GameTest(template = "dj3_empty")
    public static void underworldMobsRegistry(GameTestHelper helper) {
        List<EntityType<? extends net.minecraft.world.entity.LivingEntity>> mobs = List.of(
                com.rumaruka.lc.init.LCEntity.DEMON_SOLDIER.get(), com.rumaruka.lc.init.LCEntity.UNDERWORLD_CREEPER.get(),
                com.rumaruka.lc.init.LCEntity.UNDERWORLD_SKELETON.get(), com.rumaruka.lc.init.LCEntity.UNDERWORLD_SILVERFISH.get(),
                com.rumaruka.lc.init.LCEntity.UNDERWORLD_SLIME.get(), com.rumaruka.lc.init.LCEntity.UNDERWORLD_GHAST.get());
        var server = helper.getLevel().getServer();
        for (var type : mobs) {
            helper.assertTrue(net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(type), "sem atributos: " + type);
            if (type != com.rumaruka.lc.init.LCEntity.UNDERWORLD_SILVERFISH.get())
                helper.assertTrue(server.reloadableRegistries().getLootTable(type.getDefaultLootTable()) != LootTable.EMPTY, "sem loot: " + type);
        }
        helper.assertTrue(LCItems.SPAWN_EGGS.size() == 6, "ovos: " + LCItems.SPAWN_EGGS.size());
        for (var egg : LCItems.SPAWN_EGGS) helper.assertTrue(egg.get().getType(new ItemStack(egg.get())) != null, "ovo sem tipo: " + egg.getId());
        var access = helper.getLevel().registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.DAMAGE_TYPE).getHolder(com.rumaruka.lc.common.entities.ElectricAttack.CANNON).isPresent(),
                "sem damage type lightningcraft:cannon");
        var biome = access.registryOrThrow(Registries.BIOME).getOrThrow(com.rumaruka.lc.init.LCWorld.UNDERWORLD_BIOME);
        var spawns = biome.getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap();
        helper.assertTrue(spawns.stream().anyMatch(d -> d.type == com.rumaruka.lc.init.LCEntity.DEMON_SOLDIER.get()), "bioma sem Demon Soldier");
        helper.assertTrue(spawns.stream().anyMatch(d -> d.type == com.rumaruka.lc.init.LCEntity.UNDERWORLD_GHAST.get()), "bioma sem Underghast");
        RecipeManager manager = helper.getLevel().getRecipeManager();
        for (String id : List.of("lightning_tnt", "mystic_tnt", "lightning_cannon", "elite_lightning_cannon"))
            helper.assertTrue(manager.byKey(ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, id)).isPresent(), "sem receita " + id);
        helper.assertTrue(LCBlocks.CANNONS.size() == 3, "canhões: " + LCBlocks.CANNONS.size());
        helper.succeed();
    }

    /** Fora da Underworld o demônio não ataca sozinho; revida quem bate e larga o alvo com Demon Warding. */
    @GameTest(template = "dj3_box", timeoutTicks = 200)
    public static void demonSoldierTargets(GameTestHelper helper) {
        var player = mockPlayer(helper);
        player.setGameMode(GameType.SURVIVAL);
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 1000, 4));
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 1, 4.5)));
        var demon = helper.spawn(com.rumaruka.lc.init.LCEntity.DEMON_SOLDIER.get(), new BlockPos(1, 1, 1));
        float[] healthAtWarding = {0};
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(demon.getTarget() == null, "atacou sem ser provocado fora da Underworld: " + demon.getTarget());
                    demon.hurt(player.damageSources().playerAttack(player), 1f);
                    helper.assertTrue(demon.getTarget() == player, "não revidou");
                    demon.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.rumaruka.lc.init.LCEffects.DEMON_WARDING, 400));
                    healthAtWarding[0] = demon.getHealth();
                })
                .thenWaitUntil(() -> helper.assertTrue(demon.getTarget() == null, "Demon Warding não tirou o alvo"))
                .thenWaitUntil(() -> helper.assertTrue(demon.getHealth() < healthAtWarding[0], "Demon Warding não feriu o demônio"))
                .thenSucceed();
    }

    /** Undercreep com raio 6; Underslime se divide no mesmo tipo. */
    @GameTest(template = "dj3_box", timeoutTicks = 40)
    public static void underworldMobTraits(GameTestHelper helper) {
        var creeper = helper.spawn(com.rumaruka.lc.init.LCEntity.UNDERWORLD_CREEPER.get(), new BlockPos(1, 1, 1));
        helper.assertTrue(creeper.explosionRadius == 6, "raio do creeper: " + creeper.explosionRadius);
        creeper.discard();
        var slime = helper.spawn(com.rumaruka.lc.init.LCEntity.UNDERWORLD_SLIME.get(), new BlockPos(3, 1, 3));
        slime.setSize(2, true);
        helper.assertTrue(!slime.fireImmune(), "Underslime imune a fogo");
        slime.setHealth(0);
        slime.remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
        helper.succeedWhen(() -> helper.assertEntityPresent(com.rumaruka.lc.init.LCEntity.UNDERWORLD_SLIME.get()));
    }

    /** Acender a Lightning TNT cria a TNT do mod com pavio de 1 s e a variante certa. */
    @GameTest(template = "dj3_box")
    public static void underTntPrimes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.LIGHTNING_TNT.get());
        var abs = helper.absolutePos(pos);
        var level = helper.getLevel();
        LCBlocks.LIGHTNING_TNT.get().onCaughtFire(level.getBlockState(abs), level, abs, null, null);
        var found = level.getEntitiesOfClass(com.rumaruka.lc.common.entities.LCPrimedTnt.class, new net.minecraft.world.phys.AABB(abs).inflate(2));
        helper.assertTrue(found.size() == 1, "TNTs ativadas: " + found.size());
        var tnt = found.get(0);
        int fuse = tnt.getFuse();
        var kind = tnt.kind();
        var shown = tnt.getBlockState();
        found.forEach(net.minecraft.world.entity.Entity::discard);
        helper.assertTrue(fuse == 20, "pavio: " + fuse);
        helper.assertTrue(kind == com.rumaruka.lc.common.blocks.UnderTntBlock.Kind.LIGHTNING, "variante: " + kind);
        helper.assertTrue(shown.is(LCBlocks.LIGHTNING_TNT.get()), "bloco mostrado: " + shown);
        helper.succeed();
    }

    /** Elite Lightning Cannon no modo "só monstros": gasta 10 LE e mata o zumbi com o tiro elétrico. */
    @GameTest(template = "dj3_box", timeoutTicks = 200)
    public static void cannonShootsMobs(GameTestHelper helper) {
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 2), 100);
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, LCBlocks.CANNONS.get(2).get());
        com.rumaruka.lc.common.tiles.CannonBE cannon = helper.getBlockEntity(pos);
        cannon.rotateMode();
        helper.assertTrue(cannon.mode == com.rumaruka.lc.common.tiles.CannonBE.Mode.MOBS, "modo: " + cannon.mode);
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 1, 4));
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(4, 1, 1));
        helper.succeedWhen(() -> {
            helper.assertTrue(!zombie.isAlive(), "o zumbi sobreviveu (vida " + zombie.getHealth() + ")");
            helper.assertTrue(cell.getStoredPower() <= 90 + 1e-6, "LE na cell: " + cell.getStoredPower());
            helper.assertTrue(cow.isAlive() && cow.getHealth() == cow.getMaxHealth(), "atirou na vaca no modo só monstros");
        });
    }

    // ---------------------------------------------------------------- Fase 4c

    private static ResourceLocation lcId(String path) {
        return ResourceLocation.fromNamespaceAndPath(LightningCraft.MODID, path);
    }

    /** As 3 estruturas, os structure sets, os templates (com baús e spawners) e as loot tables dos baús. */
    @GameTest(template = "dj3_empty")
    public static void underworldStructuresRegistry(GameTestHelper helper) {
        var level = helper.getLevel();
        var access = level.registryAccess();
        var manager = level.getStructureManager();
        for (var kind : com.rumaruka.lc.common.world.UnderworldStructure.Kind.values()) {
            String id = "underworld_" + kind.id;
            var structure = access.registryOrThrow(Registries.STRUCTURE).get(lcId(id));
            helper.assertTrue(structure instanceof com.rumaruka.lc.common.world.UnderworldStructure u && u.kind == kind, "estrutura " + id + ": " + structure);
            helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(lcId(id)), "sem structure set " + id);
            var template = manager.get(kind.template());
            helper.assertTrue(template.isPresent(), "sem template " + id);
            var size = template.get().getSize();
            helper.assertTrue(size.getX() == kind.sizeX && size.getZ() == kind.sizeZ && size.getY() >= kind.sizeY, id + " com tamanho " + size);
            String table = "lightningcraft:chests/" + id;
            helper.assertTrue(level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(table)))
                    != LootTable.EMPTY, "sem loot table " + table);
        }
        helper.assertTrue(level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, lcId("chests/underworld_rampart_center")))
                != LootTable.EMPTY, "sem loot do baú do meio da Rampart");
        helper.succeed();
    }

    /** Coloca os 3 templates longe da caixa e confere baús com loot, spawners e blocos principais; a Tower girada fica no mesmo quadrado. */
    @GameTest(template = "dj3_empty", timeoutTicks = 100)
    public static void underworldStructuresPlace(GameTestHelper helper) {
        var level = helper.getLevel();
        var base = helper.absolutePos(BlockPos.ZERO).offset(5000, 0, 5000);
        int i = 0;
        for (var kind : com.rumaruka.lc.common.world.UnderworldStructure.Kind.values()) {
            BlockPos origin = base.offset(i++ * 128, 0, 0);
            var rotation = kind.rotates ? net.minecraft.world.level.block.Rotation.CLOCKWISE_90 : net.minecraft.world.level.block.Rotation.NONE;
            var settings = com.rumaruka.lc.common.world.UnderworldStructurePiece.settings(kind, rotation);
            var template = level.getStructureManager().getOrCreate(kind.template());
            var box = template.getBoundingBox(settings, origin);
            helper.assertTrue(box.minX() == origin.getX() && box.minZ() == origin.getZ(), kind + " girada saiu do quadrado: " + box);
            template.placeInWorld(level, origin, origin, settings, level.random, 2);
            int chests = 0, spawners = 0, bricks = 0;
            for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                var st = level.getBlockState(p);
                if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c) {
                    helper.assertTrue(c.getLootTable() != null, kind + ": baú sem loot table em " + p);
                    chests++;
                }
                if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity sp) {
                    var e = sp.getSpawner().getOrCreateDisplayEntity(level, p);
                    helper.assertTrue(e != null, kind + ": spawner vazio em " + p);
                    spawners++;
                }
                if (st.is(LCBlocks.THUNDERSTONE_BRICKS.get()) || st.is(LCBlocks.UNDERSTONE_BRICKS.get()) || st.is(LCBlocks.DEMONSTONE_BRICKS.get())) bricks++;
            }
            int[] expected = switch (kind) {
                case TOWER -> new int[]{4, 3};
                case WATER_TEMPLE -> new int[]{1, 1};
                case RAMPART -> new int[]{5, 5};
            };
            LightningCraft.logger.info("[DJ3 port] {}: {} baús, {} spawners, {} tijolos", kind, chests, spawners, bricks);
            helper.assertTrue(chests == expected[0], kind + ": baús " + chests);
            helper.assertTrue(spawners == expected[1], kind + ": spawners " + spawners);
            helper.assertTrue(bricks > 100, kind + ": poucos tijolos " + bricks);
        }
        helper.succeed();
    }

    /** Com o terreno da Underworld, cada estrutura acha lugar em pelo menos um dos chunks testados. */
    @GameTest(template = "dj3_empty", timeoutTicks = 400)
    public static void underworldStructureSites(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var settings = access.registryOrThrow(Registries.NOISE_SETTINGS)
                .getHolderOrThrow(ResourceKey.create(Registries.NOISE_SETTINGS, lcId("underworld")));
        var biomes = access.registryOrThrow(Registries.BIOME);
        var gen = new net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator(
                new net.minecraft.world.level.biome.FixedBiomeSource(biomes.getHolderOrThrow(com.rumaruka.lc.init.LCWorld.UNDERWORLD_BIOME)), settings);
        var random = net.minecraft.world.level.levelgen.RandomState.create(settings.value(), access.lookupOrThrow(Registries.NOISE), 12345L);
        var height = net.minecraft.world.level.LevelHeightAccessor.create(0, 256);
        StringBuilder sb = new StringBuilder();
        List<String> missing = new ArrayList<>();
        for (var kind : com.rumaruka.lc.common.world.UnderworldStructure.Kind.values()) {
            var cols = new com.rumaruka.lc.common.world.UnderworldStructure.Columns(gen, height, random);
            int tried = 0, found = 0, first = -1;
            for (int cx = 0; cx < 20 && found < 5; cx++) {
                for (int cz = 0; cz < 20 && found < 5; cz++) {
                    tried++;
                    var y = com.rumaruka.lc.common.world.UnderworldStructure.findY(kind, cols, cx * 16 * 7, cz * 16 * 7);
                    if (y.isPresent()) {
                        found++;
                        if (kind == com.rumaruka.lc.common.world.UnderworldStructure.Kind.TOWER) {
                            // Do chão ao topo, no centro da Tower: no máximo 10% de rocha.
                            int rock = 0;
                            for (int dy = 2; dy <= kind.sizeY; dy++)
                                if (!gen.getBaseColumn(cx * 16 * 7 + 5, cz * 16 * 7 + 5, height, random).getBlock(y.getAsInt() + dy).isAir()) rock++;
                            helper.assertTrue(rock <= 3, "Tower com rocha no meio: " + rock + " blocos em y " + y.getAsInt());
                        }
                        if (first < 0) first = y.getAsInt();
                    }
                }
            }
            sb.append(kind).append(": ").append(found).append('/').append(tried).append(" (y ").append(first).append(") ");
            if (found == 0) missing.add(kind.toString());
            if (kind == com.rumaruka.lc.common.world.UnderworldStructure.Kind.WATER_TEMPLE && found > 0)
                helper.assertTrue(first == 31, "templo fora do nível do mar: " + first);
        }
        LightningCraft.logger.info("[DJ3 port] lugares das estruturas: {}", sb);
        helper.assertTrue(missing.isEmpty(), "sem lugar para " + missing + " — " + sb);
        helper.succeed();
    }
    /**
     * O {@code makeMockServerPlayerInLevel} do vanilla, mas com a conexão falsa configurada pelo NeoForge com todos os
     * canais: sem isso, mods que mandam pacotes no login (Mantle, Jade) derrubam o teste.
     */
    private static net.minecraft.server.level.ServerPlayer mockPlayer(GameTestHelper helper) {
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), false);
        var level = helper.getLevel();
        var player = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation()) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return true;
            }
        };
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }

    // ---------------------------------------------------------------- fase 5a: metais fundidos e Tinkers

    @GameTest(template = "dj3_empty")
    public static void moltenFluids(GameTestHelper helper) {
        for (String m : List.of("electricium", "skyfather", "mystic")) {
            var fluid = BuiltInRegistries.FLUID.get(lcId("molten_" + m));
            var flowing = BuiltInRegistries.FLUID.get(lcId("flowing_molten_" + m));
            helper.assertTrue(fluid != net.minecraft.world.level.material.Fluids.EMPTY, "fluido ausente: molten_" + m);
            var tag = net.minecraft.tags.TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "molten_" + m));
            helper.assertTrue(fluid.is(tag) && flowing.is(tag), "fluido fora de c:molten_" + m);
            var bucket = BuiltInRegistries.ITEM.get(lcId("molten_" + m + "_bucket"));
            helper.assertTrue(bucket instanceof net.minecraft.world.item.BucketItem b && b.content == fluid, "balde errado: " + m);
            helper.assertTrue(fluid.getFluidType().getTemperature() >= 800, "temperatura baixa: " + m);
            // a fonte vira bloco líquido no mundo
            BlockPos pos = new BlockPos(1, 2, 1);
            helper.setBlock(pos, fluid.defaultFluidState().createLegacyBlock());
            helper.assertTrue(helper.getLevel().getFluidState(helper.absolutePos(pos)).getType() == fluid, "bloco não guarda o fluido: " + m);
        }
        helper.succeed();
    }

    @GameTest(template = "dj3_empty")
    public static void tinkersIntegration(GameTestHelper helper) {
        boolean tinkers = net.neoforged.fml.ModList.get().isLoaded("tconstruct");
        RecipeManager rm = helper.getLevel().getRecipeManager();
        List<String> recipes = List.of("tconstruct/melting/mystic/ingot", "tconstruct/melting/electricium/block",
                "tconstruct/casting/skyfather/ingot_gold_cast", "tconstruct/casting/mystic/block",
                "tconstruct/materials/electricium/ingot", "tconstruct/materials/skyfather/casting");
        for (String r : recipes)
            helper.assertTrue(rm.byKey(lcId(r)).isPresent() == tinkers, "receita " + r + (tinkers ? " não carregou" : " carregou sem o Tinkers"));
        if (tinkers) {
            List<String> problems = com.rumaruka.lc.common.compat.tconstruct.LCTinkersChecks.check();
            helper.assertTrue(problems.isEmpty(), String.join("; ", problems));
        }
        LightningCraft.logger.info("[DJ3 port] Tinkers {}: {} receitas conferidas", tinkers ? "presente" : "ausente", recipes.size());
        helper.succeed();
    }
    // ---------------------------------------------------------------- fase 5b: Jade

    @GameTest(template = "dj3_empty")
    public static void jadeTooltip(GameTestHelper helper) {
        helper.assertTrue(net.neoforged.fml.ModList.get().isLoaded("jade"), "Jade fora do runtime de teste");
        LightningCellBE cell = chargedCell(helper, new BlockPos(1, 1, 1), 500.4);
        var tag = new net.minecraft.nbt.CompoundTag();
        helper.assertTrue(com.rumaruka.lc.common.compat.jade.JadeLC.writeData(tag, cell), "cell sem dados");
        var lines = com.rumaruka.lc.common.compat.jade.JadeLC.lines(tag).stream().map(c -> c.getString()).toList();
        String expected = String.format("Power: 500 / %.0f LE", cell.getMaxPower());
        helper.assertTrue(lines.equals(List.of(expected)), "linhas da cell: " + lines);

        helper.setBlock(new BlockPos(3, 1, 3), LCBlocks.LIGHTNING_FURNACE.get());
        LightningFurnaceBE furnace = helper.getBlockEntity(new BlockPos(3, 1, 3));
        furnace.applyUpgrade();
        tag = new net.minecraft.nbt.CompoundTag();
        com.rumaruka.lc.common.compat.jade.JadeLC.writeData(tag, furnace);
        lines = com.rumaruka.lc.common.compat.jade.JadeLC.lines(tag).stream().map(c -> c.getString()).toList();
        helper.assertTrue(lines.equals(List.of("(Upgraded)")), "linhas da furnace: " + lines);
        helper.succeed();
    }
    // ---------------------------------------------------------------- fase 5d: Lightning Guide

    /** As edições seguem os advancements; o livro e o índice de infusões carregam no Patchouli. */
    @GameTest(template = "dj3_empty")
    public static void lightningGuide(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(lcId("guide")).isPresent(), "sem receita do guia");
        var root = server.getAdvancements().get(lcId("root"));
        var sky = server.getAdvancements().get(com.rumaruka.lc.common.items.LightningGuideItem.SKYFATHER);
        var under = server.getAdvancements().get(com.rumaruka.lc.common.items.LightningGuideItem.UNDERWORLD);
        helper.assertTrue(root != null && sky != null && under != null, "advancements das edições não carregaram");

        var player = mockPlayer(helper);
        ItemStack guide = new ItemStack(LCItems.GUIDE.get());
        int[] editions = new int[3];
        editions[0] = com.rumaruka.lc.common.items.LightningGuideItem.edition(player);
        for (String c : sky.value().criteria().keySet()) player.getAdvancements().award(sky, c);
        editions[1] = com.rumaruka.lc.common.items.LightningGuideItem.edition(player);
        com.rumaruka.lc.common.items.LightningGuideItem.applyEdition(guide, editions[1]);
        var rarity1 = guide.getRarity();
        for (String c : under.value().criteria().keySet()) player.getAdvancements().award(under, c);
        editions[2] = com.rumaruka.lc.common.items.LightningGuideItem.edition(player);
        com.rumaruka.lc.common.items.LightningGuideItem.applyEdition(guide, editions[2]);
        helper.assertTrue(java.util.Arrays.equals(editions, new int[]{0, 1, 2}), "edições: " + java.util.Arrays.toString(editions));
        helper.assertTrue(rarity1 == net.minecraft.world.item.Rarity.UNCOMMON && guide.getRarity() == net.minecraft.world.item.Rarity.RARE
                && guide.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA).value() == 2, "item não mudou de edição");
        player.discard();

        helper.assertTrue(net.neoforged.fml.ModList.get().isLoaded("patchouli"), "Patchouli fora do runtime de teste");
        helper.assertTrue(com.rumaruka.lc.common.compat.patchouli.LCPatchouli.bookRegistered(), "livro lightningcraft:guide não registrado");
        // o processador do índice lê cada receita de infusão
        List<String> bad = new ArrayList<>();
        for (var holder : helper.getLevel().getRecipeManager().getAllRecipesFor(LCRecipes.INFUSION_TYPE.get())) {
            var proc = new com.rumaruka.lc.common.compat.patchouli.InfusionProcessor();
            String id = holder.id().toString();
            proc.setup(helper.getLevel(), new vazkii.patchouli.api.IVariableProvider() {
                @Override
                public vazkii.patchouli.api.IVariable get(String key, net.minecraft.core.HolderLookup.Provider registries) {
                    return vazkii.patchouli.api.IVariable.wrap(id);
                }

                @Override
                public boolean has(String key) {
                    return key.equals("recipe");
                }
            });
            if (proc.recipe() == null || proc.process(helper.getLevel(), "cost").asString().isEmpty()) {
                bad.add(id);
                continue;
            }
            // como o cliente faz ao montar a página: cada variável de item precisa virar ItemStack[]
            try {
                for (String key : List.of("center", "s0", "s1", "s2", "s3", "result")) {
                    ItemStack[] stacks = proc.process(helper.getLevel(), key).as(ItemStack[].class);
                    boolean filled = stacks.length > 0 && !stacks[0].isEmpty();
                    boolean expectFilled = !key.startsWith("s") || key.charAt(1) - '0' < proc.recipe().surrounding().size();
                    if (filled != expectFilled) bad.add(id + " " + key);
                }
            } catch (RuntimeException e) {
                bad.add(id + " (" + e + ")");
            }
        }
        helper.assertTrue(bad.isEmpty(), "índice falhou em " + bad);
        helper.succeed();
    }
}
