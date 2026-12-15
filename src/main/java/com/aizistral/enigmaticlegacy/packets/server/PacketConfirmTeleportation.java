package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.EyeOfNebula;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：确认执行星云之眼随机传送。
 */
public class PacketConfirmTeleportation implements CustomPacketPayload {
    public static final Type<PacketConfirmTeleportation> TYPE = new Type<>(EnigmaticLegacy.id("confirm_teleportation"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketConfirmTeleportation> STREAM_CODEC =
            CustomPacketPayload.codec(PacketConfirmTeleportation::encode, PacketConfirmTeleportation::decode);

    private final boolean pressed;

    public PacketConfirmTeleportation(boolean pressed) {
        this.pressed = pressed;
    }

    public static void encode(PacketConfirmTeleportation msg, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(msg.pressed);
    }

    public static PacketConfirmTeleportation decode(RegistryFriendlyByteBuf buf) {
        return new PacketConfirmTeleportation(buf.readBoolean());
    }

    public static void handle(PacketConfirmTeleportation msg, ServerPlayer playerServ) {
        for (int counter = 0; counter <= 32; counter++) {
            if (SuperpositionHandler.validTeleportRandomly(playerServ, playerServ.level(), (int) EyeOfNebula.dodgeRange.getValue())) {
                break;
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
