package com.aizistral.enigmaticlegacy.brewing;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import javax.annotation.Nonnull;
import java.util.Objects;

/**
 * 对输入药水组件敏感的特殊酿造配方（如回城药水、扭曲药水）。
 */
public class SpecialBrewingRecipe extends AbstractBrewingRecipe {
    @Nonnull
    private final BrewingStackIngredient input;
    @Nonnull
    private final BrewingStackIngredient ingredient;
    @Nonnull
    private final ItemStack output;

    public SpecialBrewingRecipe(BrewingStackIngredient input, BrewingStackIngredient ingredient, ItemStack output) {
        this(input, ingredient, output, EnigmaticLegacy.id(ItemNBTHelper.getString(output, "EnigmaticPotion", "unknown")));
    }

    public SpecialBrewingRecipe(BrewingStackIngredient input, BrewingStackIngredient ingredient, ItemStack output, Identifier name) {
        super(name);
        this.input = input;
        this.ingredient = ingredient;
        this.output = output;
    }

    @Override
    public boolean isInput(@Nonnull ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            PotionContents stackContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            for (ItemStack testStack : this.getInput().getItems()) {
                PotionContents testContents = testStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                if (testStack.getItem() == stack.getItem()
                        && Objects.equals(testContents.potion(), stackContents.potion())) {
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

    public BrewingStackIngredient getInput() {
        return this.input;
    }

    public BrewingStackIngredient getIngredient() {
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
