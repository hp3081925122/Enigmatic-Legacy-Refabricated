package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：设置《致知之书》Patchouli 条目已读/未读状态。
 */
public class PacketSetEntryState implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("set_entry_state");

    private final boolean isRead;
    private final String entryId;

    public PacketSetEntryState(boolean read, String id) {
        this.isRead = read;
        this.entryId = id;
    }

    public static void encode(PacketSetEntryState msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.isRead);
        buf.writeUtf(msg.entryId);
    }

    public static PacketSetEntryState decode(FriendlyByteBuf buf) {
        return new PacketSetEntryState(buf.readBoolean(), buf.readUtf());
    }

    public static void handle(PacketSetEntryState msg) {
        EnigmaticLegacy.PROXY.markPatchouliEntry(new ResourceLocation(msg.entryId), msg.isRead);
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
