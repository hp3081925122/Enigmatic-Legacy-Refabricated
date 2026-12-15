package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.Quote;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/**
 * 模组音效事件注册表（含所有建筑师旁白语音事件）。
 */
public class EnigmaticSounds {
    public static SoundEvent CHARGED_ON;
    public static SoundEvent CHARGED_OFF;
    public static SoundEvent SHIELD_TRIGGER;
    public static SoundEvent DEFLECT;
    public static SoundEvent WRITE;
    public static SoundEvent LEARN;
    public static SoundEvent SWORD_HIT_REJECT;
    public static SoundEvent EAT_REVERSE;
    public static SoundEvent PAN_CLANG;
    public static SoundEvent PAN_CLANG_FR;

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        CHARGED_ON = register("misc.hhon");
        CHARGED_OFF = register("misc.hhoff");
        SHIELD_TRIGGER = register("misc.shield_trigger");
        DEFLECT = register("misc.deflect");
        WRITE = register("misc.write");
        LEARN = register("misc.learn");
        SWORD_HIT_REJECT = register("misc.sword_hit_reject");
        EAT_REVERSE = register("misc.uneat");
        PAN_CLANG = register("misc.pan_clang");
        PAN_CLANG_FR = register("misc.pan_clang_fr");

        // 触发旁白语音类的全部静态音效注册
        Quote.getByID(0);
    }

    private static SoundEvent register(String name) {
        return Registry.register(
                BuiltInRegistries.SOUND_EVENT,
                EnigmaticLegacy.id(name),
                SoundEvent.createVariableRangeEvent(EnigmaticLegacy.id(name))
        );
    }
}
