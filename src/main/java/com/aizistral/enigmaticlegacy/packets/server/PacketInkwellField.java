package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.gui.containers.LoreInscriberContainer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：同步建筑师墨水瓶界面的输入框内容以更新成品预览。
 */
public class PacketInkwellField implements CustomPacketPayload {
    public static final Type<PacketInkwellField> TYPE = new Type<>(EnigmaticLegacy.id("inkwell_field"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketInkwellField> STREAM_CODEC =
            CustomPacketPayload.codec(PacketInkwellField::encode, PacketInkwellField::decode);

    private final String field;

    public PacketInkwellField(String field) {
        this.field = field;
    }

    public static void encode(PacketInkwellField msg, RegistryFriendlyByteBuf buf) {
        buf.writeUtf(msg.field);
    }

    public static PacketInkwellField decode(RegistryFriendlyByteBuf buf) {
        return new PacketInkwellField(buf.readUtf(128));
    }

    public static void handle(PacketInkwellField msg, ServerPlayer playerServ) {
        if (playerServ.containerMenu instanceof LoreInscriberContainer container) {
            container.updateItemName(msg.field);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
