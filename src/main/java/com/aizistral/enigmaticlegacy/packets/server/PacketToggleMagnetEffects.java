package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：切换磁铁指环吸附开关。
 */
public class PacketToggleMagnetEffects implements CustomPacketPayload {
    public static final Type<PacketToggleMagnetEffects> TYPE = new Type<>(EnigmaticLegacy.id("toggle_magnet_effects"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketToggleMagnetEffects> STREAM_CODEC =
            CustomPacketPayload.codec(PacketToggleMagnetEffects::encode, PacketToggleMagnetEffects::decode);

    public static void encode(PacketToggleMagnetEffects msg, RegistryFriendlyByteBuf buf) {
    }

    public static PacketToggleMagnetEffects decode(RegistryFriendlyByteBuf buf) {
        return new PacketToggleMagnetEffects();
    }

    public static void handle(PacketToggleMagnetEffects msg, ServerPlayer playerServ) {
        TransientPlayerData data = TransientPlayerData.get(playerServ);
        data.setDisabledMagnetRingEffects(!data.getDisabledMagnetRingEffects());
        data.syncToAllClients();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
