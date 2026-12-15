package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：同步设置客户端玩家视角旋转。
 */
public class PacketPlayerRotations implements CustomPacketPayload {
    public static final Type<PacketPlayerRotations> TYPE = new Type<>(EnigmaticLegacy.id("player_rotations"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPlayerRotations> STREAM_CODEC =
            CustomPacketPayload.codec(PacketPlayerRotations::encode, PacketPlayerRotations::decode);

    private final float rotationYaw;
    private final float rotationPitch;
    private final float rotationYawHead;

    public PacketPlayerRotations(float rotationYaw, float rotationPitch, float rotationYawHead) {
        this.rotationYaw = rotationYaw;
        this.rotationPitch = rotationPitch;
        this.rotationYawHead = rotationYawHead;
    }

    public static void encode(PacketPlayerRotations msg, RegistryFriendlyByteBuf buf) {
        buf.writeFloat(msg.rotationYaw);
        buf.writeFloat(msg.rotationPitch);
        buf.writeFloat(msg.rotationYawHead);
    }

    public static PacketPlayerRotations decode(RegistryFriendlyByteBuf buf) {
        return new PacketPlayerRotations(buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    public static void handle(PacketPlayerRotations msg) {
        Player player = EnigmaticLegacy.PROXY.getClientPlayer();
        if (player != null) {
            player.turn(msg.rotationYaw, msg.rotationPitch);
            player.yHeadRot = msg.rotationYawHead;
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
