package com.aizistral.enigmaticlegacy.fabric;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 基于 Cardinal Components API 8.0.1 的玩家持久化标签存储实现。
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
    public void readData(ValueInput input) {
        this.data = input.read("PersistentData", CompoundTag.CODEC)
                .map(CompoundTag::copy)
                .orElseGet(CompoundTag::new);
    }

    @Override
    public void writeData(ValueOutput output) {
        output.store("PersistentData", CompoundTag.CODEC, this.data.copy());
    }
}
