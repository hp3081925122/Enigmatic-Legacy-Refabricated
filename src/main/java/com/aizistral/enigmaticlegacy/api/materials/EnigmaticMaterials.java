package com.aizistral.enigmaticlegacy.api.materials;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.etherium.core.IEtheriumConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * 自定义工具材质定义，1.21.1 使用不兼容方块标签替代原挖掘等级整型。
 */
public enum EnigmaticMaterials implements Tier {
    ELDRITCH_PAN(0, 4000, 6.0F, 3.0F, 24,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            () -> EnigmaticRuntimeHooks.getEldritchPanRepairMaterial.get()),
    FORBIDDEN_AXE(0, 2000, 6.0F, 3.0F, 16,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            () -> Ingredient.EMPTY),
    ENDER_SLAYER(0, 2000, 6.0F, 3.0F, 16,
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            () -> Ingredient.of(Blocks.OBSIDIAN)),
    ETHERIUM(5, 3000, 8.0F, 5.0F, 32,
            TagKey.create(Registries.BLOCK, EnigmaticLegacy.id("incorrect_for_etherium_tool")),
            () -> getEtheriumConfig().getRepairMaterial()),
    CREATION(6, 10000, 32.0F, 0.0F, 40,
            TagKey.create(Registries.BLOCK, EnigmaticLegacy.id("incorrect_for_creation_tool")),
            () -> Ingredient.EMPTY);

    private static IEtheriumConfig etheriumConfig;

    private final int harvestLevel;
    private final int maxUses;
    private final float efficiency;
    private final float attackDamage;
    private final int enchantability;
    private final TagKey<Block> incorrectBlocksForDrops;
    private final Supplier<Ingredient> repairMaterial;

    EnigmaticMaterials(
            int harvestLevelIn,
            int maxUsesIn,
            float efficiencyIn,
            float attackDamageIn,
            int enchantabilityIn,
            TagKey<Block> incorrectBlocksForDrops,
            Supplier<Ingredient> repairMaterialIn
    ) {
        this.harvestLevel = harvestLevelIn;
        this.maxUses = maxUsesIn;
        this.efficiency = efficiencyIn;
        this.attackDamage = attackDamageIn;
        this.enchantability = enchantabilityIn;
        this.incorrectBlocksForDrops = incorrectBlocksForDrops;
        this.repairMaterial = repairMaterialIn;
    }

    @Override
    public int getUses() {
        return this.maxUses;
    }

    @Override
    public float getSpeed() {
        return this.efficiency;
    }

    @Override
    public float getAttackDamageBonus() {
        return this.attackDamage;
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return this.incorrectBlocksForDrops;
    }

    public int getLevel() {
        return this.harvestLevel;
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairMaterial.get();
    }

    public static IEtheriumConfig getEtheriumConfig() {
        return etheriumConfig;
    }

    public static void setEtheriumConfig(IEtheriumConfig config) {
        etheriumConfig = Objects.requireNonNull(config);
    }
}
