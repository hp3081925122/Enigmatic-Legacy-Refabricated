package com.aizistral.enigmaticlegacy.brewing;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 占位校验配方：允许已完成酿造的自定义药水继续停留在炼药台输入槽中。
 */
public class ValidationBrewingRecipe {
    private final Ingredient input;
    private final Ingredient ingredient;

    public ValidationBrewingRecipe(Ingredient input, Ingredient ingredient) {
        this.input = input;
        this.ingredient = ingredient;
    }

    public boolean isInput(ItemStack stack) {
        return stack != null && !stack.isEmpty() && this.input != null && this.input.test(stack);
    }

    public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        return ItemStack.EMPTY;
    }

    public Ingredient getInput() {
        return this.input;
    }

    public Ingredient getIngredient() {
        return this.ingredient;
    }

    public ItemStack getOutput() {
        return ItemStack.EMPTY;
    }

    public boolean isIngredient(ItemStack ingredient) {
        return ingredient != null && !ingredient.isEmpty() && this.ingredient != null && this.ingredient.test(ingredient);
    }
}
