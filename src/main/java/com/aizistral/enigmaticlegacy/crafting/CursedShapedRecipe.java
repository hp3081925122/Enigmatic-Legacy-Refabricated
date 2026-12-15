package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.api.items.ITaintable;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

/**
 * 诅咒污染专属有序合成配方（要求材料中所有可污染物品均带有已污染标记）。
 */
public class CursedShapedRecipe extends ShapedRecipe {

    public CursedShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.CURSED_SHAPED;
    }

    @Override
    public boolean matches(CraftingInput inv, Level worldIn) {
        boolean isAllTainted = true;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (checkedItemStack.getItem() instanceof ITaintable taintable && !taintable.isTainted(checkedItemStack)) {
                isAllTainted = false;
            }
        }

        return super.matches(inv, worldIn) && isAllTainted;
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider access) {
        return super.assemble(inv, access);
    }

    public static class Serializer implements RecipeSerializer<CursedShapedRecipe> {
        private static final MapCodec<CursedShapedRecipe> CODEC = RecipeSerializer.SHAPED_RECIPE.codec().xmap(
                Serializer::fromVanilla,
                recipe -> recipe
        );
        private static final StreamCodec<RegistryFriendlyByteBuf, CursedShapedRecipe> STREAM_CODEC = RecipeSerializer.SHAPED_RECIPE.streamCodec().map(
                Serializer::fromVanilla,
                recipe -> recipe
        );

        private static CursedShapedRecipe fromVanilla(ShapedRecipe recipe) {
            handleTainted(recipe.getIngredients());
            return new CursedShapedRecipe(
                    recipe.getGroup(),
                    recipe.category(),
                    recipe.pattern,
                    recipe.result,
                    recipe.showNotification()
            );
        }

        private static void handleTainted(NonNullList<Ingredient> ingredientList) {
            for (Ingredient ing : ingredientList) {
                for (ItemStack stack : ing.getItems()) {
                    if (stack.getItem() instanceof ITaintable) {
                        ItemNBTHelper.setBoolean(stack, "isTainted", true);
                    }
                }
            }
        }

        @Override
        public MapCodec<CursedShapedRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CursedShapedRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
