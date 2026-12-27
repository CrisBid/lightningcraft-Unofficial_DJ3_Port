package com.rumaruka.lc.common.recipes.crusher;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rumaruka.lc.init.LCRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;

/**
 * PORT (DJ3 1.21.1): receitas do Lightning Crusher (LightningCrusherRecipes do original),
 * agora em JSON: {"type":"lightningcraft:crusher","ingredient":{...},"result":{...}}.
 */
public record LightningCrusherRecipe(Ingredient ingredient, ItemStack result) implements Recipe<SingleRecipeInput> {
    public static final MapCodec<LightningCrusherRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(LightningCrusherRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(LightningCrusherRecipe::result)
    ).apply(i, LightningCrusherRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, LightningCrusherRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, LightningCrusherRecipe::ingredient,
            ItemStack.STREAM_CODEC, LightningCrusherRecipe::result,
            LightningCrusherRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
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
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return LCRecipes.CRUSHER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return LCRecipes.CRUSHER_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    /** Resultado para o item, ou vazio. Procura as receitas e depois a regra automática de pós. */
    public static ItemStack getCrushingResult(Level level, ItemStack input) {
        if (input.isEmpty()) return ItemStack.EMPTY;
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        return level.getRecipeManager().getRecipeFor(LCRecipes.CRUSHER_TYPE.get(), recipeInput, level)
                .map(r -> r.value().assemble(recipeInput, level.registryAccess()))
                .orElseGet(() -> dustFor(input));
    }

    /**
     * O addDustRecipes do original: minério vira 2 pós, lingote ou gema vira 1 pó, quando existe
     * a tag c:dusts/&lt;material&gt;. Aqui com as tags c:ores/X, c:ingots/X e c:gems/X.
     */
    public static ItemStack dustFor(ItemStack input) {
        var tags = input.getItemHolder().tags().toList();
        for (String kind : new String[]{"ores", "ingots", "gems"}) {
            for (TagKey<Item> tag : tags) {
                ResourceLocation id = tag.location();
                if (!id.getNamespace().equals("c") || !id.getPath().startsWith(kind + "/")) continue;
                String material = id.getPath().substring(kind.length() + 1);
                TagKey<Item> dustTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dusts/" + material));
                var dust = BuiltInRegistries.ITEM.getTag(dustTag).flatMap(set -> set.stream().findFirst());
                if (dust.isPresent()) {
                    return new ItemStack(dust.get(), kind.equals("ores") ? 2 : 1);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static class Serializer implements RecipeSerializer<LightningCrusherRecipe> {
        @Override
        public MapCodec<LightningCrusherRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LightningCrusherRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
