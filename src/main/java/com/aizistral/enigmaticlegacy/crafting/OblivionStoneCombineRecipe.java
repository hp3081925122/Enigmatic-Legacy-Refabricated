package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.OblivionStone;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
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
 * 遗忘拱石添加/清空销毁名单配方（使用 1.21.1 LEGACY_DATA 组件持久化列表）。
 */
public class OblivionStoneCombineRecipe extends CustomRecipe {
    public static final SimpleCraftingRecipeSerializer<OblivionStoneCombineRecipe> SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(OblivionStoneCombineRecipe::new);

    public OblivionStoneCombineRecipe(CraftingBookCategory ctg) {
        super(ctg);
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider access) {
        List<ItemStack> stackList = new ArrayList<>();
        ItemStack voidStone = null;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (!checkedItemStack.isEmpty()) {
                if (checkedItemStack.getItem() == EnigmaticItems.VOID_STONE) {
                    if (voidStone == null) {
                        voidStone = checkedItemStack;
                    } else {
                        return ItemStack.EMPTY;
                    }
                } else {
                    stackList.add(checkedItemStack);
                }
            }
        }

        if (voidStone != null && stackList.size() == 1) {
            ItemStack savedStack = stackList.get(0);
            CompoundTag nbt = ItemNBTHelper.getNBT(voidStone);
            ListTag arr = nbt.getList("SupersolidID", Tag.TAG_STRING);

            if (arr.size() >= OblivionStone.itemHardcap.getValue()) {
                return ItemStack.EMPTY;
            }

            String targetId = BuiltInRegistries.ITEM.getKey(savedStack.getItem()).toString();
            for (Tag sUncast : arr) {
                if (sUncast.getAsString().equals(targetId)) {
                    return ItemStack.EMPTY;
                }
            }

            ListTag arrCopy = arr.copy();
            arrCopy.add(StringTag.valueOf(targetId));

            ItemStack returnedStack = voidStone.copy();
            ItemNBTHelper.updateNBT(returnedStack, tag -> tag.put("SupersolidID", arrCopy));
            return returnedStack;
        } else if (voidStone != null && stackList.isEmpty()) {
            ItemStack returnedStack = voidStone.copyWithCount(1);
            ItemNBTHelper.removeTag(returnedStack, "SupersolidID");
            return returnedStack;
        } else {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public boolean matches(CraftingInput inv, Level world) {
        List<ItemStack> stackList = new ArrayList<>();
        ItemStack voidStone = null;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (!checkedItemStack.isEmpty()) {
                if (checkedItemStack.getItem() == EnigmaticItems.VOID_STONE) {
                    if (voidStone == null) {
                        voidStone = checkedItemStack;
                    } else {
                        return false;
                    }
                } else {
                    stackList.add(checkedItemStack);
                }
            }
        }

        if (voidStone != null && stackList.size() == 1) {
            ItemStack savedStack = stackList.get(0);
            CompoundTag nbt = ItemNBTHelper.getNBT(voidStone);
            ListTag arr = nbt.getList("SupersolidID", Tag.TAG_STRING);

            if (arr.size() >= OblivionStone.itemHardcap.getValue()) {
                return false;
            }

            String targetId = BuiltInRegistries.ITEM.getKey(savedStack.getItem()).toString();
            for (Tag sUncast : arr) {
                if (sUncast.getAsString().equals(targetId)) {
                    return false;
                }
            }

            return true;
        } else {
            return voidStone != null && stackList.isEmpty();
        }
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return NonNullList.withSize(inv.size(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.OBLIVION_STONE_COMBINE != null ? EnigmaticRecipes.OBLIVION_STONE_COMBINE : SERIALIZER;
    }
}
