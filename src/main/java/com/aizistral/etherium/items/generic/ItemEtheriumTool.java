package com.aizistral.etherium.items.generic;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.etherium.core.IEtheriumTool;
import com.google.common.collect.Sets;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * 以太通用挖掘工具基类，接入多方块标签判断与范围挖掘配置（1.20.1 适配）。
 */
public abstract class ItemEtheriumTool extends DiggerItem implements IEtheriumTool, ICreativeTabMember {
    public Set<TagKey<Block>> effectiveTags;

    public ItemEtheriumTool(float attackDamageIn, float attackSpeedIn, TagKey<Block> blocks, Properties builder) {
        super(attackDamageIn, attackSpeedIn, EnigmaticMaterials.ETHERIUM, blocks, builder);
        this.effectiveTags = Sets.newHashSet();
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState blockIn) {
        if (super.isCorrectToolForDrops(blockIn)) {
            return true;
        }
        int level = this.getTier().getLevel();
        if (level < 3 && blockIn.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
            return false;
        } else if (level < 2 && blockIn.is(BlockTags.NEEDS_IRON_TOOL)) {
            return false;
        } else if (level < 1 && blockIn.is(BlockTags.NEEDS_STONE_TOOL)) {
            return false;
        }
        return this.hasAnyTag(blockIn, this.effectiveTags);
    }

    protected boolean hasAnyTag(BlockState state, Set<TagKey<Block>> tags) {
        return tags.stream().anyMatch(tag -> this.hasTag(state, tag));
    }

    protected boolean hasTag(BlockState state, TagKey<Block> tag) {
        return state.is(tag);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return !this.hasAnyTag(state, this.effectiveTags) ? super.getDestroySpeed(stack, state) : this.getTier().getSpeed();
    }
}
