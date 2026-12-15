package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：在指定坐标点周围生成末地传送门粒子。
 */
public class PacketPortalParticles implements CustomPacketPayload {
    public static final Type<PacketPortalParticles> TYPE = new Type<>(EnigmaticLegacy.id("portal_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPortalParticles> STREAM_CODEC =
            CustomPacketPayload.codec(PacketPortalParticles::encode, PacketPortalParticles::decode);

    private final double x;
    private final double y;
    private final double z;
    private final int num;
    private final double rangeModifier;
    private final boolean check;

    public PacketPortalParticles(double x, double y, double z, int number, double rangeModifier, boolean checkSettings) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.num = number;
        this.rangeModifier = rangeModifier;
        this.check = checkSettings;
    }

    public static void encode(PacketPortalParticles msg, RegistryFriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeDouble(msg.rangeModifier);
        buf.writeBoolean(msg.check);
    }

    public static PacketPortalParticles decode(RegistryFriendlyByteBuf buf) {
        return new PacketPortalParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readDouble(), buf.readBoolean());
    }

    public static void handle(PacketPortalParticles msg) {
        EnigmaticLegacy.PROXY.spawnPortalParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.rangeModifier, msg.check);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
