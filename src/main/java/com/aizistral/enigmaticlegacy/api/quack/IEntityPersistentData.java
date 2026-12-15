package com.aizistral.enigmaticlegacy.api.quack;

import net.minecraft.nbt.CompoundTag;

/**
 * 为所有非玩家实体（如末影人、潜影贝）提供跨存档与运行期的轻量自定义持久化标签访问。
 */
public interface IEntityPersistentData {
    CompoundTag enigmaticlegacy$getPersistentData();
}
