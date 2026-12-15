package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.gui.containers.LoreInscriberContainer;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：同步建筑师墨水瓶界面的输入框内容以更新成品预览。
 */
public class PacketInkwellField implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("inkwell_field");

    private final String field;

    public PacketInkwellField(String field) {
        this.field = field;
    }

    public static void encode(PacketInkwellField msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.field);
    }

    public static PacketInkwellField decode(FriendlyByteBuf buf) {
        return new PacketInkwellField(buf.readUtf(128));
    }

    public static void handle(PacketInkwellField msg, ServerPlayer playerServ) {
        if (playerServ.containerMenu instanceof LoreInscriberContainer container) {
            container.updateItemName(msg.field);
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
