package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 传说碎片：用于铭文篆刻台编写并转移自定义名称与描述行至工具装备。
 */
public class LoreFragment extends ItemBase {

    public LoreFragment() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.UNCOMMON).stacksTo(16));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        if (stack.has(DataComponents.CUSTOM_NAME) || !stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines().isEmpty()) {
            return;
        }

        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.loreFragment1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.loreFragment2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.loreFragment3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.loreFragment4");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }
}
