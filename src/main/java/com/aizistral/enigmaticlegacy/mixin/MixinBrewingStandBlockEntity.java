package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.brewing.EnigmaticBrewingRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 允许漏斗与容器交互向酿造台药水槽位放入 Enigmatic Legacy 自定义药水瓶。
 */
@Mixin(BrewingStandBlockEntity.class)
public class MixinBrewingStandBlockEntity {

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void onCanPlaceItem(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (slot >= 0 && slot < 3 && EnigmaticBrewingRegistry.isValidInput(stack)) {
            info.setReturnValue(true);
        }
    }
}
