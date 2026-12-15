package com.aizistral.etherium.core;

import com.aizistral.enigmaticlegacy.objects.Perhaps;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;

/**
 * 以太套件配置抽象接口，向以太装备与工具提供统一的属性、冷却与矿镐挖掘范围配置。
 */
public interface IEtheriumConfig {

    Ingredient getRepairMaterial();

    CreativeModeTab getCreativeTab();

    String getOwnerMod();

    Holder<ArmorMaterial> getArmorMaterial();

    Tier getToolMaterial();

    Perhaps getShieldThreshold(@Nullable Player player);

    Perhaps getShieldReduction();

    boolean disableAOEShiftInhibition();

    SoundEvent getAOESoundOn();

    SoundEvent getAOESoundOff();

    SoundEvent getShieldTriggerSound();

    int getAxeMiningVolume();

    int getScytheMiningVolume();

    int getPickaxeMiningRadius();

    int getPickaxeMiningDepth();

    int getShovelMiningRadius();

    int getShovelMiningDepth();

    int getSwordCooldown();

    int getAOEBoost(@Nullable Player player);

    void knockBack(LivingEntity entityIn, float strength, double xRatio, double zRatio);

    boolean isStandalone();
}
