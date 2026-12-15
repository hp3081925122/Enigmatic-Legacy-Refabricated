package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.objects.SpecialLootModifier;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 挂载动态战利品修饰（莫测之眼、灵液瓶限次、天体果实、可疑方块大地之心），替代 Forge GlobalLootModifier。
 */
@Mixin(LootTable.class)
public class MixinLootTable {
    @Unique
    private static final Map<LootTable, ResourceLocation> ENIGMATIC_LOOT_ID_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    @Inject(
            method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
            at = @At("RETURN")
    )
    private void onGetRandomItems(LootContext context, CallbackInfoReturnable<ObjectArrayList<ItemStack>> info) {
        ObjectArrayList<ItemStack> generated = info.getReturnValue();
        if (generated == null || context == null || context.getLevel() == null || context.getLevel().getServer() == null) {
            return;
        }
        LootTable self = (LootTable) (Object) this;
        ResourceLocation tableId = ENIGMATIC_LOOT_ID_CACHE.get(self);
        if (tableId == null) {
            LootDataManager manager = context.getLevel().getServer().getLootData();
            for (ResourceLocation key : manager.getKeys(LootDataType.TABLE)) {
                if (manager.getLootTable(key) == self) {
                    tableId = key;
                    ENIGMATIC_LOOT_ID_CACHE.put(self, key);
                    break;
                }
            }
        }
        if (tableId != null) {
            SpecialLootModifier.apply(tableId, generated, context);
        }
    }
}
