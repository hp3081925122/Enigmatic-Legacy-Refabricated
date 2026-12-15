package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：打开附魔台界面后解锁《致知之书》通用附魔章节。
 */
public class PacketEnchantingGUI implements CustomPacketPayload {
    public static final Type<PacketEnchantingGUI> TYPE = new Type<>(EnigmaticLegacy.id("enchanting_gui"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketEnchantingGUI> STREAM_CODEC =
            CustomPacketPayload.codec(PacketEnchantingGUI::encode, PacketEnchantingGUI::decode);

    public static void encode(PacketEnchantingGUI msg, RegistryFriendlyByteBuf buf) {
    }

    public static PacketEnchantingGUI decode(RegistryFriendlyByteBuf buf) {
        return new PacketEnchantingGUI();
    }

    public static void handle(PacketEnchantingGUI msg, ServerPlayer playerServ) {
        SuperpositionHandler.grantAdvancement(playerServ, EnigmaticLegacy.id("book/enchantments/generic"));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
