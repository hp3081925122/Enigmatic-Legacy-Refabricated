package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.brewing.EnigmaticBrewingRegistry;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 允许玩家在酿造台界面手动/快捷放置与取出自定义药水。
 */
@Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot")
public class MixinBrewingStandPotionSlot {

    @Inject(method = "mayPlaceItem", at = @At("HEAD"), cancellable = true)
    private static void onMayPlaceItem(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (EnigmaticBrewingRegistry.isValidInput(stack)) {
            info.setReturnValue(true);
        }
    }
}
