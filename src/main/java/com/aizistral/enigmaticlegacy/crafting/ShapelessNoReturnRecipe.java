package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * 不返还容器残留物品的无序合成配方。
 */
public class ShapelessNoReturnRecipe extends ShapelessRecipe {

    public ShapelessNoReturnRecipe(String group, CraftingBookCategory category, ItemStack output, NonNullList<Ingredient> inputs) {
        super(group, category, output, inputs);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return NonNullList.withSize(inv.size(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.SHAPELESS_NO_RETURN;
    }

    public static class Serializer implements RecipeSerializer<ShapelessNoReturnRecipe> {
        private static final MapCodec<ShapelessNoReturnRecipe> CODEC = RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(
                Serializer::fromVanilla,
                recipe -> recipe
        );
        private static final StreamCodec<RegistryFriendlyByteBuf, ShapelessNoReturnRecipe> STREAM_CODEC = RecipeSerializer.SHAPELESS_RECIPE.streamCodec().map(
                Serializer::fromVanilla,
                recipe -> recipe
        );

        private static ShapelessNoReturnRecipe fromVanilla(ShapelessRecipe recipe) {
            return new ShapelessNoReturnRecipe(recipe.group, recipe.category, recipe.result, recipe.ingredients);
        }

        @Override
        public MapCodec<ShapelessNoReturnRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ShapelessNoReturnRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
