package com.aizistral.enigmaticlegacy.objects;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * 解锁额外 Trinkets（魂石 / 卷轴）槽位时显示的自定义 Toast 提示框。
 */
@Environment(EnvType.CLIENT)
public class SlotUnlockedToast implements Toast {
    private static final Identifier TEXTURE = EnigmaticLegacy.id("textures/gui/enigmatic_toasts.png");
    private final ItemStack drawnStack;
    private final String identifier;
    private Visibility wantedVisibility = Visibility.SHOW;

    public SlotUnlockedToast(ItemStack stack, String id) {
        this.drawnStack = stack;
        this.identifier = id;
    }

    @Override
    public int height() {
        return 43;
    }

    @Override
    public Visibility getWantedVisibility() {
        return this.wantedVisibility;
    }

    @Override
    public void update(ToastManager toastManager, long delta) {
        this.wantedVisibility = delta >= 5000L * toastManager.getNotificationDisplayTimeMultiplier()
                ? Visibility.HIDE
                : Visibility.SHOW;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long delta) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0.0F, 0.0F, 160, 43, 256, 256);
        graphics.text(font, I18n.get("enigmaticlegacy.toasts.slotUnlocked.title",
                I18n.get("enigmaticlegacy.curiotype." + this.identifier)), 7, 7, -11534256, false);
        graphics.text(font, I18n.get("enigmaticlegacy.toasts.slotUnlocked.text1"), 30, 18, -16777216, false);
        graphics.text(font, I18n.get("enigmaticlegacy.toasts.slotUnlocked.text2"), 30, 28, -16777216, false);
        graphics.fakeItem(this.drawnStack, 8, 18);
    }
}
