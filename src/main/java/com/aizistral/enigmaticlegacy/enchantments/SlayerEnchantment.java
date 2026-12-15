package com.aizistral.enigmaticlegacy.enchantments;

import static com.aizistral.enigmaticlegacy.objects.RegisteredMeleeAttack.getRegisteredAttackStregth;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;

/**
 * 怪物杀手附魔附加伤害计算。
 */
public final class SlayerEnchantment {
    private SlayerEnchantment() {
    }

    public static float bonusDamageByCreature(LivingEntity attacker, LivingEntity living, int level) {
        float calculated = living instanceof Monster ? level * 1.5F : 0F;
        calculated *= getRegisteredAttackStregth(attacker);
        return calculated;
    }
}
