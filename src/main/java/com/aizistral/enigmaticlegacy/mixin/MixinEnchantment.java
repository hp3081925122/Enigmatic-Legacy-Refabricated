package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.items.EldritchPan;
import com.aizistral.enigmaticlegacy.items.InfernalShield;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.BindingCurseEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让饕餮平底锅沿用钻石剑附魔兼容规则，炼狱之盾沿用盾牌附魔兼容规则，并允许 IBindable 接受绑定诅咒。
 */
@Mixin(Enchantment.class)
public class MixinEnchantment {

    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void onCanEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        Enchantment self = (Enchantment) (Object) this;
        if (stack.getItem() instanceof EldritchPan) {
            info.setReturnValue(self.canEnchant(new ItemStack(Items.DIAMOND_SWORD)));
        } else if (stack.getItem() instanceof InfernalShield) {
            info.setReturnValue(self.canEnchant(new ItemStack(Items.SHIELD)));
        } else if (stack.getItem() instanceof IBindable
                && (self instanceof BindingCurseEnchantment || self == EnigmaticEnchantments.ETERNAL_BINDING)) {
            info.setReturnValue(true);
        }
    }
}
