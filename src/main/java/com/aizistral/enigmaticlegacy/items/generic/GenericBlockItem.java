package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 模组方块物品通用基类（自动绑定 26.1.2 Item ResourceKey 并桥接 Tooltip 签名）。
 */
public class GenericBlockItem extends BlockItem implements ICreativeTabMember {
    private final Supplier<CreativeModeTab> tab;

    public GenericBlockItem(Block blockIn) {
        this(blockIn, GenericBlockItem.getDefaultProperties());
    }

    public GenericBlockItem(Block blockIn, Properties props) {
        this(blockIn, props, () -> EnigmaticTabs.MAIN);
    }

    public GenericBlockItem(Block blockIn, Properties props, Supplier<CreativeModeTab> tab) {
        super(blockIn, EnigmaticItems.attachPendingId(props));
        this.tab = tab;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flagIn) {
        List<Component> lines = new ArrayList<>();
        this.appendHoverText(stack, context, lines, flagIn);
        lines.forEach(tooltipAdder);
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        // 留空由子类按需覆写
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return this.tab.get();
    }

    public static Properties getDefaultProperties() {
        Properties props = new Item.Properties();
        props.stacksTo(64);
        props.rarity(Rarity.COMMON);
        return props;
    }
}
