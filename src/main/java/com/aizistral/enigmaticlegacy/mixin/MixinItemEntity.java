package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.items.EvilEssence;
import com.aizistral.enigmaticlegacy.items.EvilIngot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为掉落物实体中的邪恶精华与邪恶锭挂载爆炸伤害免疫。
 */
@Mixin(ItemEntity.class)
public abstract class MixinItemEntity {

    @Shadow
    public abstract ItemStack getItem();

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void onHurt(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        ItemStack stack = this.getItem();
        if (!stack.isEmpty()) {
            if (stack.getItem() instanceof EvilEssence essence && !essence.canBeHurtBy(source)) {
                info.setReturnValue(false);
            } else if (stack.getItem() instanceof EvilIngot ingot && !ingot.canBeHurtBy(source)) {
                info.setReturnValue(false);
            }
        }
    }
}
