package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：在指定坐标点周围生成末地传送门粒子。
 */
public class PacketPortalParticles implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("portal_particles");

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

    public static void encode(PacketPortalParticles msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeDouble(msg.rangeModifier);
        buf.writeBoolean(msg.check);
    }

    public static PacketPortalParticles decode(FriendlyByteBuf buf) {
        return new PacketPortalParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readDouble(), buf.readBoolean());
    }

    public static void handle(PacketPortalParticles msg) {
        EnigmaticLegacy.PROXY.spawnPortalParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.rangeModifier, msg.check);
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
