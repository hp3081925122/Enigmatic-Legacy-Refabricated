package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.GuiBookEntry;

/**
 * 让《致知之书》内部外部链接默认标记为可信，保留确认弹窗或直接跳转能力。
 */
@Mixin(GuiBook.class)
public class MixinGuiBook {

    @Inject(method = "openWebLink", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void onOpenWebLink(Screen prevScreen, String address, CallbackInfo info) {
        if (prevScreen instanceof GuiBookEntry entry) {
            if (EnigmaticLegacy.MODID.equals(entry.book.id.getNamespace())) {
                info.cancel();
                Minecraft mc = Minecraft.getInstance();
                mc.setScreen(new ConfirmLinkScreen(yes -> {
                    if (yes) {
                        Util.getPlatform().openUri(address);
                    }
                    mc.setScreen(prevScreen);
                }, address, true));
            }
        }
    }
}
