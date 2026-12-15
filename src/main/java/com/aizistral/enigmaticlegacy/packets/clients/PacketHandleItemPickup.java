package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：播放永恒掉落物拾取动画与音效。
 */
public class PacketHandleItemPickup implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("handle_item_pickup");

    private final int item_id;
    private final int pickuper_id;

    public PacketHandleItemPickup(int itemID, int pickuperID) {
        this.item_id = itemID;
        this.pickuper_id = pickuperID;
    }

    public static void encode(PacketHandleItemPickup msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.item_id);
        buf.writeInt(msg.pickuper_id);
    }

    public static PacketHandleItemPickup decode(FriendlyByteBuf buf) {
        return new PacketHandleItemPickup(buf.readInt(), buf.readInt());
    }

    public static void handle(PacketHandleItemPickup msg) {
        EnigmaticLegacy.PROXY.handleItemPickup(msg.pickuper_id, msg.item_id);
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
