package com.aizistral.enigmaticlegacy.fabric;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * 基于 Cardinal Components API 的玩家持久化标签存储实现。
 */
public class PlayerPersistentData implements IPlayerPersistentData {
    private CompoundTag data = new CompoundTag();

    @Override
    public CompoundTag getTag() {
        return this.data;
    }

    @Override
    public void setTag(CompoundTag tag) {
        this.data = tag == null ? new CompoundTag() : tag.copy();
    }

    @Override
    public void readFromNbt(CompoundTag tag, HolderLookup.Provider registryLookup) {
        if (tag.contains("PersistentData")) {
            this.data = tag.getCompound("PersistentData").copy();
        } else {
            this.data = new CompoundTag();
        }
    }

    @Override
    public void writeToNbt(CompoundTag tag, HolderLookup.Provider registryLookup) {
        tag.put("PersistentData", this.data.copy());
    }
}
