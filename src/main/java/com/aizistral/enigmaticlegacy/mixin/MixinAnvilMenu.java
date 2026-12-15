package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.items.TheAcknowledgment;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * 铁砧兼容钩子：
 * 1. 支持使用含显示信息的知识碎片对物品写入自定义名称与描述行（Lore）；
 * 2. 落实饰品、七咒之戒与启迪之书的附魔书铁砧排斥规则（isBookEnchantable）。
 */
@Mixin(AnvilMenu.class)
public abstract class MixinAnvilMenu extends ItemCombinerMenu {
    @Shadow
    private int repairItemCountCost;

    @Shadow @Final
    private DataSlot cost;

    protected MixinAnvilMenu(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId, playerInventory, access);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void onCreateResultHead(CallbackInfo info) {
        ItemStack left = this.inputSlots.getItem(0);
        ItemStack right = this.inputSlots.getItem(1);

        if (!left.isEmpty() && left.getCount() == 1 && right.is(EnigmaticItems.LORE_FRAGMENT)) {
            CompoundTag displayTag = right.getTagElement("display");
            boolean hasDisplayData = right.hasCustomHoverName()
                    || (displayTag != null && displayTag.contains("Lore", Tag.TAG_LIST));
            if (hasDisplayData) {
                this.resultSlots.setItem(0, ItemLoreHelper.mergeDisplayData(right, left.copy()));
                this.repairItemCountCost = 1;
                this.cost.set(4);
                this.broadcastChanges();
                info.cancel();
            }
        }
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void onCreateResultReturn(CallbackInfo info) {
        ItemStack left = this.inputSlots.getItem(0);
        ItemStack right = this.inputSlots.getItem(1);
        ItemStack result = this.resultSlots.getItem(0);

        if (left.isEmpty() || result.isEmpty() || !right.is(Items.ENCHANTED_BOOK)) {
            return;
        }

        boolean allowed = true;
        if (left.getItem() instanceof CursedRing ring) {
            allowed = ring.isBookEnchantable(left, right);
        } else if (left.getItem() instanceof ItemBaseCurio curio) {
            allowed = curio.isBookEnchantable(left, right);
        } else if (left.getItem() instanceof TheAcknowledgment ack) {
            allowed = ack.isBookEnchantable(left, right);
        }

        if (!allowed) {
            Map<Enchantment, Integer> before = EnchantmentHelper.getEnchantments(left);
            Map<Enchantment, Integer> after = EnchantmentHelper.getEnchantments(result);
            if (!before.equals(after)) {
                this.resultSlots.setItem(0, ItemStack.EMPTY);
                this.cost.set(0);
                this.broadcastChanges();
            }
        }
    }
}
