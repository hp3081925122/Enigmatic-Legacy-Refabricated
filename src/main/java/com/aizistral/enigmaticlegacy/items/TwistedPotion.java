package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBasePotion;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPortalParticles;
import com.aizistral.enigmaticlegacy.packets.clients.PacketRecallParticles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 扭曲药水：仅供被诅咒者饮用，将玩家瞬间传送至上次死亡维度与坐标并将生命值降为 1。
 */
public class TwistedPotion extends ItemBasePotion implements ICursed {

    public TwistedPotion() {
        super(getDefaultProperties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.twistedPotion1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.twistedPotion2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.twistedPotion3");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        ItemLoreHelper.indicateCursedOnesOnly(list);
    }

    @Override
    public void onConsumed(Level worldIn, Player playerIn, ItemStack potion) {
        if (playerIn instanceof ServerPlayer player) {
            CompoundTag location = this.getLastDeathLocation(player);

            if (location != null) {
                double x = location.getDouble("x");
                double y = location.getDouble("y");
                double z = location.getDouble("z");
                ResourceLocation dimLoc = ResourceLocation.tryParse(location.getString("dimension"));
                ResourceKey<Level> dimension = dimLoc != null ? ResourceKey.create(Registries.DIMENSION, dimLoc) : Level.OVERWORLD;

                player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
                player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1, 1);
                if (player.level() instanceof ServerLevel serverLevel) {
                    EnigmaticNetwork.sendToNear(serverLevel, player.getX(), player.getY(), player.getZ(), 128,
                            new PacketPortalParticles(player.getX(), player.getY() + (player.getBbHeight() / 2), player.getZ(), 100, 1.25F, false));
                }

                SuperpositionHandler.sendToDimension(player, dimension);
                player.moveTo(x, y, z);
                player.setHealth(1);

                player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
                player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1, 1);
                if (player.level() instanceof ServerLevel afterLevel) {
                    EnigmaticNetwork.sendToNear(afterLevel, player.getX(), player.getY(), player.getZ(), 128,
                            new PacketRecallParticles(player.getX(), player.getY() + (player.getBbHeight() / 2), player.getZ(), 48, false));
                }
            }
        }
    }

    @Override
    public boolean canDrink(Level world, Player player, ItemStack potion) {
        return SuperpositionHandler.isTheCursedOne(player) && this.getLastDeathLocation(player) != null;
    }

    private CompoundTag getLastDeathLocation(Player player) {
        return (CompoundTag) SuperpositionHandler.getPersistentTag(player, "LastDeathLocation", null);
    }
}
