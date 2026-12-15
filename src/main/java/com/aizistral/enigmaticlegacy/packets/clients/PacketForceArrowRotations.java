package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：强制同步弹射物（箭矢）旋转角度与速度矢量。
 */
public class PacketForceArrowRotations implements CustomPacketPayload {
    public static final Type<PacketForceArrowRotations> TYPE = new Type<>(EnigmaticLegacy.id("force_arrow_rotations"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketForceArrowRotations> STREAM_CODEC =
            CustomPacketPayload.codec(PacketForceArrowRotations::encode, PacketForceArrowRotations::decode);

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

    public static void encode(PacketForceArrowRotations msg, RegistryFriendlyByteBuf buf) {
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

    public static PacketForceArrowRotations decode(RegistryFriendlyByteBuf buf) {
        return new PacketForceArrowRotations(buf.readInt(), buf.readFloat(), buf.readFloat(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(PacketForceArrowRotations msg) {
        EnigmaticLegacy.PROXY.forceArrowRotationsClient(msg.entityID, msg.rotationYaw, msg.rotationPitch,
                msg.motionX, msg.motionY, msg.motionZ, msg.posX, msg.posY, msg.posZ);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
