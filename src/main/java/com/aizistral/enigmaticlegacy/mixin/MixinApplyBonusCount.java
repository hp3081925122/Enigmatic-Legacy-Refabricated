package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为矿石与方块掉落计数战利品函数接入饰品（贪婪卷轴/采矿护符/魔方/七咒之戒）的额外时运等级。
 */
@Mixin(ApplyBonusCount.class)
public class MixinApplyBonusCount {
    @Shadow @Final
    private Holder<Enchantment> enchantment;

    @Unique
    private static final ThreadLocal<LootContext> ENIGMATIC_CONTEXT = new ThreadLocal<>();

    @Inject(method = "run", at = @At("HEAD"))
    private void onRunHead(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> info) {
        ENIGMATIC_CONTEXT.set(context);
    }

    @ModifyVariable(method = "run", at = @At(value = "STORE"), ordinal = 0)
    private int addCurioFortune(int level) {
        LootContext context = ENIGMATIC_CONTEXT.get();
        if (context != null && this.enchantment.is(Enchantments.FORTUNE)
                && context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof LivingEntity living) {
            return level + SuperpositionHandler.getCurioFortuneLevel(living);
        }
        return level;
    }

    @Inject(method = "run", at = @At("RETURN"))
    private void onRunReturn(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> info) {
        ENIGMATIC_CONTEXT.remove();
    }
}
