package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 捕获 26.1.2 GuiGraphicsExtractor 延后 Tooltip 队列对应的物品栈上下文，在帧末渲染自定义边框时精确还原。
 */
@Mixin(GuiGraphicsExtractor.class)
public class MixinGuiGraphics {
    @Unique
    private ItemStack enigmatic$deferredTooltipStack = ItemStack.EMPTY;

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD"))
    private void onSetItemTooltipHead(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo info) {
        EnigmaticClientHelper.setPendingTooltipStack(stack);
    }

    @Inject(method = "setTooltipForNextFrameInternal", at = @At("HEAD"))
    private void onSetTooltipInternal(Font font, List<ClientTooltipComponent> components, int x, int y,
                                      ClientTooltipPositioner positioner, Identifier background, boolean focused,
                                      CallbackInfo info) {
        this.enigmatic$deferredTooltipStack = EnigmaticClientHelper.consumePendingTooltipStack();
    }

    @Inject(method = "extractDeferredElements", at = @At("HEAD"))
    private void onExtractDeferredHead(int mouseX, int mouseY, float partialTick, CallbackInfo info) {
        EnigmaticClientHelper.pushTooltipStack(this.enigmatic$deferredTooltipStack);
    }

    @Inject(method = "extractDeferredElements", at = @At("RETURN"))
    private void onExtractDeferredReturn(int mouseX, int mouseY, float partialTick, CallbackInfo info) {
        EnigmaticClientHelper.popTooltipStack();
        this.enigmatic$deferredTooltipStack = ItemStack.EMPTY;
    }
}
