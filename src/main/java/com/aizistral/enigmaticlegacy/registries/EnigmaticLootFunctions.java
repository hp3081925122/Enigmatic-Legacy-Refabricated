package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.LootFunctionRevelation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

/**
 * 模组战利品函数注册表（26.1.2 直接向 LOOT_FUNCTION_TYPE 注册 MapCodec）。
 */
public class EnigmaticLootFunctions {
    public static MapCodec<LootFunctionRevelation> REVELATION;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        REVELATION = register("revelation", LootFunctionRevelation.CODEC);
    }

    private static <T extends LootItemFunction> MapCodec<T> register(String id, MapCodec<T> codec) {
        return Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, EnigmaticLegacy.id(id), codec);
    }
}
