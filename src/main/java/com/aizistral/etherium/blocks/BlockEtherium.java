package com.aizistral.etherium.blocks;

import com.aizistral.enigmaticlegacy.registries.EnigmaticBlocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/**
 * 以太金属方块。
 */
public class BlockEtherium extends Block {

    public BlockEtherium() {
        super(EnigmaticBlocks.attachPendingId(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .requiresCorrectToolForDrops()
                .strength(5F, 1200F)
                .lightLevel(state -> 10)));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(this));
    }
}
