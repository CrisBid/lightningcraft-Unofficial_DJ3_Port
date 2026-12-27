package com.rumaruka.lc.common.compat.jei.infusion;

import com.rumaruka.lc.common.compat.jei.ModConts;
import com.rumaruka.lc.common.recipes.infusion.LightningInfusionRecipe;
import com.rumaruka.lc.init.LCBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Lightning Infusion Table: o item do centro e até quatro em volta, com o custo em LE. */
public class InfusionCategory extends AbstractRecipeCategory<RecipeHolder<LightningInfusionRecipe>> {
    private static final int[][] AROUND = {{21, 1}, {41, 21}, {21, 41}, {1, 21}};
    private final IGuiHelper gui;
    private final IDrawableAnimated arrow;

    public InfusionCategory(IGuiHelper gui) {
        super(ModConts.INFUSION, Component.translatable("gui.jei.category.lightningcraft.infusion"), gui.createDrawableItemLike(LCBlocks.LIGHTNING_INFUSER.get()), 120, 60);
        this.gui = gui;
        this.arrow = gui.createAnimatedRecipeArrow(600);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<LightningInfusionRecipe> recipe, IFocusGroup focuses) {
        LightningInfusionRecipe r = recipe.value();
        builder.addSlot(RecipeIngredientRole.INPUT, 21, 21).setBackground(gui.getSlotDrawable(), -1, -1).addIngredients(r.infuse());
        for (int i = 0; i < r.surrounding().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, AROUND[i][0], AROUND[i][1]).setBackground(gui.getSlotDrawable(), -1, -1)
                    .addIngredients(r.surrounding().get(i));
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 98, 21).setBackground(gui.getOutputSlot(), -5, -5).addItemStack(r.result());
    }

    @Override
    public void draw(RecipeHolder<LightningInfusionRecipe> recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        arrow.draw(g, 66, 20);
        String cost = recipe.value().cost() + " LE";
        var font = Minecraft.getInstance().font;
        g.drawString(font, cost, 78 - font.width(cost) / 2, 44, 0xFF808080, false);
    }
}
