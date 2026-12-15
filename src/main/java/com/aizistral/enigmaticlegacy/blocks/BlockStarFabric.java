package com.aizistral.enigmaticlegacy.blocks;

import com.aizistral.enigmaticlegacy.registries.EnigmaticBlocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/**
 * 星织方块。
 */
public class BlockStarFabric extends Block {

    public BlockStarFabric() {
        super(EnigmaticBlocks.attachPendingId(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(1F, 10F)
                .lightLevel(arg -> 10)
                .noOcclusion()
                .sound(SoundType.WOOL)));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(this));
    }
}
