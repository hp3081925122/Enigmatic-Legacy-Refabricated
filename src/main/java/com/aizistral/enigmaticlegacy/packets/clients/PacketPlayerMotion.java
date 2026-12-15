package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：在客户端同步设置玩家瞬时动量。
 */
public class PacketPlayerMotion implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("player_motion");

    private final double x;
    private final double y;
    private final double z;

    public PacketPlayerMotion(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static void encode(PacketPlayerMotion msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
    }

    public static PacketPlayerMotion decode(FriendlyByteBuf buf) {
        return new PacketPlayerMotion(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(PacketPlayerMotion msg) {
        Player player = EnigmaticLegacy.PROXY.getClientPlayer();
        if (player != null) {
            player.setDeltaMovement(msg.x, msg.y, msg.z);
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
