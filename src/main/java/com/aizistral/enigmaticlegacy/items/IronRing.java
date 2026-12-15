package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/**
 * 铁戒指：提供 +1 基础护甲值加成。
 */
public class IronRing extends ItemBaseCurio {

    public IronRing() {
        super(ItemBaseCurio.getDefaultProperties());
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier slotIdentifier) {
        Multimap<Holder<Attribute>, AttributeModifier> atts = HashMultimap.create();
        atts.put(Attributes.ARMOR, new AttributeModifier(slotIdentifier.withSuffix("_armor"), 1.0, AttributeModifier.Operation.ADD_VALUE));

        return atts;
    }
}
