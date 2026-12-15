package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：爆发一团回城龙息粒子。
 */
public class PacketRecallParticles implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("recall_particles");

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

    public static void encode(PacketRecallParticles msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
    }

    public static PacketRecallParticles decode(FriendlyByteBuf buf) {
        return new PacketRecallParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readBoolean());
    }

    public static void handle(PacketRecallParticles msg) {
        EnigmaticLegacy.PROXY.spawnRecallParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.check);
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
