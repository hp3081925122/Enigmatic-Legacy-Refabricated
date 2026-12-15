package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.ConfigurableItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 1.21.1 数据驱动附魔资源键与配置开关映射表。
 */
public class EnigmaticEnchantments {

    @ConfigurableItem("Sharpshooter Enchantment")
    public static final ResourceKey<Enchantment> SHARPSHOOTER = register("sharpshooter");

    @ConfigurableItem("Ceaseless Enchantment")
    public static final ResourceKey<Enchantment> CEASELESS = register("ceaseless");

    @ConfigurableItem("Torrent Enchantment")
    public static final ResourceKey<Enchantment> TORRENT = register("torrent");

    @ConfigurableItem("Wrath Enchantment")
    public static final ResourceKey<Enchantment> WRATH = register("wrath");

    @ConfigurableItem("Slayer Enchantment")
    public static final ResourceKey<Enchantment> SLAYER = register("slayer");

    @ConfigurableItem("Curse of Nemesis")
    public static final ResourceKey<Enchantment> NEMESIS = register("nemesis");

    @ConfigurableItem("Curse of Eternal Binding")
    public static final ResourceKey<Enchantment> ETERNAL_BINDING = register("eternal_binding");

    @ConfigurableItem("Curse of Sorrow")
    public static final ResourceKey<Enchantment> SORROW = register("sorrow");

    private static ResourceKey<Enchantment> register(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, EnigmaticLegacy.id(name));
    }

    public static void initialize() {
        // 触发静态字段初始化以便 @ConfigurableItem 扫描
    }
}
