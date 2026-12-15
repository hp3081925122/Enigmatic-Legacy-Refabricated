package com.aizistral.enigmaticlegacy.enchantments;

import static com.aizistral.enigmaticlegacy.objects.RegisteredMeleeAttack.getRegisteredAttackStregth;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

/**
 * 激流附魔（Torrent）对免疫火焰、畏水生物及末影龙的附加伤害计算。
 */
public final class TorrentEnchantment {
    private TorrentEnchantment() {
    }

    public static float bonusDamageByCreature(LivingEntity attacker, LivingEntity living, int level) {
        float calculated = (living.fireImmune() || living.isSensitiveToWater() || living instanceof EnderDragon)
                ? level * 2.5F : 0F;
        calculated *= getRegisteredAttackStregth(attacker);
        return calculated;
    }
}
