package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：终极凋灵之首烟雾粒子特效。
 */
public class PacketWitherParticles implements CustomPacketPayload {
    public static final Type<PacketWitherParticles> TYPE = new Type<>(EnigmaticLegacy.id("wither_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketWitherParticles> STREAM_CODEC =
            CustomPacketPayload.codec(PacketWitherParticles::encode, PacketWitherParticles::decode);

    private final double x;
    private final double y;
    private final double z;
    private final int num;
    private final boolean check;
    private final int mode;

    public PacketWitherParticles(double x, double y, double z, int number, boolean checkSettings) {
        this(x, y, z, number, checkSettings, 0);
    }

    public PacketWitherParticles(double x, double y, double z, int number, boolean checkSettings, int mode) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.num = number;
        this.check = checkSettings;
        this.mode = mode;
    }

    public static void encode(PacketWitherParticles msg, RegistryFriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
        buf.writeInt(msg.mode);
    }

    public static PacketWitherParticles decode(RegistryFriendlyByteBuf buf) {
        return new PacketWitherParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readBoolean(), buf.readInt());
    }

    public static void handle(PacketWitherParticles msg) {
        EnigmaticLegacy.PROXY.spawnWitherParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.check, msg.mode);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
