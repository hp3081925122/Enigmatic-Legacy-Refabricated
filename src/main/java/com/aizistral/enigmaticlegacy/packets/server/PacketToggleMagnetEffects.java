package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：切换磁铁指环吸附开关。
 */
public class PacketToggleMagnetEffects implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("toggle_magnet_effects");

    public static void encode(PacketToggleMagnetEffects msg, FriendlyByteBuf buf) {
    }

    public static PacketToggleMagnetEffects decode(FriendlyByteBuf buf) {
        return new PacketToggleMagnetEffects();
    }

    public static void handle(PacketToggleMagnetEffects msg, ServerPlayer playerServ) {
        TransientPlayerData data = TransientPlayerData.get(playerServ);
        data.setDisabledMagnetRingEffects(!data.getDisabledMagnetRingEffects());
        data.syncToAllClients();
    }

    @Override
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
