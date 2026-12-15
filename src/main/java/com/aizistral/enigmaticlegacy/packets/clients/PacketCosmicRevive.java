package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * S2C：触发宇宙重生动画（不朽之物 / 魔方）。
 */
public class PacketCosmicRevive implements CustomPacketPayload {
    public static final Type<PacketCosmicRevive> TYPE = new Type<>(EnigmaticLegacy.id("cosmic_revive"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketCosmicRevive> STREAM_CODEC =
            CustomPacketPayload.codec(PacketCosmicRevive::encode, PacketCosmicRevive::decode);

    private final int entityID;
    private final int reviveType;

    public PacketCosmicRevive(int entityID, int reviveType) {
        this.entityID = entityID;
        this.reviveType = reviveType;
    }

    public static void encode(PacketCosmicRevive msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.entityID);
        buf.writeInt(msg.reviveType);
    }

    public static PacketCosmicRevive decode(RegistryFriendlyByteBuf buf) {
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
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
