package com.aizistral.enigmaticlegacy.api.materials;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.etherium.core.IEtheriumConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * 26.1.2 盔甲材质定义（以太套，完整保留上游耐久、防御、附魔值与韧性数值）。
 */
public final class EnigmaticArmorMaterials {
    private static final int[] MAX_DAMAGE_ARRAY = new int[]{13, 15, 16, 11};
    private static final int ETHERIUM_DURABILITY_FACTOR = 132;
    private static IEtheriumConfig etheriumConfig;

    public static final ResourceKey<EquipmentAsset> ETHERIUM_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, EnigmaticLegacy.id("etherium"));

    public static final ArmorMaterial ETHERIUM = new ArmorMaterial(
            ETHERIUM_DURABILITY_FACTOR,
            createEtheriumDefense(),
            24,
            SoundEvents.ARMOR_EQUIP_IRON,
            4.0F,
            0.0F,
            TagKey.create(Registries.ITEM, EnigmaticLegacy.id("repairs_etherium")),
            ETHERIUM_ASSET
    );

    private EnigmaticArmorMaterials() {
    }

    private static Map<ArmorType, Integer> createEtheriumDefense() {
        EnumMap<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.HELMET, 4);
        map.put(ArmorType.CHESTPLATE, 7);
        map.put(ArmorType.LEGGINGS, 9);
        map.put(ArmorType.BOOTS, 4);
        map.put(ArmorType.BODY, 9);
        return map;
    }

    /**
     * 沿用上游盔甲耐久倍率计算公式（与 1.20.1 / 1.21.1 保持逐件一致）。
     */
    public static int getDurabilityForType(ArmorType slot) {
        int idx = Math.min(slot.ordinal(), MAX_DAMAGE_ARRAY.length - 1);
        return MAX_DAMAGE_ARRAY[idx] * ETHERIUM_DURABILITY_FACTOR;
    }

    public static IEtheriumConfig getEtheriumConfig() {
        return etheriumConfig;
    }

    public static void setEtheriumConfig(IEtheriumConfig config) {
        etheriumConfig = Objects.requireNonNull(config);
    }
}
