package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：强制应用《致知之书》建议 GUI 缩放等级。
 */
public class PacketPatchouliForce implements CustomPacketPayload {
    public static final Type<PacketPatchouliForce> TYPE = new Type<>(EnigmaticLegacy.id("patchouli_force"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPatchouliForce> STREAM_CODEC =
            CustomPacketPayload.codec(PacketPatchouliForce::encode, PacketPatchouliForce::decode);

    public static void encode(PacketPatchouliForce msg, RegistryFriendlyByteBuf buf) {
    }

    public static PacketPatchouliForce decode(RegistryFriendlyByteBuf buf) {
        return new PacketPatchouliForce();
    }

    public static void handle(PacketPatchouliForce msg) {
        EnigmaticLegacy.PROXY.forcePatchouliBookScale();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
