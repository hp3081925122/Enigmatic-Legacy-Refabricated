package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 附魔台容器混入：
 * 1. 携带附魔珍珠时免青金石消耗，并在附魔结果上额外抽取高阶附魔池合并与触发永恒绑定转写；
 * 2. 客户端显示青金石充足（64）；
 * 3. 在七咒携带者附近为附魔台槽位提供额外附魔等级加成。
 */
@Mixin(EnchantmentMenu.class)
public abstract class MixinEnchantmentContainer extends AbstractContainerMenu {
    @Shadow @Final
    public Container enchantSlots;

    @Shadow @Final
    public ContainerLevelAccess access;

    @Shadow @Final
    public DataSlot enchantmentSeed;

    @Shadow @Final
    public int[] costs;

    protected MixinEnchantmentContainer(MenuType<?> type, int id) {
        super(type, id);
    }

    @Shadow
    public abstract List<EnchantmentInstance> getEnchantmentList(ItemStack stack, int slot, int cost);

    @Redirect(
            method = "method_17411",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantmentCost(Lnet/minecraft/util/RandomSource;IILnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private int onGetEnchantmentCost(RandomSource random, int slot, int bookshelves, ItemStack stack) {
        int baseCost = EnchantmentHelper.getEnchantmentCost(random, slot, bookshelves, stack);
        if (baseCost <= 0) {
            return baseCost;
        }
        int[] modified = new int[]{baseCost};
        this.access.execute((level, pos) -> modified[0] = EnigmaticEventHandler.onEnchantmentLevelSet(level, pos, baseCost));
        return modified[0];
    }

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void onEnchantedItem(Player player, int clickedID, CallbackInfoReturnable<Boolean> info) {
        if (!EnigmaticItems.ENCHANTER_PEARL.isPresent(player)) {
            return;
        }

        if (clickedID < 0 || clickedID >= this.costs.length) {
            info.setReturnValue(false);
            return;
        }

        ItemStack inputItem = this.enchantSlots.getItem(0);
        int levelsRequired = clickedID + 1;

        if (this.costs[clickedID] <= 0 || inputItem.isEmpty()
                || (player.experienceLevel < levelsRequired || player.experienceLevel < this.costs[clickedID])
                && !player.getAbilities().instabuild) {
            info.setReturnValue(false);
            return;
        }

        this.access.execute((world, blockPos) -> {
            ItemStack enchantedItem = inputItem;
            List<EnchantmentInstance> rolledEnchantments = this.getEnchantmentList(inputItem, clickedID, this.costs[clickedID]);
            if (!rolledEnchantments.isEmpty()) {
                ItemStack doubleRoll = EnchantmentHelper.enchantItem(
                        player.getRandom(),
                        enchantedItem.copy(),
                        Math.min(this.costs[clickedID] + 7, 40),
                        false
                );

                player.onEnchantmentPerformed(inputItem, levelsRequired);
                boolean isBook = inputItem.is(Items.BOOK);
                if (isBook) {
                    enchantedItem = new ItemStack(Items.ENCHANTED_BOOK);
                    if (inputItem.hasTag()) {
                        enchantedItem.setTag(inputItem.getTag().copy());
                    }
                    this.enchantSlots.setItem(0, enchantedItem);
                }

                for (EnchantmentInstance enchantmentData : rolledEnchantments) {
                    if (isBook) {
                        EnchantedBookItem.addEnchantment(enchantedItem, enchantmentData);
                    } else {
                        enchantedItem.enchant(enchantmentData.enchantment, enchantmentData.level);
                    }
                }

                enchantedItem = SuperpositionHandler.mergeEnchantments(enchantedItem, doubleRoll, false, false);
                enchantedItem = SuperpositionHandler.maybeApplyEternalBinding(enchantedItem);

                this.enchantSlots.setItem(0, enchantedItem);

                player.awardStat(Stats.ENCHANT_ITEM);
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, enchantedItem, levelsRequired);
                }

                this.enchantSlots.setChanged();
                this.enchantmentSeed.set(player.getEnchantmentSeed());
                this.slotsChanged(this.enchantSlots);
                world.playSound(null, blockPos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS,
                        1.0F, world.random.nextFloat() * 0.1F + 0.9F);
            }
        });

        info.setReturnValue(true);
    }

    @Environment(EnvType.CLIENT)
    @Inject(method = "getGoldCount", at = @At("HEAD"), cancellable = true)
    public void onGetLapisAmount(CallbackInfoReturnable<Integer> info) {
        Player containerUser = null;
        for (Slot slot : this.slots) {
            if (slot.container instanceof Inventory playerInv) {
                containerUser = playerInv.player;
                break;
            }
        }

        if (containerUser != null && EnigmaticItems.ENCHANTER_PEARL.isPresent(containerUser)) {
            info.setReturnValue(64);
        }
    }
}
