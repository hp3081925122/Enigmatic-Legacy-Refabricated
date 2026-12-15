package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：令客户端玩家视角面向空间中的指定坐标点。
 */
public class PacketPlayerSetlook implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("player_setlook");

    private final double x;
    private final double y;
    private final double z;

    public PacketPlayerSetlook(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static void encode(PacketPlayerSetlook msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
    }

    public static PacketPlayerSetlook decode(FriendlyByteBuf buf) {
        return new PacketPlayerSetlook(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(PacketPlayerSetlook msg) {
        EnigmaticLegacy.PROXY.lookAtClient(msg.x, msg.y, msg.z);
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
