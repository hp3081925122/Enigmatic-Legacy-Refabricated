package com.aizistral.enigmaticlegacy.brewing;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nonnull;

/**
 * 对输入药水类型敏感的特殊酿造配方（如回城药水、扭曲药水）。
 */
public class SpecialBrewingRecipe extends AbstractBrewingRecipe {
    @Nonnull
    private final Ingredient input;
    @Nonnull
    private final Ingredient ingredient;
    @Nonnull
    private final ItemStack output;

    public SpecialBrewingRecipe(Ingredient input, Ingredient ingredient, ItemStack output) {
        this(input, ingredient, output, EnigmaticLegacy.id(ItemNBTHelper.getString(output, "EnigmaticPotion", "unknown")));
    }

    public SpecialBrewingRecipe(Ingredient input, Ingredient ingredient, ItemStack output, ResourceLocation name) {
        super(name);
        this.input = input;
        this.ingredient = ingredient;
        this.output = output;
    }

    @Override
    public boolean isInput(@Nonnull ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            for (ItemStack testStack : this.getInput().getItems()) {
                if (testStack.getItem() == stack.getItem()
                        && PotionUtils.getPotion(testStack).equals(PotionUtils.getPotion(stack))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        return this.isInput(input) && this.isIngredient(ingredient) ? this.getOutput().copy() : ItemStack.EMPTY;
    }

    public Ingredient getInput() {
        return this.input;
    }

    public Ingredient getIngredient() {
        return this.ingredient;
    }

    public ItemStack getOutput() {
        return this.output;
    }

    @Override
    public boolean isIngredient(ItemStack ingredient) {
        return ingredient != null && !ingredient.isEmpty() && this.ingredient.test(ingredient);
    }
}
