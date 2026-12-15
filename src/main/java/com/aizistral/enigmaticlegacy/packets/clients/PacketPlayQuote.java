package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.Quote;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：播放建筑师旁白语音与字幕。
 */
public class PacketPlayQuote implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("play_quote");

    private final Quote quote;
    private final int delay;

    public PacketPlayQuote(Quote quote, int delay) {
        this.quote = quote;
        this.delay = delay;
    }

    public static void encode(PacketPlayQuote msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.quote.getID());
        buf.writeInt(msg.delay);
    }

    public static PacketPlayQuote decode(FriendlyByteBuf buf) {
        return new PacketPlayQuote(Quote.getByID(buf.readInt()), buf.readInt());
    }

    public static void handle(PacketPlayQuote msg) {
        if (msg.quote != null) {
            msg.quote.play(msg.delay);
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
