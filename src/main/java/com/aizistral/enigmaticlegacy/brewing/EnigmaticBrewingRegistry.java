package com.aizistral.enigmaticlegacy.brewing;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Enigmatic Legacy 自定义酿造配方统一注册与匹配中心（于阶段 6 通过 Mixin 接入原生炼药台）。
 */
public final class EnigmaticBrewingRegistry {
    private static final List<AbstractBrewingRecipe> RECIPES = new CopyOnWriteArrayList<>();
    private static final List<ValidationBrewingRecipe> VALIDATIONS = new CopyOnWriteArrayList<>();

    private EnigmaticBrewingRegistry() {
    }

    public static void addRecipe(AbstractBrewingRecipe recipe) {
        if (recipe != null) {
            RECIPES.add(recipe);
        }
    }

    public static void addValidation(ValidationBrewingRecipe validation) {
        if (validation != null) {
            VALIDATIONS.add(validation);
        }
    }

    public static List<AbstractBrewingRecipe> getRecipes() {
        return Collections.unmodifiableList(RECIPES);
    }

    public static List<ValidationBrewingRecipe> getValidations() {
        return Collections.unmodifiableList(VALIDATIONS);
    }

    public static boolean isValidInput(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (AbstractBrewingRecipe recipe : RECIPES) {
            if (recipe.isInput(stack)) {
                return true;
            }
        }
        for (ValidationBrewingRecipe validation : VALIDATIONS) {
            if (validation.isInput(stack)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isIngredient(ItemStack ingredient) {
        if (ingredient.isEmpty()) {
            return false;
        }
        for (AbstractBrewingRecipe recipe : RECIPES) {
            if (recipe.isIngredient(ingredient)) {
                return true;
            }
        }
        for (ValidationBrewingRecipe validation : VALIDATIONS) {
            if (validation.isIngredient(ingredient)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasOutput(ItemStack input, ItemStack ingredient) {
        return !getOutput(input, ingredient).isEmpty();
    }

    public static ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        if (input.isEmpty() || ingredient.isEmpty()) {
            return ItemStack.EMPTY;
        }
        for (AbstractBrewingRecipe recipe : RECIPES) {
            ItemStack out = recipe.getOutput(input, ingredient);
            if (!out.isEmpty()) {
                return out;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean canBrew(List<ItemStack> inputs, ItemStack ingredient) {
        if (ingredient.isEmpty()) {
            return false;
        }
        for (int i = 0; i < Math.min(3, inputs.size()); i++) {
            ItemStack slot = inputs.get(i);
            if (!slot.isEmpty() && !getOutput(slot, ingredient).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static void brewPotions(List<ItemStack> inputs, ItemStack ingredient) {
        for (int i = 0; i < Math.min(3, inputs.size()); i++) {
            ItemStack slot = inputs.get(i);
            if (!slot.isEmpty()) {
                ItemStack out = getOutput(slot, ingredient);
                if (!out.isEmpty()) {
                    inputs.set(i, out);
                }
            }
        }
    }

    public static List<AbstractBrewingRecipe> snapshotRecipes() {
        return new ArrayList<>(RECIPES);
    }
}
