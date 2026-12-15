package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 金戒指：提供 +1 幸运值、使猪灵中立并可作猪灵交易货币（第 6 阶段 PiglinAi Mixin 挂载）。
 */
public class GoldenRing extends ItemBaseCurio {

    public GoldenRing() {
        super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.UNCOMMON));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Minecraft.getInstance().hasShiftDown()) {
            Player clientPlayer = EnigmaticRuntimeHooks.getClientPlayer.get();
            if (clientPlayer != null && SuperpositionHandler.isTheCursedOne(clientPlayer)) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.goldenRing1Cursed");
            } else {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.goldenRing1");
            }
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier slotIdentifier) {
        Multimap<Holder<Attribute>, AttributeModifier> attributes = HashMultimap.create();
        attributes.put(Attributes.LUCK, new AttributeModifier(
                slotIdentifier.withSuffix("_luck"),
                1.0,
                AttributeModifier.Operation.ADD_VALUE
        ));

        return attributes;
    }

    public boolean makesPiglinsNeutral(LivingEntity wearer) {
        return true;
    }

    public boolean isPiglinCurrency(ItemStack stack) {
        return true;
    }
}
