package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.api.events.EndPortalActivatedEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 监听末影之眼激活末地传送门框架全服事件并派发 EndPortalActivatedEvent。
 */
@Mixin(EnderEyeItem.class)
public class MixinEnderEyeItem {
    @Unique
    private UseOnContext lastContext;

    @Inject(method = "useOn", at = @At("HEAD"))
    private void onUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> info) {
        this.lastContext = context;
    }

    @Redirect(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;globalLevelEvent(ILnet/minecraft/core/BlockPos;I)V"
            )
    )
    private void globalEvent(Level level, int id, BlockPos pos, int data) {
        if (this.lastContext != null) {
            EndPortalActivatedEvent.EVENT.invoker()
                    .onEndPortalActivated(new EndPortalActivatedEvent(this.lastContext.getPlayer(), pos));
        }

        level.globalLevelEvent(id, pos, data);
    }

    @Inject(method = "useOn", at = @At("RETURN"))
    private void onUseOnReturn(UseOnContext context, CallbackInfoReturnable<InteractionResult> info) {
        this.lastContext = null;
    }
}
