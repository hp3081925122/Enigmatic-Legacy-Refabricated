package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦截佩戴建筑师徽章玩家的头顶名称牌提交，绘制自定义头衔与真名副标。
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {

    @Shadow
    public abstract Font getFont();

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void onSubmitNameDisplay(EntityRenderState state, PoseStack stack, SubmitNodeCollector nodeCollector,
                                     CameraRenderState cameraRenderState, CallbackInfo info) {
        Component customName = state.getData(EnigmaticClientHelper.INSIGNIA_CUSTOM_NAME);
        if (customName != null) {
            info.cancel();
            EnigmaticClientHelper.submitInsigniaNameplate(
                    state, customName, stack, nodeCollector, cameraRenderState, this.getFont());
        }
    }
}
