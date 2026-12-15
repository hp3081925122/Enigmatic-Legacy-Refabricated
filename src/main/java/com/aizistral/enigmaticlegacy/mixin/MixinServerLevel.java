package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在生物或玩家死亡掉落结算期间拦截常规掉落物实体入世，交由 EnigmaticEventHandler 统一处理后再生成。
 */
@Mixin(ServerLevel.class)
public class MixinServerLevel {

    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void onAddFreshEntity(Entity entity, CallbackInfoReturnable<Boolean> info) {
        if (EnigmaticEventHandler.tryCaptureDrop(entity)) {
            info.setReturnValue(true);
        }
    }
}
