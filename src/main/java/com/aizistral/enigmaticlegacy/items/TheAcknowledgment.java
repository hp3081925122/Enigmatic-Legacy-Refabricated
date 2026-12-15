package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.PatchouliAPI;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * 启迪之书（鸣谢之书）：Patchouli 模组百科指南，同时具备武器攻击属性、灼烧击中及特定附魔过滤机制。
 */
public class TheAcknowledgment extends ItemBase {
    private static final ResourceLocation BOOK_ID = EnigmaticLegacy.id("the_acknowledgment");
    private boolean allowAllEnchantments = false;

    protected TheAcknowledgment(Properties props, String name, double attackDamage, double attackSpeed) {
        super(props.attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()));
    }

    public TheAcknowledgment() {
        this(getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1), BOOK_ID.getPath(), 3.5, -2.1);
    }

    public static boolean isOpen() {
        return BOOK_ID.equals(PatchouliAPI.get().getOpenBookGui());
    }

    public static Component getEdition() {
        return PatchouliAPI.get().getSubtitle(BOOK_ID);
    }

    public static Component getTitle(ItemStack stack) {
        Component title = stack.getHoverName();

        String akashicTomeNBT = "akashictome:displayName";
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && customData.contains(akashicTomeNBT)) {
            title = Component.literal(customData.copyTag().getString(akashicTomeNBT));
        }

        return title;
    }

    protected void setAllowAllEnchantments(boolean allowAllEnchantments) {
        this.allowAllEnchantments = allowAllEnchantments;
    }

    public boolean isAllowAllEnchantments() {
        return this.allowAllEnchantments;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.igniteForSeconds(4);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public int getEnchantmentValue() {
        return 24;
    }

    @Nonnull
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player instanceof ServerPlayer playerMP) {
            PatchouliAPI.get().openBookGUI(playerMP, BOOK_ID);
        }

        return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
    }

    /**
     * 供第 6 阶段铁砧 Mixin 检查附魔书是否适用于该书。
     */
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        ItemEnchantments stored = book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (this.allowAllEnchantments) {
            for (Holder<Enchantment> holder : stored.keySet()) {
                if (holder.is(Enchantments.UNBREAKING)) {
                    return false;
                }
            }
            return !stored.isEmpty();
        }

        if (stored.size() == 1) {
            for (Holder<Enchantment> holder : stored.keySet()) {
                if (holder.is(Enchantments.BANE_OF_ARTHROPODS)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    /**
     * 供第 6 阶段附魔台 Mixin 过滤允许附魔列表。
     */
    public boolean canApplyAtEnchantingTable(ItemStack stack, Holder<Enchantment> enchantment) {
        if (this.allowAllEnchantments) {
            return !enchantment.is(Enchantments.UNBREAKING);
        }
        return enchantment.is(Enchantments.BANE_OF_ARTHROPODS);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theAcknowledgment1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.theAcknowledgment2");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }
}
