package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.quack.IProperShieldUser;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticAttributes;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 生物核心逻辑 Mixin：
 * 承载盾牌举盾判定、水下加速、效果免疫、治疗与击退修正、受击前/中/后伤害管线、死亡掉落拦截及每 tick 更新。
 */
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity extends Entity implements IProperShieldUser {
    @Shadow
    protected ItemStack useItem;

    @Shadow
    protected int useItemRemaining;

    @Shadow
    @Nullable
    protected Player lastHurtByPlayer;

    protected MixinLivingEntity(EntityType<?> type, Level world) {
        super(type, world);
        throw new IllegalStateException("Mixin stub");
    }

    @Shadow
    public abstract boolean isUsingItem();

    @Inject(method = "createLivingAttributes", at = @At("RETURN"))
    private static void onCreateLivingAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> info) {
        if (EnigmaticAttributes.ENTITY_GRAVITY != null) {
            info.getReturnValue().add(EnigmaticAttributes.ENTITY_GRAVITY);
        }
        if (EnigmaticAttributes.BLOCK_REACH != null) {
            info.getReturnValue().add(EnigmaticAttributes.BLOCK_REACH);
        }
    }

    @Inject(method = "isDamageSourceBlocked", at = @At("HEAD"), cancellable = true)
    private void onDamageSourceBlocking(DamageSource source, CallbackInfoReturnable<Boolean> info) {
        if (SuperpositionHandler.onDamageSourceBlocking((LivingEntity) (Object) this, this.useItem, source, info)) {
            info.setReturnValue(true);
        }
    }

    @Override
    public boolean isActuallyReallyBlocking() {
        if (this.isUsingItem() && !this.useItem.isEmpty()) {
            Item item = this.useItem.getItem();
            if (item.getUseAnimation(this.useItem) != UseAnim.BLOCK) {
                return false;
            } else {
                return item.getUseDuration(this.useItem) - this.useItemRemaining >= 0;
            }
        }
        return false;
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void onTick(CallbackInfo info) {
        EnigmaticEventHandler.onLivingTick((LivingEntity) (Object) this);
    }

    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void onCanBeAffected(MobEffectInstance effect, CallbackInfoReturnable<Boolean> info) {
        if (EnigmaticEventHandler.onApplyPotionCanceled((LivingEntity) (Object) this, effect)) {
            info.setReturnValue(false);
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void onHurtHead(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (EnigmaticLegacy.etheriumHandler != null && EnigmaticLegacy.etheriumHandler.onEntityAttacked(self, source)) {
            info.setReturnValue(false);
            return;
        }
        if (EnigmaticEventHandler.onEntityAttacked(self, source, amount)) {
            info.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
    private float modifyLivingHurtAmount(float amount, DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player) {
            return amount;
        }
        float modified = EnigmaticEventHandler.onEntityHurt(self, source, amount);
        if (modified < 0.0F) {
            return -999.0F;
        }
        if (EnigmaticLegacy.etheriumHandler != null) {
            modified = EnigmaticLegacy.etheriumHandler.onEntityHurt(self, source, modified);
        }
        return modified;
    }

    @Inject(
            method = "actuallyHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"
            ),
            cancellable = true
    )
    private void cancelLivingHurtIfBlocked(DamageSource source, float amount, CallbackInfo info) {
        if (amount < 0.0F) {
            info.cancel();
        }
    }

    @Redirect(
            method = "actuallyHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V"
            )
    )
    private void onLivingRecordDamage(CombatTracker tracker, DamageSource source, float finalDamage) {
        EnigmaticEventHandler.onEntityDamaged((LivingEntity) (Object) this, source, finalDamage);
        tracker.recordDamage(source, finalDamage);
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void onLivingDieHead(DamageSource source, CallbackInfo info) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player)) {
            EnigmaticEventHandler.onEntityDeath(self, source);
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void onDropAllDeathLootHead(DamageSource source, CallbackInfo info) {
        EnigmaticEventHandler.beginDropCapture((LivingEntity) (Object) this);
    }

    @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
    private void onDropAllDeathLootReturn(DamageSource source, CallbackInfo info) {
        EnigmaticEventHandler.finishDropCapture((LivingEntity) (Object) this, source);
    }

    @ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
    private float modifyHealAmount(float amount) {
        return EnigmaticEventHandler.onLivingHeal((LivingEntity) (Object) this, amount);
    }

    @ModifyVariable(method = "knockback", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double modifyKnockbackStrength(double strength) {
        return EnigmaticEventHandler.onLivingKnockback((LivingEntity) (Object) this, strength);
    }

    @Redirect(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V",
                    ordinal = 0
            )
    )
    private void modifySwimSpeed(LivingEntity self, float speed, Vec3 travelVector) {
        float finalSpeed = speed;
        if (self.isInWater()) {
            finalSpeed *= EnigmaticEventHandler.getSwimSpeedMultiplier(self);
        }
        self.moveRelative(finalSpeed, travelVector);
    }

    @Inject(method = "getExperienceReward", at = @At("RETURN"), cancellable = true)
    private void onGetExperienceReward(CallbackInfoReturnable<Integer> info) {
        int updated = EnigmaticEventHandler.onExperienceDrop((LivingEntity) (Object) this, this.lastHurtByPlayer, info.getReturnValue());
        info.setReturnValue(updated);
    }
}
