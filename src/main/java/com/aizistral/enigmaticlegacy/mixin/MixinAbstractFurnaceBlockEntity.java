package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 监听熔炉燃料消耗事件，在启示录典籍投入燃烧时向最后持有者授予成就进度。
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public class MixinAbstractFurnaceBlockEntity {

    @Redirect(
            method = "consumeFuel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"
            )
    )
    private static void onShrinkFuel(ItemStack fuelStack, int amount) {
        EnigmaticEventHandler.onItemBurnt(fuelStack);
        fuelStack.shrink(amount);
    }
}
