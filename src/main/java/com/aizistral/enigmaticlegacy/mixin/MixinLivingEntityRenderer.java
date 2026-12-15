package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.etherium.items.EtheriumArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * 1) 当本地玩家佩戴并启用建筑师徽章铭牌展示时，允许在第三人称/界面中渲染自己的头顶徽章名牌；
 * 2) 在 26.1.2 extractRenderState 阶段将威严之翼、以太护盾与建筑师徽章状态写入 RenderStateDataKey。
 */
@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntityRenderer {

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void onShouldShowName(LivingEntity entity, double distanceToCameraSq, CallbackInfoReturnable<Boolean> info) {
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && mc.player != null) {
            ItemStack insignia = SuperpositionHandler.getCurioStack(mc.player, EnigmaticItems.INSIGNIA);
            if (insignia != null && !insignia.isEmpty() && ItemNBTHelper.getBoolean(insignia, "tagDisplayEnabled", true)) {
                info.setReturnValue(true);
            }
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("RETURN"))
    private void onExtractRenderState(LivingEntity entity, LivingEntityRenderState state, float partialTick,
                                      CallbackInfo info) {
        boolean hasElytra = SuperpositionHandler.hasEnigmaticElytra(entity);
        state.setData(EnigmaticClientHelper.HAS_ENIGMATIC_ELYTRA, hasElytra);
        if (hasElytra) {
            ItemStack elytraStack = SuperpositionHandler.getEnigmaticElytra(entity);
            state.setData(EnigmaticClientHelper.ENIGMATIC_ELYTRA_FOIL, elytraStack != null && elytraStack.hasFoil());
        } else {
            state.setData(EnigmaticClientHelper.ENIGMATIC_ELYTRA_FOIL, false);
        }

        if (entity instanceof Player player) {
            state.setData(EnigmaticClientHelper.HAS_ETHERIUM_SHIELD, EtheriumArmor.hasShield(player));

            ItemStack insignia = SuperpositionHandler.getCurioStack(player, EnigmaticItems.INSIGNIA);
            if (insignia != null && !insignia.isEmpty()) {
                Optional<Component> customName = EnigmaticItems.INSIGNIA.getCustomName(insignia);
                if (customName.isPresent()) {
                    state.setData(EnigmaticClientHelper.INSIGNIA_CUSTOM_NAME, customName.get());
                    state.setData(EnigmaticClientHelper.INSIGNIA_TRUE_NAME, player.getDisplayName());
                    state.setData(EnigmaticClientHelper.INSIGNIA_IS_LOCAL_PLAYER,
                            player == Minecraft.getInstance().player);
                    return;
                }
            }
        } else {
            state.setData(EnigmaticClientHelper.HAS_ETHERIUM_SHIELD, false);
        }

        state.setData(EnigmaticClientHelper.INSIGNIA_CUSTOM_NAME, null);
        state.setData(EnigmaticClientHelper.INSIGNIA_TRUE_NAME, null);
        state.setData(EnigmaticClientHelper.INSIGNIA_IS_LOCAL_PLAYER, false);
    }
}
