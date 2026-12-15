package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.ISpellstone;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * C2S：触发已装备魂石主动技能。
 */
public class PacketSpellstoneKey implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("spellstone_key");

    private final boolean pressed;

    public PacketSpellstoneKey(boolean pressed) {
        this.pressed = pressed;
    }

    public static void encode(PacketSpellstoneKey msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.pressed);
    }

    public static PacketSpellstoneKey decode(FriendlyByteBuf buf) {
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
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
