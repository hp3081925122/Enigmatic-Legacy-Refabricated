package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：播放永恒掉落物拾取动画与音效。
 */
public class PacketHandleItemPickup implements CustomPacketPayload {
    public static final Type<PacketHandleItemPickup> TYPE = new Type<>(EnigmaticLegacy.id("handle_item_pickup"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketHandleItemPickup> STREAM_CODEC =
            CustomPacketPayload.codec(PacketHandleItemPickup::encode, PacketHandleItemPickup::decode);

    private final int item_id;
    private final int pickuper_id;

    public PacketHandleItemPickup(int itemID, int pickuperID) {
        this.item_id = itemID;
        this.pickuper_id = pickuperID;
    }

    public static void encode(PacketHandleItemPickup msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.item_id);
        buf.writeInt(msg.pickuper_id);
    }

    public static PacketHandleItemPickup decode(RegistryFriendlyByteBuf buf) {
        return new PacketHandleItemPickup(buf.readInt(), buf.readInt());
    }

    public static void handle(PacketHandleItemPickup msg) {
        EnigmaticLegacy.PROXY.handleItemPickup(msg.pickuper_id, msg.item_id);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
