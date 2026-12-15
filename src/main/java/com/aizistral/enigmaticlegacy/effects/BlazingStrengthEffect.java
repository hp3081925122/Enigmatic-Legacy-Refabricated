package com.aizistral.enigmaticlegacy.effects;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 烈焰之力效果：每级固定增加 3 点攻击伤害（1.21.1 原生属性修饰符实现）。
 */
public class BlazingStrengthEffect extends MobEffect {

    public BlazingStrengthEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF5000);
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                EnigmaticLegacy.id("effect.blazing_strength"),
                3.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }
}
