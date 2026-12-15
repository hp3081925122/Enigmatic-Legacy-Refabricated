package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：显示版本更新提示信息。
 */
public class PacketUpdateNotification implements CustomPacketPayload {
    public static final Type<PacketUpdateNotification> TYPE = new Type<>(EnigmaticLegacy.id("update_notification"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketUpdateNotification> STREAM_CODEC =
            CustomPacketPayload.codec(PacketUpdateNotification::encode, PacketUpdateNotification::decode);

    public static void encode(PacketUpdateNotification msg, RegistryFriendlyByteBuf buf) {
    }

    public static PacketUpdateNotification decode(RegistryFriendlyByteBuf buf) {
        return new PacketUpdateNotification();
    }

    public static void handle(PacketUpdateNotification msg) {
        EnigmaticLegacy.PROXY.showUpdateNotification(EnigmaticLegacy.PROXY.getClientPlayer());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
