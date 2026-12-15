package com.aizistral.etherium.items;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.etherium.core.EtheriumUtil;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

/**
 * 以太碎片：拆解或精炼前的零碎以太残片。
 */
public class EtheriumScraps extends Item implements ICreativeTabMember {

    public EtheriumScraps() {
        super(EtheriumUtil.defaultProperties(EtheriumScraps.class).stacksTo(64));
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }
}
