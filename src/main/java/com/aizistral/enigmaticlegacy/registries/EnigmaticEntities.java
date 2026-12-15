package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.entities.EnigmaticPotionEntity;
import com.aizistral.enigmaticlegacy.entities.PermanentItemEntity;
import com.aizistral.enigmaticlegacy.entities.UltimateWitherSkullEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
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

        PERMANENT_ITEM_ENTITY = register(
                "permanent_item_entity",
                EntityType.Builder.<PermanentItemEntity>of(PermanentItemEntity::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(64)
                        .updateInterval(2)
                        .alwaysUpdateVelocity(true)
        );

        ENIGMATIC_POTION = register(
                "enigmatic_potion_entity",
                EntityType.Builder.<EnigmaticPotionEntity>of(EnigmaticPotionEntity::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(64)
                        .updateInterval(10)
                        .alwaysUpdateVelocity(true)
        );

        ULTIMATE_WITHER_SKULL = register(
                "ultimate_wither_skull_entity",
                EntityType.Builder.<UltimateWitherSkullEntity>of(UltimateWitherSkullEntity::new, MobCategory.MISC)
                        .sized(0.25F, 0.25F)
                        .clientTrackingRange(64)
        );
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, EnigmaticLegacy.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }
}
