package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.helpers.ExperienceHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：同步玩家精确经验值。
 */
public class PacketUpdateExperience implements CustomPacketPayload {
    public static final Type<PacketUpdateExperience> TYPE = new Type<>(EnigmaticLegacy.id("update_experience"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketUpdateExperience> STREAM_CODEC =
            CustomPacketPayload.codec(PacketUpdateExperience::encode, PacketUpdateExperience::decode);

    private final int experience;

    public PacketUpdateExperience(int xp) {
        this.experience = xp;
    }

    public static void encode(PacketUpdateExperience msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.experience);
    }

    public static PacketUpdateExperience decode(RegistryFriendlyByteBuf buf) {
        return new PacketUpdateExperience(buf.readInt());
    }

    public static void handle(PacketUpdateExperience msg) {
        Player player = EnigmaticLegacy.PROXY.getClientPlayer();
        if (player != null) {
            int diff = msg.experience - ExperienceHelper.getPlayerXP(player);
            ExperienceHelper.addPlayerXP(player, diff);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
