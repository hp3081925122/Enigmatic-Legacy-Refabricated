package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 怪物通用事件钩子：
 * 1. 在荒芜之戒领域内拦截特定中立/召唤生物自然生成（替代 Forge FinalizeSpawn）；
 * 2. 拦截虫类生物对启迪之书节肢免疫持有者、以及守卫者对守卫者之心持有者的仇恨锁定（替代 LivingChangeTargetEvent）。
 */
@Mixin(Mob.class)
public abstract class MixinMob {

    @Inject(method = "finalizeSpawn", at = @At("HEAD"), cancellable = true)
    private void onFinalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                 @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag,
                                 CallbackInfoReturnable<SpawnGroupData> info) {
        Mob mob = (Mob) (Object) this;
        if (EnigmaticEventHandler.onEntitySpawnBlocked(mob, spawnType)) {
            mob.discard();
            info.setReturnValue(spawnData);
        }
    }

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void onSetTarget(@Nullable LivingEntity target, CallbackInfo info) {
        Mob mob = (Mob) (Object) this;
        if (EnigmaticEventHandler.onAttackTargetSet(mob, target)) {
            info.cancel();
        }
    }
}
