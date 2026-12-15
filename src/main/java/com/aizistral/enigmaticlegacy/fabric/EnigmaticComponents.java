package com.aizistral.enigmaticlegacy.fabric;

/**
 * 1.20.1 物品数据组件占位类。
 * 1.20.1 原生使用 ItemStack NBT（由 ItemNBTHelper 直接读写），此类仅保留空初始化入口以兼容既有调用。
 */
public final class EnigmaticComponents {
    private EnigmaticComponents() {
    }

    /**
     * 1.20.1 无需注册 DataComponentType，保留空方法占位。
     */
    public static void init() {
    }
}
