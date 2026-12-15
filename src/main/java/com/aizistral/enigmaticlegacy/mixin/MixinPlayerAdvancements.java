package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 监听玩家进度达成，替代 Forge AdvancementEvent 用于解锁饰品槽位与同步指南书条目阅读状态。
 */
@Mixin(PlayerAdvancements.class)
public abstract class MixinPlayerAdvancements {
    @Shadow
    private ServerPlayer player;

    @Shadow
    public abstract AdvancementProgress getOrStartProgress(AdvancementHolder advancement);

    @Unique
    private boolean enigmaticlegacy$wasDoneBefore;

    @Inject(method = "award", at = @At("HEAD"))
    private void onAwardHead(AdvancementHolder advancement, String criterionKey, CallbackInfoReturnable<Boolean> info) {
        this.enigmaticlegacy$wasDoneBefore = this.getOrStartProgress(advancement).isDone();
    }

    @Inject(method = "award", at = @At("RETURN"))
    private void onAwardReturn(AdvancementHolder advancement, String criterionKey, CallbackInfoReturnable<Boolean> info) {
        if (!this.enigmaticlegacy$wasDoneBefore && info.getReturnValue() && this.getOrStartProgress(advancement).isDone()) {
            EnigmaticEventHandler.onAdvancement(this.player, advancement);
        }
    }
}
