package com.aizistral.enigmaticlegacy.gui.containers;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantmentTableBlock;

import java.util.List;

/**
 * 模组附魔容器扩展（1.20.1 适配 EnchantmentTableBlock.BOOKSHELF_OFFSETS 与 BuiltInRegistries.ENCHANTMENT）。
 */
public class EnigmaticEnchantmentContainer extends EnchantmentMenu {
    private Container tableInventory = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            EnigmaticEnchantmentContainer.this.slotsChanged(this);
        }
    };

    private final ContainerLevelAccess worldPosCallable;
    private final RandomSource rand = RandomSource.create();
    private final DataSlot xpSeed = DataSlot.standalone();
    public int[] enchantLevels = new int[3];
    public int[] enchantClue = new int[] { -1, -1, -1 };
    public int[] worldClue = new int[] { -1, -1, -1 };

    public static EnigmaticEnchantmentContainer fromOld(EnchantmentMenu oldContainer, Player player) {
        EnigmaticEnchantmentContainer newContainer = new EnigmaticEnchantmentContainer(
                oldContainer.containerId, player.getInventory(), oldContainer.access);

        newContainer.tableInventory = oldContainer.enchantSlots;
        newContainer.enchantLevels = oldContainer.costs;
        newContainer.enchantClue = oldContainer.enchantClue;
        newContainer.worldClue = oldContainer.levelClue;

        return newContainer;
    }

    private EnigmaticEnchantmentContainer(int id, Inventory inventory, ContainerLevelAccess pos) {
        super(id, inventory, pos);

        this.worldPosCallable = pos;
        this.addSlot(new Slot(this.tableInventory, 0, 15, 47) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return true;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addSlot(new Slot(this.tableInventory, 1, 35, 47) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.LAPIS_LAZULI);
            }
        });

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; ++k) {
            this.addSlot(new Slot(inventory, k, 8 + k * 18, 142));
        }

        this.addDataSlot(DataSlot.shared(this.enchantLevels, 0));
        this.addDataSlot(DataSlot.shared(this.enchantLevels, 1));
        this.addDataSlot(DataSlot.shared(this.enchantLevels, 2));
        this.addDataSlot(this.xpSeed).set(inventory.player.getEnchantmentSeed());
        this.addDataSlot(DataSlot.shared(this.enchantClue, 0));
        this.addDataSlot(DataSlot.shared(this.enchantClue, 1));
        this.addDataSlot(DataSlot.shared(this.enchantClue, 2));
        this.addDataSlot(DataSlot.shared(this.worldClue, 0));
        this.addDataSlot(DataSlot.shared(this.worldClue, 1));
        this.addDataSlot(DataSlot.shared(this.worldClue, 2));
    }

    @Override
    public void slotsChanged(Container inventoryIn) {
        if (inventoryIn == this.tableInventory) {
            ItemStack itemstack = inventoryIn.getItem(0);
            if (!itemstack.isEmpty() && itemstack.isEnchantable()) {
                this.worldPosCallable.execute((level, pos) -> {
                    int power = 0;

                    for (BlockPos offset : EnchantmentTableBlock.BOOKSHELF_OFFSETS) {
                        if (EnchantmentTableBlock.isValidBookShelf(level, pos, offset)) {
                            power++;
                        }
                    }

                    this.rand.setSeed(this.xpSeed.get());

                    for (int slot = 0; slot < 3; ++slot) {
                        this.enchantLevels[slot] = EnchantmentHelper.getEnchantmentCost(this.rand, slot, power, itemstack);
                        this.enchantClue[slot] = -1;
                        this.worldClue[slot] = -1;
                        if (this.enchantLevels[slot] < slot + 1) {
                            this.enchantLevels[slot] = 0;
                        }
                    }

                    for (int slot = 0; slot < 3; ++slot) {
                        if (this.enchantLevels[slot] > 0) {
                            List<EnchantmentInstance> list = this.getEnchantmentList(itemstack, slot, this.enchantLevels[slot]);
                            if (list != null && !list.isEmpty()) {
                                EnchantmentInstance enchantmentdata = list.get(this.rand.nextInt(list.size()));
                                this.enchantClue[slot] = BuiltInRegistries.ENCHANTMENT.getId(enchantmentdata.enchantment);
                                this.worldClue[slot] = enchantmentdata.level;
                            }
                        }
                    }

                    this.broadcastChanges();
                });
            } else {
                for (int i = 0; i < 3; ++i) {
                    this.enchantLevels[i] = 0;
                    this.enchantClue[i] = -1;
                    this.worldClue[i] = -1;
                }
            }
        }
    }

    @Override
    public boolean clickMenuButton(Player playerIn, int id) {
        ItemStack itemstack = this.tableInventory.getItem(0);
        ItemStack itemstack1 = this.tableInventory.getItem(1);
        int i = id + 1;
        if ((itemstack1.isEmpty() || itemstack1.getCount() < i) && !playerIn.getAbilities().instabuild) {
            return false;
        } else if (this.enchantLevels[id] <= 0 || itemstack.isEmpty()
                || (playerIn.experienceLevel < i || playerIn.experienceLevel < this.enchantLevels[id])
                && !playerIn.getAbilities().instabuild) {
            return false;
        } else {
            this.worldPosCallable.execute((level, pos) -> {
                ItemStack itemstack2 = itemstack;
                List<EnchantmentInstance> list = this.getEnchantmentList(itemstack, id, this.enchantLevels[id]);
                if (!list.isEmpty()) {
                    playerIn.onEnchantmentPerformed(itemstack, i);
                    boolean flag = itemstack.is(Items.BOOK);
                    if (flag) {
                        itemstack2 = new ItemStack(Items.ENCHANTED_BOOK);
                        CompoundTag compoundtag = itemstack.getTag();
                        if (compoundtag != null) {
                            itemstack2.setTag(compoundtag.copy());
                        }
                        this.tableInventory.setItem(0, itemstack2);
                    }

                    for (EnchantmentInstance enchantmentdata : list) {
                        if (flag) {
                            EnchantedBookItem.addEnchantment(itemstack2, enchantmentdata);
                        } else {
                            itemstack2.enchant(enchantmentdata.enchantment, enchantmentdata.level);
                        }
                    }

                    if (!playerIn.getAbilities().instabuild) {
                        itemstack1.shrink(i);
                        if (itemstack1.isEmpty()) {
                            this.tableInventory.setItem(1, ItemStack.EMPTY);
                        }
                    }

                    playerIn.awardStat(Stats.ENCHANT_ITEM);
                    if (playerIn instanceof ServerPlayer serverPlayer) {
                        CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, itemstack2, i);
                    }

                    this.tableInventory.setChanged();
                    this.xpSeed.set(playerIn.getEnchantmentSeed());
                    this.slotsChanged(this.tableInventory);
                    level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS,
                            1.0F, level.random.nextFloat() * 0.1F + 0.9F);
                }
            });
            return true;
        }
    }

    // 直接复用父类 EnchantmentMenu 经 AccessWidener 开放的 getEnchantmentList 方法

    @Override
    @Environment(EnvType.CLIENT)
    public int getGoldCount() {
        ItemStack itemstack = this.tableInventory.getItem(1);
        return itemstack.isEmpty() ? 0 : itemstack.getCount();
    }

    @Override
    @Environment(EnvType.CLIENT)
    public int getEnchantmentSeed() {
        return this.xpSeed.get();
    }

    @Override
    public void removed(Player playerIn) {
        super.removed(playerIn);
        this.worldPosCallable.execute((level, pos) -> this.clearContainer(playerIn, this.tableInventory));
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return stillValid(this.worldPosCallable, playerIn, Blocks.ENCHANTING_TABLE);
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(itemstack1, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (index == 1) {
                if (!this.moveItemStackTo(itemstack1, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (itemstack1.is(Items.LAPIS_LAZULI)) {
                if (!this.moveItemStackTo(itemstack1, 1, 2, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.slots.get(0).hasItem() || !this.slots.get(0).mayPlace(itemstack1)) {
                    return ItemStack.EMPTY;
                }

                ItemStack itemstack2 = itemstack1.copyWithCount(1);
                itemstack1.shrink(1);
                this.slots.get(0).set(itemstack2);
            }

            if (itemstack1.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(playerIn, itemstack1);
        }

        return itemstack;
    }
}
