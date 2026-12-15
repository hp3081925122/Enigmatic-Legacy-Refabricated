package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 佩戴星云之眼或魔方时，免疫末影珍珠落地自伤（替代 Forge EntityTeleportEvent.EnderPearl）。
 */
@Mixin(ThrownEnderpearl.class)
public abstract class MixinThrownEnderpearl extends ThrowableItemProjectile {

    protected MixinThrownEnderpearl() {
        super(null, null);
        throw new IllegalStateException("Mixin stub");
    }

    @ModifyArg(
            method = "onHit",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            ),
            index = 2
    )
    private float enigmaticlegacy$modifyPearlDamage(float amount) {
        if (this.getOwner() instanceof Player player) {
            if (SuperpositionHandler.hasCurio(player, EnigmaticItems.EYE_OF_NEBULA)
                    || SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
                return 0.0F;
            }
        }
        return amount;
    }
}
