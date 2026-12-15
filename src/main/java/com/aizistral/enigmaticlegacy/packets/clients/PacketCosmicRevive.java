package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：触发宇宙重生动画（不朽之物 / 魔方）。
 */
public class PacketCosmicRevive implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("cosmic_revive");

    private final int entityID;
    private final int reviveType;

    public PacketCosmicRevive(int entityID, int reviveType) {
        this.entityID = entityID;
        this.reviveType = reviveType;
    }

    public static void encode(PacketCosmicRevive msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityID);
        buf.writeInt(msg.reviveType);
    }

    public static PacketCosmicRevive decode(FriendlyByteBuf buf) {
        return new PacketCosmicRevive(buf.readInt(), buf.readInt());
    }

    public static void handle(PacketCosmicRevive msg) {
        if (msg.reviveType == 0) {
            EnigmaticLegacy.PROXY.displayReviveAnimation(msg.entityID, msg.reviveType);
        } else {
            Player player = EnigmaticLegacy.PROXY.getClientPlayer();
            if (player == null) {
                return;
            }
            Entity entity = player.level().getEntity(msg.entityID);
            if (entity == player) {
                EnigmaticEventHandler.scheduledCubeRevive = 5;
            } else {
                EnigmaticLegacy.PROXY.displayReviveAnimation(msg.entityID, msg.reviveType);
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
