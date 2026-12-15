package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 替代 Forge RenderTooltipEvent.Color：为模组诅咒/宇宙物品绘制自定义提示框背景与渐变边框。
 */
@Mixin(TooltipRenderUtil.class)
public class MixinTooltipRenderUtil {

    @Inject(method = "renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIII)V",
            at = @At("HEAD"), cancellable = true)
    private static void onRenderTooltipBackground(GuiGraphics graphics, int mouseX, int mouseY,
                                                  int width, int height, int z, CallbackInfo info) {
        if (EnigmaticClientHelper.renderCustomTooltipBackground(graphics, mouseX, mouseY, width, height, z)) {
            info.cancel();
        }
    }
}
