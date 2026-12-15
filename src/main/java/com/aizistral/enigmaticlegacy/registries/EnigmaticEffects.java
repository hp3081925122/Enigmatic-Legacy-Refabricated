package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.effects.BlazingStrengthEffect;
import com.aizistral.enigmaticlegacy.effects.GrowingBloodlustEffect;
import com.aizistral.enigmaticlegacy.effects.GrowingHungerEffect;
import com.aizistral.enigmaticlegacy.effects.MoltenHeartEffect;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * 模组状态效果注册表（必须在配置加载完成之后初始化）。
 */
public class EnigmaticEffects {
    public static BlazingStrengthEffect BLAZING_STRENGTH_EFFECT;
    public static MoltenHeartEffect MOLTEN_HEART_EFFECT;
    public static GrowingHungerEffect GROWING_HUNGER_EFFECT;
    public static GrowingBloodlustEffect GROWING_BLOODLUST_EFFECT;

    public static BlazingStrengthEffect BLAZING_STRENGTH;
    public static MoltenHeartEffect MOLTEN_HEART;
    public static GrowingHungerEffect GROWING_HUNGER;
    public static GrowingBloodlustEffect GROWING_BLOODLUST;

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        BLAZING_STRENGTH_EFFECT = Registry.register(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("blazing_strength"), new BlazingStrengthEffect());
        MOLTEN_HEART_EFFECT = Registry.register(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("molten_heart"), new MoltenHeartEffect());
        GROWING_HUNGER_EFFECT = Registry.register(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("growing_hunger"), new GrowingHungerEffect());
        GROWING_BLOODLUST_EFFECT = Registry.register(BuiltInRegistries.MOB_EFFECT,
                EnigmaticLegacy.id("growing_bloodlust"), new GrowingBloodlustEffect());

        BLAZING_STRENGTH = BLAZING_STRENGTH_EFFECT;
        MOLTEN_HEART = MOLTEN_HEART_EFFECT;
        GROWING_HUNGER = GROWING_HUNGER_EFFECT;
        GROWING_BLOODLUST = GROWING_BLOODLUST_EFFECT;
    }
}
