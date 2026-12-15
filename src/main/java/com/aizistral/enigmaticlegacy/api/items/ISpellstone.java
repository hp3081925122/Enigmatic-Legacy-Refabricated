package com.aizistral.enigmaticlegacy.api.items;

import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 魔石饰品统一接口，提供主动技能触发入口。
 */
public interface ISpellstone {

    default void triggerActiveAbility(Level world, ServerPlayer player, ItemStack stack) {
        if (EnigmaticRuntimeHooks.hasSpellstoneCooldown.test(player)) {
            return;
        }
    }
}
