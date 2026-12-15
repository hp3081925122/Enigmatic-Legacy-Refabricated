package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为概率表型时运条件（如燧石、苹果、树苗等）接入饰品额外时运等级。
 */
@Mixin(BonusLevelTableCondition.class)
public class MixinBonusLevelTableCondition {
    @Shadow @Final
    private Holder<Enchantment> enchantment;

    @Unique
    private static final ThreadLocal<LootContext> ENIGMATIC_CONTEXT = new ThreadLocal<>();

    @Inject(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At("HEAD"))
    private void onTestHead(LootContext context, CallbackInfoReturnable<Boolean> info) {
        ENIGMATIC_CONTEXT.set(context);
    }

    @ModifyVariable(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At(value = "STORE"), ordinal = 0)
    private int addCurioFortune(int level) {
        LootContext context = ENIGMATIC_CONTEXT.get();
        if (context != null && this.enchantment.is(Enchantments.FORTUNE)
                && context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof LivingEntity living) {
            return level + SuperpositionHandler.getCurioFortuneLevel(living);
        }
        return level;
    }

    @Inject(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At("RETURN"))
    private void onTestReturn(LootContext context, CallbackInfoReturnable<Boolean> info) {
        ENIGMATIC_CONTEXT.remove();
    }
}
