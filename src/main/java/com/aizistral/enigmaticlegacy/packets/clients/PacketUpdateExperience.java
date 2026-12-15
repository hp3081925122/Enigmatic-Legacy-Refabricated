package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.helpers.ExperienceHelper;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：同步玩家精确经验值。
 */
public class PacketUpdateExperience implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("update_experience");

    private final int experience;

    public PacketUpdateExperience(int xp) {
        this.experience = xp;
    }

    public static void encode(PacketUpdateExperience msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.experience);
    }

    public static PacketUpdateExperience decode(FriendlyByteBuf buf) {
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
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
