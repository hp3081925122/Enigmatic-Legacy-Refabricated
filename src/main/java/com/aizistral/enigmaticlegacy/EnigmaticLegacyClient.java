package com.aizistral.enigmaticlegacy;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticClientEventHandler;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticKeybindHandler;
import com.aizistral.enigmaticlegacy.proxy.ClientProxy;
import net.fabricmc.api.ClientModInitializer;

/**
 * Enigmatic Legacy 1.21.1 Fabric 客户端入口：装配 ClientProxy、按键绑定、客户端事件与渲染管线。
 */
public class EnigmaticLegacyClient implements ClientModInitializer {
    public static EnigmaticKeybindHandler keybindHandler;

    @Override
    public void onInitializeClient() {
        EnigmaticLegacy.INTERNAL_LOGGER.info("Initializing Enigmatic Legacy Fabric client...");

        ClientProxy clientProxy = new ClientProxy();
        EnigmaticLegacy.PROXY = clientProxy;
        clientProxy.initClientSetup();

        keybindHandler = new EnigmaticKeybindHandler();
        keybindHandler.registerKeys();

        EnigmaticClientEventHandler.init(keybindHandler);

        EnigmaticLegacy.INTERNAL_LOGGER.info("Enigmatic Legacy Fabric client initialized successfully.");
    }
}
