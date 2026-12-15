package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.IEldritch;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 邪神护符（深渊护符）：唯有值得之人可佩戴，死亡时原位保留全部背包道具并在注视时对周围敌对或玩家施加诅咒减益。
 */
public class EldritchAmulet extends AscensionAmulet implements IEldritch {

    public EldritchAmulet() {
        super(getDefaultProperties().rarity(Rarity.EPIC).fireResistant(), "eldritch_amulet");
    }

    @Override
    public List<ItemStack> getCreativeTabStacks() {
        return ImmutableList.of(new ItemStack(this));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        String name = ItemNBTHelper.getString(stack, "Inscription", null);

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eldritchAmulet1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eldritchAmulet2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eldritchAmulet3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eldritchAmulet4");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eldritchAmulet5");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.indicateWorthyOnesOnly(list);
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");

            if (name != null) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticAmuletInscription", ChatFormatting.DARK_RED, name);
            }
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.indicateCursedOnesOnly(list);
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        this.addAttributes(list, stack);
    }

    @Override
    @Environment(EnvType.CLIENT)
    protected void addAttributes(List<Component> list, ItemStack stack) {
        ItemLoreHelper.addLocalizedFormattedString(list, "curios.modifiers.charm", ChatFormatting.GOLD);
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eldritchAmuletStat1");
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eldritchAmuletStat2");
    }

    private Multimap<Holder<Attribute>, AttributeModifier> getEldritchModifiers() {
        Multimap<Holder<Attribute>, AttributeModifier> multimap = HashMultimap.create();
        multimap.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                EnigmaticLegacy.id("eldritch_amulet_attack_bonus"),
                3.0,
                AttributeModifier.Operation.ADD_VALUE
        ));
        return multimap;
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            AttributeMap map = player.getAttributes();
            map.removeAttributeModifiers(this.getEldritchModifiers());
        }
    }

    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            AttributeMap map = player.getAttributes();
            map.addTransientAttributeModifiers(this.getEldritchModifiers());

            if (player.tickCount % 5 == 0 && SuperpositionHandler.isTheWorthyOne(player)) {
                List<LivingEntity> entities = SuperpositionHandler.getObservedEntities(player, player.level(), 3, 128, false);
                for (LivingEntity target : entities) {
                    if (target instanceof ServerPlayer otherPlayer && SuperpositionHandler.hasCurio(otherPlayer, this)
                            && SuperpositionHandler.isTheWorthyOne(otherPlayer)) {
                        continue;
                    }

                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1));
                    target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 10, 1));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10, 1));
                }
            }
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (entity instanceof Player player) {
            return !SuperpositionHandler.hasCurio(player, EnigmaticItems.ELDRITCH_AMULET)
                    && SuperpositionHandler.isTheWorthyOne(player)
                    && super.canEquip(stack, slot, entity);
        } else {
            return false;
        }
    }

    private Map<String, NonNullList<ItemStack>> inventoryMap(Player player) {
        Map<String, NonNullList<ItemStack>> inventories = new HashMap<>();
        inventories.put("Armor", player.getInventory().armor);
        inventories.put("Main", player.getInventory().items);
        inventories.put("Offhand", player.getInventory().offhand);
        return inventories;
    }

    public void storeInventory(ServerPlayer player) {
        Map<String, NonNullList<ItemStack>> inventories = this.inventoryMap(player);
        var enchantmentRegistry = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var vanishingCurse = enchantmentRegistry.getOrThrow(Enchantments.VANISHING_CURSE);

        CompoundTag tag = new CompoundTag();

        inventories.forEach((key, items) -> {
            ListTag list = new ListTag();

            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = items.get(i);

                if (!stack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(vanishingCurse, stack) > 0) {
                    stack = ItemStack.EMPTY;
                }

                if (stack.isEmpty()) {
                    list.add(new CompoundTag());
                } else {
                    list.add(stack.save(player.registryAccess()));
                }
                items.set(i, ItemStack.EMPTY);
            }

            tag.put("Inventory" + key, list);
        });

        SuperpositionHandler.setPersistentTag(player, "ELPersistentInventory", tag);
    }

    public boolean reclaimInventory(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        Map<String, NonNullList<ItemStack>> inventories = this.inventoryMap(newPlayer);
        Tag maybeTag = SuperpositionHandler.getPersistentTag(oldPlayer, "ELPersistentInventory", null);
        boolean hadTag = false;

        if (maybeTag instanceof CompoundTag tag) {
            SuperpositionHandler.removePersistentTag(newPlayer, "ELPersistentInventory");
            hadTag = true;

            inventories.forEach((key, items) -> {
                Tag maybeList = tag.get("Inventory" + key);

                if (maybeList instanceof ListTag list) {
                    for (int i = 0; i < Math.min(items.size(), list.size()); i++) {
                        CompoundTag stackTag = list.getCompound(i);
                        ItemStack stack = stackTag.isEmpty() ? ItemStack.EMPTY : ItemStack.parseOptional(newPlayer.registryAccess(), stackTag);
                        items.set(i, stack);
                    }
                }
            });
        }

        return hadTag;
    }
}
