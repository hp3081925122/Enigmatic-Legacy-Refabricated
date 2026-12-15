package com.aizistral.enigmaticlegacy.enchantments;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;

/**
 * 永恒附魔（Ceaseless）配置与辅助逻辑；具体附魔定义由 1.21.1 数据驱动 JSON 与事件共同承接。
 */
public final class CeaselessEnchantment {
    public static Omniconfig.BooleanParameter allowNoArrow;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("CeaselessEnchantment");

        allowNoArrow = builder
                .comment("Whether or not crossbows with Ceaseless should be able to shoot basic arrows even if there are none in player's inventory.")
                .getBoolean("AllowNoArrow", true);

        builder.popPrefix();
    }

    private CeaselessEnchantment() {
    }
}
