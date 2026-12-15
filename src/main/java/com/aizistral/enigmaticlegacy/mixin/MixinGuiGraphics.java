package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 捕获直接通过 GuiGraphics.renderTooltip(Font, ItemStack, int, int) 渲染 Tooltip 的物品栈上下文。
 */
@Mixin(GuiGraphics.class)
public class MixinGuiGraphics {

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD"))
    private void onRenderTooltipHead(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo info) {
        EnigmaticClientHelper.pushTooltipStack(stack);
    }

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("RETURN"))
    private void onRenderTooltipReturn(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo info) {
        EnigmaticClientHelper.popTooltipStack();
    }
}
