package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.LootFunctionRevelation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

/**
 * 模组战利品函数注册表。
 */
public class EnigmaticLootFunctions {
    public static LootItemFunctionType<LootFunctionRevelation> REVELATION;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        REVELATION = register("revelation", LootFunctionRevelation.CODEC);
    }

    private static <T extends LootItemFunction> LootItemFunctionType<T> register(String id, MapCodec<T> codec) {
        return Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, EnigmaticLegacy.id(id), new LootItemFunctionType<>(codec));
    }
}
