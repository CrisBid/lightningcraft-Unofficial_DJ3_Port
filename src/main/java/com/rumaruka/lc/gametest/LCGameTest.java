package com.rumaruka.lc.gametest;

import com.rumaruka.lc.LightningCraft;
import com.rumaruka.lc.init.LCBlocks;
import com.rumaruka.lc.init.LCItems;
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
}
