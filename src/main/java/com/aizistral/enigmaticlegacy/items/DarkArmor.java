package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseArmor;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nonnull;

/**
 * 未启用的暗黑护甲占位实现（保留自上游并从创造标签页隐藏）。
 */
public class DarkArmor extends ItemBaseArmor {
    public final String TEXTURE = EnigmaticLegacy.MODID + ":textures/models/armor/dark_armor.png";

    public DarkArmor(Holder<ArmorMaterial> materialIn, ArmorItem.Type slot) {
        super(materialIn, slot, ItemBaseArmor.getDefaultProperties().rarity(Rarity.RARE).fireResistant());
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return null;
    }

    @Nonnull
    @Override
    public final String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return this.TEXTURE;
    }
}
