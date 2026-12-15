package com.aizistral.enigmaticlegacy.brewing;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;

/**
 * 酿造配方专用物品栈匹配器（26.1.2 原版 Ingredient 不再携带 ItemStack 组件，此类完整保留组件级药水匹配与展示）。
 */
public final class BrewingStackIngredient {
    public static final BrewingStackIngredient EMPTY = new BrewingStackIngredient(List.of());

    private final ItemStack[] items;

    private BrewingStackIngredient(List<ItemStack> stacks) {
        this.items = stacks.stream()
                .filter(s -> s != null && !s.isEmpty())
                .map(ItemStack::copy)
                .toArray(ItemStack[]::new);
    }

    public static BrewingStackIngredient of(ItemStack... stacks) {
        if (stacks == null || stacks.length == 0) {
            return EMPTY;
        }
        return new BrewingStackIngredient(Arrays.asList(stacks));
    }

    public static BrewingStackIngredient of(ItemLike... items) {
        if (items == null || items.length == 0) {
            return EMPTY;
        }
        List<ItemStack> stacks = Arrays.stream(items)
                .filter(i -> i != null)
                .map(ItemStack::new)
                .toList();
        return new BrewingStackIngredient(stacks);
    }

    public ItemStack[] getItems() {
        return this.items;
    }

    public boolean isEmpty() {
        return this.items.length == 0;
    }

    public boolean test(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        for (ItemStack candidate : this.items) {
            if (candidate.getItem() == stack.getItem()) {
                return true;
            }
        }
        return false;
    }
}
