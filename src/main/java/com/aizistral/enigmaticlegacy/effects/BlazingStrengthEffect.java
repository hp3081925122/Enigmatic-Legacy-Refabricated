package com.aizistral.enigmaticlegacy.effects;

import net.minecraft.world.effect.AttackDamageMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 烈焰之力效果：每级固定增加 3 点攻击伤害。
 */
public class BlazingStrengthEffect extends AttackDamageMobEffect {

    public BlazingStrengthEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF5000, 3.0D);
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                "9D86B288-C0E2-45DD-95BF-AE43ED7E2116",
                0.0D,
                AttributeModifier.Operation.ADDITION
        );
    }
}
