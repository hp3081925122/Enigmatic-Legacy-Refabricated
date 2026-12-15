package com.aizistral.enigmaticlegacy.handlers;

import com.aizistral.enigmaticlegacy.brewing.AbstractBrewingRecipe;
import com.aizistral.enigmaticlegacy.brewing.BrewingStackIngredient;
import com.aizistral.enigmaticlegacy.brewing.ComplexBrewingRecipe;
import com.aizistral.enigmaticlegacy.brewing.SpecialBrewingRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Patchouli 指南书高级酿造配方组件处理器（26.1.2 适配 BrewingStackIngredient）。
 */
public class AdvancedBrewingRecipeProcessor implements IComponentProcessor {
    private AbstractBrewingRecipe recipe;

    public static List<IVariable> wrapStackList(HolderLookup.Provider registries, ItemStack... stackList) {
        List<IVariable> variableList = new ArrayList<>();
        for (ItemStack catalyst : stackList) {
            variableList.add(IVariable.from(catalyst, registries));
        }
        return variableList;
    }

    public static List<IVariable> wrapIngredient(HolderLookup.Provider registries, BrewingStackIngredient ingredient) {
        return wrapStackList(registries, ingredient.getItems());
    }

    public static List<IVariable> wrapIngredientSet(HolderLookup.Provider registries, Iterable<BrewingStackIngredient> ingredientSet) {
        List<IVariable> variableList = new ArrayList<>();
        for (BrewingStackIngredient ingredient : ingredientSet) {
            variableList.addAll(AdvancedBrewingRecipeProcessor.wrapIngredient(registries, ingredient));
        }
        return variableList;
    }

    @Override
    public void setup(Level level, IVariableProvider variables) {
        com.aizistral.enigmaticlegacy.EnigmaticLegacy.ensureDynamicRecipesRegistered();
        Identifier recipeId = Identifier.parse(variables.get("recipe", level.registryAccess()).asString());
        int index = variables.get("index", level.registryAccess()).asNumber().intValue();

        this.recipe = AbstractBrewingRecipe.recipeMap.containsKey(recipeId)
                ? AbstractBrewingRecipe.recipeMap.get(recipeId).get(index)
                : AbstractBrewingRecipe.EMPTY_RECIPE;
    }

    @Override
    public IVariable process(Level level, String key) {
        HolderLookup.Provider registries = level.registryAccess();

        if (this.recipe instanceof SpecialBrewingRecipe special) {
            if (key.startsWith("catalyst"))
                return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapIngredient(registries, special.getIngredient()), registries);
            else if (key.startsWith("input"))
                return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapIngredient(registries, special.getInput()), registries);
            else if (key.startsWith("output"))
                return IVariable.from(special.getOutput(), registries);
        } else if (this.recipe instanceof ComplexBrewingRecipe complex) {
            HashMap<BrewingStackIngredient, BrewingStackIngredient> processingMappings = complex.getProcessingMappings();

            if (key.startsWith("catalyst"))
                return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapIngredientSet(registries, processingMappings.values()), registries);
            else if (key.startsWith("input"))
                return IVariable.wrapList(AdvancedBrewingRecipeProcessor.wrapIngredientSet(registries, processingMappings.keySet()), registries);
            else if (key.startsWith("output"))
                return IVariable.from(complex.getOutput(), registries);
        }
        return null;
    }
}
