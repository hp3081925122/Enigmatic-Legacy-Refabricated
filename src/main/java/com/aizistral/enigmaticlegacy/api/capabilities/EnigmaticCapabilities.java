package com.aizistral.enigmaticlegacy.api.capabilities;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.IPlayerPersistentData;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;

/**
 * Cardinal Components API 组件键定义，替代 Forge Capability 注册。
 */
public class EnigmaticCapabilities {
    public static final ComponentKey<IPlaytimeCounter> PLAYTIME_COUNTER =
            ComponentRegistry.getOrCreate(EnigmaticLegacy.id("playtime_counter"), IPlaytimeCounter.class);

    public static final ComponentKey<IPlayerPersistentData> PERSISTENT_DATA =
            ComponentRegistry.getOrCreate(EnigmaticLegacy.id("persistent_data"), IPlayerPersistentData.class);
}
