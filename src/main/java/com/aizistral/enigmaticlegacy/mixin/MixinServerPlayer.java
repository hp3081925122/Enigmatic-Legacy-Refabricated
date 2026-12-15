package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在服务端玩家死亡前保存遗物快照（末地锚点重生位置查找在 1.20.1 中由 MixinPlayer 接管）。
 */
@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer {

    @Inject(method = "die", at = @At("HEAD"))
    private void onServerPlayerDieHead(DamageSource source, CallbackInfo info) {
        EnigmaticEventHandler.onEntityDeath((ServerPlayer) (Object) this, source);
    }
}
