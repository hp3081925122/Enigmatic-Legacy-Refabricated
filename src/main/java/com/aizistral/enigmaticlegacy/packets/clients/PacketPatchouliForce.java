package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：强制应用《致知之书》建议 GUI 缩放等级。
 */
public class PacketPatchouliForce implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("patchouli_force");

    public static void encode(PacketPatchouliForce msg, FriendlyByteBuf buf) {
    }

    public static PacketPatchouliForce decode(FriendlyByteBuf buf) {
        return new PacketPatchouliForce();
    }

    public static void handle(PacketPatchouliForce msg) {
        EnigmaticLegacy.PROXY.forcePatchouliBookScale();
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
