package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 监听合成结果取出回调，替代 Forge PlayerEvent.ItemCraftedEvent 以触发转写音效等反馈。
 */
@Mixin(ResultSlot.class)
public class MixinResultSlot {
    @Shadow @Final
    private CraftingContainer craftSlots;

    @Shadow @Final
    private Player player;

    @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
    private void onCheckTakeAchievements(ItemStack stack, CallbackInfo info) {
        EnigmaticEventHandler.onItemCrafted(this.player, this.craftSlots, stack);
    }
}
