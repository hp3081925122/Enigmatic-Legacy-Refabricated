package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.hoglin.HoglinAi;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * 携带动物伴侣指南的玩家免疫疣猪兽的主动索敌攻击。
 */
@Mixin(HoglinAi.class)
public class MixinHoglinTasks {

    @Inject(at = @At("RETURN"), method = "findNearestValidAttackTarget", cancellable = true)
    private static void onHoglinShallAttack(ServerLevel level, Hoglin hoglin, CallbackInfoReturnable<Optional<? extends LivingEntity>> info) {
        Optional<? extends LivingEntity> returnedTarget = info.getReturnValue();

        if (returnedTarget.isPresent() && returnedTarget.get() instanceof Player returnedPlayer) {
            if (SuperpositionHandler.hasItem(returnedPlayer, EnigmaticItems.ANIMAL_GUIDEBOOK)) {
                info.setReturnValue(Optional.empty());
            }
        }
    }
}
