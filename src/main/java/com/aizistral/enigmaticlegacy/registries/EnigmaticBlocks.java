package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.blocks.BlockAstralDust;
import com.aizistral.enigmaticlegacy.blocks.BlockBigLamp;
import com.aizistral.enigmaticlegacy.blocks.BlockCosmicCake;
import com.aizistral.enigmaticlegacy.blocks.BlockEndAnchor;
import com.aizistral.enigmaticlegacy.blocks.BlockMassiveLamp;
import com.aizistral.enigmaticlegacy.blocks.BlockStarFabric;
import com.aizistral.enigmaticlegacy.items.CosmicCake;
import com.aizistral.enigmaticlegacy.items.EndAnchor;
import com.aizistral.enigmaticlegacy.items.generic.GenericBlockItem;
import com.aizistral.etherium.blocks.BlockEtherium;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 模组方块注册表及其对应方块物品构建映射。
 */
public class EnigmaticBlocks {
    private static final Map<Identifier, BlockItemSupplier> BLOCK_ITEM_MAP = new LinkedHashMap<>();

    public static BlockMassiveLamp MASSIVE_LAMP;
    public static BlockMassiveLamp MASSIVE_SHROOMLAMP;
    public static BlockMassiveLamp MASSIVE_REDSTONELAMP;
    public static BlockBigLamp BIG_LAMP;
    public static BlockBigLamp BIG_SHROOMLAMP;
    public static BlockBigLamp BIG_REDSTONELAMP;
    public static BlockEtherium ETHERIUM_BLOCK;
    public static BlockCosmicCake COSMIC_CAKE;
    public static BlockAstralDust ASTRAL_BLOCK;
    public static BlockEndAnchor END_ANCHOR;
    public static BlockStarFabric STAR_FABRIC;

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        MASSIVE_LAMP = register("massive_lamp", BlockMassiveLamp::new, GenericBlockItem::new);
        MASSIVE_SHROOMLAMP = register("massive_shroomlamp", BlockMassiveLamp::new, GenericBlockItem::new);
        MASSIVE_REDSTONELAMP = register("massive_redstonelamp", BlockMassiveLamp::new, GenericBlockItem::new);
        BIG_LAMP = register("big_lamp", BlockBigLamp::new, GenericBlockItem::new);
        BIG_SHROOMLAMP = register("big_shroomlamp", BlockBigLamp::new, GenericBlockItem::new);
        BIG_REDSTONELAMP = register("big_redstonelamp", BlockBigLamp::new, GenericBlockItem::new);
        COSMIC_CAKE = register("cosmic_cake", BlockCosmicCake::new, block -> new CosmicCake());
        END_ANCHOR = register("end_anchor", BlockEndAnchor::new, block -> new EndAnchor());

        ETHERIUM_BLOCK = register("etherium_block", BlockEtherium::new, block ->
                new GenericBlockItem(block, GenericBlockItem.getDefaultProperties().rarity(Rarity.RARE)));
        ASTRAL_BLOCK = register("astral_block", BlockAstralDust::new, block ->
                new GenericBlockItem(block, GenericBlockItem.getDefaultProperties().rarity(Rarity.EPIC)));
        STAR_FABRIC = register("star_fabric", BlockStarFabric::new, block ->
                new GenericBlockItem(block, GenericBlockItem.getDefaultProperties().rarity(Rarity.EPIC)));
    }

    private static final ThreadLocal<ResourceKey<Block>> PENDING_BLOCK_KEY = new ThreadLocal<>();

    public static BlockBehaviour.Properties attachPendingId(BlockBehaviour.Properties props) {
        ResourceKey<Block> key = PENDING_BLOCK_KEY.get();
        if (key != null) {
            props.setId(key);
        }
        return props;
    }

    private static <T extends Block> T register(String name, Supplier<T> blockSupplier, BlockItemSupplier itemSupplier) {
        Identifier id = EnigmaticLegacy.id(name);
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
        PENDING_BLOCK_KEY.set(key);
        T block;
        try {
            block = Registry.register(BuiltInRegistries.BLOCK, key, blockSupplier.get());
        } finally {
            PENDING_BLOCK_KEY.remove();
        }
        BLOCK_ITEM_MAP.put(id, itemSupplier);
        return block;
    }

    public static Map<Identifier, BlockItemSupplier> getBlockItemMap() {
        return Collections.unmodifiableMap(BLOCK_ITEM_MAP);
    }

    @FunctionalInterface
    public interface BlockItemSupplier extends Function<Block, BlockItem> {
        @Override
        BlockItem apply(Block block);
    }
}
