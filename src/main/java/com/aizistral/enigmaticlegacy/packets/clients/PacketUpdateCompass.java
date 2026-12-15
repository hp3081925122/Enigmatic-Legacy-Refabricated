package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：同步亡灵寻路指南针指向的最近魂晶坐标。
 */
public class PacketUpdateCompass implements CustomPacketPayload {
    public static final Type<PacketUpdateCompass> TYPE = new Type<>(EnigmaticLegacy.id("update_compass"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketUpdateCompass> STREAM_CODEC =
            CustomPacketPayload.codec(PacketUpdateCompass::encode, PacketUpdateCompass::decode);

    private final int x, y, z;
    private final boolean noValid;

    public PacketUpdateCompass(int x, int y, int z, boolean noValid) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.noValid = noValid;
    }

    public static void encode(PacketUpdateCompass msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.x);
        buf.writeInt(msg.y);
        buf.writeInt(msg.z);
        buf.writeBoolean(msg.noValid);
    }

    public static PacketUpdateCompass decode(RegistryFriendlyByteBuf buf) {
        return new PacketUpdateCompass(buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean());
    }

    public static void handle(PacketUpdateCompass msg) {
        if (EnigmaticItems.SOUL_COMPASS != null) {
            EnigmaticItems.SOUL_COMPASS.setNearestCrystal(msg.noValid ? null : new BlockPos(msg.x, msg.y, msg.z));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
