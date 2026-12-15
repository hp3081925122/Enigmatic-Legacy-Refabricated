package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为弩附魔神射手提供弹道基础伤害加成，并为永恒附魔弩箭设为仅创造拾取。
 */
@Mixin(CrossbowItem.class)
public class MixinCrossbowItem {

    @Inject(method = "createProjectile", at = @At("RETURN"))
    private void onCreateProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit,
                                    CallbackInfoReturnable<Projectile> info) {
        Projectile projectile = info.getReturnValue();
        if (projectile instanceof AbstractArrow arrow) {
            int sharpshooter = EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.SHARPSHOOTER, weapon);
            if (sharpshooter > 0) {
                arrow.setBaseDamage(((AccessorAbstractArrowEntity) arrow).getBaseDamageValue() + (0.8 * sharpshooter));
            }

            if (EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.CEASELESS, weapon) > 0) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
        }
    }
}
