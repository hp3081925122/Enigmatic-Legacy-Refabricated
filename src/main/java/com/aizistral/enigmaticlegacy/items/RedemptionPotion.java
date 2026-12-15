package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBasePotion;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 赎罪药水：清除禁忌果实带来的饱食状态覆盖效果。
 */
public class RedemptionPotion extends ItemBasePotion {

    public RedemptionPotion() {
        super(getDefaultProperties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.redemptionPotion1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.redemptionPotion2");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    @Override
    public void onConsumed(Level worldIn, Player player, ItemStack potion) {
        EnigmaticItems.FORBIDDEN_FRUIT.defineConsumedFruit(player, false);
    }

    @Override
    public boolean canDrink(Level world, Player player, ItemStack potion) {
        return EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player);
    }
}
