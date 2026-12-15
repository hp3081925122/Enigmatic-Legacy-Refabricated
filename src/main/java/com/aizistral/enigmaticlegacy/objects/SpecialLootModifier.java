package com.aizistral.enigmaticlegacy.objects;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.omniconfig.Configuration;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 动态战利品修饰处理器，替代 Forge GlobalLootModifier：
 * 1. 首次开启原版箱子必出莫测之眼；
 * 2. 每名玩家仅可从箱子获取一次灵液瓶；
 * 3. 七咒携带者首次开启末地城宝箱必出天体果实；
 * 4. 可疑方块考古战利品按配置概率替换为大地之心。
 */
public class SpecialLootModifier {
    public static final List<ResourceLocation> SUSPICIOUS_TABLES = ImmutableList.of(
            ResourceLocation.withDefaultNamespace("archaeology/desert_pyramid"),
            ResourceLocation.withDefaultNamespace("archaeology/desert_well"),
            ResourceLocation.withDefaultNamespace("archaeology/ocean_ruin_cold"),
            ResourceLocation.withDefaultNamespace("archaeology/ocean_ruin_warm"),
            ResourceLocation.withDefaultNamespace("archaeology/trail_ruins_common"),
            ResourceLocation.withDefaultNamespace("archaeology/trail_ruins_rare")
    );

    public static Omniconfig.DoubleParameter earthHeartChance;

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("CustomLoot");

        if (builder.config.getSidedType() != Configuration.SidedConfigType.CLIENT) {
            earthHeartChance = builder
                    .comment("The chance for Heart of the Earth to be obtained from suspicious blocks (default is 3%).")
                    .getDouble("EarthHeartChance", 0.03);
        }

        builder.popPrefix();
    }

    public static ObjectArrayList<ItemStack> apply(@Nullable ResourceLocation lootTableId, ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (lootTableId == null || context == null) {
            return generatedLoot;
        }

        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);

        if (entity instanceof ServerPlayer player) {
            if (isVanillaChest(lootTableId)) {
                Item enigmaticEye = BuiltInRegistries.ITEM.getOptional(EnigmaticLegacy.id("enigmatic_eye")).orElse(null);
                if (enigmaticEye != null && OmniconfigHandler.isItemEnabled(enigmaticEye)) {
                    if (!EnigmaticRuntimeHooks.hasPersistentTag(player, "LootedArchitectEye")) {
                        EnigmaticRuntimeHooks.setPersistentBoolean(player, "LootedArchitectEye", true);
                        generatedLoot.add(new ItemStack(enigmaticEye, 1));
                    }
                }

                Item ichorBottle = BuiltInRegistries.ITEM.getOptional(EnigmaticLegacy.id("ichor_bottle")).orElse(null);
                if (ichorBottle != null) {
                    if (EnigmaticRuntimeHooks.hasPersistentTag(player, "LootedIchorBottle")) {
                        generatedLoot.removeIf(stack -> stack.is(ichorBottle));
                    } else if (generatedLoot.stream().anyMatch(stack -> stack.is(ichorBottle))) {
                        EnigmaticRuntimeHooks.setPersistentBoolean(player, "LootedIchorBottle", true);
                    }
                }
            }

            Item astralFruit = BuiltInRegistries.ITEM.getOptional(EnigmaticLegacy.id("astral_fruit")).orElse(null);
            if (astralFruit != null && OmniconfigHandler.isItemEnabled(astralFruit)) {
                if ("minecraft:chests/end_city_treasure".equals(lootTableId.toString())) {
                    if (!EnigmaticRuntimeHooks.hasPersistentTag(player, "LootedFirstEndCityChest")) {
                        EnigmaticRuntimeHooks.setPersistentBoolean(player, "LootedFirstEndCityChest", true);

                        if (EnigmaticRuntimeHooks.isTheCursedOne.test(player)) {
                            generatedLoot.add(new ItemStack(astralFruit, 1));
                        }
                    }
                }
            }

            Item earthHeart = BuiltInRegistries.ITEM.getOptional(EnigmaticLegacy.id("earth_heart")).orElse(null);
            if (earthHeart != null && OmniconfigHandler.isItemEnabled(earthHeart)) {
                if (SUSPICIOUS_TABLES.stream().anyMatch(table -> table.equals(lootTableId))) {
                    if (earthHeartChance != null && context.getRandom().nextDouble() < earthHeartChance.getValue()) {
                        generatedLoot.clear();
                        generatedLoot.add(new ItemStack(earthHeart, 1));
                    }
                }
            }
        }

        return generatedLoot;
    }

    private static boolean isVanillaChest(ResourceLocation lootTableId) {
        return lootTableId.toString().startsWith("minecraft:chests/");
    }
}
