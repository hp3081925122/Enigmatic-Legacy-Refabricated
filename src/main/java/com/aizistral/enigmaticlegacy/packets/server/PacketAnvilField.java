package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：铁砧输入栏内容同步数据包（保留上游协议兼容）。
 */
public class PacketAnvilField implements CustomPacketPayload {
    public static final Type<PacketAnvilField> TYPE = new Type<>(EnigmaticLegacy.id("anvil_field"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketAnvilField> STREAM_CODEC =
            CustomPacketPayload.codec(PacketAnvilField::encode, PacketAnvilField::decode);

    private final String field;

    public PacketAnvilField(String field) {
        this.field = field;
    }

    public static void encode(PacketAnvilField msg, RegistryFriendlyByteBuf buf) {
        buf.writeUtf(msg.field);
    }

    public static PacketAnvilField decode(RegistryFriendlyByteBuf buf) {
        return new PacketAnvilField(buf.readUtf(128));
    }

    public static void handle(PacketAnvilField msg, ServerPlayer player) {
        // 与上游 1.20.X 一致暂未启用服务端缓存写入
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
