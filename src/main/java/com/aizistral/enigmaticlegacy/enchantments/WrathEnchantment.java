package com.aizistral.enigmaticlegacy.enchantments;

import net.minecraft.world.entity.LivingEntity;

/**
 * 怒火附魔（Wrath）辅助伤害计算。
 */
public final class WrathEnchantment {
    private WrathEnchantment() {
    }

    public static float bonusDamageByCreature(LivingEntity attacker, LivingEntity living, int level) {
        return 0F;
    }

    public static float getDamageBonus(int level) {
        return level * 1.25F;
    }
}
