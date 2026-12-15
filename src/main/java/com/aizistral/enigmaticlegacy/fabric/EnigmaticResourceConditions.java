package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.util.function.Predicate;

/**
 * 注册 1.20.1 Fabric 资源加载条件 enigmaticlegacy:is_enabled，对应原版 81 个配方的开关条件。
 */
public final class EnigmaticResourceConditions {
    public static final ResourceLocation IS_ENABLED_ID = EnigmaticLegacy.id("is_enabled");
    private static volatile Predicate<ResourceLocation> itemEnabledPredicate = id -> true;

    private EnigmaticResourceConditions() {
    }

    public static void setItemEnabledPredicate(Predicate<ResourceLocation> predicate) {
        itemEnabledPredicate = predicate == null ? id -> true : predicate;
    }

    public static void init() {
        ResourceConditions.register(IS_ENABLED_ID, EnigmaticResourceConditions::testIsEnabled);
    }

    private static boolean testIsEnabled(JsonObject object) {
        String itemStr = GsonHelper.getAsString(object, "item", "");
        if (itemStr.isEmpty()) {
            return false;
        }
        ResourceLocation itemId = ResourceLocation.tryParse(itemStr);
        return itemId != null && itemEnabledPredicate.test(itemId);
    }
}
