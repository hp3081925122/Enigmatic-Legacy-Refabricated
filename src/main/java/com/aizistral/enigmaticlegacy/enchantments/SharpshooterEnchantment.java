package com.aizistral.enigmaticlegacy.enchantments;

import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;

/**
 * 神射手附魔（Sharpshooter）辅助规则。
 */
public final class SharpshooterEnchantment {
    private SharpshooterEnchantment() {
    }

    public static boolean isEnabled() {
        return OmniconfigHandler.isItemEnabled(EnigmaticEnchantments.SHARPSHOOTER);
    }
}
