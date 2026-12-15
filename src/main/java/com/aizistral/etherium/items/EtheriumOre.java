package com.aizistral.etherium.items;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.etherium.core.EtheriumUtil;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

/**
 * 粗以太矿（以太矿石成品）：末地箱与异界战利品产出原料。
 */
public class EtheriumOre extends Item implements ICreativeTabMember {

    public EtheriumOre() {
        super(EtheriumUtil.defaultProperties(EtheriumOre.class).stacksTo(64).fireResistant());
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }
}
