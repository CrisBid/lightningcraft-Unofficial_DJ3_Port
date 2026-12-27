package com.rumaruka.lc.common.recipes.infusion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rumaruka.lc.init.LCRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * PORT (DJ3 1.21.1): receitas da Lightning Infusion Table (LightningInfusionRecipes do original).
 * Um item no centro e até 4 em volta, em qualquer posição; custa "cost" LE.
 * JSON: {"type":"lightningcraft:infusion","infuse":{...},"surrounding":[...],"cost":30,"result":{...}}
 */
public record LightningInfusionRecipe(Ingredient infuse, List<Ingredient> surrounding, int cost, ItemStack result)
        implements Recipe<InfusionInput> {
    public static final int ITEMS_NEEDED = 4;

    public static final MapCodec<LightningInfusionRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("infuse").forGetter(LightningInfusionRecipe::infuse),
            Ingredient.CODEC_NONEMPTY.listOf(0, ITEMS_NEEDED).optionalFieldOf("surrounding", List.of()).forGetter(LightningInfusionRecipe::surrounding),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("cost").forGetter(LightningInfusionRecipe::cost),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(LightningInfusionRecipe::result)
    ).apply(i, LightningInfusionRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, LightningInfusionRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, LightningInfusionRecipe::infuse,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(ITEMS_NEEDED)), LightningInfusionRecipe::surrounding,
            ByteBufCodecs.VAR_INT, LightningInfusionRecipe::cost,
            ItemStack.STREAM_CODEC, LightningInfusionRecipe::result,
            LightningInfusionRecipe::new);

    @Override
    public boolean matches(InfusionInput input, Level level) {
        if (!infuse.test(input.infuse())) return false;
        List<ItemStack> present = new ArrayList<>();
        for (int i = 1; i <= ITEMS_NEEDED; i++) {
            if (!input.getItem(i).isEmpty()) present.add(input.getItem(i));
        }
        // como no original, os espaços vazios também contam: o número de itens tem que bater
        if (present.size() != surrounding.size()) return false;
        return assign(present, 0, new boolean[surrounding.size()]);
    }

    /** Casamento sem ordem (cada item com um ingrediente diferente). */
    private boolean assign(List<ItemStack> present, int index, boolean[] used) {
        if (index == present.size()) return true;
        for (int j = 0; j < surrounding.size(); j++) {
            if (!used[j] && surrounding.get(j).test(present.get(index))) {
                used[j] = true;
                if (assign(present, index + 1, used)) return true;
                used[j] = false;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(InfusionInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(infuse);
        list.addAll(surrounding);
        return list;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return LCRecipes.INFUSION.get();
    }

    @Override
    public RecipeType<?> getType() {
        return LCRecipes.INFUSION_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public static class Serializer implements RecipeSerializer<LightningInfusionRecipe> {
        @Override
        public MapCodec<LightningInfusionRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LightningInfusionRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
