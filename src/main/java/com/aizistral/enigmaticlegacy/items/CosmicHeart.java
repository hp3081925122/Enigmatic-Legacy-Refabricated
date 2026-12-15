package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * 寰宇之心：忠实信徒持有时标记祈福状态并展示专属提示。
 */
public class CosmicHeart extends ItemBase {
    public static BiConsumer<ItemStack, Player> blessableHandler = (stack, player) -> {
    };
    public static BiConsumer<ItemStack, List<Component>> tooltipHandler = (stack, tooltip) -> {
    };

    public CosmicHeart() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, EquipmentSlot slot) {
        if (entityIn instanceof Player player && !entityIn.level().isClientSide()) {
            if (SuperpositionHandler.isTheBlessedOne(player)) {
                if (!ItemNBTHelper.getBoolean(stack, "isBelieverBlessed", false)) {
                    ItemNBTHelper.setBoolean(stack, "isBelieverBlessed", true);
                }
            } else {
                if (ItemNBTHelper.getBoolean(stack, "isBelieverBlessed", false)) {
                    ItemNBTHelper.setBoolean(stack, "isBelieverBlessed", false);
                }
            }
        }
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (ItemNBTHelper.getBoolean(stack, "isBelieverBlessed", false)) {
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.blessed1");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.blessed2");
        }
    }
}
