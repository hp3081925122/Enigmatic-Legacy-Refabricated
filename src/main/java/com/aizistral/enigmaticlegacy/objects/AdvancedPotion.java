package com.aizistral.enigmaticlegacy.objects;

import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 轻量级进阶药水定义对象，模拟原版 Potion 结构以便自定义药水体系复用。
 */
public class AdvancedPotion {
    private final List<MobEffectInstance> effects;
    private final String id;

    public AdvancedPotion(String identifier, MobEffectInstance... effects) {
        this.effects = new ArrayList<>();
        Collections.addAll(this.effects, effects);
        this.id = identifier;
    }

    public String getId() {
        return this.id;
    }

    public List<MobEffectInstance> getEffects() {
        List<MobEffectInstance> returnList = new ArrayList<>();
        for (MobEffectInstance effect : this.effects) {
            returnList.add(new MobEffectInstance(effect));
        }
        return returnList;
    }
}
