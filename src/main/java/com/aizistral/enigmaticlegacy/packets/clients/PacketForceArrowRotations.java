package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：强制同步弹射物（箭矢）旋转角度与速度矢量。
 */
public class PacketForceArrowRotations implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("force_arrow_rotations");

    private final int entityID;
    private final double motionX, motionY, motionZ, posX, posY, posZ;
    private final float rotationYaw;
    private final float rotationPitch;

    public PacketForceArrowRotations(int entityID, float rotationYaw, float rotationPitch, double vecX, double vecY, double vecZ, double posX, double posY, double posZ) {
        this.entityID = entityID;
        this.rotationYaw = rotationYaw;
        this.rotationPitch = rotationPitch;
        this.motionX = vecX;
        this.motionY = vecY;
        this.motionZ = vecZ;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
    }

    public static void encode(PacketForceArrowRotations msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityID);
        buf.writeFloat(msg.rotationYaw);
        buf.writeFloat(msg.rotationPitch);
        buf.writeDouble(msg.motionX);
        buf.writeDouble(msg.motionY);
        buf.writeDouble(msg.motionZ);
        buf.writeDouble(msg.posX);
        buf.writeDouble(msg.posY);
        buf.writeDouble(msg.posZ);
    }

    public static PacketForceArrowRotations decode(FriendlyByteBuf buf) {
        return new PacketForceArrowRotations(buf.readInt(), buf.readFloat(), buf.readFloat(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(PacketForceArrowRotations msg) {
        EnigmaticLegacy.PROXY.forceArrowRotationsClient(msg.entityID, msg.rotationYaw, msg.rotationPitch,
                msg.motionX, msg.motionY, msg.motionZ, msg.posX, msg.posY, msg.posZ);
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
