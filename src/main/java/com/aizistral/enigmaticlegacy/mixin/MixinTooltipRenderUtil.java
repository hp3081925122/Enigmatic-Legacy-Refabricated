package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 替代 Forge RenderTooltipEvent.Color：为模组诅咒/宇宙物品绘制自定义提示框背景与渐变边框。
 */
@Mixin(TooltipRenderUtil.class)
public class MixinTooltipRenderUtil {

    @Inject(method = "extractTooltipBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIILnet/minecraft/resources/Identifier;)V",
            at = @At("HEAD"), cancellable = true)
    private static void onExtractTooltipBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                   int width, int height, @Nullable Identifier background,
                                                   CallbackInfo info) {
        if (EnigmaticClientHelper.renderCustomTooltipBackground(graphics, mouseX, mouseY, width, height)) {
            info.cancel();
        }
    }
}
