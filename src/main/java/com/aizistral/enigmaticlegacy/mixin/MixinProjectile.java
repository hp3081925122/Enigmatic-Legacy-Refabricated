package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦截弹射物命中玩家前的碰撞回调，实现天使之佑/魔方/紫护符的弹射物弹反机制。
 */
@Mixin(Projectile.class)
public class MixinProjectile {

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void onProjectileHit(HitResult result, CallbackInfo info) {
        if (EnigmaticEventHandler.onProjectileImpact((Projectile) (Object) this, result)) {
            info.cancel();
        }
    }
}
