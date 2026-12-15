package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.CosmicHeart;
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
 * 信仰祝福专属有序合成配方（要求材料中的宇宙之心已获得信念祝福标记）。
 */
public class BlessedShapedRecipe extends ShapedRecipe {

    public BlessedShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.BLESSED_SHAPED;
    }

    @Override
    public boolean matches(CraftingInput inv, Level worldIn) {
        boolean isAllBlessed = true;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (checkedItemStack.getItem() instanceof CosmicHeart
                    && !ItemNBTHelper.getBoolean(checkedItemStack, "isBelieverBlessed", false)) {
                isAllBlessed = false;
            }
        }

        return isAllBlessed && super.matches(inv, worldIn);
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider access) {
        return super.assemble(inv, access);
    }

    public static class Serializer implements RecipeSerializer<BlessedShapedRecipe> {
        private static final MapCodec<BlessedShapedRecipe> CODEC = RecipeSerializer.SHAPED_RECIPE.codec().xmap(
                Serializer::fromVanilla,
                recipe -> recipe
        );
        private static final StreamCodec<RegistryFriendlyByteBuf, BlessedShapedRecipe> STREAM_CODEC = RecipeSerializer.SHAPED_RECIPE.streamCodec().map(
                Serializer::fromVanilla,
                recipe -> recipe
        );

        private static BlessedShapedRecipe fromVanilla(ShapedRecipe recipe) {
            handleBlessed(recipe.getIngredients());
            return new BlessedShapedRecipe(
                    recipe.getGroup(),
                    recipe.category(),
                    recipe.pattern,
                    recipe.result,
                    recipe.showNotification()
            );
        }

        private static void handleBlessed(NonNullList<Ingredient> ingredientList) {
            for (Ingredient ing : ingredientList) {
                for (ItemStack stack : ing.getItems()) {
                    if (stack.getItem() instanceof CosmicHeart) {
                        ItemNBTHelper.setBoolean(stack, "isBelieverBlessed", true);
                    }
                }
            }
        }

        @Override
        public MapCodec<BlessedShapedRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BlessedShapedRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
