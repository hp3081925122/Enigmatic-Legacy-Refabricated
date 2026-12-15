package com.aizistral.enigmaticlegacy.objects;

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

import javax.annotation.Nonnull;

/**
 * 启示之书（启示典籍）吸收经验时弹出的客户端 Toast 提示。
 */
@Environment(EnvType.CLIENT)
public class RevelationTomeToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE =
            ResourceLocation.withDefaultNamespace("toast/recipe");
    private final ItemStack tome;
    private final int xpPoints;
    private final int revelationPoints;

    public RevelationTomeToast(ItemStack tome, int xpPoints, int revelationPoints) {
        this.tome = tome;
        this.xpPoints = xpPoints;
        this.revelationPoints = revelationPoints;
    }

    @Nonnull
    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent toastGui, long delta) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blitSprite(BACKGROUND_SPRITE, 0, 0, this.width(), this.height());

        Font font = toastGui.getMinecraft().font;
        graphics.drawString(font, I18n.get("enigmaticlegacy.toasts.revelationTome.title", this.xpPoints),
                30, 7, -11534256);
        graphics.drawString(font, I18n.get("enigmaticlegacy.toasts.revelationTome.text", this.revelationPoints),
                30, 17, -16777216);
        graphics.renderFakeItem(this.tome, 8, 8);

        return delta >= 5000L ? Visibility.HIDE : Visibility.SHOW;
    }
}
