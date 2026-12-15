package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.quack.IEntityPersistentData;
import net.minecraft.world.entity.monster.EnderMan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 拦截被末影杀手封禁传送的末影人瞬移行为。
 */
@Mixin(EnderMan.class)
public abstract class MixinEnderMan {

    @Inject(method = "teleport(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void enigmaticlegacy$onTeleport(double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
        if (((IEntityPersistentData) this).enigmaticlegacy$getPersistentData().contains("ELTeleportBlock")) {
            info.setReturnValue(false);
        }
    }
}
