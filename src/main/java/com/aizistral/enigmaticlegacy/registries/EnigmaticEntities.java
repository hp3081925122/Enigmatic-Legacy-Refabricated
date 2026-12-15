package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.entities.EnigmaticPotionEntity;
import com.aizistral.enigmaticlegacy.entities.PermanentItemEntity;
import com.aizistral.enigmaticlegacy.entities.UltimateWitherSkullEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * 模组自定义实体类型注册表。
 */
public class EnigmaticEntities {
    public static EntityType<PermanentItemEntity> PERMANENT_ITEM_ENTITY;
    public static EntityType<EnigmaticPotionEntity> ENIGMATIC_POTION;
    public static EntityType<UltimateWitherSkullEntity> ULTIMATE_WITHER_SKULL;

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        PERMANENT_ITEM_ENTITY = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                EnigmaticLegacy.id("permanent_item_entity"),
                EntityType.Builder.<PermanentItemEntity>of(PermanentItemEntity::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(64)
                        .updateInterval(2)
                        .build(EnigmaticLegacy.MODID + ":permanent_item_entity")
        );

        ENIGMATIC_POTION = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                EnigmaticLegacy.id("enigmatic_potion_entity"),
                EntityType.Builder.<EnigmaticPotionEntity>of(EnigmaticPotionEntity::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(64)
                        .updateInterval(10)
                        .build(EnigmaticLegacy.MODID + ":enigmatic_potion_entity")
        );

        ULTIMATE_WITHER_SKULL = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                EnigmaticLegacy.id("ultimate_wither_skull_entity"),
                EntityType.Builder.<UltimateWitherSkullEntity>of(UltimateWitherSkullEntity::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(64)
                        .build(EnigmaticLegacy.MODID + ":ultimate_wither_skull_entity")
        );
    }
}
