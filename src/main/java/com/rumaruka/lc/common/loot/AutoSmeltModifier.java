package com.rumaruka.lc.common.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rumaruka.lc.common.config.LCConfig;
import com.rumaruka.lc.common.items.gear.GearLore;
import com.rumaruka.lc.common.items.gear.GearTier;
import com.rumaruka.lc.common.items.gear.LCGear;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * PORT (DJ3 1.21.1): ToolEvents.onBlockDropSmelt. A picareta, o machado e a pá Skyfather e Mystic fundem os
 * drops do bloco (sem Toque Suave e sem estar agachado), com chamas e 1 de desgaste por drop fundido.
 * <p>
 * O original fundia o próprio bloco e sorteava a quantidade pela Fortuna. Na 1.21 os minérios soltam minério
 * bruto, já com a Fortuna aplicada; aqui cada drop é fundido mantendo a quantidade.
 */
public class AutoSmeltModifier extends LootModifier {
    public static final MapCodec<AutoSmeltModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, AutoSmeltModifier::new));

    public AutoSmeltModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!LCConfig.CONFIG.AUTO_SMELT.get() || !context.hasParam(LootContextParams.BLOCK_STATE)) return loot;
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (tool == null || !(entity instanceof Player player) || player.isShiftKeyDown()) return loot;
        GearTier tier = LCGear.gearTier(tool);
        if (tier == null || !tier.isSky() || GearLore.hasSilkTouch(tool)) return loot;
        if (!(tool.getItem() instanceof PickaxeItem || tool.getItem() instanceof AxeItem || tool.getItem() instanceof ShovelItem)) return loot;

        ServerLevel level = context.getLevel();
        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
        ObjectArrayList<ItemStack> out = new ObjectArrayList<>(loot.size());
        int smelted = 0;
        for (ItemStack drop : loot) {
            ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(drop), level)
                    .map(r -> r.value().getResultItem(level.registryAccess()))
                    .filter(r -> !r.isEmpty())
                    .orElse(ItemStack.EMPTY);
            if (result.isEmpty()) {
                out.add(drop);
                continue;
            }
            out.add(result.copyWithCount(Math.min(result.getMaxStackSize(), result.getCount() * drop.getCount())));
            smelted++;
        }
        if (smelted > 0) {
            // o TOOL do loot é uma cópia (ServerPlayerGameMode.destroyBlock); o desgaste vai na ferramenta da mão
            ItemStack held = player.getMainHandItem();
            if (ItemStack.isSameItem(held, tool)) held.hurtAndBreak(smelted, player, EquipmentSlot.MAINHAND);
            if (origin != null) level.sendParticles(ParticleTypes.FLAME, origin.x, origin.y, origin.z, 2 * smelted, 0.3, 0.3, 0.3, 0.01);
        }
        return out;
    }

    @Override
    public MapCodec<? extends LootModifier> codec() {
        return CODEC;
    }
}
