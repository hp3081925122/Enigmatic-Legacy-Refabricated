package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import com.aizistral.enigmaticlegacy.items.EldritchPan;
import com.aizistral.enigmaticlegacy.items.InfernalShield;
import com.aizistral.enigmaticlegacy.items.TheAcknowledgment;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 附魔助手联动：
 * 1. 让永恒绑定诅咒触发原版 PREVENT_ARMOR_CHANGE（等效于原版绑定诅咒阻止脱下）；
 * 2. 为饰品（弑魔徽章、七咒之戒）叠加额外抢夺等级；
 * 3. 在附魔台抽选阶段接管 IBindable、启迪之书、饕餮平底锅与炼狱之盾的兼容判定。
 */
@Mixin(EnchantmentHelper.class)
public class MixinEnchantmentHelper {

    @Inject(method = "has", at = @At("RETURN"), cancellable = true)
    private static void onHasEffectComponent(ItemStack stack, DataComponentType<?> component,
                                             CallbackInfoReturnable<Boolean> info) {
        if (!info.getReturnValue() && component == EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) {
            if (EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.ETERNAL_BINDING, stack) > 0) {
                info.setReturnValue(true);
            }
        }
    }

    @Inject(method = "getEnchantmentLevel", at = @At("RETURN"), cancellable = true)
    private static void onGetEnchantmentLevel(Holder<Enchantment> enchantment, LivingEntity entity,
                                              CallbackInfoReturnable<Integer> info) {
        if (enchantment.is(Enchantments.LOOTING)) {
            int bonus = SuperpositionHandler.getCurioLootingLevel(entity);
            if (bonus > 0) {
                info.setReturnValue(info.getReturnValue() + bonus);
            }
        }
    }

    @Inject(method = "getAvailableEnchantmentResults", at = @At("HEAD"), cancellable = true)
    private static void onGetAvailableEnchantmentResults(int level, ItemStack stack,
                                                         Stream<Holder<Enchantment>> possibleEnchantments,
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

        possibleEnchantments.filter(holder -> {
            Enchantment ench = holder.value();
            if (isAck && stack.getItem() instanceof TheAcknowledgment ack) {
                return ack.canApplyAtEnchantingTable(stack, holder);
            }
            if (isPan) {
                return ench.canEnchant(new ItemStack(Items.DIAMOND_SWORD)) && ench.isPrimaryItem(new ItemStack(Items.DIAMOND_SWORD));
            }
            if (isShield) {
                return ench.canEnchant(new ItemStack(Items.SHIELD)) || holder.is(Enchantments.UNBREAKING);
            }
            if (isBindable && (holder.is(Enchantments.BINDING_CURSE) || holder.is(EnigmaticEnchantments.ETERNAL_BINDING))) {
                return true;
            }
            return ench.isPrimaryItem(stack) || isBook;
        }).forEach(holder -> {
            Enchantment enchantment = holder.value();
            for (int lvl = enchantment.getMaxLevel(); lvl >= enchantment.getMinLevel(); --lvl) {
                if (level >= enchantment.getMinCost(lvl) && level <= enchantment.getMaxCost(lvl)) {
                    list.add(new EnchantmentInstance(holder, lvl));
                    break;
                }
            }
        });

        info.setReturnValue(list);
    }
}
