package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.items.AstralBreaker;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：星辰破坏镐破坏粒子特效数据包。
 */
public class PacketFlameParticles implements CustomPacketPayload {
    public static final Type<PacketFlameParticles> TYPE = new Type<>(EnigmaticLegacy.id("flame_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketFlameParticles> STREAM_CODEC =
            CustomPacketPayload.codec(PacketFlameParticles::encode, PacketFlameParticles::decode);

    private final double x;
    private final double y;
    private final double z;
    private final int num;
    private final boolean check;

    public PacketFlameParticles(double x, double y, double z, int number, boolean checkSettings) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.num = number;
        this.check = checkSettings;
    }

    public static void encode(PacketFlameParticles msg, RegistryFriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
    }

    public static PacketFlameParticles decode(RegistryFriendlyByteBuf buf) {
        return new PacketFlameParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt(), buf.readBoolean());
    }

    public static void handle(PacketFlameParticles msg) {
        if (AstralBreaker.flameParticlesToggle == null || AstralBreaker.flameParticlesToggle.getValue()) {
            EnigmaticLegacy.PROXY.spawnFlameParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.check);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
