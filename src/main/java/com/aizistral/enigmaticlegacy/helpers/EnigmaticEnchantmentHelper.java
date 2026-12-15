package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * 1.21.1 数据驱动附魔读取辅助类，统一提供专有附魔键查询。
 */
public class EnigmaticEnchantmentHelper {
    public static final ResourceKey<Enchantment> KEY_SHARPSHOOTER = key("sharpshooter");
    public static final ResourceKey<Enchantment> KEY_CEASELESS = key("ceaseless");
    public static final ResourceKey<Enchantment> KEY_TORRENT = key("torrent");
    public static final ResourceKey<Enchantment> KEY_WRATH = key("wrath");
    public static final ResourceKey<Enchantment> KEY_SLAYER = key("slayer");
    public static final ResourceKey<Enchantment> KEY_NEMESIS = key("nemesis");
    public static final ResourceKey<Enchantment> KEY_ETERNAL_BINDING = key("eternal_binding");
    public static final ResourceKey<Enchantment> KEY_SORROW = key("sorrow");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, EnigmaticLegacy.id(name));
    }

    /**
     * 从物品栈的附魔组件或存储附魔组件中读取指定附魔等级。
     */
    public static int getEnchantmentLevel(ResourceKey<Enchantment> enchantmentKey, ItemStack stack) {
        if (stack == null || stack.isEmpty() || enchantmentKey == null) {
            return 0;
        }
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(enchantmentKey)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    public static boolean hasCustomCrossbowEnchantments(ItemStack crossbowStack) {
        return getCeaselessLevel(crossbowStack) > 0 || getSharpshooterLevel(crossbowStack) > 0;
    }

    public static boolean hasSharpshooterEnchantment(ItemStack stack) {
        return getSharpshooterLevel(stack) > 0;
    }

    public static boolean hasCeaselessEnchantment(ItemStack stack) {
        return getCeaselessLevel(stack) > 0;
    }

    public static boolean hasNemesisCurseEnchantment(ItemStack stack) {
        return getNemesisCurseLevel(stack) > 0;
    }

    public static int getSharpshooterLevel(ItemStack stack) {
        return getEnchantmentLevel(KEY_SHARPSHOOTER, stack);
    }

    public static int getCeaselessLevel(ItemStack stack) {
        return getEnchantmentLevel(KEY_CEASELESS, stack);
    }

    public static int getNemesisCurseLevel(ItemStack stack) {
        return getEnchantmentLevel(KEY_NEMESIS, stack);
    }
}
