package com.aizistral.enigmaticlegacy.brewing;

import net.minecraft.world.item.ItemStack;

/**
 * 占位校验配方：允许已完成酿造的自定义药水继续停留在炼药台输入槽中。
 */
public class ValidationBrewingRecipe {
    private final BrewingStackIngredient input;
    private final BrewingStackIngredient ingredient;

    public ValidationBrewingRecipe(BrewingStackIngredient input, BrewingStackIngredient ingredient) {
        this.input = input;
        this.ingredient = ingredient;
    }

    public boolean isInput(ItemStack stack) {
        return stack != null && !stack.isEmpty() && this.input != null && this.input.test(stack);
    }

    public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        return ItemStack.EMPTY;
    }

    public BrewingStackIngredient getInput() {
        return this.input;
    }

    public BrewingStackIngredient getIngredient() {
        return this.ingredient;
    }

    public ItemStack getOutput() {
        return ItemStack.EMPTY;
    }

    public boolean isIngredient(ItemStack ingredient) {
        return ingredient != null && !ingredient.isEmpty() && this.ingredient != null && this.ingredient.test(ingredient);
    }
}
