package com.rumaruka.lc.common.compat.jei.transform;

import com.rumaruka.lc.common.compat.jei.ModConts;
import com.rumaruka.lc.common.recipes.transform.TransformRecipe;
import com.rumaruka.lc.init.LCItems;
import com.rumaruka.lc.misc.LCUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.phys.Vec2;

/** PORT (DJ3 1.21.1): itens jogados no chão que um raio transforma. Entradas em círculo, resultado à direita. */
public class TransformCategory extends AbstractRecipeCategory<RecipeHolder<TransformRecipe>> {
    private final IGuiHelper gui;
    private final IDrawableStatic arrow;

    public TransformCategory(IGuiHelper gui) {
        super(ModConts.TRANSFORM, Component.translatable("gui.jei.category.lightning"), gui.createDrawableItemLike(LCItems.LIGHTNING.get()), 100, 56);
        this.gui = gui;
        this.arrow = gui.getRecipeArrow();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<TransformRecipe> recipe, IFocusGroup focuses) {
        var ingredients = recipe.value().getIngredients();
        double step = 360.0 / Math.max(1, ingredients.size());
        Vec2 point = new Vec2(19, 1), center = new Vec2(19, 19);
        for (var ingredient : ingredients) {
            builder.addSlot(RecipeIngredientRole.INPUT, (int) point.x, (int) point.y)
                    .setBackground(gui.getSlotDrawable(), -1, -1)
                    .addIngredients(ingredient);
            point = LCUtils.rotatePointAbout(point, center, step);
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 80, 19)
                .setBackground(gui.getOutputSlot(), -5, -5)
                .addItemStack(recipe.value().result);
    }

    @Override
    public void draw(RecipeHolder<TransformRecipe> recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        arrow.draw(g, 48, 19);
    }
}
