package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.effects.MoltenHeartEffect;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.BlazingCore;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEffects;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 接管岩浆水下视野雾距：持有熔岩之心效果或炽焰核心时显著拓宽岩浆中视距。
 */
@Mixin(LavaFogEnvironment.class)
public class MixinFogRenderer {

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void onSetupFogReturn(FogData fogData, Camera camera, ClientLevel level,
                                  float renderDistance, DeltaTracker deltaTracker, CallbackInfo info) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.hasEffect(EnigmaticEffects.MOLTEN_HEART)) {
            float end = (float) MoltenHeartEffect.lavafogDensity.getValue();
            fogData.environmentalStart = 0.0F;
            fogData.environmentalEnd = end;
            fogData.skyEnd = end;
            fogData.cloudEnd = end;
        } else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE)) {
            float end = (float) BlazingCore.lavafogDensity.getValue();
            fogData.environmentalStart = 0.0F;
            fogData.environmentalEnd = end;
            fogData.skyEnd = end;
            fogData.cloudEnd = end;
        }
    }
}
