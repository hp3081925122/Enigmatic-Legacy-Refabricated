package com.aizistral.enigmaticlegacy.effects;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.omniconfig.Configuration;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.ImmutableList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * 熔岩之心效果：免疫岩浆/火焰/炽热方块伤害，并在客户端优化岩浆视野。
 */
public class MoltenHeartEffect extends MobEffect {
    private static final List<ResourceKey<DamageType>> IMMUNITIES = ImmutableList.of(
            DamageTypes.LAVA, DamageTypes.IN_FIRE, DamageTypes.ON_FIRE, DamageTypes.HOT_FLOOR
    );

    public static Omniconfig.DoubleParameter lavafogDensity;

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("MoltenHeart");

        if (builder.config.getSidedType() == Configuration.SidedConfigType.CLIENT) {
            lavafogDensity = builder
                    .comment("Controls how obscured your vision is in lava when Molten Heart effect is active. Higher value equals more visibility.")
                    .max(1024)
                    .clientOnly()
                    .getDouble("LavaDensity", 6);
        }

        builder.popPrefix();
    }

    public MoltenHeartEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF28E0C);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity living, int amplifier) {
        if (living.isOnFire()) {
            living.clearFire();
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    public boolean providesImmunity(DamageSource source) {
        return IMMUNITIES.stream().anyMatch(source::is);
    }
}
