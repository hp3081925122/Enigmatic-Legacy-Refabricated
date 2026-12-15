package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * C2S：按下末影指环快捷键后打开末影箱界面。
 */
public class PacketEnderRingKey implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("ender_ring_key");

    private final boolean pressed;

    public PacketEnderRingKey(boolean pressed) {
        this.pressed = pressed;
    }

    public static void encode(PacketEnderRingKey msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.pressed);
    }

    public static PacketEnderRingKey decode(FriendlyByteBuf buf) {
        return new PacketEnderRingKey(buf.readBoolean());
    }

    public static void handle(PacketEnderRingKey msg, ServerPlayer playerServ) {
        if (SuperpositionHandler.hasCurio(playerServ, EnigmaticItems.ENDER_RING)
                || SuperpositionHandler.hasCurio(playerServ, EnigmaticItems.CURSED_RING)) {
            playerServ.openMenu(new SimpleMenuProvider(
                    (syncId, playerInventory, player) -> new ChestMenu(MenuType.GENERIC_9x3, syncId,
                            playerInventory, playerServ.getEnderChestInventory(), 3) {
                        @Override
                        public void removed(Player playerIn) {
                            super.removed(playerIn);
                            if (!playerIn.level().isClientSide) {
                                playerIn.level().playSound(null, playerServ.blockPosition(),
                                        SoundEvents.ENDER_CHEST_CLOSE, SoundSource.PLAYERS,
                                        1.0F, (float) (0.8F + (Math.random() * 0.2)));
                            }
                        }
                    },
                    Component.translatable("container.enderchest")
            ));

            playerServ.level().playSound(null, playerServ.blockPosition(),
                    SoundEvents.ENDER_CHEST_OPEN, SoundSource.PLAYERS,
                    1.0F, (float) (0.8F + (Math.random() * 0.2)));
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
