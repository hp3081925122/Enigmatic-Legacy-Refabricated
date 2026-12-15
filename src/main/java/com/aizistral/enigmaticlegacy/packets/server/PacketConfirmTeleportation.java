package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.EyeOfNebula;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * C2S：确认执行星云之眼随机传送。
 */
public class PacketConfirmTeleportation implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("confirm_teleportation");

    private final boolean pressed;

    public PacketConfirmTeleportation(boolean pressed) {
        this.pressed = pressed;
    }

    public static void encode(PacketConfirmTeleportation msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.pressed);
    }

    public static PacketConfirmTeleportation decode(FriendlyByteBuf buf) {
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
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
