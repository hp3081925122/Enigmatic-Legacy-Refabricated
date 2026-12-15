package com.aizistral.enigmaticlegacy.api.items;

import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 多方块范围挖掘工具接口，负责范围开采开关状态持久化与提示音效。
 */
public interface IMultiblockMiningTool {

    default boolean areaEffectsEnabled(Player player, ItemStack stack) {
        return this.areaEffectsAllowed(stack) && (!player.isCrouching() || OmniconfigHandler.disableAOEShiftSuppression.getValue());
    }

    default boolean areaEffectsAllowed(ItemStack stack) {
        if (stack.getItem() instanceof IMultiblockMiningTool) {
            return ItemNBTHelper.getBoolean(stack, "MultiblockEffectsEnabled", true);
        }
        return false;
    }

    default void enableAreaEffects(Player player, ItemStack stack) {
        if (stack.getItem() instanceof IMultiblockMiningTool) {
            ItemNBTHelper.setBoolean(stack, "MultiblockEffectsEnabled", true);
            if (!player.level().isClientSide()) {
                SoundEvent sound = EnigmaticRuntimeHooks.getChargedOnSound.get();
                if (sound != null) {
                    player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2F)));
                }
            }
        }
    }

    default void disableAreaEffects(Player player, ItemStack stack) {
        if (stack.getItem() instanceof IMultiblockMiningTool) {
            ItemNBTHelper.setBoolean(stack, "MultiblockEffectsEnabled", false);
            if (!player.level().isClientSide()) {
                SoundEvent sound = EnigmaticRuntimeHooks.getChargedOffSound.get();
                if (sound != null) {
                    player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2F)));
                }
            }
        }
    }

    default void toggleAreaEffects(Player player, ItemStack stack) {
        if (stack.getItem() instanceof IMultiblockMiningTool) {
            if (this.areaEffectsAllowed(stack)) {
                this.disableAreaEffects(player, stack);
            } else {
                this.enableAreaEffects(player, stack);
            }
        }
    }
}
