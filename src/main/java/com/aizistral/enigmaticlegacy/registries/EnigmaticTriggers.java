package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.triggers.BeheadingTrigger;
import com.aizistral.enigmaticlegacy.triggers.CursedInventoryChangedTrigger;
import com.aizistral.enigmaticlegacy.triggers.CursedRingEquippedTrigger;
import com.aizistral.enigmaticlegacy.triggers.DesolationRingEquippedTrigger;
import com.aizistral.enigmaticlegacy.triggers.ForbiddenFruitTrigger;
import com.aizistral.enigmaticlegacy.triggers.RevelationGainTrigger;
import com.aizistral.enigmaticlegacy.triggers.RevelationTomeBurntTrigger;
import com.aizistral.enigmaticlegacy.triggers.UseUnholyGrailTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * 模组自定义进度触发器注册表。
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

        Registry.register(BuiltInRegistries.TRIGGER_TYPES, UseUnholyGrailTrigger.ID, UseUnholyGrailTrigger.INSTANCE);
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, BeheadingTrigger.ID, BeheadingTrigger.INSTANCE);
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, RevelationGainTrigger.ID, RevelationGainTrigger.INSTANCE);
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, CursedRingEquippedTrigger.ID, CursedRingEquippedTrigger.INSTANCE);
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, DesolationRingEquippedTrigger.ID, DesolationRingEquippedTrigger.INSTANCE);
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, RevelationTomeBurntTrigger.ID, RevelationTomeBurntTrigger.INSTANCE);
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, ForbiddenFruitTrigger.ID, ForbiddenFruitTrigger.INSTANCE);
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, CursedInventoryChangedTrigger.ID, CursedInventoryChangedTrigger.INSTANCE);
    }
}
