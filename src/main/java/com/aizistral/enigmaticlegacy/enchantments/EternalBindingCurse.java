package com.aizistral.enigmaticlegacy.enchantments;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 永恒绑定诅咒辅助规则（物品可附魔校验与互斥关键字检查）。
 */
public final class EternalBindingCurse {
    private static final List<String> INCOMPATIBLE_KEYWORDS = List.of("soulbound", "soulbinding");

    private EternalBindingCurse() {
    }

    public static boolean canEnchant(ItemStack stack) {
        if (!OmniconfigHandler.isItemEnabled(EnigmaticEnchantments.ETERNAL_BINDING)) {
            return false;
        }

        if (stack.is(EnigmaticItems.CURSED_RING) || stack.is(EnigmaticItems.ESCAPE_SCROLL)
                || stack.is(EnigmaticItems.ENIGMATIC_AMULET) || stack.is(EnigmaticItems.DESOLATION_RING)) {
            return false;
        }

        return stack.getItem() instanceof IBindable;
    }

    public static boolean isCompatibleWith(Holder<Enchantment> other) {
        ResourceLocation key = other.unwrapKey().map(k -> k.location()).orElse(null);
        if (key != null && INCOMPATIBLE_KEYWORDS.stream().anyMatch(kw -> StringUtils.containsIgnoreCase(kw, key.getPath()))) {
            return false;
        }
        return !other.is(Enchantments.BINDING_CURSE) && !other.is(Enchantments.VANISHING_CURSE)
                && !other.is(EnigmaticEnchantments.ETERNAL_BINDING);
    }
}
