package com.aizistral.enigmaticlegacy.enchantments;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 永恒绑定诅咒：禁止穿戴后脱下，且与灵魂绑定类附魔互斥。
 */
public class EternalBindingCurse extends Enchantment {
    private static final List<String> INCOMPATIBLE_KEYWORDS = List.of("soulbound", "soulbinding");

    public EternalBindingCurse(EquipmentSlot... slots) {
        super(Enchantment.Rarity.RARE, EnchantmentCategory.WEARABLE, slots);
    }

    @Override
    public int getMinCost(int enchantmentLevel) {
        return 25;
    }

    @Override
    public int getMaxCost(int enchantmentLevel) {
        return 50;
    }

    @Override
    public int getMinLevel() {
        return 1;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        if (!OmniconfigHandler.isItemEnabled(this)) {
            return false;
        }

        if (stack.is(EnigmaticItems.CURSED_RING) || stack.is(EnigmaticItems.ESCAPE_SCROLL)
                || stack.is(EnigmaticItems.ENIGMATIC_AMULET) || stack.is(EnigmaticItems.DESOLATION_RING)) {
            return false;
        }

        return stack.getItem() instanceof IBindable || super.canEnchant(stack);
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    @Override
    public boolean isCurse() {
        return true;
    }

    @Override
    public boolean isTradeable() {
        return OmniconfigHandler.isItemEnabled(this);
    }

    @Override
    public boolean isDiscoverable() {
        return false;
    }

    @Override
    protected boolean checkCompatibility(Enchantment ench) {
        ResourceLocation key = BuiltInRegistries.ENCHANTMENT.getKey(ench);
        if (key != null && INCOMPATIBLE_KEYWORDS.stream().anyMatch(keyword ->
                StringUtils.containsIgnoreCase(keyword, key.getPath()))) {
            return false;
        }

        return ench != Enchantments.BINDING_CURSE && ench != Enchantments.VANISHING_CURSE && super.checkCompatibility(ench);
    }
}
