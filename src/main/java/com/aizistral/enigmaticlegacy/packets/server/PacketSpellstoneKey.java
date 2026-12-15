package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.ISpellstone;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * C2S：触发已装备魂石主动技能。
 */
public class PacketSpellstoneKey implements CustomPacketPayload {
    public static final Type<PacketSpellstoneKey> TYPE = new Type<>(EnigmaticLegacy.id("spellstone_key"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSpellstoneKey> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSpellstoneKey::encode, PacketSpellstoneKey::decode);

    private final boolean pressed;

    public PacketSpellstoneKey(boolean pressed) {
        this.pressed = pressed;
    }

    public static void encode(PacketSpellstoneKey msg, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(msg.pressed);
    }

    public static PacketSpellstoneKey decode(RegistryFriendlyByteBuf buf) {
        return new PacketSpellstoneKey(buf.readBoolean());
    }

    public static void handle(PacketSpellstoneKey msg, ServerPlayer playerServ) {
        if (SuperpositionHandler.hasSpellstone(playerServ)) {
            ItemStack spellstone = SuperpositionHandler.getSpellstone(playerServ);
            if (spellstone != null && spellstone.getItem() instanceof ISpellstone function) {
                function.triggerActiveAbility(playerServ.level(), playerServ, spellstone);
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
