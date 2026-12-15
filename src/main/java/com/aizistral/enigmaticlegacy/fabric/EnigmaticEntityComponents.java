package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.api.capabilities.EnigmaticCapabilities;
import com.aizistral.enigmaticlegacy.api.capabilities.PlayerPlaytimeCounter;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.entity.RespawnCopyStrategy;

/**
 * Cardinal Components API 实体组件注册入口，负责为玩家挂接七咒计时与持久化数据组件。
 */
public class EnigmaticEntityComponents implements EntityComponentInitializer {
    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(
                EnigmaticCapabilities.PLAYTIME_COUNTER,
                PlayerPlaytimeCounter::new,
                RespawnCopyStrategy.ALWAYS_COPY
        );
        registry.registerForPlayers(
                EnigmaticCapabilities.PERSISTENT_DATA,
                player -> new PlayerPersistentData(),
                RespawnCopyStrategy.ALWAYS_COPY
        );
    }
}
