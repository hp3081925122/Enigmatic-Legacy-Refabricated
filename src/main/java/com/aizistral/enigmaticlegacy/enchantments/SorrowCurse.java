package com.aizistral.enigmaticlegacy.enchantments;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * 悲痛诅咒负面状态施加逻辑。
 */
public final class SorrowCurse {
    private static final List<Holder<MobEffect>> DEBUFF_LIST = List.of(
            MobEffects.BLINDNESS,
            MobEffects.CONFUSION,
            MobEffects.WEAKNESS,
            MobEffects.MOVEMENT_SLOWDOWN,
            MobEffects.DIG_SLOWDOWN,
            MobEffects.HUNGER
    );

    private SorrowCurse() {
    }

    public static void maybeApplyDebuff(Player player, float damage) {
        if (player.getRandom().nextDouble() < 0.1) {
            float severity = damage > 4 ? damage / 4 : 1;
            severity *= 0.5F + player.getRandom().nextFloat();

            int amplifier = (int) (severity / 2);
            if (amplifier > 3) {
                amplifier = 3;
            }

            Holder<MobEffect> debuff = DEBUFF_LIST.get(player.getRandom().nextInt(DEBUFF_LIST.size()));
            MobEffectInstance instance = new MobEffectInstance(debuff, (int) (300 * severity), amplifier, false, true);
            player.addEffect(instance);
        }
    }
}
