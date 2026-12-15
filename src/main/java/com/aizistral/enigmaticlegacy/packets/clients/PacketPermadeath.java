package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：灵魂永久耗竭后显示永久死亡界面。
 */
public class PacketPermadeath implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("permadeath");

    public static void encode(PacketPermadeath msg, FriendlyByteBuf buf) {
    }

    public static PacketPermadeath decode(FriendlyByteBuf buf) {
        return new PacketPermadeath();
    }

    public static void handle(PacketPermadeath msg) {
        EnigmaticLegacy.PROXY.displayPermadeathScreen();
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
