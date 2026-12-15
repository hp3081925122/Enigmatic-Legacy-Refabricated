package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：显示 Trinkets 饰品槽位解锁弹窗通知。
 */
public class PacketSlotUnlocked implements CustomPacketPayload {
    public static final Type<PacketSlotUnlocked> TYPE = new Type<>(EnigmaticLegacy.id("slot_unlocked"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSlotUnlocked> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSlotUnlocked::encode, PacketSlotUnlocked::decode);

    private final String slotType;

    public PacketSlotUnlocked(String type) {
        this.slotType = type;
    }

    public static void encode(PacketSlotUnlocked msg, RegistryFriendlyByteBuf buf) {
        buf.writeUtf(msg.slotType);
    }

    public static PacketSlotUnlocked decode(RegistryFriendlyByteBuf buf) {
        return new PacketSlotUnlocked(buf.readUtf());
    }

    public static void handle(PacketSlotUnlocked msg) {
        EnigmaticLegacy.PROXY.pushSlotUnlockedToast(msg.slotType);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
