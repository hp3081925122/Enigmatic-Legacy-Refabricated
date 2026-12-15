package com.aizistral.enigmaticlegacy.enchantments;

import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;

/**
 * 报应诅咒（Curse of Nemesis）辅助规则。
 */
public final class NemesisCurse {
    private NemesisCurse() {
    }

    public static boolean isEnabled() {
        return OmniconfigHandler.isItemEnabled(EnigmaticEnchantments.NEMESIS);
    }
}
