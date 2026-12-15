package com.aizistral.enigmaticlegacy.api.materials;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.etherium.core.IEtheriumConfig;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

/**
 * 1.21.1 盔甲材质注册与定义（以太套）。
 */
public final class EnigmaticArmorMaterials {
    private static final int[] MAX_DAMAGE_ARRAY = new int[]{13, 15, 16, 11};
    private static final int ETHERIUM_DURABILITY_FACTOR = 132;
    private static IEtheriumConfig etheriumConfig;

    public static final Holder<ArmorMaterial> ETHERIUM = Registry.registerForHolder(
            BuiltInRegistries.ARMOR_MATERIAL,
            EnigmaticLegacy.id("etherium"),
            new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.HELMET, 4);
                        map.put(ArmorItem.Type.CHESTPLATE, 7);
                        map.put(ArmorItem.Type.LEGGINGS, 9);
                        map.put(ArmorItem.Type.BOOTS, 4);
                        map.put(ArmorItem.Type.BODY, 9);
                    }),
                    24,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> getEtheriumConfig().getRepairMaterial(),
                    List.of(new ArmorMaterial.Layer(EnigmaticLegacy.id("etherium"))),
                    4.0F,
                    0.0F
            )
    );

    private EnigmaticArmorMaterials() {
    }

    /**
     * 沿用上游盔甲耐久倍率计算公式（与 1.20.1 保持逐件一致）。
     */
    public static int getDurabilityForType(ArmorItem.Type slot) {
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
