package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.items.IEldritch;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 深渊之心：唯有值得之人（高受苦时间比例）方能驾驭的诡异核心。
 */
public class AbyssalHeart extends ItemBase implements IEldritch {

    public AbyssalHeart() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.indicateWorthyOnesOnly(list);
        } else {
            list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart1"));
            list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart2"));
            list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart3"));
            list.add(Component.translatable("tooltip.enigmaticlegacy.abyssalHeart4"));

            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.indicateCursedOnesOnly(list);
        }
    }
}
