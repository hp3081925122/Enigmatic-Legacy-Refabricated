package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.minecraft.world.item.Rarity;

/**
 * 星尘：进阶合成核心材料。
 */
public class AstralDust extends ItemBase {

    public AstralDust() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC));
    }
}
