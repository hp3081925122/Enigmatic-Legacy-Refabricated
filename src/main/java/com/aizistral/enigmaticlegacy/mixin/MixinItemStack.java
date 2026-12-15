package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.items.Insignia;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 保证迷人徽章始终显示其动态染色名称而不会被斜体自定义名称覆盖。
 */
@Mixin(ItemStack.class)
public class MixinItemStack {

    @Inject(method = "getHoverName", at = @At("HEAD"), cancellable = true)
    private void onGetHoverName(CallbackInfoReturnable<Component> info) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.getItem() instanceof Insignia) {
            info.setReturnValue(stack.getItem().getName(stack));
        }
    }
}
