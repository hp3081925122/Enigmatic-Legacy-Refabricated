package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：显示版本更新提示信息。
 */
public class PacketUpdateNotification implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("update_notification");

    public static void encode(PacketUpdateNotification msg, FriendlyByteBuf buf) {
    }

    public static PacketUpdateNotification decode(FriendlyByteBuf buf) {
        return new PacketUpdateNotification();
    }

    public static void handle(PacketUpdateNotification msg) {
        EnigmaticLegacy.PROXY.showUpdateNotification(EnigmaticLegacy.PROXY.getClientPlayer());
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
