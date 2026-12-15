package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：显示 Trinkets 饰品槽位解锁弹窗通知。
 */
public class PacketSlotUnlocked implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("slot_unlocked");

    private final String slotType;

    public PacketSlotUnlocked(String type) {
        this.slotType = type;
    }

    public static void encode(PacketSlotUnlocked msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.slotType);
    }

    public static PacketSlotUnlocked decode(FriendlyByteBuf buf) {
        return new PacketSlotUnlocked(buf.readUtf());
    }

    public static void handle(PacketSlotUnlocked msg) {
        EnigmaticLegacy.PROXY.pushSlotUnlockedToast(msg.slotType);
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
