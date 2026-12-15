package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：令客户端玩家视角面向空间中的指定坐标点。
 */
public class PacketPlayerSetlook implements CustomPacketPayload {
    public static final Type<PacketPlayerSetlook> TYPE = new Type<>(EnigmaticLegacy.id("player_setlook"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPlayerSetlook> STREAM_CODEC =
            CustomPacketPayload.codec(PacketPlayerSetlook::encode, PacketPlayerSetlook::decode);

    private final double x;
    private final double y;
    private final double z;

    public PacketPlayerSetlook(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static void encode(PacketPlayerSetlook msg, RegistryFriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
    }

    public static PacketPlayerSetlook decode(RegistryFriendlyByteBuf buf) {
        return new PacketPlayerSetlook(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(PacketPlayerSetlook msg) {
        EnigmaticLegacy.PROXY.lookAtClient(msg.x, msg.y, msg.z);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
