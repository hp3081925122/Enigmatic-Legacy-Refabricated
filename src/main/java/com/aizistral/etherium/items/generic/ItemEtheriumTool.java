package com.aizistral.etherium.items.generic;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.etherium.core.IEtheriumTool;
import com.google.common.collect.Sets;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 以太通用挖掘工具基类，接入多方块标签判断与范围挖掘配置。
 */
public abstract class ItemEtheriumTool extends Item implements IEtheriumTool, ICreativeTabMember {
    public Set<TagKey<Block>> effectiveTags;

    public ItemEtheriumTool(float attackDamageIn, float attackSpeedIn, TagKey<Block> blocks, Properties builder) {
        super(builder.tool(EnigmaticMaterials.ETHERIUM.toToolMaterial(), blocks, attackDamageIn, attackSpeedIn, 0.0F));
        this.effectiveTags = Sets.newHashSet();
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
        return EnigmaticTabs.MAIN;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState blockIn) {
        if (super.isCorrectToolForDrops(stack, blockIn)) {
            return true;
        }
        return !blockIn.is(EnigmaticMaterials.ETHERIUM.getIncorrectBlocksForDrops()) && this.hasAnyTag(blockIn, this.effectiveTags);
    }

    protected boolean hasAnyTag(BlockState state, Set<TagKey<Block>> tags) {
        return tags.stream().anyMatch(tag -> this.hasTag(state, tag));
    }

    protected boolean hasTag(BlockState state, TagKey<Block> tag) {
        return state.is(tag);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return !this.hasAnyTag(state, this.effectiveTags) ? super.getDestroySpeed(stack, state) : EnigmaticMaterials.ETHERIUM.getSpeed();
    }
}
