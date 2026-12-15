package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.capabilities.IPlaytimeCounter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/**
 * S2C：同步玩家佩戴/未佩戴七咒之戒的累计游玩时间。
 */
public class PacketSyncPlayTime implements CustomPacketPayload {
    public static final Type<PacketSyncPlayTime> TYPE = new Type<>(EnigmaticLegacy.id("sync_play_time"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncPlayTime> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSyncPlayTime::encode, PacketSyncPlayTime::decode);

    private final UUID playerID;
    private final long timeWithCurses;
    private final long timeWithoutCurses;

    public PacketSyncPlayTime(UUID playerID, long timeWithCurses, long timeWithoutCurses) {
        this.playerID = playerID;
        this.timeWithCurses = timeWithCurses;
        this.timeWithoutCurses = timeWithoutCurses;
    }

    public static void encode(PacketSyncPlayTime msg, RegistryFriendlyByteBuf buf) {
        buf.writeUUID(msg.playerID);
        buf.writeLong(msg.timeWithCurses);
        buf.writeLong(msg.timeWithoutCurses);
    }

    public static PacketSyncPlayTime decode(RegistryFriendlyByteBuf buf) {
        return new PacketSyncPlayTime(buf.readUUID(), buf.readLong(), buf.readLong());
    }

    public static void handle(PacketSyncPlayTime msg) {
        Player clientPlayer = EnigmaticLegacy.PROXY.getClientPlayer();
        if (clientPlayer == null) {
            return;
        }
        clientPlayer.level().players().stream()
                .filter(player -> player.getUUID().equals(msg.playerID))
                .findAny()
                .ifPresent(player -> {
                    var counter = IPlaytimeCounter.get(player);
                    counter.setTimeWithCurses(msg.timeWithCurses);
                    counter.setTimeWithoutCurses(msg.timeWithoutCurses);
                });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
