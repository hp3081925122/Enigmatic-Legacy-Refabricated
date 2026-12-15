package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import javax.annotation.Nonnull;

/**
 * 模组基础盔甲基类（26.1.2 适配 humanoidArmor 属性组件与 ArmorType）。
 */
public abstract class ItemBaseArmor extends Item implements ICreativeTabMember {
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[] {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private final ArmorType armorType;

    public ItemBaseArmor(ArmorMaterial materialIn, ArmorType slot, Properties builder) {
        super(EnigmaticItems.attachPendingId(builder.humanoidArmor(materialIn, slot)));
        this.armorType = slot;
    }

    public ItemBaseArmor(ArmorMaterial materialIn, ArmorType slot) {
        this(materialIn, slot, ItemBaseArmor.getDefaultProperties());
    }

    public ArmorType getType() {
        return this.armorType;
    }

    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return EnigmaticLegacy.MODID + ":textures/models/armor/unseen_armor.png";
    }

    public boolean hasFullSet(@Nonnull Player player) {
        if (player == null) {
            return false;
        }

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!(stack.getItem().getClass() == this.getClass())) {
                return false;
            }
        }

        return true;
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }

    public static Properties getDefaultProperties() {
        Properties props = new Item.Properties();
        props.stacksTo(1);
        props.rarity(Rarity.COMMON);
        return props;
    }
}
