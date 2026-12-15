package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseFood;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 星辰烤土豆：食用后触发随机短距离紫颂果式瞬移。
 */
public class AstralPotato extends ItemBaseFood {

    public AstralPotato() {
        super(getDefaultProperties().rarity(Rarity.EPIC).fireResistant(),
                new FoodProperties.Builder().nutrition(8).saturationModifier(1.4F).build());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.astralPotato1");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return super.isFoil(stack);
    }

    @Override
    public void onConsumed(Level worldIn, Player player, ItemStack food) {
        if (player instanceof ServerPlayer playerMP) {
            playerMP.level().playSound(null, playerMP.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.5F, 1);
            playerMP.teleportTo(playerMP.getX() + (0.5 - random.nextDouble()) * 4.0, playerMP.getY(), playerMP.getZ() + (0.5 - random.nextDouble()) * 4.0);
        }
    }
}
