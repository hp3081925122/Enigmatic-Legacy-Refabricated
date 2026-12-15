package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.google.common.collect.Sets;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 模组多功能采集工具基类，支持多方块标签适配与 26.1.2 ToolMaterial 工具属性组件构建。
 */
public abstract class ItemBaseTool extends Item implements ICreativeTabMember {
    public final EnigmaticMaterials material;
    public Set<TagKey<Block>> effectiveTags;

    public ItemBaseTool(float attackDamageIn, float attackSpeedIn, EnigmaticMaterials material, Properties builder, Set<TagKey<Block>> effectiveBlocksIn) {
        super(EnigmaticItems.attachPendingId(builder.tool(
                material.toToolMaterial(),
                effectiveBlocksIn.stream().findAny().orElse(BlockTags.MINEABLE_WITH_PICKAXE),
                attackDamageIn,
                attackSpeedIn,
                0.0F
        )));
        this.material = material;
        this.effectiveTags = effectiveBlocksIn;
    }

    public ItemBaseTool(EnigmaticMaterials material) {
        this(4F, -2.8F, material, ItemBaseTool.getDefaultProperties(), Sets.newHashSet(BlockTags.MINEABLE_WITH_PICKAXE));
    }

    public ItemBaseTool() {
        this(4F, -2.8F, EnigmaticMaterials.ETHERIUM, ItemBaseTool.getDefaultProperties(), Sets.newHashSet(BlockTags.MINEABLE_WITH_PICKAXE));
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
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState blockIn) {
        if (super.isCorrectToolForDrops(stack, blockIn)) {
            return true;
        }
        return !blockIn.is(this.material.getIncorrectBlocksForDrops()) && this.hasAnyTag(blockIn, this.effectiveTags);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return !this.hasAnyTag(state, this.effectiveTags) ? super.getDestroySpeed(stack, state) : this.material.getSpeed();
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
