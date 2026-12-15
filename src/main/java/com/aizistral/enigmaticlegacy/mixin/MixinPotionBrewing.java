package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.brewing.EnigmaticBrewingRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 扩展原版 PotionBrewing，接入全部 Enigmatic Legacy 进阶/终极药水与回城/扭曲药水酿造配方。
 */
@Mixin(PotionBrewing.class)
public class MixinPotionBrewing {

    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private static void onIsIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (EnigmaticBrewingRegistry.isIngredient(stack)) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private static void onHasMix(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<Boolean> info) {
        if (EnigmaticBrewingRegistry.hasOutput(input, ingredient)) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private static void onMix(ItemStack ingredient, ItemStack input, CallbackInfoReturnable<ItemStack> info) {
        ItemStack out = EnigmaticBrewingRegistry.getOutput(input, ingredient);
        if (!out.isEmpty()) {
            info.setReturnValue(out);
        }
    }
}
