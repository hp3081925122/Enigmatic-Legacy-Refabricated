package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.quack.IEntityPersistentData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为实体挂载持久化自定义数据容器并在 NBT 序列化期间自动读写。
 */
@Mixin(Entity.class)
public abstract class MixinEntity implements IEntityPersistentData {
    @Unique
    private CompoundTag enigmaticlegacy$persistentData;

    @Override
    public CompoundTag enigmaticlegacy$getPersistentData() {
        if (this.enigmaticlegacy$persistentData == null) {
            this.enigmaticlegacy$persistentData = new CompoundTag();
        }
        return this.enigmaticlegacy$persistentData;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void enigmaticlegacy$savePersistentData(ValueOutput output, CallbackInfo info) {
        if (this.enigmaticlegacy$persistentData != null && !this.enigmaticlegacy$persistentData.isEmpty()) {
            output.store("EnigmaticPersistentData", CompoundTag.CODEC, this.enigmaticlegacy$persistentData.copy());
        }
    }

    @Inject(method = "load", at = @At("HEAD"))
    private void enigmaticlegacy$loadPersistentData(ValueInput input, CallbackInfo info) {
        input.read("EnigmaticPersistentData", CompoundTag.CODEC)
                .ifPresent(tag -> this.enigmaticlegacy$persistentData = tag.copy());
    }
}
