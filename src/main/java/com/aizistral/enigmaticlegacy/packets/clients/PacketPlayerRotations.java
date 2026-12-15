package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：同步设置客户端玩家视角旋转。
 */
public class PacketPlayerRotations implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("player_rotations");

    private final float rotationYaw;
    private final float rotationPitch;
    private final float rotationYawHead;

    public PacketPlayerRotations(float rotationYaw, float rotationPitch, float rotationYawHead) {
        this.rotationYaw = rotationYaw;
        this.rotationPitch = rotationPitch;
        this.rotationYawHead = rotationYawHead;
    }

    public static void encode(PacketPlayerRotations msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.rotationYaw);
        buf.writeFloat(msg.rotationPitch);
        buf.writeFloat(msg.rotationYawHead);
    }

    public static PacketPlayerRotations decode(FriendlyByteBuf buf) {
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
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
