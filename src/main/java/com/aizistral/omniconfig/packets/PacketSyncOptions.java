package com.aizistral.omniconfig.packets;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * 服务端向远程客户端同步 Omniconfig 可同步配置项的 1.20.1 Fabric 网络包。
 */
public record PacketSyncOptions(
        String fileName,
        String configVersion,
        Map<String, String> synchronizedParameters
) implements EnigmaticNetwork.EnigmaticPacket {

    public static final ResourceLocation ID = EnigmaticLegacy.id("sync_omniconfig_options");

    public PacketSyncOptions(OmniconfigWrapper wrapper) {
        this(
                wrapper.config.getConfigFile().getName(),
                String.valueOf(wrapper.config.getLoadedConfigVersion()),
                collectSynchronizedParameters(wrapper)
        );
    }

    private static Map<String, String> collectSynchronizedParameters(OmniconfigWrapper wrapper) {
        Map<String, String> params = new HashMap<>();
        for (Omniconfig.GenericParameter param : wrapper.retrieveInvocationList()) {
            if (param.isSynchronized()) {
                params.put(param.getId(), param.valueToString());
            }
        }
        return params;
    }

    @Override
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(this.fileName, 512);
        buf.writeUtf(String.valueOf(this.configVersion), 512);
        buf.writeVarInt(this.synchronizedParameters.size());
        for (Map.Entry<String, String> entry : this.synchronizedParameters.entrySet()) {
            buf.writeUtf(entry.getKey(), 512);
            buf.writeUtf(entry.getValue(), 32768);
        }
    }

    public static PacketSyncOptions decode(FriendlyByteBuf buf) {
        String fileName = buf.readUtf(512);
        String configVersion = buf.readUtf(512);
        int count = buf.readVarInt();
        Map<String, String> params = new HashMap<>(count);
        for (int i = 0; i < count; i++) {
            String id = buf.readUtf(512);
            String val = buf.readUtf(32768);
            params.put(id, val);
        }
        return new PacketSyncOptions(fileName, configVersion, params);
    }

    public static void register() {
        EnigmaticNetwork.registerS2C(ID, PacketSyncOptions::decode, PacketSyncOptions::handleClient);
    }

    private static void handleClient(PacketSyncOptions msg) {
        OmniconfigWrapper.onRemoteServer = true;
        OmniconfigWrapper wrapper = OmniconfigWrapper.wrapperRegistry.get(msg.fileName);
        if (wrapper != null) {
            EnigmaticLegacy.LOGGER.info("Synchronizing values of " + msg.fileName + " with ones dispatched by server...");
            for (Map.Entry<String, String> entry : msg.synchronizedParameters.entrySet()) {
                Omniconfig.GenericParameter parameter = wrapper.invokationMap.get(entry.getKey());
                if (parameter != null) {
                    String oldValue = parameter.valueToString();
                    parameter.parseFromString(entry.getValue());
                    EnigmaticLegacy.LOGGER.info("Value of '" + parameter.getId() + "' was set to '" + parameter.valueToString() + "'; old value: " + oldValue);
                } else {
                    EnigmaticLegacy.LOGGER.error("Value '" + entry.getKey() + "' does not exist in " + msg.fileName + "! Skipping.");
                }
            }
        } else {
            EnigmaticLegacy.LOGGER.fatal("Received synchronization packet for non-existent config file: " + msg.fileName);
        }
    }
}
