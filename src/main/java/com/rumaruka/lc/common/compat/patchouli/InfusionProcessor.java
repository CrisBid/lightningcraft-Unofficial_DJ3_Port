package com.rumaruka.lc.common.compat.patchouli;

import com.rumaruka.lc.common.recipes.infusion.LightningInfusionRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

/**
 * Página do índice de infusões do Lightning Guide (o {@code RecipePage} do original): o item do meio, os até 4 em
 * volta, o resultado e o custo em LE, lidos da receita {@code lightningcraft:infusion} pelo id.
 */
public class InfusionProcessor implements IComponentProcessor {
    private LightningInfusionRecipe recipe;

    @Override
    public void setup(Level level, IVariableProvider variables) {
        var id = ResourceLocation.parse(variables.get("recipe", level.registryAccess()).asString());
        recipe = level.getRecipeManager().byKey(id)
                .filter(h -> h.value() instanceof LightningInfusionRecipe)
                .map(h -> (LightningInfusionRecipe) h.value()).orElse(null);
    }

    @Override
    public IVariable process(Level level, String key) {
        var registries = level.registryAccess();
        if (recipe == null) return key.equals("title") ? IVariable.wrap("?") : null;
        return switch (key) {
            case "title" -> IVariable.wrap(recipe.result().getHoverName().getString());
            case "result" -> IVariable.from(recipe.result(), registries);
            case "center" -> stacks(recipe.infuse(), registries);
            case "s0", "s1", "s2", "s3" -> {
                int i = key.charAt(1) - '0';
                yield stacks(i < recipe.surrounding().size() ? recipe.surrounding().get(i) : Ingredient.EMPTY, registries);
            }
            case "cost" -> IVariable.wrap(Component.translatable("lightningcraft.guide.cost", recipe.cost()).getString());
            default -> null;
        };
    }

    /**
     * O componente de item do Patchouli lê cada entrada como {@code {"item": id, ...}}: o JSON de um ingrediente de
     * tag, com componentes (a poção de água da argila) ou vazio não serve. Por isso vai a lista dos itens, e o espaço
     * vazio vai como ar.
     */
    private static IVariable stacks(Ingredient ingredient, net.minecraft.core.HolderLookup.Provider registries) {
        var items = ingredient.getItems();
        if (items.length == 0) return IVariable.from(net.minecraft.world.item.ItemStack.EMPTY, registries);
        return IVariable.wrapList(java.util.Arrays.stream(items).map(st -> IVariable.from(st, registries)).toList(), registries);
    }

    /** Para o GameTest. */
    public LightningInfusionRecipe recipe() {
        return recipe;
    }
}
