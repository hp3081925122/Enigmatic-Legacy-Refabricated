package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * 血腥勇气徽章（狂战士徽章）：损失的生命值比例越高，攻击伤害、攻击速度、移动速度与伤害减免越高。
 */
public class BerserkEmblem extends ItemBaseCurio implements ICursed {
    public static Omniconfig.DoubleParameter attackDamage;
    public static Omniconfig.DoubleParameter attackSpeed;
    public static Omniconfig.DoubleParameter movementSpeed;
    public static Omniconfig.DoubleParameter damageResistance;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("BerserkEmblem");

        attackDamage = builder
                .comment("Damage increase provided by Emblem of Bloodstained Valor for each missing percent of health. Measured as percentage.")
                .getDouble("DamageBoost", 1);

        attackSpeed = builder
                .comment("Attack speed increase provided by Emblem of Bloodstained Valor for each missing percent of health. Measured as percentage.")
                .getDouble("AttackSpeedBoost", 1);

        movementSpeed = builder
                .comment("Movement speed increase provided by Emblem of Bloodstained Valor for each missing percent of health. Measured as percentage.")
                .getDouble("SpeedBoost", 0.5);

        damageResistance = builder
                .comment("Damage resistance provided by Emblem of Bloodstained Valor for each missing percent of health. Measured as percentage.")
                .getDouble("ResistanceBoost", 0.5);

        builder.popPrefix();
    }

    public BerserkEmblem() {
        super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.EPIC));
    }

    private static final UUID ATTACK_SPEED_UUID = UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7");
    private static final UUID MOVEMENT_SPEED_UUID = UUID.fromString("8d0f778a-8536-41ef-a55c-f180d20a1bf8");

    private Multimap<Attribute, AttributeModifier> createAttributeMap(LivingEntity entity) {
        Multimap<Attribute, AttributeModifier> attributesDefault = HashMultimap.create();

        float missingHealthPool = SuperpositionHandler.getMissingHealthPool(entity);

        attributesDefault.put(Attributes.ATTACK_SPEED, new AttributeModifier(
                ATTACK_SPEED_UUID,
                "enigmaticlegacy:berserk_emblem_attack_speed",
                missingHealthPool * attackSpeed.getValue(),
                AttributeModifier.Operation.MULTIPLY_BASE
        ));
        attributesDefault.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                MOVEMENT_SPEED_UUID,
                "enigmaticlegacy:berserk_emblem_movement_speed",
                missingHealthPool * movementSpeed.getValue(),
                AttributeModifier.Operation.MULTIPLY_BASE
        ));

        return attributesDefault;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm1", ChatFormatting.GOLD, minimizeNumber(attackDamage.getValue()) + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm2", ChatFormatting.GOLD, minimizeNumber(attackSpeed.getValue()) + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm3", ChatFormatting.GOLD, minimizeNumber(movementSpeed.getValue()) + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm4", ChatFormatting.GOLD, minimizeNumber(damageResistance.getValue()) + "%");

            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm5");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm6");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        Player clientPlayer = EnigmaticRuntimeHooks.getClientPlayer.get();
        if (clientPlayer != null) {
            if (SuperpositionHandler.getCurioStack(clientPlayer, this) == stack) {
                float missingPool = SuperpositionHandler.getMissingHealthPool(clientPlayer);
                int percentage = (int) (missingPool * 100F);

                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm7");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm8", ChatFormatting.GOLD, minimizeNumber(attackDamage.getValue() * percentage) + "%");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm9", ChatFormatting.GOLD, minimizeNumber(attackSpeed.getValue() * percentage) + "%");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm10", ChatFormatting.GOLD, minimizeNumber(movementSpeed.getValue() * percentage) + "%");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.berserk_charm11", ChatFormatting.GOLD, minimizeNumber(damageResistance.getValue() * percentage) + "%");
            }
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        ItemLoreHelper.indicateCursedOnesOnly(list);
    }

    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (!entity.level().isClientSide) {
            entity.getAttributes().addTransientAttributeModifiers(this.createAttributeMap(entity));
        }
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (!entity.level().isClientSide) {
            entity.getAttributes().removeAttributeModifiers(this.createAttributeMap(entity));
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (!super.canEquip(stack, slot, entity)) {
            return false;
        }
        return !(entity instanceof Player player) || SuperpositionHandler.isTheCursedOne(player);
    }
}
