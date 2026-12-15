package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：在客户端同步设置玩家瞬时动量。
 */
public class PacketPlayerMotion implements CustomPacketPayload {
    public static final Type<PacketPlayerMotion> TYPE = new Type<>(EnigmaticLegacy.id("player_motion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPlayerMotion> STREAM_CODEC =
            CustomPacketPayload.codec(PacketPlayerMotion::encode, PacketPlayerMotion::decode);

    private final double x;
    private final double y;
    private final double z;

    public PacketPlayerMotion(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static void encode(PacketPlayerMotion msg, RegistryFriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
    }

    public static PacketPlayerMotion decode(RegistryFriendlyByteBuf buf) {
        return new PacketPlayerMotion(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(PacketPlayerMotion msg) {
        Player player = EnigmaticLegacy.PROXY.getClientPlayer();
        if (player != null) {
            player.setDeltaMovement(msg.x, msg.y, msg.z);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
