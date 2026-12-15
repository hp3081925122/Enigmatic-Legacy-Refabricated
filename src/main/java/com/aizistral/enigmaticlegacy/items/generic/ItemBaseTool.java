package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.google.common.collect.Sets;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * 模组多功能采集工具基类，支持多方块标签适配与 1.21.1 工具属性组件构建。
 */
public abstract class ItemBaseTool extends DiggerItem implements ICreativeTabMember {
    public Set<TagKey<Block>> effectiveTags;

    public ItemBaseTool(float attackDamageIn, float attackSpeedIn, Tier tier, Properties builder, Set<TagKey<Block>> effectiveBlocksIn) {
        super(tier, effectiveBlocksIn.stream().findAny().orElse(BlockTags.MINEABLE_WITH_PICKAXE),
                builder.attributes(DiggerItem.createAttributes(tier, attackDamageIn, attackSpeedIn)));
        this.effectiveTags = effectiveBlocksIn;
    }

    public ItemBaseTool(Tier tier) {
        this(4F, -2.8F, tier, ItemBaseTool.getDefaultProperties(), Sets.newHashSet(BlockTags.MINEABLE_WITH_PICKAXE));
    }

    public ItemBaseTool() {
        this(4F, -2.8F, EnigmaticMaterials.ETHERIUM, ItemBaseTool.getDefaultProperties(), Sets.newHashSet(BlockTags.MINEABLE_WITH_PICKAXE));
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState blockIn) {
        if (super.isCorrectToolForDrops(stack, blockIn)) {
            return true;
        }
        return !blockIn.is(this.getTier().getIncorrectBlocksForDrops()) && this.hasAnyTag(blockIn, this.effectiveTags);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return !this.hasAnyTag(state, this.effectiveTags) ? super.getDestroySpeed(stack, state) : this.getTier().getSpeed();
    }

    protected boolean hasAnyTag(BlockState state, Set<TagKey<Block>> tags) {
        return tags.stream().anyMatch(tag -> this.hasTag(state, tag));
    }

    protected boolean hasTag(BlockState state, TagKey<Block> tag) {
        return state.is(tag);
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }

    public static Properties getDefaultProperties() {
        Properties props = new Item.Properties();
        props.stacksTo(1);
        props.rarity(Rarity.COMMON);
        return props;
    }
}
