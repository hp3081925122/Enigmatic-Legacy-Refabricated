package com.aizistral.enigmaticlegacy.fabric;

import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotAttributes;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Trinkets 3.7.2 统一饰品兼容层，完整承接原版 Curios 槽位查询、装卸与动态解锁槽位语义。
 */
public final class TrinketsCompat {
    public static final String GROUP_CHEST = "chest";
    public static final String GROUP_HAND = "hand";
    public static final String GROUP_OFFHAND = "offhand";

    public static final String SLOT_CHARM = "charm";
    public static final String SLOT_BACK = "back";
    public static final String SLOT_SPELLSTONE = "spellstone";
    public static final String SLOT_SCROLL = "scroll";
    public static final String SLOT_RING = "ring";

    private TrinketsCompat() {
    }

    /**
     * 将 ResourceLocation 稳定映射为确定性 UUID，供 1.20.1 属性与槽位修饰符复用。
     */
    public static UUID toUuid(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static Optional<TrinketComponent> getComponent(LivingEntity entity) {
        return entity == null ? Optional.empty() : TrinketsApi.getTrinketComponent(entity);
    }

    public static boolean hasTrinket(LivingEntity entity, Item item) {
        return getComponent(entity).map(comp -> comp.isEquipped(item)).orElse(false);
    }

    public static boolean hasTrinket(LivingEntity entity, Predicate<ItemStack> predicate) {
        return getComponent(entity).map(comp -> comp.isEquipped(predicate)).orElse(false);
    }

    public static ItemStack getTrinketStack(LivingEntity entity, Item item) {
        return getComponent(entity)
                .map(comp -> comp.getEquipped(item))
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0).getB())
                .orElse(ItemStack.EMPTY);
    }

    public static ItemStack getTrinketStack(LivingEntity entity, Predicate<ItemStack> predicate) {
        return getComponent(entity)
                .map(comp -> comp.getEquipped(predicate))
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0).getB())
                .orElse(ItemStack.EMPTY);
    }

    public static List<Tuple<SlotReference, ItemStack>> getAllEquipped(LivingEntity entity) {
        return getComponent(entity).map(TrinketComponent::getAllEquipped).orElseGet(List::of);
    }

    public static List<Tuple<SlotReference, ItemStack>> getEquipped(LivingEntity entity, Predicate<ItemStack> predicate) {
        return getComponent(entity).map(comp -> comp.getEquipped(predicate)).orElseGet(List::of);
    }

    /**
     * 获取指定槽位名称下所有 TrinketInventory（支持 Curios 风格的简化槽位名：charm/back/spellstone/scroll/ring）。
     */
    public static List<TrinketInventory> getSlotInventories(LivingEntity entity, String slotName) {
        List<TrinketInventory> result = new ArrayList<>();
        getComponent(entity).ifPresent(comp -> {
            Map<String, Map<String, TrinketInventory>> invMap = comp.getInventory();
            if (SLOT_RING.equals(slotName)) {
                addIfPresent(result, invMap, GROUP_HAND, SLOT_RING);
                addIfPresent(result, invMap, GROUP_OFFHAND, SLOT_RING);
            } else if (SLOT_CHARM.equals(slotName) || SLOT_BACK.equals(slotName)
                    || SLOT_SPELLSTONE.equals(slotName) || SLOT_SCROLL.equals(slotName)) {
                addIfPresent(result, invMap, GROUP_CHEST, slotName);
            } else {
                for (Map<String, TrinketInventory> group : invMap.values()) {
                    TrinketInventory inv = group.get(slotName);
                    if (inv != null) {
                        result.add(inv);
                    }
                }
            }
        });
        return result;
    }

    private static void addIfPresent(List<TrinketInventory> list, Map<String, Map<String, TrinketInventory>> invMap,
                                     String group, String slot) {
        Map<String, TrinketInventory> groupMap = invMap.get(group);
        if (groupMap != null) {
            TrinketInventory inv = groupMap.get(slot);
            if (inv != null) {
                list.add(inv);
            }
        }
    }

    /**
     * 向指定 Trinkets 槽位添加持久化槽位数量修饰符（用于动态解锁 spellstone / scroll 等槽位）。
     */
    public static void addSlotModifier(LivingEntity entity, String group, String slot, ResourceLocation id, double amount) {
        unlockSlot(entity, group, slot, id, amount);
    }

    public static void addSlotModifier(LivingEntity entity, String group, String slot, UUID uuid, String name, double amount) {
        unlockSlot(entity, group, slot, uuid, name, amount);
    }

    /**
     * 若指定槽位尚未存在该解锁修饰符则添加之；返回是否实际新解锁。
     */
    public static boolean unlockSlot(LivingEntity entity, String group, String slot, ResourceLocation id, double amount) {
        return unlockSlot(entity, group, slot, toUuid(id), id.toString(), amount);
    }

    public static boolean unlockSlot(LivingEntity entity, String group, String slot, UUID uuid, String name, double amount) {
        final boolean[] unlocked = {false};
        getComponent(entity).ifPresent(comp -> {
            Map<String, TrinketInventory> groupMap = comp.getInventory().get(group);
            if (groupMap != null) {
                TrinketInventory inv = groupMap.get(slot);
                if (inv != null && !inv.getModifiers().containsKey(uuid)) {
                    inv.addPersistentModifier(new AttributeModifier(uuid, name, amount, AttributeModifier.Operation.ADDITION));
                    unlocked[0] = true;
                }
            }
        });
        return unlocked[0];
    }

    /**
     * 移除指定 Trinkets 槽位的动态数量修饰符。
     */
    public static void removeSlotModifier(LivingEntity entity, String group, String slot, ResourceLocation id) {
        removeSlotModifier(entity, group, slot, toUuid(id));
    }

    public static void removeSlotModifier(LivingEntity entity, String group, String slot, UUID uuid) {
        getComponent(entity).ifPresent(comp -> {
            Map<String, TrinketInventory> groupMap = comp.getInventory().get(group);
            if (groupMap != null) {
                TrinketInventory inv = groupMap.get(slot);
                if (inv != null) {
                    inv.removeModifier(uuid);
                }
            }
        });
    }

    /**
     * 向 Multimap 写入饰品附带的额外槽位修饰符（供佩戴时临时增槽，如咒戒/护符等）。
     */
    public static void putTransientSlotBonus(
            Multimap<Attribute, AttributeModifier> map,
            String groupAndSlot,
            UUID uuid,
            double amount
    ) {
        SlotAttributes.addSlotModifier(map, groupAndSlot, uuid, amount, AttributeModifier.Operation.ADDITION);
    }

    public static void putTransientSlotBonus(
            Multimap<Attribute, AttributeModifier> map,
            String groupAndSlot,
            ResourceLocation id,
            double amount
    ) {
        SlotAttributes.addSlotModifier(map, groupAndSlot, toUuid(id), amount, AttributeModifier.Operation.ADDITION);
    }
}
