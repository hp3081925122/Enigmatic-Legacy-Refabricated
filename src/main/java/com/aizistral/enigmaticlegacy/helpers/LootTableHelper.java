package com.aizistral.enigmaticlegacy.helpers;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 战利品表兼容辅助类（Fabric 1.21.1 原生支持 LootTableEvents 修改，无 Forge 冻结锁机制，保留无害兼容方法）。
 */
public class LootTableHelper {
    public static void unfreezePlease(LootTable table) {
        // Fabric 环境无需解冻 LootTable
    }

    public static void unfreezePlease(LootPool pool) {
        // Fabric 环境无需解冻 LootPool
    }
}
