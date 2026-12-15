package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 与 Dark Utilities 睡眠护符联动：七咒携带者无法触发睡眠护符的快速睡眠效果。
 */
@Pseudo
@Mixin(targets = "net.darkhax.darkutils.features.charms.CharmEffects", remap = false)
public class MixinCharmEffects {

    @Inject(method = "applySleepCharmEffect", at = @At("HEAD"), cancellable = true, require = 0)
    private static void onApplySleepCharmEffect(Entity user, ItemStack item, CallbackInfo info) {
        if (user instanceof Player player && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
            info.cancel();
        }
    }
}
