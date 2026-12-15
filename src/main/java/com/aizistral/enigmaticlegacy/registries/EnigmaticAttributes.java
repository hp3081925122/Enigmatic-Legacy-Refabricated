package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * 1.20.1 自定义实体属性注册表（补齐 1.21.1 原版 GRAVITY 与 BLOCK_INTERACTION_RANGE 属性，供神秘护符/海洋之石/神秘之眼/采矿护符挂载）。
 */
public final class EnigmaticAttributes {
    public static Attribute ENTITY_GRAVITY;
    public static Attribute BLOCK_REACH;
    private static boolean initialized = false;

    private EnigmaticAttributes() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        ENTITY_GRAVITY = Registry.register(
                BuiltInRegistries.ATTRIBUTE,
                EnigmaticLegacy.id("entity_gravity"),
                new RangedAttribute("attribute.name.enigmaticlegacy.entity_gravity", 0.08D, -8.0D, 8.0D).setSyncable(true)
        );

        BLOCK_REACH = Registry.register(
                BuiltInRegistries.ATTRIBUTE,
                EnigmaticLegacy.id("block_reach"),
                new RangedAttribute("attribute.name.enigmaticlegacy.block_reach", 0.0D, 0.0D, 1024.0D).setSyncable(true)
        );
    }
}
