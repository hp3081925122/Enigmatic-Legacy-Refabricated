package com.aizistral.enigmaticlegacy.objects;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 解锁额外 Trinkets（魂石 / 卷轴）槽位时显示的自定义 Toast 提示框。
 */
@Environment(EnvType.CLIENT)
public class SlotUnlockedToast implements Toast {
    private static final ResourceLocation TEXTURE = EnigmaticLegacy.id("textures/gui/enigmatic_toasts.png");
    private final long firstDrawTime = 0L;
    private final ItemStack drawnStack;
    private final String identifier;

    public SlotUnlockedToast(ItemStack stack, String id) {
        this.drawnStack = stack;
        this.identifier = id;
    }

    @Override
    public int height() {
        return 43;
    }

    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent toastGui, long delta) {
        RenderSystem.setShaderTexture(0, TEXTURE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        Font font = toastGui.getMinecraft().font;

        graphics.blit(TEXTURE, 0, 0, 0, 0, 160, 43);
        graphics.drawString(font, I18n.get("enigmaticlegacy.toasts.slotUnlocked.title",
                I18n.get("enigmaticlegacy.curiotype." + this.identifier)), 7, 7, -11534256);
        graphics.drawString(font, I18n.get("enigmaticlegacy.toasts.slotUnlocked.text1"), 30, 18, -16777216);
        graphics.drawString(font, I18n.get("enigmaticlegacy.toasts.slotUnlocked.text2"), 30, 28, -16777216);

        graphics.renderFakeItem(this.drawnStack, 8, 18);

        return delta - this.firstDrawTime >= 5000L ? Visibility.HIDE : Visibility.SHOW;
    }
}
