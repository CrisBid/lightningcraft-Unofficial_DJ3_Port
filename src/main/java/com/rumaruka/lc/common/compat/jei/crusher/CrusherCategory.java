package com.rumaruka.lc.common.compat.jei.crusher;

import com.rumaruka.lc.common.compat.jei.ModConts;
import com.rumaruka.lc.common.recipes.crusher.LightningCrusherRecipe;
import com.rumaruka.lc.init.LCBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Lightning Crusher: 5 LE a cada dois itens. */
public class CrusherCategory extends AbstractRecipeCategory<RecipeHolder<LightningCrusherRecipe>> {
    private final IGuiHelper gui;
    private final IDrawableAnimated arrow;

    public CrusherCategory(IGuiHelper gui) {
        super(ModConts.CRUSHER, Component.translatable("gui.jei.category.lightningcraft.crusher"), gui.createDrawableItemLike(LCBlocks.LIGHTNING_CRUSHER.get()), 82, 36);
        this.gui = gui;
        this.arrow = gui.createAnimatedRecipeArrow(80);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<LightningCrusherRecipe> recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 10).setBackground(gui.getSlotDrawable(), -1, -1).addIngredients(recipe.value().ingredient());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 61, 10).setBackground(gui.getOutputSlot(), -5, -5).addItemStack(recipe.value().result());
    }

    @Override
    public void draw(RecipeHolder<LightningCrusherRecipe> recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        arrow.draw(g, 26, 9);
        g.drawString(net.minecraft.client.Minecraft.getInstance().font, "2.5 LE", 24, 28, 0xFF808080, false);
    }
}
