package com.aizistral.enigmaticlegacy.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * 客户端 GUI 渐变矩形绘制工具。
 */
@Environment(EnvType.CLIENT)
public class GUIUtils {
    public static final int DEFAULT_BACKGROUND_COLOR = 0xF0100010;
    public static final int DEFAULT_BORDER_COLOR_START = 0x505000FF;
    public static final int DEFAULT_BORDER_COLOR_END =
            (DEFAULT_BORDER_COLOR_START & 0xFEFEFE) >> 1 | DEFAULT_BORDER_COLOR_START & 0xFF000000;

    public static void drawGradientRect(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom,
                                        int startColor, int endColor) {
        graphics.fillGradient(left, top, right, bottom, startColor, endColor);
    }
}
