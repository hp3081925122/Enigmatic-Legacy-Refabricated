package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.AvariceScroll;
import com.aizistral.enigmaticlegacy.items.GoldenRing;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 猪灵 AI 联动：
 * 1. 金戒指/贪婪卷轴令猪灵保持中立（替代 Forge makesPiglinsNeutral）；
 * 2. 金戒指可作为猪灵喜爱与以物易物物品；
 * 3. 贪婪卷轴为猪灵以物易物提供至多 3 倍额外产出。
 */
@Mixin(PiglinAi.class)
public class MixinPiglinTasks {
    @Unique
    private static final String AVARICE_SCROLL_TAG = EnigmaticLegacy.MODID + ":avarice_scroll_effect";

    @Unique
    private static void markPiglinWithCondition(Piglin piglin, Player player) {
        if (player != null && piglin != null && SuperpositionHandler.hasCurio(player, EnigmaticItems.AVARICE_SCROLL)) {
            if (!piglin.entityTags().contains(AVARICE_SCROLL_TAG)) {
                piglin.addTag(AVARICE_SCROLL_TAG);
            }
        }
    }

    @Unique
    private static List<ItemStack> distributeExcess(ItemStack stack) {
        List<ItemStack> newStacks = new ArrayList<>();
        while (stack.getCount() > stack.getMaxStackSize()) {
            newStacks.add(stack.split(stack.getMaxStackSize()));
        }
        return newStacks;
    }

    @Inject(method = "isWearingSafeArmor", at = @At("HEAD"), cancellable = true)
    private static void onIsWearingGold(LivingEntity entity, CallbackInfoReturnable<Boolean> info) {
        ItemStack goldenRing = SuperpositionHandler.getCurioStack(entity, EnigmaticItems.GOLDEN_RING);
        if (goldenRing != null && goldenRing.getItem() instanceof GoldenRing ring && ring.makesPiglinsNeutral(entity)) {
            info.setReturnValue(true);
            return;
        }
        ItemStack avariceScroll = SuperpositionHandler.getCurioStack(entity, EnigmaticItems.AVARICE_SCROLL);
        if (avariceScroll != null && avariceScroll.getItem() instanceof AvariceScroll scroll && scroll.makesPiglinsNeutral(entity)) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "isLovedItem", at = @At("HEAD"), cancellable = true)
    private static void onIsLovedItem(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (!stack.isEmpty() && stack.getItem() instanceof GoldenRing ring && ring.isPiglinCurrency(stack)) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "isBarterCurrency", at = @At("HEAD"), cancellable = true)
    private static void onIsBarterCurrency(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (!stack.isEmpty() && stack.getItem() instanceof GoldenRing ring && ring.isPiglinCurrency(stack)) {
            info.setReturnValue(true);
        }
    }

    @Inject(at = @At("RETURN"), method = "pickUpItem")
    private static void onPiglinItemPickup(ServerLevel level, Piglin piglin, ItemEntity itemEntity, CallbackInfo info) {
        UUID ownerID = itemEntity.thrower != null ? itemEntity.thrower.getUUID() : null;
        if (!itemEntity.isAlive() && ownerID != null) {
            markPiglinWithCondition(piglin, level.getPlayerByUUID(ownerID));
        }
    }

    @Inject(at = @At("RETURN"), method = "mobInteract")
    private static void onBarterByHand(ServerLevel level, Piglin piglin, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
        if (info.getReturnValue() == InteractionResult.CONSUME) {
            markPiglinWithCondition(piglin, player);
        }
    }

    @Inject(at = @At("HEAD"), method = "stopHoldingOffHandItem", cancellable = true)
    private static void onPiglinBarter(ServerLevel level, Piglin piglin, boolean repay, CallbackInfo info) {
        ItemStack stack = piglin.getItemInHand(InteractionHand.OFF_HAND);

        if (piglin.level() instanceof ServerLevel && piglin.entityTags().contains(AVARICE_SCROLL_TAG)) {
            piglin.removeTag(AVARICE_SCROLL_TAG);

            if (piglin.isAdult()) {
                boolean isCurrency = stack.is(PiglinAi.BARTERING_ITEM)
                        || (stack.getItem() instanceof GoldenRing ring && ring.isPiglinCurrency(stack));
                if (repay && isCurrency) {
                    info.cancel();

                    piglin.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    List<ItemStack> generatedLoot = PiglinAi.getBarterResponseItems(piglin);
                    List<ItemStack> newStacks = new ArrayList<>();

                    generatedLoot.forEach(lootStack -> {
                        if (lootStack != null && !lootStack.isEmpty()) {
                            double multiplier = EnigmaticEventHandler.THEY_SEE_ME_ROLLIN.nextDouble() * 2.0;
                            int bonusAmount = (int) Math.round(lootStack.getCount() * multiplier);
                            int newCount = lootStack.getCount() + bonusAmount;
                            lootStack.setCount(newCount);

                            newStacks.addAll(distributeExcess(lootStack));
                        }
                    });

                    generatedLoot.addAll(newStacks);
                    PiglinAi.throwItems(piglin, generatedLoot);
                }
            }
        }
    }
}
