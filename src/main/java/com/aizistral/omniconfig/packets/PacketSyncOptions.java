package com.aizistral.omniconfig.packets;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.HashMap;
import java.util.Map;

/**
 * 服务端向远程客户端同步 Omniconfig 可同步配置项的 1.21.1 Fabric 网络包。
 */
public record PacketSyncOptions(
        String fileName,
        String configVersion,
        Map<String, String> synchronizedParameters
) implements CustomPacketPayload {

    public static final Type<PacketSyncOptions> TYPE = new Type<>(EnigmaticLegacy.id("sync_omniconfig_options"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncOptions> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeUtf(msg.fileName, 512);
                buf.writeUtf(String.valueOf(msg.configVersion), 512);
                buf.writeVarInt(msg.synchronizedParameters.size());
                for (Map.Entry<String, String> entry : msg.synchronizedParameters.entrySet()) {
                    buf.writeUtf(entry.getKey(), 512);
                    buf.writeUtf(entry.getValue(), 32768);
                }
            },
            buf -> {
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
    );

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
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        EnigmaticNetwork.registerS2C(TYPE, STREAM_CODEC, PacketSyncOptions::handleClient);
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
