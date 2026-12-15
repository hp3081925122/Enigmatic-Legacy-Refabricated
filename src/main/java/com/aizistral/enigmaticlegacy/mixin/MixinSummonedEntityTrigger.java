package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.events.SummonedEntityEvent;
import net.minecraft.advancements.critereon.SummonedEntityTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在玩家召唤实体（如凋灵/铁傀儡）触发进步判据时派发 Fabric SummonedEntityEvent。
 */
@Mixin(SummonedEntityTrigger.class)
public class MixinSummonedEntityTrigger {

    @Inject(method = "trigger", at = @At("HEAD"))
    private void onTrigger(ServerPlayer player, Entity entity, CallbackInfo info) {
        SummonedEntityEvent.EVENT.invoker().onSummonedEntity(new SummonedEntityEvent(player, entity));
    }
}
