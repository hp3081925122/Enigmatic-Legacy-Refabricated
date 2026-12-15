package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 替代 Caelus RenderCapeEvent：当玩家背饰槽或胸甲槽佩戴威严之翼时取消原版披风渲染，防止穿模。
 */
@Mixin(CapeLayer.class)
public class MixinCapeLayer {

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void onSubmitCape(PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight,
                              AvatarRenderState state, float yRot, float xRot, CallbackInfo info) {
        if (state.getDataOrDefault(EnigmaticClientHelper.HAS_ENIGMATIC_ELYTRA, false)) {
            info.cancel();
        }
    }
}
