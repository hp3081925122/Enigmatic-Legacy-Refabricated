package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 处于荒芜之戒抑制范围内时阻止村民召唤铁傀儡。
 */
@Mixin(Villager.class)
public abstract class MixinVillager extends AbstractVillager {

    public MixinVillager() {
        super(null, null);
        throw new IllegalStateException("Mixin stub");
    }

    @Inject(method = "spawnGolemIfNeeded", at = @At("HEAD"), cancellable = true)
    private void onGolemCreation(ServerLevel level, long gameTime, int villagersRequired, CallbackInfo info) {
        if (EnigmaticEventHandler.DESOLATION_BOXES.values().stream().anyMatch(this.getBoundingBox()::intersects)) {
            info.cancel();
        }
    }
}
