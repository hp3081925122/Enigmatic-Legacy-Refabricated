package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * 拦截佩戴建筑师徽章玩家的头顶名称牌渲染，绘制自定义头衔与真名副标。
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {
    @Shadow
    @Final
    protected EntityRenderDispatcher entityRenderDispatcher;

    @Shadow
    public abstract Font getFont();

    @Inject(method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
            at = @At("HEAD"), cancellable = true)
    private void onRenderNameTag(Entity entity, Component name, PoseStack stack,
                                 MultiBufferSource buffer, int packedLight, float partialTick, CallbackInfo info) {
        if (entity instanceof Player player) {
            ItemStack insignia = SuperpositionHandler.getCurioStack(player, EnigmaticItems.INSIGNIA);

            if (insignia != null && !insignia.isEmpty()) {
                Optional<Component> customName = EnigmaticItems.INSIGNIA.getCustomName(insignia);

                if (customName.isPresent()) {
                    info.cancel();
                    EnigmaticClientHelper.renderInsigniaNameplate(
                            entity, customName.get(), stack, buffer, packedLight, this.entityRenderDispatcher, this.getFont());
                }
            }
        }
    }
}
