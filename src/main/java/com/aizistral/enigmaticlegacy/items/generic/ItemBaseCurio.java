package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import eu.pb4.trinkets.api.TrinketDropRule;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.function.BiConsumer;

/**
 * 模组 Trinkets Updated 4.0.1 饰品统一基类，提供默认佩戴限制、属性修饰符桥接、掉落规则与绑定诅咒兼容。
 */
public abstract class ItemBaseCurio extends ItemBase implements TrinketCallback, IBindable {

    public ItemBaseCurio() {
        this(getDefaultProperties());
    }

    public ItemBaseCurio(Properties props) {
        super(props);
    }

    @Override
    public void onEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        // 默认无额外装备回调
    }

    @Override
    public void onUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        // 默认无额外卸下回调
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        // 默认无每 tick 更新逻辑
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level worldIn, Player playerIn) {
        // 默认无合成后回调
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
        return true;
    }

    @Override
    public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return !SuperpositionHandler.hasCurio(entity, this);
    }

    @Override
    public boolean canUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return true;
    }

    @Override
    public TrinketDropRule getDropRule(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return TrinketDropRule.DEFAULT;
    }

    /**
     * 供子类统一覆写的饰品属性修饰符钩子，自动转发至 Trinkets Updated 4.0.1 的 forEachTrinketModifier。
     */
    public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier slotIdentifier) {
        return HashMultimap.create();
    }

    @Override
    public void forEachTrinketModifier(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier slotIdentifier,
                                       BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = this.getModifiers(stack, slot, entity, slotIdentifier);
        if (modifiers != null && !modifiers.isEmpty()) {
            modifiers.forEach(consumer);
        }
    }

    public static Properties getDefaultProperties() {
        Properties props = new Item.Properties();
        props.stacksTo(1);
        props.rarity(Rarity.COMMON);
        return props;
    }

    /**
     * 供铁砧 Mixin 判定：允许纯绑定诅咒附魔书应用至饰品。
     */
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        ItemEnchantments stored = book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (stored.size() == 1) {
            for (Holder<Enchantment> holder : stored.keySet()) {
                if (holder.is(Enchantments.BINDING_CURSE)) {
                    return true;
                }
            }
        }
        return false;
    }
}
