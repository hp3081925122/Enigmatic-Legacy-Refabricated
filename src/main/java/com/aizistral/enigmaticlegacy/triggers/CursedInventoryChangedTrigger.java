package com.aizistral.enigmaticlegacy.triggers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.IEldritch;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * 诅咒/异端物品背包变更成就触发器：包含 IEldritch 物品的“受青睐者”权限检测。
 */
public class CursedInventoryChangedTrigger extends SimpleCriterionTrigger<CursedInventoryChangedTrigger.TriggerInstance> {
    public static final ResourceLocation ID = EnigmaticLegacy.id("cursed_inventory_changed");
    public static final CursedInventoryChangedTrigger INSTANCE = new CursedInventoryChangedTrigger();

    private CursedInventoryChangedTrigger() {
    }

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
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

    public record TriggerInstance(
            Optional<ContextAwarePredicate> player,
            InventoryChangeTrigger.TriggerInstance.Slots slots,
            List<ItemPredicate> items
    ) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                InventoryChangeTrigger.TriggerInstance.Slots.CODEC.optionalFieldOf("slots", InventoryChangeTrigger.TriggerInstance.Slots.ANY).forGetter(TriggerInstance::slots),
                ItemPredicate.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(TriggerInstance::items)
        ).apply(inst, TriggerInstance::new));

        public boolean matches(Inventory pInventory, ItemStack pStack, int full, int empty, int occupied) {
            if (!this.slots.matches(full, empty, occupied)) {
                return false;
            }

            if (this.items.isEmpty()) {
                return true;
            } else if (this.items.size() != 1) {
                List<ItemPredicate> remaining = new ObjectArrayList<>(this.items);
                int size = pInventory.getContainerSize();

                for (int k = 0; k < size; ++k) {
                    if (remaining.isEmpty()) {
                        return true;
                    }

                    ItemStack itemstack = pInventory.getItem(k);
                    if (!itemstack.isEmpty()) {
                        remaining.removeIf(predicate -> {
                            if (itemstack.getItem() instanceof IEldritch) {
                                return predicate.test(itemstack) && SuperpositionHandler.isTheWorthyOne(pInventory.player);
                            }
                            return predicate.test(itemstack);
                        });
                    }
                }

                return remaining.isEmpty();
            } else {
                if (!pStack.isEmpty()) {
                    if (pStack.getItem() instanceof IEldritch) {
                        return this.items.get(0).test(pStack) && SuperpositionHandler.isTheWorthyOne(pInventory.player);
                    }
                    return this.items.get(0).test(pStack);
                }
                return false;
            }
        }
    }
}
