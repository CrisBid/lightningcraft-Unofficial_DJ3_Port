package com.rumaruka.lc.init;


import com.rumaruka.lc.common.recipes.crusher.LightningCrusherRecipe;
import com.rumaruka.lc.common.recipes.infusion.LightningInfusionRecipe;
import com.rumaruka.lc.common.recipes.transform.TransformRecipe;
import com.rumaruka.lc.misc.LCUtils;
import com.rumaruka.lc.common.recipes.transform.TransformRecipeSerializer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.rumaruka.lc.LightningCraft.MODID;

public class LCRecipes {

   // PORT (DJ3 1.21.1): os tipos de receita não estavam no registro
   private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, MODID);
   public static final DeferredHolder<RecipeType<?>, RecipeType<TransformRecipe>> TRANSFORM_TYPE = RECIPE_TYPES.register("transform", () -> TransformRecipe.RECIPE_TYPE);
   public static final DeferredHolder<RecipeType<?>, RecipeType<LightningCrusherRecipe>> CRUSHER_TYPE = RECIPE_TYPES.register("crusher", () -> RecipeType.simple(LCUtils.rl("crusher")));
   public static final DeferredHolder<RecipeType<?>, RecipeType<LightningInfusionRecipe>> INFUSION_TYPE = RECIPE_TYPES.register("infusion", () -> RecipeType.simple(LCUtils.rl("infusion")));
   private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZER = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, MODID);

   public static void setup(IEventBus bus) {
       RECIPE_SERIALIZER.register(bus);
       RECIPE_TYPES.register(bus);

   }

  public static final DeferredHolder<RecipeSerializer<?>, TransformRecipeSerializer> TRANSFORM = RECIPE_SERIALIZER.register("transform", TransformRecipeSerializer::new);
  public static final DeferredHolder<RecipeSerializer<?>, LightningCrusherRecipe.Serializer> CRUSHER = RECIPE_SERIALIZER.register("crusher", LightningCrusherRecipe.Serializer::new);
  public static final DeferredHolder<RecipeSerializer<?>, LightningInfusionRecipe.Serializer> INFUSION = RECIPE_SERIALIZER.register("infusion", LightningInfusionRecipe.Serializer::new);

}
