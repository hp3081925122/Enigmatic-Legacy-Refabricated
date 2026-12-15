package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.quack.IEntityPersistentData;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.monster.Shulker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 拦截被末影杀手封禁传送的潜影贝瞬移行为。
 */
@Mixin(Shulker.class)
public abstract class MixinShulker extends AbstractGolem {

    protected MixinShulker() {
        super(null, null);
        throw new IllegalStateException("Mixin stub");
    }

    @Inject(method = "teleportSomewhere", at = @At("HEAD"), cancellable = true)
    private void onTeleportSomewhere(CallbackInfoReturnable<Boolean> info) {
        if (((IEntityPersistentData) this).enigmaticlegacy$getPersistentData().contains("ELTeleportBlock")) {
            info.setReturnValue(false);
        }
    }
}
