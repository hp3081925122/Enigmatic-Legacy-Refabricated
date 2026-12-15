package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.items.InfernalShield;
import com.aizistral.enigmaticlegacy.objects.RegisteredMeleeAttack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 玩家核心逻辑 Mixin：
 * 1. 炼狱之盾免除破盾失能；
 * 2. 采矿速度与水下/浮空挖掘加成；
 * 3. 近战蓄力强度的精确记录；
 * 4. 永恒附魔弩箭弹药补给；
 * 5. 玩家专属 actuallyHurt 伤血/吸血/反伤/以太护盾事件流与死亡记录。
 */
@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity {

    protected MixinPlayer(EntityType<? extends LivingEntity> type, Level world) {
        super(type, world);
        throw new IllegalStateException("Mixin stub");
    }

    @Inject(method = "blockUsingItem", at = @At("HEAD"), cancellable = true)
    private void onDisableShield(ServerLevel level, LivingEntity attacker, CallbackInfo info) {
        if (this.useItem != null && this.useItem.getItem() instanceof InfernalShield) {
            info.cancel();
        }
    }

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void onGetDestroySpeed(BlockState state, CallbackInfoReturnable<Float> info) {
        float modified = EnigmaticEventHandler.onBreakSpeed((Player) (Object) this, info.getReturnValue());
        info.setReturnValue(modified);
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void onAttackEntity(Entity target, CallbackInfo info) {
        Player self = (Player) (Object) this;
        if (!self.level().isClientSide()) {
            RegisteredMeleeAttack.registerAttack(self);
        }
    }

    @Inject(method = "getProjectile", at = @At("RETURN"), cancellable = true)
    private void onGetProjectile(ItemStack weapon, CallbackInfoReturnable<ItemStack> info) {
        ItemStack modified = EnigmaticEventHandler.onGetProjectile(weapon, info.getReturnValue());
        if (modified != null) {
            info.setReturnValue(modified);
        }
    }

    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
    private float modifyPlayerHurtAmount(float amount, ServerLevel level, DamageSource source) {
        Player self = (Player) (Object) this;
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
                    target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"
            ),
            cancellable = true
    )
    private void cancelPlayerHurtIfBlocked(ServerLevel level, DamageSource source, float amount, CallbackInfo info) {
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
    private void onPlayerRecordDamage(CombatTracker tracker, DamageSource source, float finalDamage) {
        EnigmaticEventHandler.onEntityDamaged((Player) (Object) this, source, finalDamage);
        tracker.recordDamage(source, finalDamage);
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void onPlayerDieHead(DamageSource source, CallbackInfo info) {
        Player self = (Player) (Object) this;
        EnigmaticEventHandler.onEntityDeath(self, source);
    }
}
