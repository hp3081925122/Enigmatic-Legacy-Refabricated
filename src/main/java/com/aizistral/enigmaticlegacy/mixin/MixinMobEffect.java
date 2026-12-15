package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 在剧毒效果触发持续扣血前标记 EnigmaticEventHandler.isPoisonHurt，防止虚空珍珠等机制误杀。
 */
@Mixin(targets = "net.minecraft.world.effect.PoisonMobEffect")
public class MixinMobEffect {

    @Redirect(
            method = "applyEffectTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private boolean onHurt(LivingEntity entity, DamageSource source, float amount) {
        EnigmaticEventHandler.isPoisonHurt = true;
        try {
            return entity.hurt(source, amount);
        } finally {
            EnigmaticEventHandler.isPoisonHurt = false;
        }
    }
}
