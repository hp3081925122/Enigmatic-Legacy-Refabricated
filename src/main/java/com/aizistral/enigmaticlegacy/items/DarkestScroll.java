package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.minecraft.world.item.Rarity;

/**
 * 至暗卷轴：恶念向卷轴合成基底。
 */
public class DarkestScroll extends ItemBase {

    public DarkestScroll() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.UNCOMMON).stacksTo(1));
    }
}
