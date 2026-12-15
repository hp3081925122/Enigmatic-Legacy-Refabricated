package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：铁砧输入栏内容同步数据包（保留上游协议兼容）。
 */
public class PacketAnvilField implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("anvil_field");

    private final String field;

    public PacketAnvilField(String field) {
        this.field = field;
    }

    public static void encode(PacketAnvilField msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.field);
    }

    public static PacketAnvilField decode(FriendlyByteBuf buf) {
        return new PacketAnvilField(buf.readUtf(128));
    }

    public static void handle(PacketAnvilField msg, ServerPlayer player) {
        // 与上游 1.20.X 一致暂未启用服务端缓存写入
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
