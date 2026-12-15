package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.triggers.BeheadingTrigger;
import com.aizistral.enigmaticlegacy.triggers.CursedInventoryChangedTrigger;
import com.aizistral.enigmaticlegacy.triggers.CursedRingEquippedTrigger;
import com.aizistral.enigmaticlegacy.triggers.DesolationRingEquippedTrigger;
import com.aizistral.enigmaticlegacy.triggers.ForbiddenFruitTrigger;
import com.aizistral.enigmaticlegacy.triggers.RevelationGainTrigger;
import com.aizistral.enigmaticlegacy.triggers.RevelationTomeBurntTrigger;
import com.aizistral.enigmaticlegacy.triggers.UseUnholyGrailTrigger;
import net.minecraft.advancements.CriteriaTriggers;

/**
 * 模组自定义进度触发器注册表（1.20.1 使用 CriteriaTriggers.register）。
 */
public final class EnigmaticTriggers {
    private static boolean initialized = false;

    private EnigmaticTriggers() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        CriteriaTriggers.register(UseUnholyGrailTrigger.INSTANCE);
        CriteriaTriggers.register(BeheadingTrigger.INSTANCE);
        CriteriaTriggers.register(RevelationGainTrigger.INSTANCE);
        CriteriaTriggers.register(CursedRingEquippedTrigger.INSTANCE);
        CriteriaTriggers.register(DesolationRingEquippedTrigger.INSTANCE);
        CriteriaTriggers.register(RevelationTomeBurntTrigger.INSTANCE);
        CriteriaTriggers.register(ForbiddenFruitTrigger.INSTANCE);
        CriteriaTriggers.register(CursedInventoryChangedTrigger.INSTANCE);
    }
}
