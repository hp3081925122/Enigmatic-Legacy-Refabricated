package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nonnull;

/**
 * 模组基础盔甲基类（客户端模型渲染由第 7 阶段 Fabric ArmorRenderer 挂载）。
 */
public abstract class ItemBaseArmor extends ArmorItem implements ICreativeTabMember {

    public ItemBaseArmor(Holder<ArmorMaterial> materialIn, ArmorItem.Type slot, Properties builder) {
        super(materialIn, slot, builder);
    }

    public ItemBaseArmor(Holder<ArmorMaterial> materialIn, ArmorItem.Type slot) {
        this(materialIn, slot, ItemBaseArmor.getDefaultProperties());
    }

    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return EnigmaticLegacy.MODID + ":textures/models/armor/unseen_armor.png";
    }

    public boolean hasFullSet(@Nonnull Player player) {
        if (player == null) {
            return false;
        }

        for (ItemStack stack : player.getArmorSlots()) {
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
