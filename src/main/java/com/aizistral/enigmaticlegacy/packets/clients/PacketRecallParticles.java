package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：爆发一团回城龙息粒子。
 */
public class PacketRecallParticles implements CustomPacketPayload {
    public static final Type<PacketRecallParticles> TYPE = new Type<>(EnigmaticLegacy.id("recall_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketRecallParticles> STREAM_CODEC =
            CustomPacketPayload.codec(PacketRecallParticles::encode, PacketRecallParticles::decode);

    private final double x;
    private final double y;
    private final double z;
    private final int num;
    private final boolean check;

    public PacketRecallParticles(double x, double y, double z, int number, boolean checkSettings) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.num = number;
        this.check = checkSettings;
    }

    public static void encode(PacketRecallParticles msg, RegistryFriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
    }

    public static PacketRecallParticles decode(RegistryFriendlyByteBuf buf) {
        return new PacketRecallParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readBoolean());
    }

    public static void handle(PacketRecallParticles msg) {
        EnigmaticLegacy.PROXY.spawnRecallParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.check);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
