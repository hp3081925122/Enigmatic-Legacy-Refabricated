package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.CustomData;

/**
 * 1.21.1 自定义物品数据组件注册。
 * 供 ItemNBTHelper 与全部遗物/卷轴/护符/药水零损耗承接原版 ItemStack NBT 数据并保持持久化与同步。
 */
public final class EnigmaticComponents {
    public static final DataComponentType<CustomData> LEGACY_DATA = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            EnigmaticLegacy.id("legacy_data"),
            DataComponentType.<CustomData>builder()
                    .persistent(CustomData.CODEC)
                    .networkSynchronized(CustomData.STREAM_CODEC)
                    .build()
    );

    private EnigmaticComponents() {
    }

    /**
     * 触发类加载完成数据组件注册。
     */
    public static void init() {
    }
}
