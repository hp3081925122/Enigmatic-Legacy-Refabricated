package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * C2S：按下永恒智慧卷轴快捷键后触发存/取经验切换。
 */
public class PacketXPScrollKey implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("xp_scroll_key");

    private final boolean pressed;

    public PacketXPScrollKey(boolean pressed) {
        this.pressed = pressed;
    }

    public static void encode(PacketXPScrollKey msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.pressed);
    }

    public static PacketXPScrollKey decode(FriendlyByteBuf buf) {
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
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
