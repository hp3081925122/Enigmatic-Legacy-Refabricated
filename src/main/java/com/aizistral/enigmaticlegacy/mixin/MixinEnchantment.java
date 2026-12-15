package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.items.EldritchPan;
import com.aizistral.enigmaticlegacy.items.InfernalShield;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让饕餮平底锅沿用钻石剑附魔兼容规则，并让炼狱之盾沿用盾牌附魔兼容规则。
 */
@Mixin(Enchantment.class)
public class MixinEnchantment {

    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void onCanEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (stack.getItem() instanceof EldritchPan) {
            info.setReturnValue(((Enchantment) (Object) this).canEnchant(new ItemStack(Items.DIAMOND_SWORD)));
        } else if (stack.getItem() instanceof InfernalShield) {
            info.setReturnValue(((Enchantment) (Object) this).canEnchant(new ItemStack(Items.SHIELD)));
        } else if (stack.getItem() instanceof IBindable
                && ((Enchantment) (Object) this).effects().has(EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "isPrimaryItem", at = @At("HEAD"), cancellable = true)
    private void onIsPrimaryItem(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (stack.getItem() instanceof EldritchPan) {
            info.setReturnValue(((Enchantment) (Object) this).isPrimaryItem(new ItemStack(Items.DIAMOND_SWORD)));
        } else if (stack.getItem() instanceof InfernalShield) {
            info.setReturnValue(((Enchantment) (Object) this).isPrimaryItem(new ItemStack(Items.SHIELD)));
        }
    }
}
