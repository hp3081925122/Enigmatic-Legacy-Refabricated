package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import javax.annotation.Nullable;
import java.util.List;

/**
 * 遗忘之石：按物品白名单（SupersolidID）自动销毁或保留单组玩家背包中的指定物品。
 */
public class OblivionStone extends ItemBase {
    public static Omniconfig.IntParameter itemSoftcap;
    public static Omniconfig.IntParameter itemHardcap;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("OblivionStone");

        itemSoftcap = builder
                .comment("Soft cap for Keystone of The Oblivion. When it's reached, the list view seen in it's Ctrl tooltip will be fixed at this amount of items, and become chaotic and unreadable. Required since monitors are not infinitely large these days.")
                .min(1)
                .getInt("Softcap", 25);

        itemHardcap = builder
                .comment("Hard cap for Keystone of The Oblivion. When it's reached, you will no longer be able to add new items to it's list via crafting. Required to prevent potential perfomance issues with ridiculously large lists.")
                .min(1)
                .getInt("Hardcap", 100);

        builder.popPrefix();
    }

    public OblivionStone() {
        super(ItemBase.getDefaultProperties().stacksTo(1).rarity(Rarity.RARE).fireResistant());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone4");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone5");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone6");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone7");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone8");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone10");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone11");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone12");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone13");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone14");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone15");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStone16");
        } else if (Screen.hasControlDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStoneCtrlList");
            if (ItemNBTHelper.verifyExistance(stack, "SupersolidID")) {
                CompoundTag nbt = ItemNBTHelper.getNBT(stack);
                ListTag arr = nbt.getList("SupersolidID", Tag.TAG_STRING);

                if (arr.size() <= itemSoftcap.getValue()) {
                    for (Tag element : arr) {
                        String idStr = ((StringTag) element).getAsString();
                        ResourceLocation rl = ResourceLocation.tryParse(idStr);
                        Item something = rl != null ? BuiltInRegistries.ITEM.getOptional(rl).orElse(null) : null;
                        if (something != null) {
                            ItemStack displayStack = new ItemStack(something, 1);
                            list.add(Component.literal(" - " + displayStack.getHoverName().getString()).withStyle(ChatFormatting.GOLD));
                        }
                    }
                } else {
                    for (int s = 0; s < itemSoftcap.getValue(); s++) {
                        int randomID = random.nextInt(arr.size());
                        String idStr = ((StringTag) arr.get(randomID)).getAsString();
                        ResourceLocation rl = ResourceLocation.tryParse(idStr);
                        Item something = rl != null ? BuiltInRegistries.ITEM.getOptional(rl).orElse(null) : null;

                        if (something != null) {
                            ItemStack displayStack = new ItemStack(something, 1);
                            list.add(Component.literal(" - " + displayStack.getHoverName().getString()).withStyle(ChatFormatting.GOLD));
                        }
                    }
                }
            }
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStoneHoldCtrl");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        MutableComponent mode;
        if (ItemNBTHelper.getBoolean(stack, "IsActive", true)) {
            mode = Component.translatable("tooltip.enigmaticlegacy.voidStoneMode" + ItemNBTHelper.getInt(stack, "ConsumptionMode", 0));
        } else {
            mode = Component.translatable("tooltip.enigmaticlegacy.voidStoneModeInactive");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidStoneModeDesc", null, mode.getString());
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action == ClickAction.PRIMARY || !slot.mayPlace(stack) || !slot.mayPickup(player) || other.isEmpty()) {
            return false;
        }

        other.setCount(0);

        if (player.level().isClientSide) {
            player.level().playSound(player, player.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.25F, 1.2F + (float) Math.random() * 0.4F);
        }

        return true;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action == ClickAction.PRIMARY || !slot.mayPlace(stack) || !slot.mayPickup(player) || !slot.hasItem()) {
            return false;
        }

        slot.set(ItemStack.EMPTY);

        if (player.level().isClientSide) {
            player.level().playSound(player, player.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.25F, 1.2F + (float) Math.random() * 0.4F);
        }

        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int mode = ItemNBTHelper.getInt(stack, "ConsumptionMode", 0);

        if (player.isCrouching()) {
            world.playSound(null, player.blockPosition(), ItemNBTHelper.getBoolean(stack, "IsActive", true) ? EnigmaticSounds.CHARGED_OFF : EnigmaticSounds.CHARGED_ON,
                    SoundSource.PLAYERS, (float) (0.8F + (Math.random() * 0.2F)), (float) (0.8F + (Math.random() * 0.2F)));
            ItemNBTHelper.setBoolean(stack, "IsActive", !ItemNBTHelper.getBoolean(stack, "IsActive", true));
        } else {
            if (mode >= 0 && mode < 2) {
                ItemNBTHelper.setInt(stack, "ConsumptionMode", mode + 1);
            } else {
                ItemNBTHelper.setInt(stack, "ConsumptionMode", 0);
            }

            world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2F)));
        }

        player.swing(hand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int itemSlot, boolean isSelected) {
        if (!(entity instanceof Player player) || entity.tickCount % 4 != 0) {
            return;
        }

        if (!ItemNBTHelper.getBoolean(stack, "IsActive", true) || !ItemNBTHelper.verifyExistance(stack, "SupersolidID")) {
            return;
        }

        ListTag arr = ItemNBTHelper.getNBT(stack).getList("SupersolidID", Tag.TAG_STRING);
        if (arr.isEmpty()) {
            return;
        }

        OblivionStone.consumeStuff(player, arr, ItemNBTHelper.getInt(stack, "ConsumptionMode", 0));
    }

    public static void consumeStuff(Player player, ListTag list, int mode) {
        HashMap<Integer, ItemStack> stackMap = new HashMap<>();
        int filledStacks = 0;

        for (int slot = 0; slot < player.getInventory().items.size(); slot++) {
            ItemStack invStack = player.getInventory().items.get(slot);
            if (!invStack.isEmpty()) {
                filledStacks += 1;
                if (invStack.getItem() != EnigmaticItems.VOID_STONE) {
                    stackMap.put(slot, invStack);
                }
            }
        }

        if (stackMap.isEmpty()) {
            return;
        }

        if (mode == 0) {
            for (Tag sID : list) {
                ResourceLocation rl = ResourceLocation.tryParse(((StringTag) sID).getAsString());
                Item target = rl != null ? BuiltInRegistries.ITEM.getOptional(rl).orElse(null) : null;
                if (target == null) {
                    continue;
                }

                for (int slot : stackMap.keySet()) {
                    if (stackMap.get(slot).getItem() == target) {
                        player.getInventory().setItem(slot, ItemStack.EMPTY);
                    }
                }
            }
        } else if (mode == 1) {
            for (Tag sID : list) {
                ResourceLocation rl = ResourceLocation.tryParse(((StringTag) sID).getAsString());
                Item target = rl != null ? BuiltInRegistries.ITEM.getOptional(rl).orElse(null) : null;
                if (target == null) {
                    continue;
                }

                HashMap<Integer, ItemStack> localStackMap = new HashMap<>(stackMap);
                Multimap<Integer, Integer> stackSizeMultimap = ArrayListMultimap.create();

                for (int slot : stackMap.keySet()) {
                    if (stackMap.get(slot).getItem() != target) {
                        localStackMap.remove(slot);
                    }
                }

                for (int slot : localStackMap.keySet()) {
                    stackSizeMultimap.put(localStackMap.get(slot).getCount(), slot);
                }

                while (localStackMap.size() > (player.getInventory().offhand.get(0).getItem() == target ? 0 : 1)) {
                    int smallestStackSize = Collections.min(stackSizeMultimap.keySet());
                    Collection<Integer> smallestStacks = stackSizeMultimap.get(smallestStackSize);
                    int slotWithSmallestStack = Collections.max(smallestStacks);

                    player.getInventory().setItem(slotWithSmallestStack, ItemStack.EMPTY);
                    stackSizeMultimap.remove(smallestStackSize, slotWithSmallestStack);
                    localStackMap.remove(slotWithSmallestStack);
                }
            }
        } else if (mode == 2) {
            if (filledStacks >= player.getInventory().items.size()) {
                for (Tag sID : list) {
                    ResourceLocation rl = ResourceLocation.tryParse(((StringTag) sID).getAsString());
                    Item target = rl != null ? BuiltInRegistries.ITEM.getOptional(rl).orElse(null) : null;
                    if (target == null) {
                        continue;
                    }

                    HashMap<Integer, ItemStack> localStackMap = new HashMap<>(stackMap);
                    Multimap<Integer, Integer> stackSizeMultimap = ArrayListMultimap.create();

                    for (int slot : stackMap.keySet()) {
                        if (stackMap.get(slot).getItem() != target) {
                            localStackMap.remove(slot);
                        }
                    }

                    for (int slot : localStackMap.keySet()) {
                        stackSizeMultimap.put(localStackMap.get(slot).getCount(), slot);
                    }

                    if (!localStackMap.isEmpty()) {
                        int smallestStackSize = Collections.min(stackSizeMultimap.keySet());
                        Collection<Integer> smallestStacks = stackSizeMultimap.get(smallestStackSize);
                        int slotWithSmallestStack = Collections.max(smallestStacks);

                        player.getInventory().setItem(slotWithSmallestStack, ItemStack.EMPTY);
                        return;
                    }
                }
            }
        }
    }
}
