package com.rumaruka.lc.init;


import com.rumaruka.lc.common.recipes.crusher.CrusherRecipe;
import com.rumaruka.lc.common.recipes.crusher.CrusherRecipeSerializer;
import com.rumaruka.lc.common.recipes.infuser.InfuserRecipe;
import com.rumaruka.lc.common.recipes.infuser.InfuserRecipeSerializer;
import com.rumaruka.lc.common.recipes.transform.TransformRecipe;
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
   public static final DeferredHolder<RecipeType<?>, RecipeType<CrusherRecipe>> CRUSHER_TYPE = RECIPE_TYPES.register("crusher", () -> CrusherRecipe.RECIPE_TYPE);
   public static final DeferredHolder<RecipeType<?>, RecipeType<InfuserRecipe>> INFUSER_TYPE = RECIPE_TYPES.register("infuser", () -> InfuserRecipe.RECIPE_TYPE);
   private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZER = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, MODID);

   public static void setup(IEventBus bus) {
       RECIPE_SERIALIZER.register(bus);
       RECIPE_TYPES.register(bus);

   }

  public static final DeferredHolder<RecipeSerializer<?>, TransformRecipeSerializer> TRANSFORM = RECIPE_SERIALIZER.register("transform", TransformRecipeSerializer::new);
  public static final DeferredHolder<RecipeSerializer<?>, CrusherRecipeSerializer<CrusherRecipe>> CRUSHER = RECIPE_SERIALIZER.register("crusher", () -> new CrusherRecipeSerializer<>(CrusherRecipe::new,100));
  public static final DeferredHolder<RecipeSerializer<?>, InfuserRecipeSerializer<InfuserRecipe>> INFUSHER = RECIPE_SERIALIZER.register("infuser", () -> new InfuserRecipeSerializer<>(InfuserRecipe::new,100));

}
