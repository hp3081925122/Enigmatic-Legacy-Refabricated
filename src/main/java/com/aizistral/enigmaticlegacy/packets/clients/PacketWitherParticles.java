package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：终极凋灵之首烟雾粒子特效。
 */
public class PacketWitherParticles implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("wither_particles");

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

    public static void encode(PacketWitherParticles msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
        buf.writeInt(msg.mode);
    }

    public static PacketWitherParticles decode(FriendlyByteBuf buf) {
        return new PacketWitherParticles(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readBoolean(), buf.readInt());
    }

    public static void handle(PacketWitherParticles msg) {
        EnigmaticLegacy.PROXY.spawnWitherParticlesClient(msg.x, msg.y, msg.z, msg.num, msg.check, msg.mode);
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
