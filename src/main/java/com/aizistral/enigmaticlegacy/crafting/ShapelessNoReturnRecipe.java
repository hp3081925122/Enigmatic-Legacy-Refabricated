package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * 不返还容器残留物品的无序合成配方。
 */
public class ShapelessNoReturnRecipe extends ShapelessRecipe {

    public ShapelessNoReturnRecipe(ResourceLocation id, String group, CraftingBookCategory category, ItemStack output, NonNullList<Ingredient> inputs) {
        super(id, group, category, output, inputs);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer inv) {
        return NonNullList.withSize(inv.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.SHAPELESS_NO_RETURN;
    }

    public static class Serializer implements RecipeSerializer<ShapelessNoReturnRecipe> {
        private static ShapelessNoReturnRecipe fromVanilla(ShapelessRecipe recipe) {
            return new ShapelessNoReturnRecipe(
                    recipe.getId(),
                    recipe.getGroup(),
                    recipe.category(),
                    recipe.getResultItem(RegistryAccess.EMPTY),
                    recipe.getIngredients()
            );
        }

        @Override
        public ShapelessNoReturnRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            return fromVanilla(RecipeSerializer.SHAPELESS_RECIPE.fromJson(recipeId, json));
        }

        @Override
        public ShapelessNoReturnRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            return fromVanilla(RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(recipeId, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ShapelessNoReturnRecipe recipe) {
            RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
