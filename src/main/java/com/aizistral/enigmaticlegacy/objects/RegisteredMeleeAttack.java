package com.aizistral.enigmaticlegacy.objects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 记录玩家近战攻击瞬间蓄力比，以便在伤害后段事件中准确还原暴击/满蓄力倍率。
 */
public class RegisteredMeleeAttack {
    private static final Map<Player, RegisteredMeleeAttack> attackRegistry = new WeakHashMap<>();

    public static boolean hasRegisteredMeleeAttack(Player player) {
        return attackRegistry.containsKey(player);
    }

    public static RegisteredMeleeAttack getRegisteredMeleeAttack(Player player) {
        return attackRegistry.get(player);
    }

    public static void registerAttack(Player player) {
        attackRegistry.put(player, new RegisteredMeleeAttack(player));
    }

    public static float getRegisteredAttackStregth(LivingEntity attacker) {
        float attackStrength = 1F;
        if (attacker instanceof Player player && hasRegisteredMeleeAttack(player)) {
            RegisteredMeleeAttack attack = getRegisteredMeleeAttack(player);
            if (attack.ticksExisted == attacker.tickCount) {
                attackStrength = attack.cooledAttackStrength;
            }
        }
        return attackStrength;
    }

    public static void clearRegistry() {
        attackRegistry.clear();
    }

    public final Player player;
    public final int ticksSinceLastSwing;
    public final int ticksExisted;
    public final float cooledAttackStrength;

    private RegisteredMeleeAttack(Player player) {
        this.player = player;
        this.ticksExisted = player.tickCount;
        this.ticksSinceLastSwing = player.attackStrengthTicker;
        this.cooledAttackStrength = player.getAttackStrengthScale(0.5F);
    }
}
