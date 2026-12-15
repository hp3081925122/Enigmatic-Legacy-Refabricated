package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.minecraft.world.item.Rarity;

/**
 * 活性烈焰：炼金与合成基础稀有材料。
 */
public class LivingFlame extends ItemBase {

    public LivingFlame() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.UNCOMMON));
    }
}
