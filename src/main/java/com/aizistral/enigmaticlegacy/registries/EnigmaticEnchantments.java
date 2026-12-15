package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.ConfigurableItem;
import com.aizistral.enigmaticlegacy.enchantments.CeaselessEnchantment;
import com.aizistral.enigmaticlegacy.enchantments.EternalBindingCurse;
import com.aizistral.enigmaticlegacy.enchantments.NemesisCurse;
import com.aizistral.enigmaticlegacy.enchantments.SharpshooterEnchantment;
import com.aizistral.enigmaticlegacy.enchantments.SlayerEnchantment;
import com.aizistral.enigmaticlegacy.enchantments.SorrowCurse;
import com.aizistral.enigmaticlegacy.enchantments.TorrentEnchantment;
import com.aizistral.enigmaticlegacy.enchantments.WrathEnchantment;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 1.20.1 模组附魔注册表与配置开关映射。
 */
public class EnigmaticEnchantments {
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @ConfigurableItem("Sharpshooter Enchantment")
    public static SharpshooterEnchantment SHARPSHOOTER;

    @ConfigurableItem("Ceaseless Enchantment")
    public static CeaselessEnchantment CEASELESS;

    @ConfigurableItem("Torrent Enchantment")
    public static TorrentEnchantment TORRENT;

    @ConfigurableItem("Wrath Enchantment")
    public static WrathEnchantment WRATH;

    @ConfigurableItem("Slayer Enchantment")
    public static SlayerEnchantment SLAYER;

    @ConfigurableItem("Curse of Nemesis")
    public static NemesisCurse NEMESIS;

    @ConfigurableItem("Curse of Eternal Binding")
    public static EternalBindingCurse ETERNAL_BINDING;

    @ConfigurableItem("Curse of Sorrow")
    public static SorrowCurse SORROW;

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        SHARPSHOOTER = register("sharpshooter", new SharpshooterEnchantment(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND));
        CEASELESS = register("ceaseless", new CeaselessEnchantment(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND));
        TORRENT = register("torrent", new TorrentEnchantment(EquipmentSlot.MAINHAND));
        WRATH = register("wrath", new WrathEnchantment(EquipmentSlot.MAINHAND));
        SLAYER = register("slayer", new SlayerEnchantment(EquipmentSlot.MAINHAND));
        NEMESIS = register("nemesis", new NemesisCurse(EquipmentSlot.MAINHAND));
        ETERNAL_BINDING = register("eternal_binding", new EternalBindingCurse(ARMOR_SLOTS));
        SORROW = register("sorrow", new SorrowCurse(ARMOR_SLOTS));
    }

    private static <T extends Enchantment> T register(String name, T enchantment) {
        return Registry.register(BuiltInRegistries.ENCHANTMENT, EnigmaticLegacy.id(name), enchantment);
    }
}
