package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * 修复合剂完全修复可损坏装备耐久配方。
 */
public class MendingMixtureRepairRecipe extends CustomRecipe {
    public static final SimpleCraftingRecipeSerializer<MendingMixtureRepairRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(MendingMixtureRepairRecipe::new);

    public MendingMixtureRepairRecipe(CraftingBookCategory ctg) {
        super(ctg);
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider access) {
        List<ItemStack> stackList = new ArrayList<>();

        for (int i = 0; i < inv.size(); i++) {
            ItemStack slotStack = inv.getItem(i);
            if (!slotStack.isEmpty()) {
                stackList.add(slotStack);
            }
        }

        if (stackList.size() == 2
                && (stackList.get(0).isDamageableItem() || stackList.get(1).isDamageableItem())
                && (stackList.get(0).getItem() == EnigmaticItems.MENDING_MIXTURE || stackList.get(1).getItem() == EnigmaticItems.MENDING_MIXTURE)) {
            ItemStack tool = stackList.get(0).isDamageableItem() ? stackList.get(0).copy() : stackList.get(1).copy();
            tool.setDamageValue(0);
            return tool;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput inv, Level world) {
        List<ItemStack> stackList = new ArrayList<>();

        for (int i = 0; i < inv.size(); i++) {
            ItemStack slotStack = inv.getItem(i);
            if (!slotStack.isEmpty()) {
                stackList.add(slotStack);
            }
        }

        return stackList.size() == 2
                && (stackList.get(0).isDamageableItem() || stackList.get(1).isDamageableItem())
                && (stackList.get(0).getItem() == EnigmaticItems.MENDING_MIXTURE || stackList.get(1).getItem() == EnigmaticItems.MENDING_MIXTURE);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.MENDING_MIXTURE_REPAIR != null ? EnigmaticRecipes.MENDING_MIXTURE_REPAIR : SERIALIZER;
    }
}
