package com.rumaruka.lc.common.compat.jei;

import com.rumaruka.lc.common.compat.jei.transform.TransformCategory;
import com.rumaruka.lc.common.recipes.transform.TransformRecipe;
import com.rumaruka.lc.common.compat.jei.crusher.CrusherCategory;
import com.rumaruka.lc.common.compat.jei.infusion.InfusionCategory;
import com.rumaruka.lc.init.LCBlocks;
import com.rumaruka.lc.init.LCItems;
import com.rumaruka.lc.init.LCRecipes;
import com.rumaruka.lc.misc.LCUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

@JeiPlugin
public class JEILCPlugin implements IModPlugin {
    private static final ResourceLocation ID = LCUtils.rl("lc");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        RecipeManager recipeManager = level.getRecipeManager();
        var transform = recipeManager.getAllRecipesFor(TransformRecipe.RECIPE_TYPE);
        registration.addRecipes(ModConts.TRANSFORM, transform);
        registration.addRecipes(ModConts.CRUSHER, recipeManager.getAllRecipesFor(LCRecipes.CRUSHER_TYPE.get()));
        registration.addRecipes(ModConts.INFUSION, recipeManager.getAllRecipesFor(LCRecipes.INFUSION_TYPE.get()));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new TransformCategory(gui), new CrusherCategory(gui), new InfusionCategory(gui));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(LCItems.LIGHTNING.get()), ModConts.TRANSFORM);
        registration.addRecipeCatalyst(new ItemStack(LCItems.GOLF_CLUB.get()), ModConts.TRANSFORM);
        registration.addRecipeCatalyst(new ItemStack(LCItems.GOLDEN_GOLF_CLUB.get()), ModConts.TRANSFORM);
        registration.addRecipeCatalyst(new ItemStack(LCBlocks.LIGHTNING_CRUSHER.get()), ModConts.CRUSHER);
        registration.addRecipeCatalyst(new ItemStack(LCBlocks.LIGHTNING_INFUSER.get()), ModConts.INFUSION);
        registration.addRecipeCatalyst(new ItemStack(LCBlocks.LIGHTNING_FURNACE.get()), mezz.jei.api.constants.RecipeTypes.SMELTING);
    }


}
