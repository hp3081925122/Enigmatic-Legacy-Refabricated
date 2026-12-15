package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：设置《致知之书》Patchouli 条目已读/未读状态。
 */
public class PacketSetEntryState implements CustomPacketPayload {
    public static final Type<PacketSetEntryState> TYPE = new Type<>(EnigmaticLegacy.id("set_entry_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetEntryState> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetEntryState::encode, PacketSetEntryState::decode);

    private final boolean isRead;
    private final String entryId;

    public PacketSetEntryState(boolean read, String id) {
        this.isRead = read;
        this.entryId = id;
    }

    public static void encode(PacketSetEntryState msg, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(msg.isRead);
        buf.writeUtf(msg.entryId);
    }

    public static PacketSetEntryState decode(RegistryFriendlyByteBuf buf) {
        return new PacketSetEntryState(buf.readBoolean(), buf.readUtf());
    }

    public static void handle(PacketSetEntryState msg) {
        EnigmaticLegacy.PROXY.markPatchouliEntry(ResourceLocation.parse(msg.entryId), msg.isRead);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
