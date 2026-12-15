package com.aizistral.enigmaticlegacy.api.materials;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.etherium.core.IEtheriumConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;

import java.util.Objects;

/**
 * 26.1.2 自定义工具材质定义，映射到原版 ToolMaterial 记录与修复物品标签。
 */
public enum EnigmaticMaterials {
    ELDRITCH_PAN(0, 4000, 6.0F, 3.0F, 24,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            TagKey.create(Registries.ITEM, EnigmaticLegacy.id("repairs_eldritch_pan"))),
    FORBIDDEN_AXE(0, 2000, 6.0F, 3.0F, 16,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            TagKey.create(Registries.ITEM, EnigmaticLegacy.id("repairs_none"))),
    ENDER_SLAYER(0, 2000, 6.0F, 3.0F, 16,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            TagKey.create(Registries.ITEM, EnigmaticLegacy.id("repairs_ender_slayer"))),
    ETHERIUM(5, 3000, 8.0F, 5.0F, 32,
            TagKey.create(Registries.BLOCK, EnigmaticLegacy.id("incorrect_for_etherium_tool")),
            TagKey.create(Registries.ITEM, EnigmaticLegacy.id("repairs_etherium"))),
    CREATION(6, 10000, 32.0F, 0.0F, 40,
            TagKey.create(Registries.BLOCK, EnigmaticLegacy.id("incorrect_for_creation_tool")),
            TagKey.create(Registries.ITEM, EnigmaticLegacy.id("repairs_none")));

    private static IEtheriumConfig etheriumConfig;

    private final int harvestLevel;
    private final int maxUses;
    private final float efficiency;
    private final float attackDamage;
    private final int enchantability;
    private final TagKey<Block> incorrectBlocksForDrops;
    private final TagKey<Item> repairItems;
    private final ToolMaterial toolMaterial;

    EnigmaticMaterials(
            int harvestLevelIn,
            int maxUsesIn,
            float efficiencyIn,
            float attackDamageIn,
            int enchantabilityIn,
            TagKey<Block> incorrectBlocksForDrops,
            TagKey<Item> repairItems
    ) {
        this.harvestLevel = harvestLevelIn;
        this.maxUses = maxUsesIn;
        this.efficiency = efficiencyIn;
        this.attackDamage = attackDamageIn;
        this.enchantability = enchantabilityIn;
        this.incorrectBlocksForDrops = incorrectBlocksForDrops;
        this.repairItems = repairItems;
        this.toolMaterial = new ToolMaterial(
                incorrectBlocksForDrops,
                maxUsesIn,
                efficiencyIn,
                attackDamageIn,
                enchantabilityIn,
                repairItems
        );
    }

    public ToolMaterial toToolMaterial() {
        return this.toolMaterial;
    }

    public int getUses() {
        return this.maxUses;
    }

    public float getSpeed() {
        return this.efficiency;
    }

    public float getAttackDamageBonus() {
        return this.attackDamage;
    }

    public TagKey<Block> getIncorrectBlocksForDrops() {
        return this.incorrectBlocksForDrops;
    }

    public TagKey<Item> getRepairItems() {
        return this.repairItems;
    }

    public int getLevel() {
        return this.harvestLevel;
    }

    public int getEnchantmentValue() {
        return this.enchantability;
    }

    public static IEtheriumConfig getEtheriumConfig() {
        return etheriumConfig;
    }

    public static void setEtheriumConfig(IEtheriumConfig config) {
        etheriumConfig = Objects.requireNonNull(config);
    }
}
