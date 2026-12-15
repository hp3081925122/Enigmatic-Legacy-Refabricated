package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：同步玩家瞬态能力状态数据（鞘翅推进、咒戒计数、磁铁开关等）。
 */
public class PacketSyncTransientData implements CustomPacketPayload {
    public static final Type<PacketSyncTransientData> TYPE = new Type<>(EnigmaticLegacy.id("sync_transient_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncTransientData> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSyncTransientData::encode, PacketSyncTransientData::decode);

    private final TransientPlayerData playerData;

    public PacketSyncTransientData(TransientPlayerData data) {
        this.playerData = data;
    }

    public static void encode(PacketSyncTransientData msg, RegistryFriendlyByteBuf buf) {
        TransientPlayerData.encode(msg.playerData, buf);
    }

    public static PacketSyncTransientData decode(RegistryFriendlyByteBuf buf) {
        return new PacketSyncTransientData(TransientPlayerData.decode(buf));
    }

    public static void handle(PacketSyncTransientData msg) {
        if (msg.playerData != null && msg.playerData.getPlayer() != null && msg.playerData.getPlayer().level().isClientSide()) {
            TransientPlayerData.set(msg.playerData.getPlayer(), msg.playerData);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
