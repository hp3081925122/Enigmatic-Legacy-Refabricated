package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：灵魂永久耗竭后显示永久死亡界面。
 */
public class PacketPermadeath implements CustomPacketPayload {
    public static final Type<PacketPermadeath> TYPE = new Type<>(EnigmaticLegacy.id("permadeath"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPermadeath> STREAM_CODEC =
            CustomPacketPayload.codec(PacketPermadeath::encode, PacketPermadeath::decode);

    public static void encode(PacketPermadeath msg, RegistryFriendlyByteBuf buf) {
    }

    public static PacketPermadeath decode(RegistryFriendlyByteBuf buf) {
        return new PacketPermadeath();
    }

    public static void handle(PacketPermadeath msg) {
        EnigmaticLegacy.PROXY.displayPermadeathScreen();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
