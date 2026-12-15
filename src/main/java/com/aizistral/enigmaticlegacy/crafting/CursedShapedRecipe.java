package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.api.items.ITaintable;
import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 诅咒污染专属有序合成配方（要求材料中所有可污染物品均带有已污染标记）。
 */
public class CursedShapedRecipe extends NormalCraftingRecipe {
    public static final MapCodec<CursedShapedRecipe> MAP_CODEC = ShapedRecipe.MAP_CODEC.xmap(
            CursedShapedRecipe::new,
            CursedShapedRecipe::delegate
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, CursedShapedRecipe> STREAM_CODEC = ShapedRecipe.STREAM_CODEC.map(
            CursedShapedRecipe::new,
            CursedShapedRecipe::delegate
    );
    public static final RecipeSerializer<CursedShapedRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final ShapedRecipe delegate;

    public CursedShapedRecipe(ShapedRecipe delegate) {
        super(new Recipe.CommonInfo(delegate.showNotification()),
                new CraftingRecipe.CraftingBookInfo(delegate.category(), delegate.group()));
        this.delegate = delegate;
    }

    public ShapedRecipe delegate() {
        return this.delegate;
    }

    @Override
    public RecipeSerializer<CursedShapedRecipe> getSerializer() {
        return EnigmaticRecipes.CURSED_SHAPED != null ? EnigmaticRecipes.CURSED_SHAPED : SERIALIZER;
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
    public boolean matches(CraftingInput inv, Level worldIn) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (checkedItemStack.getItem() instanceof ITaintable taintable && !taintable.isTainted(checkedItemStack)) {
                return false;
            }
        }
        return this.delegate.matches(inv, worldIn);
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        return this.delegate.assemble(inv);
    }
}
