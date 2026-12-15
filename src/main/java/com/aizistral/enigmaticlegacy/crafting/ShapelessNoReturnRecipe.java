package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 不返还容器残留物品的无序合成配方。
 */
public class ShapelessNoReturnRecipe extends NormalCraftingRecipe {
    public static final MapCodec<ShapelessNoReturnRecipe> MAP_CODEC = ShapelessRecipe.MAP_CODEC.xmap(
            ShapelessNoReturnRecipe::new,
            ShapelessNoReturnRecipe::delegate
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessNoReturnRecipe> STREAM_CODEC = ShapelessRecipe.STREAM_CODEC.map(
            ShapelessNoReturnRecipe::new,
            ShapelessNoReturnRecipe::delegate
    );
    public static final RecipeSerializer<ShapelessNoReturnRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final ShapelessRecipe delegate;

    public ShapelessNoReturnRecipe(ShapelessRecipe delegate) {
        super(new Recipe.CommonInfo(delegate.showNotification()),
                new CraftingRecipe.CraftingBookInfo(delegate.category(), delegate.group()));
        this.delegate = delegate;
    }

    public ShapelessRecipe delegate() {
        return this.delegate;
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return this.delegate.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return this.delegate.display();
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        return this.delegate.matches(inv, level);
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        return this.delegate.assemble(inv);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return NonNullList.withSize(inv.size(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<ShapelessNoReturnRecipe> getSerializer() {
        return EnigmaticRecipes.SHAPELESS_NO_RETURN != null ? EnigmaticRecipes.SHAPELESS_NO_RETURN : SERIALIZER;
    }
}
