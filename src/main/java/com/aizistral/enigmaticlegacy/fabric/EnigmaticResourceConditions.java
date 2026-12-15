package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * 注册 Fabric 资源加载条件 enigmaticlegacy:is_enabled，对应原版 81 个配方的开关条件。
 */
public final class EnigmaticResourceConditions {
    private static volatile Predicate<ResourceLocation> itemEnabledPredicate = id -> true;

    public static final ResourceConditionType<IsEnabledCondition> IS_ENABLED = ResourceConditionType.create(
            EnigmaticLegacy.id("is_enabled"),
            IsEnabledCondition.CODEC
    );

    private EnigmaticResourceConditions() {
    }

    public static void setItemEnabledPredicate(Predicate<ResourceLocation> predicate) {
        itemEnabledPredicate = predicate == null ? id -> true : predicate;
    }

    public static void init() {
        ResourceConditions.register(IS_ENABLED);
    }

    public record IsEnabledCondition(ResourceLocation item) implements ResourceCondition {
        public static final MapCodec<IsEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        ResourceLocation.CODEC.fieldOf("item").forGetter(IsEnabledCondition::item)
                ).apply(instance, IsEnabledCondition::new)
        );

        @Override
        public ResourceConditionType<?> getType() {
            return IS_ENABLED;
        }

        @Override
        public boolean test(@Nullable HolderLookup.Provider registryLookup) {
            return itemEnabledPredicate.test(this.item);
        }
    }
}
