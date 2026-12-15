package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.gui.containers.LoreInscriberContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

/**
 * 模组容器菜单类型注册表。
 */
public class EnigmaticMenus {
    public static MenuType<LoreInscriberContainer> LORE_INSCRIBER_CONTAINER;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        LORE_INSCRIBER_CONTAINER = Registry.register(
                BuiltInRegistries.MENU,
                EnigmaticLegacy.id("lore_inscriber_container"),
                new MenuType<>(LoreInscriberContainer::new, FeatureFlags.VANILLA_SET)
        );
    }
}
