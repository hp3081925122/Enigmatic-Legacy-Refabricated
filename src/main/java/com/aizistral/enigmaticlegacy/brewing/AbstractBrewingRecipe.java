package com.aizistral.enigmaticlegacy.brewing;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 模组抽象酿造配方基类：支持基于组件匹配的输入与触媒，同时供 Patchouli 指南书查询。
 */
public abstract class AbstractBrewingRecipe {

    public static final HashMap<Identifier, List<AbstractBrewingRecipe>> recipeMap = new HashMap<>();
    public static final AbstractBrewingRecipe EMPTY_RECIPE = new SpecialBrewingRecipe(
            BrewingStackIngredient.EMPTY,
            BrewingStackIngredient.EMPTY,
            ItemStack.EMPTY,
            EnigmaticLegacy.id("empty_recipe")
    );

    public AbstractBrewingRecipe(Identifier registryName) {
        AbstractBrewingRecipe.recipeMap.computeIfAbsent(registryName, k -> new ArrayList<>()).add(this);
    }

    public abstract boolean isInput(@Nonnull ItemStack stack);

    public abstract boolean isIngredient(ItemStack ingredient);

    public abstract ItemStack getOutput(ItemStack input, ItemStack ingredient);
}
