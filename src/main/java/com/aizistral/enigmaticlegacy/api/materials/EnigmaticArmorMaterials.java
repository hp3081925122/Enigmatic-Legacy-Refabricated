package com.aizistral.enigmaticlegacy.api.materials;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.etherium.core.IEtheriumConfig;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * 1.20.1 盔甲材质定义（以太套）。
 */
public enum EnigmaticArmorMaterials implements ArmorMaterial {
    ETHERIUM(
            EnigmaticLegacy.MODID + ":etherium",
            132,
            new int[]{4, 7, 9, 4},
            24,
            SoundEvents.ARMOR_EQUIP_IRON,
            4.0F,
            0.0F,
            () -> getEtheriumConfig().getRepairMaterial()
    );

    private static final int[] MAX_DAMAGE_ARRAY = new int[]{13, 15, 16, 11};
    private static IEtheriumConfig etheriumConfig;

    private final String name;
    private final int maxDamageFactor;
    private final int[] damageReductionAmountArray;
    private final int enchantability;
    private final SoundEvent soundEvent;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repairMaterial;

    EnigmaticArmorMaterials(
            String nameIn,
            int maxDamageFactorIn,
            int[] damageReductionAmountsIn,
            int enchantabilityIn,
            SoundEvent equipSoundIn,
            float toughnessIn,
            float knockbackResistanceIn,
            Supplier<Ingredient> repairMaterialSupplier
    ) {
        this.name = nameIn;
        this.maxDamageFactor = maxDamageFactorIn;
        this.damageReductionAmountArray = damageReductionAmountsIn;
        this.enchantability = enchantabilityIn;
        this.soundEvent = equipSoundIn;
        this.toughness = toughnessIn;
        this.knockbackResistance = knockbackResistanceIn;
        this.repairMaterial = repairMaterialSupplier;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return MAX_DAMAGE_ARRAY[type.getSlot().getIndex()] * this.maxDamageFactor;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return this.damageReductionAmountArray[type.getSlot().getIndex()];
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantability;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.soundEvent;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairMaterial.get();
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }

    public static IEtheriumConfig getEtheriumConfig() {
        return etheriumConfig;
    }

    public static void setEtheriumConfig(IEtheriumConfig config) {
        etheriumConfig = Objects.requireNonNull(config);
    }
}
