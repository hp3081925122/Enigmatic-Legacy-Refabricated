package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 存档列表条目 Mixin：显示被诅咒/永久毁灭存档标记，并拦截进入已彻底魂逝的永久死亡存档。
 */
@Mixin(WorldSelectionList.WorldListEntry.class)
public class MixinWorldListEntry {
    @Shadow
    @Final
    LevelSummary summary;

    @Unique
    private Component cachedInfo;

    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/LevelSummary;getInfo()Lnet/minecraft/network/chat/Component;"))
    private Component getAltInfo(LevelSummary summary) {
        if (this.cachedInfo == null) {
            this.cachedInfo = EnigmaticClientHelper.getAltInfo(summary);
        }
        return this.cachedInfo;
    }

    @Inject(method = "joinWorld", at = @At("HEAD"), cancellable = true)
    private void onJoinWorld(CallbackInfo info) {
        if (SuperpositionHandler.isWorldFractured(EnigmaticClientHelper.getSaveFolder(this.summary))) {
            EnigmaticLegacy.PROXY.displayPermadeathScreen();
            info.cancel();
        }
    }
}
