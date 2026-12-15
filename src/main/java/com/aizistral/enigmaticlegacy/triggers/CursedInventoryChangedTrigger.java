package com.aizistral.enigmaticlegacy.triggers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.IEldritch;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;

/**
 * 诅咒/异端物品背包变更成就触发器：包含 IEldritch 物品的“受青睐者”权限检测。
 */
public class CursedInventoryChangedTrigger extends SimpleCriterionTrigger<CursedInventoryChangedTrigger.TriggerInstance> {
    public static final ResourceLocation ID = EnigmaticLegacy.id("cursed_inventory_changed");
    public static final CursedInventoryChangedTrigger INSTANCE = new CursedInventoryChangedTrigger();

    private CursedInventoryChangedTrigger() {
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public TriggerInstance createInstance(JsonObject json, ContextAwarePredicate entityPredicate, DeserializationContext context) {
        JsonObject slotsObj = GsonHelper.getAsJsonObject(json, "slots", new JsonObject());
        MinMaxBounds.Ints occupied = MinMaxBounds.Ints.fromJson(slotsObj.get("occupied"));
        MinMaxBounds.Ints full = MinMaxBounds.Ints.fromJson(slotsObj.get("full"));
        MinMaxBounds.Ints empty = MinMaxBounds.Ints.fromJson(slotsObj.get("empty"));
        ItemPredicate[] predicates = ItemPredicate.fromJsonArray(json.get("items"));
        return new TriggerInstance(entityPredicate, occupied, full, empty, predicates);
    }

    public void trigger(ServerPlayer pPlayer, Inventory pInventory, ItemStack pStack) {
        int full = 0;
        int empty = 0;
        int occupied = 0;

        for (int l = 0; l < pInventory.getContainerSize(); ++l) {
            ItemStack itemstack = pInventory.getItem(l);
            if (itemstack.isEmpty()) {
                ++empty;
            } else {
                ++occupied;
                if (itemstack.getCount() >= itemstack.getMaxStackSize()) {
                    ++full;
                }
            }
        }

        this.trigger(pPlayer, pInventory, pStack, full, empty, occupied);
    }

    private void trigger(ServerPlayer pPlayer, Inventory pInventory, ItemStack pStack, int full, int empty, int occupied) {
        this.trigger(pPlayer, instance -> instance.matches(pInventory, pStack, full, empty, occupied));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Ints slotsOccupied;
        private final MinMaxBounds.Ints slotsFull;
        private final MinMaxBounds.Ints slotsEmpty;
        private final ItemPredicate[] predicates;

        public TriggerInstance(ContextAwarePredicate player, MinMaxBounds.Ints slotsOccupied, MinMaxBounds.Ints slotsFull, MinMaxBounds.Ints slotsEmpty, ItemPredicate[] predicates) {
            super(ID, player);
            this.slotsOccupied = slotsOccupied;
            this.slotsFull = slotsFull;
            this.slotsEmpty = slotsEmpty;
            this.predicates = predicates;
        }

        public static TriggerInstance hasItems(ItemPredicate... items) {
            return new TriggerInstance(ContextAwarePredicate.ANY, MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, items);
        }

        public static TriggerInstance hasItems(ItemLike... items) {
            ItemPredicate[] predicates = new ItemPredicate[items.length];
            for (int i = 0; i < items.length; ++i) {
                predicates[i] = new ItemPredicate(null, ImmutableSet.of(items[i].asItem()), MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, EnchantmentPredicate.NONE, EnchantmentPredicate.NONE, null, NbtPredicate.ANY);
            }
            return hasItems(predicates);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject json = super.serializeToJson(conditions);
            if (!this.slotsOccupied.isAny() || !this.slotsFull.isAny() || !this.slotsEmpty.isAny()) {
                JsonObject slots = new JsonObject();
                slots.add("occupied", this.slotsOccupied.serializeToJson());
                slots.add("full", this.slotsFull.serializeToJson());
                slots.add("empty", this.slotsEmpty.serializeToJson());
                json.add("slots", slots);
            }

            if (this.predicates.length > 0) {
                JsonArray array = new JsonArray();
                for (ItemPredicate predicate : this.predicates) {
                    array.add(predicate.serializeToJson());
                }
                json.add("items", array);
            }

            return json;
        }

        public boolean matches(Inventory pInventory, ItemStack pStack, int full, int empty, int occupied) {
            if (!this.slotsFull.matches(full) || !this.slotsEmpty.matches(empty) || !this.slotsOccupied.matches(occupied)) {
                return false;
            }

            int count = this.predicates.length;
            if (count == 0) {
                return true;
            } else if (count != 1) {
                List<ItemPredicate> remaining = new ObjectArrayList<>(this.predicates);
                int size = pInventory.getContainerSize();

                for (int k = 0; k < size; ++k) {
                    if (remaining.isEmpty()) {
                        return true;
                    }

                    ItemStack itemstack = pInventory.getItem(k);
                    if (!itemstack.isEmpty()) {
                        remaining.removeIf(predicate -> {
                            if (itemstack.getItem() instanceof IEldritch) {
                                return predicate.matches(itemstack) && SuperpositionHandler.isTheWorthyOne(pInventory.player);
                            }
                            return predicate.matches(itemstack);
                        });
                    }
                }

                return remaining.isEmpty();
            } else {
                if (!pStack.isEmpty()) {
                    if (pStack.getItem() instanceof IEldritch) {
                        return this.predicates[0].matches(pStack) && SuperpositionHandler.isTheWorthyOne(pInventory.player);
                    }
                    return this.predicates[0].matches(pStack);
                }
                return false;
            }
        }
    }
}
