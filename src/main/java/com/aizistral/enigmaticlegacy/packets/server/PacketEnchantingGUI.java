package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：打开附魔台界面后解锁《致知之书》通用附魔章节。
 */
public class PacketEnchantingGUI implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("enchanting_gui");

    public static void encode(PacketEnchantingGUI msg, FriendlyByteBuf buf) {
    }

    public static PacketEnchantingGUI decode(FriendlyByteBuf buf) {
        return new PacketEnchantingGUI();
    }

    public static void handle(PacketEnchantingGUI msg, ServerPlayer playerServ) {
        SuperpositionHandler.grantAdvancement(playerServ, EnigmaticLegacy.id("book/enchantments/generic"));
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
