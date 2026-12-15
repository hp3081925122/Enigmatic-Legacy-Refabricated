package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.capabilities.IPlaytimeCounter;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/**
 * S2C：同步玩家佩戴/未佩戴七咒之戒的累计游玩时间。
 */
public class PacketSyncPlayTime implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("sync_play_time");

    private final UUID playerID;
    private final long timeWithCurses;
    private final long timeWithoutCurses;

    public PacketSyncPlayTime(UUID playerID, long timeWithCurses, long timeWithoutCurses) {
        this.playerID = playerID;
        this.timeWithCurses = timeWithCurses;
        this.timeWithoutCurses = timeWithoutCurses;
    }

    public static void encode(PacketSyncPlayTime msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.playerID);
        buf.writeLong(msg.timeWithCurses);
        buf.writeLong(msg.timeWithoutCurses);
    }

    public static PacketSyncPlayTime decode(FriendlyByteBuf buf) {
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
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
