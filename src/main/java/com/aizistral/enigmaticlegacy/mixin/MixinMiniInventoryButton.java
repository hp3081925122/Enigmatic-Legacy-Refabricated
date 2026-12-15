package com.aizistral.enigmaticlegacy.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Quark 物品栏迷你整理按钮水平偏移兼容（未安装 Quark 时自动忽略）。
 */
@Pseudo
@Mixin(targets = "vazkii.quark.content.management.client.screen.widgets.MiniInventoryButton")
public class MixinMiniInventoryButton {

    @Redirect(method = {"extractWidgetRenderState", "render", "method_25394", "m_6305_"}, remap = false, require = 0,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getGuiLeft()I"))
    private int onGetGuiLeft(AbstractContainerScreen<?> parent) {
        return parent.leftPos + 2;
    }
}
