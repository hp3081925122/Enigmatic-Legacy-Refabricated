package com.aizistral.etherium.items;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticArmorMaterials;
import com.aizistral.enigmaticlegacy.config.EtheriumConfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.etherium.core.EtheriumUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 以太盔甲：穿戴全套并在低生命值阈值触发减伤护盾。
 */
public class EtheriumArmor extends Item implements ICreativeTabMember {
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[] {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private final ArmorType armorType;

    public EtheriumArmor(ArmorType slot) {
        super(EtheriumUtil.defaultProperties(EtheriumArmor.class)
                .humanoidArmor(EnigmaticArmorMaterials.ETHERIUM, slot)
                .durability(EnigmaticArmorMaterials.getDurabilityForType(slot))
                .fireResistant());
        this.armorType = slot;
    }

    public ArmorType getType() {
        return this.armorType;
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }

    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "enigmaticlegacy:textures/models/armor/unseen_armor.png";
    }

    public static boolean hasFullSet(@Nonnull Player player) {
        if (player == null) {
            return false;
        }

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!(stack.getItem().getClass() == EtheriumArmor.class)) {
                return false;
            }
        }

        return true;
    }

    public static boolean hasShield(@Nonnull Player player) {
        if (player != null) {
            if (hasFullSet(player) && player.getHealth() / player.getMaxHealth()
                    <= EtheriumConfigHandler.instance().getShieldThreshold(player).asMultiplier(false)) {
                return true;
            }
        }

        return false;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flagIn) {
        List<Component> list = new ArrayList<>();
        if (Minecraft.getInstance().hasShiftDown()) {
            EtheriumArmor armor = (EtheriumArmor) stack.getItem();
            if (armor.getType() == ArmorType.HELMET) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumHelmet1");
            } else if (armor.getType() == ArmorType.CHESTPLATE) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumChestplate1");
            } else if (armor.getType() == ArmorType.LEGGINGS) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumLeggings1");
            } else if (armor.getType() == ArmorType.BOOTS) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumBoots1");
            }
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        Player clientPlayer = EnigmaticRuntimeHooks.getClientPlayer.get();
        if ((clientPlayer != null && hasFullSet(clientPlayer))
                || (ItemNBTHelper.verifyExistance(stack, "forceDisplaySetBonus")
                && ItemNBTHelper.getBoolean(stack, "forceDisplaySetBonus", false))) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumArmorSetBonus1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumArmorSetBonus2", ChatFormatting.GOLD,
                    EtheriumConfigHandler.instance().getShieldThreshold(clientPlayer).asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumArmorSetBonus3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumArmorSetBonus4", ChatFormatting.GOLD,
                    EtheriumConfigHandler.instance().getShieldReduction().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumArmorSetBonus5");
        }

        if (stack.isEnchanted()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        }
        list.forEach(tooltipAdder);
    }
}
