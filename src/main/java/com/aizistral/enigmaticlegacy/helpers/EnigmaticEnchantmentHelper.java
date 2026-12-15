package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Map;

/**
 * 1.20.1 附魔读取辅助类，统一提供专有附魔对象与键查询。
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
     * 按附魔实例读取物品栈（含附魔书）上的附魔等级。
     */
    public static int getEnchantmentLevel(Enchantment enchantment, ItemStack stack) {
        if (stack == null || stack.isEmpty() || enchantment == null) {
            return 0;
        }
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
        return enchantments.getOrDefault(enchantment, 0);
    }

    /**
     * 兼容按 ResourceKey 读取附魔等级。
     */
    public static int getEnchantmentLevel(ResourceKey<Enchantment> enchantmentKey, ItemStack stack) {
        if (stack == null || stack.isEmpty() || enchantmentKey == null) {
            return 0;
        }
        Enchantment enchantment = BuiltInRegistries.ENCHANTMENT.get(enchantmentKey);
        if (enchantment == null) {
            return 0;
        }
        return getEnchantmentLevel(enchantment, stack);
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
        return getEnchantmentLevel(EnigmaticEnchantments.SHARPSHOOTER, stack);
    }

    public static int getCeaselessLevel(ItemStack stack) {
        return getEnchantmentLevel(EnigmaticEnchantments.CEASELESS, stack);
    }

    public static int getNemesisCurseLevel(ItemStack stack) {
        return getEnchantmentLevel(EnigmaticEnchantments.NEMESIS, stack);
    }
}
