package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import com.aizistral.enigmaticlegacy.items.EldritchPan;
import com.aizistral.enigmaticlegacy.items.InfernalShield;
import com.aizistral.enigmaticlegacy.items.TheAcknowledgment;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * 附魔助手联动：
 * 1. 让永恒绑定诅咒触发原版 hasBindingCurse（阻止脱下）；
 * 2. 为饰品（弑魔徽章、七咒之戒）叠加额外抢夺等级；
 * 3. 在附魔台抽选阶段接管 IBindable、启迪之书、饕餮平底锅与炼狱之盾的兼容判定。
 */
@Mixin(EnchantmentHelper.class)
public class MixinEnchantmentHelper {

    @Inject(method = "hasBindingCurse", at = @At("RETURN"), cancellable = true)
    private static void onHasBindingCurse(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (!info.getReturnValue()) {
            if (EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.ETERNAL_BINDING, stack) > 0) {
                info.setReturnValue(true);
            }
        }
    }

    @Inject(method = "getMobLooting", at = @At("RETURN"), cancellable = true)
    private static void onGetMobLooting(LivingEntity entity, CallbackInfoReturnable<Integer> info) {
        int bonus = SuperpositionHandler.getCurioLootingLevel(entity);
        if (bonus > 0) {
            info.setReturnValue(info.getReturnValue() + bonus);
        }
    }

    @Inject(method = "getAvailableEnchantmentResults", at = @At("HEAD"), cancellable = true)
    private static void onGetAvailableEnchantmentResults(int level, ItemStack stack, boolean allowTreasure,
                                                         CallbackInfoReturnable<List<EnchantmentInstance>> info) {
        boolean isBindable = stack.getItem() instanceof IBindable;
        boolean isAck = stack.getItem() instanceof TheAcknowledgment;
        boolean isPan = stack.getItem() instanceof EldritchPan;
        boolean isShield = stack.getItem() instanceof InfernalShield;

        if (!isBindable && !isAck && !isPan && !isShield) {
            return;
        }

        List<EnchantmentInstance> list = new ArrayList<>();
        boolean isBook = stack.is(Items.BOOK);

        for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            if ((enchantment.isTreasureOnly() && !allowTreasure) || !enchantment.isDiscoverable()) {
                continue;
            }

            boolean compatible;
            if (isAck && stack.getItem() instanceof TheAcknowledgment ack) {
                compatible = ack.canApplyAtEnchantingTable(stack, enchantment);
            } else if (isPan) {
                compatible = enchantment.category.canEnchant(Items.DIAMOND_SWORD);
            } else if (isShield) {
                compatible = enchantment.category.canEnchant(Items.SHIELD) || enchantment == Enchantments.UNBREAKING;
            } else if (isBindable && (enchantment == Enchantments.BINDING_CURSE || enchantment == EnigmaticEnchantments.ETERNAL_BINDING)) {
                compatible = true;
            } else {
                compatible = enchantment.category.canEnchant(stack.getItem()) || isBook;
            }

            if (compatible) {
                for (int lvl = enchantment.getMaxLevel(); lvl >= enchantment.getMinLevel(); --lvl) {
                    if (level >= enchantment.getMinCost(lvl) && level <= enchantment.getMaxCost(lvl)) {
                        list.add(new EnchantmentInstance(enchantment, lvl));
                        break;
                    }
                }
            }
        }

        info.setReturnValue(list);
    }
}
