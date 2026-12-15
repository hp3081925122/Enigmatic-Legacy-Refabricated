package com.aizistral.enigmaticlegacy.objects;

import javax.annotation.Nullable;

/**
 * Quark 模组界面类反射探测辅助类。
 */
public class QuarkHelper {
    private static final Class<?> MINI_BUTTON_CLASS;
    private static final Class<?> MATRIX_ENCHANTER_CLASS;

    static {
        Class<?> button = null;
        Class<?> matrix = null;

        try {
            button = Class.forName("vazkii.quark.content.management.client.screen.widgets.MiniInventoryButton");
            matrix = Class.forName("vazkii.quark.addons.oddities.client.screen.MatrixEnchantingScreen");
        } catch (Exception ex) {
            // 未安装 Quark 时保持为空
        }

        MINI_BUTTON_CLASS = button;
        MATRIX_ENCHANTER_CLASS = matrix;
    }

    @Nullable
    public static Class<?> getMiniButtonClass() {
        return MINI_BUTTON_CLASS;
    }

    @Nullable
    public static Class<?> getMatrixEnchanterClass() {
        return MATRIX_ENCHANTER_CLASS;
    }
}
