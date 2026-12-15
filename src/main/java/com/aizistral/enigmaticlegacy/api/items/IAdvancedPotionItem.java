package com.aizistral.enigmaticlegacy.api.items;

/**
 * 进阶药水物品标记接口（普通进阶药水 / 终极进阶药水）。
 */
public interface IAdvancedPotionItem {

    enum PotionType {
        COMMON, ULTIMATE
    }

    PotionType getPotionType();
}
