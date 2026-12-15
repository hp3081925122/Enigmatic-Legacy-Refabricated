package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.items.EnchantmentTransposer;
import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 附魔转移宝典 / 诅咒转移宝典提取附魔配方（1.21.1 适配 ItemEnchantments）。
 */
public class EnchantmentTransposingRecipe extends CustomRecipe {
    public static final SimpleCraftingRecipeSerializer<EnchantmentTransposingRecipe> SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(EnchantmentTransposingRecipe::new);

    public EnchantmentTransposingRecipe(CraftingBookCategory ctg) {
        super(ctg);
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider access) {
        List<ItemStack> stackList = new ArrayList<>();
        ItemStack transposer = null;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (!checkedItemStack.isEmpty()) {
                if (checkedItemStack.getItem() instanceof EnchantmentTransposer) {
                    if (transposer == null) {
                        transposer = checkedItemStack.copy();
                    } else {
                        return ItemStack.EMPTY;
                    }
                } else {
                    stackList.add(checkedItemStack);
                }
            }
        }

        if (transposer != null && stackList.size() == 1 && stackList.get(0).isEnchanted()
                && this.canDisenchant(transposer, stackList.get(0))) {
            return this.disenchant(transposer, stackList.get(0)).getA();
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput inv, Level world) {
        List<ItemStack> stackList = new ArrayList<>();
        ItemStack transposer = null;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (!checkedItemStack.isEmpty()) {
                if (checkedItemStack.getItem() instanceof EnchantmentTransposer) {
                    if (transposer == null) {
                        transposer = checkedItemStack.copy();
                    } else {
                        return false;
                    }
                } else {
                    stackList.add(checkedItemStack);
                }
            }
        }

        return transposer != null && stackList.size() == 1 && stackList.get(0).isEnchanted()
                && this.canDisenchant(transposer, stackList.get(0));
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inv.size(), ItemStack.EMPTY);
        Map<ItemStack, Integer> stackList = new HashMap<>();
        ItemStack transposer = null;

        for (int i = 0; i < inv.size(); i++) {
            ItemStack checkedItemStack = inv.getItem(i);
            if (!checkedItemStack.isEmpty()) {
                if (checkedItemStack.getItem() instanceof EnchantmentTransposer) {
                    if (transposer == null) {
                        transposer = checkedItemStack.copy();
                    } else {
                        return remaining;
                    }
                } else {
                    stackList.put(checkedItemStack, i);
                }
            }
        }

        if (transposer != null && stackList.size() == 1) {
            ItemStack returned = stackList.keySet().iterator().next();
            if (returned.isEnchanted() && this.canDisenchant(transposer, returned)) {
                remaining.set(stackList.get(returned), this.disenchant(transposer, returned).getB());
            }
        }

        return remaining;
    }

    private Tuple<ItemStack, ItemStack> disenchant(ItemStack transposer, ItemStack target) {
        EnchantmentTransposer tool = (EnchantmentTransposer) transposer.getItem();
        ItemEnchantments original = EnchantmentHelper.getEnchantmentsForCrafting(target);
        ItemEnchantments.Mutable transposed = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable leftover = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);

        for (var entry : original.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            int level = entry.getIntValue();
            if (tool.canTranspose(holder)) {
                transposed.set(holder, level);
            } else {
                leftover.set(holder, level);
            }
        }

        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.setEnchantments(book, transposed.toImmutable());

        ItemStack item = target.copy();
        EnchantmentHelper.setEnchantments(item, leftover.toImmutable());

        return new Tuple<>(book, item);
    }

    private boolean canDisenchant(ItemStack transposer, ItemStack target) {
        EnchantmentTransposer tool = (EnchantmentTransposer) transposer.getItem();
        return EnchantmentHelper.getEnchantmentsForCrafting(target).keySet().stream()
                .anyMatch(tool::canTranspose);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.ENCHANTMENT_TRANSPOSING != null ? EnigmaticRecipes.ENCHANTMENT_TRANSPOSING : SERIALIZER;
    }
}
