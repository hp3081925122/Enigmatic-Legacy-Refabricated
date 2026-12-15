package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.blocks.TileEndAnchor;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * 模组方块实体注册表。
 */
public class EnigmaticTiles {
    public static BlockEntityType<TileEndAnchor> END_ANCHOR;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        END_ANCHOR = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                EnigmaticLegacy.id("tile_end_anchor"),
                FabricBlockEntityTypeBuilder.create(TileEndAnchor::new, EnigmaticBlocks.END_ANCHOR).build()
        );
    }
}
