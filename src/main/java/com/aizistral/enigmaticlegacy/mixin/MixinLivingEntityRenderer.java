package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 当本地玩家佩戴并启用建筑师徽章铭牌展示时，允许在第三人称/界面中渲染自己的头顶徽章名牌。
 */
@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntityRenderer {

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void onShouldShowName(LivingEntity entity, CallbackInfoReturnable<Boolean> info) {
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && mc.player != null) {
            ItemStack insignia = SuperpositionHandler.getCurioStack(mc.player, EnigmaticItems.INSIGNIA);
            if (insignia != null && !insignia.isEmpty() && ItemNBTHelper.getBoolean(insignia, "tagDisplayEnabled", true)) {
                info.setReturnValue(true);
            }
        }
    }
}
