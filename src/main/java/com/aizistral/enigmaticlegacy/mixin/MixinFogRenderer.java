package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.effects.MoltenHeartEffect;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.BlazingCore;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEffects;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 接管岩浆水下视野雾距：持有熔岩之心效果或炽焰核心时显著拓宽岩浆中视距。
 */
@Mixin(FogRenderer.class)
public class MixinFogRenderer {

    @Inject(method = "setupFog", at = @At("RETURN"))
    private static void onSetupFogReturn(Camera camera, FogRenderer.FogMode fogMode, float farPlaneDistance,
                                         boolean shouldCreateFog, float partialTick, CallbackInfo info) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (camera.getFluidInCamera() == FogType.LAVA) {
            if (player.hasEffect(EnigmaticEffects.MOLTEN_HEART)) {
                RenderSystem.setShaderFogStart(0.0F);
                RenderSystem.setShaderFogEnd((float) MoltenHeartEffect.lavafogDensity.getValue());
            } else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE)) {
                RenderSystem.setShaderFogStart(0.0F);
                RenderSystem.setShaderFogEnd((float) BlazingCore.lavafogDensity.getValue());
            }
        }
    }
}
