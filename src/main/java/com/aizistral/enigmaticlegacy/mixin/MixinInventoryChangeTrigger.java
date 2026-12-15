package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.triggers.CursedInventoryChangedTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 玩家背包变更时，同步向七咒携带者触发自定义的诅咒物品背包进度触发器。
 */
@Mixin(InventoryChangeTrigger.class)
public class MixinInventoryChangeTrigger {

    @Inject(
            method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD")
    )
    private void onTrigger(ServerPlayer player, Inventory inventory, ItemStack stack, CallbackInfo info) {
        if (SuperpositionHandler.isTheCursedOne(player)) {
            CursedInventoryChangedTrigger.INSTANCE.trigger(player, inventory, stack);
        }
    }
}
