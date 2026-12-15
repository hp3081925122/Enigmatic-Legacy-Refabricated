package com.aizistral.enigmaticlegacy.enchantments;

import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.List;

/**
 * 悲痛诅咒：受击时概率对穿戴者施加随机负面状态。
 */
public class SorrowCurse extends Enchantment {
    private static final List<MobEffect> DEBUFF_LIST = List.of(
            MobEffects.BLINDNESS,
            MobEffects.CONFUSION,
            MobEffects.WEAKNESS,
            MobEffects.MOVEMENT_SLOWDOWN,
            MobEffects.DIG_SLOWDOWN,
            MobEffects.HUNGER
    );

    public SorrowCurse(EquipmentSlot... slots) {
        super(Enchantment.Rarity.RARE, EnchantmentCategory.ARMOR, slots);
    }

    public static void maybeApplyDebuff(Player player, float damage) {
        if (player.getRandom().nextDouble() < 0.1) {
            float severity = damage > 4 ? damage / 4 : 1;
            severity *= 0.5F + player.getRandom().nextFloat();

            int amplifier = (int) (severity / 2);
            if (amplifier > 3) {
                amplifier = 3;
            }

            MobEffect debuff = DEBUFF_LIST.get(player.getRandom().nextInt(DEBUFF_LIST.size()));
            MobEffectInstance instance = new MobEffectInstance(debuff, (int) (300 * severity), amplifier, false, true);
            player.addEffect(instance);
        }
    }

    @Override
    public int getMinCost(int enchantmentLevel) {
        return 25;
    }

    @Override
    public int getMaxCost(int enchantmentLevel) {
        return 50;
    }

    @Override
    public int getMinLevel() {
        return 1;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return OmniconfigHandler.isItemEnabled(this) && super.canEnchant(stack);
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    @Override
    public boolean isCurse() {
        return true;
    }

    @Override
    public boolean isTradeable() {
        return OmniconfigHandler.isItemEnabled(this);
    }

    @Override
    public boolean isDiscoverable() {
        return true;
    }

    @Override
    protected boolean checkCompatibility(Enchantment ench) {
        return super.checkCompatibility(ench);
    }
}
