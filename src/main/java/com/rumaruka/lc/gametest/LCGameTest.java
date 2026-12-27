package com.rumaruka.lc.gametest;

import com.rumaruka.lc.LightningCraft;
import com.rumaruka.lc.init.LCBlocks;
import com.rumaruka.lc.common.blocks.AirTerminalBlock;
import com.rumaruka.lc.common.tiles.LightningCellBE;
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
        helper.assertTrue(infusion == 23, "esperava 23 receitas de infusion, veio " + infusion);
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
}
