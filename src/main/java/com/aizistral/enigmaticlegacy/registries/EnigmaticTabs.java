package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * 模组创造模式物品栏标签页注册表。
 */
public class EnigmaticTabs {
    public static CreativeModeTab MAIN;
    public static CreativeModeTab POTIONS;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        MAIN = FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.enigmaticCreativeTab"))
                .icon(() -> new ItemStack(EnigmaticItems.ENIGMATIC_ITEM))
                .displayItems((params, output) -> collectTabItems(MAIN, output))
                .build();

        POTIONS = FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.enigmaticPotionCreativeTab"))
                .icon(() -> new ItemStack(EnigmaticItems.RECALL_POTION))
                .displayItems((params, output) -> collectTabItems(POTIONS, output))
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, EnigmaticLegacy.id("tab_potions"), POTIONS);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, EnigmaticLegacy.id("tab_main"), MAIN);
    }

    private static void collectTabItems(CreativeModeTab tab, CreativeModeTab.Output output) {
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof ICreativeTabMember member && member.getCreativeTab() == tab) {
                member.getCreativeTabStacks().forEach(output::accept);
            }
        });
    }
}
