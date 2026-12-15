package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Rarity;

/**
 * 占位物品通用实现（用于未启用内容或兼容旧版本存档）。
 */
public class PlaceholderItem extends ItemBase {

    public PlaceholderItem(String name, Rarity rarity) {
        this(name, rarity, 1);
    }

    public PlaceholderItem(String name, Rarity rarity, int maxStackSize) {
        super(ItemBase.getDefaultProperties().rarity(rarity).stacksTo(maxStackSize));
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return null;
    }
}
