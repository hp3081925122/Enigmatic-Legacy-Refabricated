package com.aizistral.enigmaticlegacy.api.items;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 基础自定义工具接口。
 */
public interface IBaseTool {
    float getEfficiency();

    default boolean canHarvestBlock(BlockState blockIn, Player player) {
        return player.hasCorrectToolForDrops(blockIn);
    }
}
