package com.aizistral.enigmaticlegacy.brewing;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.helpers.PotionHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Objects;

/**
 * 复合高级药水酿造配方（使用 PotionContents 与 LEGACY_DATA 组件进行精准匹配）。
 */
public class ComplexBrewingRecipe extends AbstractBrewingRecipe {
    @Nonnull
    private final HashMap<BrewingStackIngredient, BrewingStackIngredient> processingMappings;
    @Nonnull
    private final ItemStack output;

    public ComplexBrewingRecipe(HashMap<BrewingStackIngredient, BrewingStackIngredient> ingredientCompliances, ItemStack output) {
        this(ingredientCompliances, output, EnigmaticLegacy.id(ItemNBTHelper.getString(output, "EnigmaticPotion", "unknown")));
    }

    public ComplexBrewingRecipe(HashMap<BrewingStackIngredient, BrewingStackIngredient> ingredientCompliances, ItemStack output, Identifier name) {
        super(name);
        this.processingMappings = ingredientCompliances;
        this.output = output;
    }

    @Override
    public boolean isInput(@Nonnull ItemStack stack) {
        for (BrewingStackIngredient ing : this.processingMappings.keySet()) {
            if (this.isInput(stack, ing)) {
                return true;
            }
        }
        return false;
    }

    public boolean isInput(@Nonnull ItemStack stack, BrewingStackIngredient ingredient) {
        PotionContents stackContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        for (ItemStack testStack : ingredient.getItems()) {
            PotionContents testContents = testStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (testStack.getItem().equals(stack.getItem())
                    && Objects.equals(testContents.potion(), stackContents.potion())
                    && PotionHelper.getAdvancedPotion(testStack).equals(PotionHelper.getAdvancedPotion(stack))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        for (BrewingStackIngredient ing : this.processingMappings.keySet()) {
            if (this.isInput(input, ing)) {
                if (this.processingMappings.get(ing).test(ingredient)) {
                    return this.output.copy();
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isIngredient(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            for (BrewingStackIngredient ing : this.processingMappings.values()) {
                if (ing.test(stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    public HashMap<BrewingStackIngredient, BrewingStackIngredient> getProcessingMappings() {
        return this.processingMappings;
    }

    public ItemStack getOutput() {
        return this.output;
    }
}
