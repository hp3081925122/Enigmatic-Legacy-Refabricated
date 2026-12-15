package com.aizistral.etherium.core;

import com.aizistral.enigmaticlegacy.config.EtheriumConfigHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Rarity;

/**
 * 以太物品默认属性构建工具。
 */
public class EtheriumUtil {

    public static Properties defaultProperties(Class<?> itemClass) {
        EtheriumConfigHandler.instance();
        Properties props = new Item.Properties();
        props.stacksTo(1);
        props.rarity(Rarity.RARE);
        return EnigmaticItems.attachPendingId(props);
    }
}
