package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：同步玩家瞬态能力状态数据（鞘翅推进、咒戒计数、磁铁开关等）。
 */
public class PacketSyncTransientData implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("sync_transient_data");

    private final TransientPlayerData playerData;

    public PacketSyncTransientData(TransientPlayerData data) {
        this.playerData = data;
    }

    public static void encode(PacketSyncTransientData msg, FriendlyByteBuf buf) {
        TransientPlayerData.encode(msg.playerData, buf);
    }

    public static PacketSyncTransientData decode(FriendlyByteBuf buf) {
        return new PacketSyncTransientData(TransientPlayerData.decode(buf));
    }

    public static void handle(PacketSyncTransientData msg) {
        if (msg.playerData != null && msg.playerData.getPlayer() != null && msg.playerData.getPlayer().level().isClientSide) {
            TransientPlayerData.set(msg.playerData.getPlayer(), msg.playerData);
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
