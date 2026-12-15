package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.CosmicHeart;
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
 * 信仰祝福专属有序合成配方（要求材料中的宇宙之心已获得信念祝福标记）。
 */
public class BlessedShapedRecipe extends NormalCraftingRecipe {
    public static final MapCodec<BlessedShapedRecipe> MAP_CODEC = ShapedRecipe.MAP_CODEC.xmap(
            BlessedShapedRecipe::new,
            BlessedShapedRecipe::delegate
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, BlessedShapedRecipe> STREAM_CODEC = ShapedRecipe.STREAM_CODEC.map(
            BlessedShapedRecipe::new,
            BlessedShapedRecipe::delegate
    );
    public static final RecipeSerializer<BlessedShapedRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final ShapedRecipe delegate;

    public BlessedShapedRecipe(ShapedRecipe delegate) {
        super(new Recipe.CommonInfo(delegate.showNotification()),
                new CraftingRecipe.CraftingBookInfo(delegate.category(), delegate.group()));
        this.delegate = delegate;
    }

    public ShapedRecipe delegate() {
        return this.delegate;
    }

    @Override
    public RecipeSerializer<BlessedShapedRecipe> getSerializer() {
        return EnigmaticRecipes.BLESSED_SHAPED != null ? EnigmaticRecipes.BLESSED_SHAPED : SERIALIZER;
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
            if (checkedItemStack.getItem() instanceof CosmicHeart
                    && !ItemNBTHelper.getBoolean(checkedItemStack, "isBelieverBlessed", false)) {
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
