package com.aizistral.enigmaticlegacy.api.items;

import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 可受七咒污化状态影响的物品接口。
 */
public interface ITaintable {

    default void handleTaintable(ItemStack stack, Player player) {
        if (EnigmaticRuntimeHooks.isTheCursedOne.test(player)) {
            if (!ItemNBTHelper.getBoolean(stack, "isTainted", false)) {
                ItemNBTHelper.setBoolean(stack, "isTainted", true);
            }
        } else {
            if (ItemNBTHelper.getBoolean(stack, "isTainted", false)) {
                ItemNBTHelper.setBoolean(stack, "isTainted", false);
            }
        }
    }

    default boolean isTainted(ItemStack stack) {
        return ItemNBTHelper.getBoolean(stack, "isTainted", false);
    }
}
