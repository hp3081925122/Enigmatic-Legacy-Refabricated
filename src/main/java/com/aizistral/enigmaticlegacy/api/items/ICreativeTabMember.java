package com.aizistral.enigmaticlegacy.api.items;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 指定物品所属创造模式标签页及其展示堆叠列表的接口。
 */
public interface ICreativeTabMember {

    @Nullable
    CreativeModeTab getCreativeTab();

    default List<ItemStack> getCreativeTabStacks() {
        if (this instanceof ItemLike item) {
            return ImmutableList.of(new ItemStack(item));
        } else {
            return ImmutableList.of();
        }
    }
}
