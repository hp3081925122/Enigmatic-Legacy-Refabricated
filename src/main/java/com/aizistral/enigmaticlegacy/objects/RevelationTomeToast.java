package com.aizistral.enigmaticlegacy.objects;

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
 * 启示之书（启示典籍）吸收经验时弹出的客户端 Toast 提示。
 */
@Environment(EnvType.CLIENT)
public class RevelationTomeToast implements Toast {
    private static final Identifier BACKGROUND_SPRITE =
            Identifier.withDefaultNamespace("toast/recipe");
    private final ItemStack tome;
    private final int xpPoints;
    private final int revelationPoints;
    private Visibility wantedVisibility = Visibility.SHOW;

    public RevelationTomeToast(ItemStack tome, int xpPoints, int revelationPoints) {
        this.tome = tome;
        this.xpPoints = xpPoints;
        this.revelationPoints = revelationPoints;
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
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        graphics.text(font, I18n.get("enigmaticlegacy.toasts.revelationTome.title", this.xpPoints),
                30, 7, -11534256, false);
        graphics.text(font, I18n.get("enigmaticlegacy.toasts.revelationTome.text", this.revelationPoints),
                30, 17, -16777216, false);
        graphics.fakeItem(this.tome, 8, 8);
    }
}
