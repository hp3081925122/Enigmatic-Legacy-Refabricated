package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.effects.BlazingStrengthEffect;
import com.aizistral.enigmaticlegacy.effects.GrowingBloodlustEffect;
import com.aizistral.enigmaticlegacy.effects.GrowingHungerEffect;
import com.aizistral.enigmaticlegacy.effects.MoltenHeartEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

/**
 * 模组状态效果注册表（必须在配置加载完成之后初始化）。
 */
public class EnigmaticEffects {
    public static BlazingStrengthEffect BLAZING_STRENGTH_EFFECT;
    public static MoltenHeartEffect MOLTEN_HEART_EFFECT;
    public static GrowingHungerEffect GROWING_HUNGER_EFFECT;
    public static GrowingBloodlustEffect GROWING_BLOODLUST_EFFECT;

    public static Holder<MobEffect> BLAZING_STRENGTH;
    public static Holder<MobEffect> MOLTEN_HEART;
    public static Holder<MobEffect> GROWING_HUNGER;
    public static Holder<MobEffect> GROWING_BLOODLUST;

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        BLAZING_STRENGTH_EFFECT = new BlazingStrengthEffect();
        MOLTEN_HEART_EFFECT = new MoltenHeartEffect();
        GROWING_HUNGER_EFFECT = new GrowingHungerEffect();
        GROWING_BLOODLUST_EFFECT = new GrowingBloodlustEffect();

        BLAZING_STRENGTH = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("blazing_strength"), BLAZING_STRENGTH_EFFECT);
        MOLTEN_HEART = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("molten_heart"), MOLTEN_HEART_EFFECT);
        GROWING_HUNGER = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("growing_hunger"), GROWING_HUNGER_EFFECT);
        GROWING_BLOODLUST = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("growing_bloodlust"), GROWING_BLOODLUST_EFFECT);
    }
}
