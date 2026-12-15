package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.Quote;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：播放建筑师旁白语音与字幕。
 */
public class PacketPlayQuote implements CustomPacketPayload {
    public static final Type<PacketPlayQuote> TYPE = new Type<>(EnigmaticLegacy.id("play_quote"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPlayQuote> STREAM_CODEC =
            CustomPacketPayload.codec(PacketPlayQuote::encode, PacketPlayQuote::decode);

    private final Quote quote;
    private final int delay;

    public PacketPlayQuote(Quote quote, int delay) {
        this.quote = quote;
        this.delay = delay;
    }

    public static void encode(PacketPlayQuote msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.quote.getID());
        buf.writeInt(msg.delay);
    }

    public static PacketPlayQuote decode(RegistryFriendlyByteBuf buf) {
        return new PacketPlayQuote(Quote.getByID(buf.readInt()), buf.readInt());
    }

    public static void handle(PacketPlayQuote msg) {
        if (msg.quote != null) {
            msg.quote.play(msg.delay);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
