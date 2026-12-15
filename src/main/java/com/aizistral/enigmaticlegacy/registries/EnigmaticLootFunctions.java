package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.LootFunctionRevelation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

/**
 * 模组战利品函数注册表（1.20.1 使用 Serializer 构造 LootItemFunctionType）。
 */
public class EnigmaticLootFunctions {
    public static LootItemFunctionType REVELATION;
    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        REVELATION = register("revelation", new LootFunctionRevelation.Serializer());
    }

    private static LootItemFunctionType register(String id, Serializer<? extends LootItemFunction> serializer) {
        return Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, EnigmaticLegacy.id(id), new LootItemFunctionType(serializer));
    }
}
