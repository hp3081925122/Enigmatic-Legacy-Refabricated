package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * C2S：按下永恒智慧卷轴快捷键后触发存/取经验切换。
 */
public class PacketXPScrollKey implements CustomPacketPayload {
    public static final Type<PacketXPScrollKey> TYPE = new Type<>(EnigmaticLegacy.id("xp_scroll_key"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketXPScrollKey> STREAM_CODEC =
            CustomPacketPayload.codec(PacketXPScrollKey::encode, PacketXPScrollKey::decode);

    private final boolean pressed;

    public PacketXPScrollKey(boolean pressed) {
        this.pressed = pressed;
    }

    public static void encode(PacketXPScrollKey msg, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(msg.pressed);
    }

    public static PacketXPScrollKey decode(RegistryFriendlyByteBuf buf) {
        return new PacketXPScrollKey(buf.readBoolean());
    }

    public static void handle(PacketXPScrollKey msg, ServerPlayer playerServ) {
        if (SuperpositionHandler.hasCurio(playerServ, EnigmaticItems.XP_SCROLL)) {
            ItemStack scroll = SuperpositionHandler.getCurioStack(playerServ, EnigmaticItems.XP_SCROLL);
            if (scroll != null) {
                EnigmaticItems.XP_SCROLL.trigger(playerServ.level(), scroll, playerServ, InteractionHand.MAIN_HAND, false);
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
