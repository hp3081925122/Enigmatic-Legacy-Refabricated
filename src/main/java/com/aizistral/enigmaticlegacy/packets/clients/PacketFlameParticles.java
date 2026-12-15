package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.items.AstralBreaker;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：星辰破坏镐破坏粒子特效数据包。
 */
public class PacketFlameParticles implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("flame_particles");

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

    public static void encode(PacketFlameParticles msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
    }

    public static PacketFlameParticles decode(FriendlyByteBuf buf) {
        return new PacketFlameParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt(), buf.readBoolean());
    }

    public static void handle(PacketFlameParticles msg) {
        if (AstralBreaker.flameParticlesToggle == null || AstralBreaker.flameParticlesToggle.getValue()) {
            EnigmaticLegacy.PROXY.spawnFlameParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.check);
        }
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
