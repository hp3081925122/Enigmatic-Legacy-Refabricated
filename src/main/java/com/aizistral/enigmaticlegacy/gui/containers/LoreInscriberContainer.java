package com.aizistral.enigmaticlegacy.gui.containers;

import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.LoreFragment;
import com.aizistral.enigmaticlegacy.registries.EnigmaticMenus;
import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nullable;

/**
 * 建筑师墨水瓶铭刻容器菜单。
 */
public class LoreInscriberContainer extends AbstractContainerMenu {
    protected final ResultContainer craftResultInv = new ResultContainer();
    protected final Container craftSlotsInv = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            LoreInscriberContainer.this.slotsChanged(this);
        }
    };

    protected final ContainerLevelAccess worldPosCallable;
    protected final Player player;

    private String unparsedInputField;

    public LoreInscriberContainer(int syncID, Inventory playerInv) {
        this(syncID, playerInv, ContainerLevelAccess.create(playerInv.player.level(), playerInv.player.blockPosition()));
    }

    private LoreInscriberContainer(int id, Inventory inventory, ContainerLevelAccess worldPosCallable) {
        this(EnigmaticMenus.LORE_INSCRIBER_CONTAINER, id, inventory, worldPosCallable);
    }

    private LoreInscriberContainer(@Nullable MenuType<?> type, int id, Inventory playerInv, ContainerLevelAccess access) {
        super(type, id);

        this.worldPosCallable = access;
        this.player = playerInv.player;
        this.addSlot(new Slot(this.craftSlotsInv, 0, 40, 51) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof LoreFragment;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addSlot(new Slot(this.craftResultInv, 2, 116, 51) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player playerIn) {
                return LoreInscriberContainer.this.canCraft(playerIn, this.hasItem());
            }

            @Override
            public void onTake(Player thePlayer, ItemStack stack) {
                this.setChanged();
                LoreInscriberContainer.this.claimResult(thePlayer, stack);
            }
        });

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; ++k) {
            if (k == this.player.getInventory().getSelectedSlot()) {
                this.addSlot(new Slot(playerInv, k, 8 + k * 18, 142) {
                    @Override
                    public boolean mayPickup(Player playerIn) {
                        return false;
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 0;
                    }
                });
            } else {
                this.addSlot(new Slot(playerInv, k, 8 + k * 18, 142));
            }
        }
    }

    @Override
    public void slotsChanged(Container inventoryIn) {
        super.slotsChanged(inventoryIn);
        if (inventoryIn == this.craftSlotsInv) {
            this.updateRepairOutput();
        }
    }

    @Override
    public void removed(Player playerIn) {
        super.removed(playerIn);
        this.clearContainer(playerIn, this.craftSlotsInv);
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return true;
    }

    @Override
    public void clicked(int slotId, int dragType, ContainerInput clickTypeIn, Player player) {
        if (clickTypeIn == ContainerInput.SWAP) {
            if (dragType == player.getInventory().getSelectedSlot() || slotId == 29 + player.getInventory().getSelectedSlot()) {
                return;
            }
        }
        super.clicked(slotId, dragType, clickTypeIn, player);
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index != 0 && index != 1) {
                if (index >= 2 && index < 38) {
                    if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(itemstack1, 2, 38, false)) {
                return ItemStack.EMPTY;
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

    protected boolean canCraft(Player player, boolean hasOutputStack) {
        return hasOutputStack;
    }

    protected ItemStack claimResult(Player player, ItemStack stack) {
        this.craftSlotsInv.setItem(0, ItemStack.EMPTY);

        if (!player.level().isClientSide()) {
            player.level().playSound(null, player.blockPosition(), EnigmaticSounds.WRITE, SoundSource.PLAYERS,
                    1.0F, (float) (0.9F + (Math.random() * 0.1F)));
        }

        return stack;
    }

    public void updateRepairOutput() {
        ItemStack input = this.craftSlotsInv.getItem(0);
        if (input.isEmpty()) {
            this.craftResultInv.setItem(0, ItemStack.EMPTY);
        } else {
            ItemStack output = input.copy();

            if (StringUtils.isBlank(this.unparsedInputField)) {
                if (input.has(DataComponents.CUSTOM_NAME)) {
                    output.remove(DataComponents.CUSTOM_NAME);
                } else {
                    output = ItemStack.EMPTY;
                }
            } else if (!this.unparsedInputField.equals(input.getHoverName().getString())) {
                this.unleashAnvilParser(output);
            } else {
                output = ItemStack.EMPTY;
            }

            this.craftResultInv.setItem(0, output);
            this.broadcastChanges();
        }
    }

    public void updateItemName(String newName) {
        this.unparsedInputField = newName;
        this.updateRepairOutput();
    }

    private void unleashAnvilParser(ItemStack itemstack) {
        ItemLoreHelper.AnvilParser parser = ItemLoreHelper.AnvilParser.parseField(this.unparsedInputField);
        if (!parser.getFormattedString().isEmpty() || parser.shouldRemoveString()) {
            if (parser.isLoreString()) {
                if (parser.getLoreIndex() != -1) {
                    ItemLoreHelper.setLoreString(itemstack, parser.getFormattedString(), parser.getLoreIndex());
                } else {
                    ItemLoreHelper.addLoreString(itemstack, parser.getFormattedString());
                }
            } else if (parser.shouldRemoveString()) {
                ItemLoreHelper.removeLoreString(itemstack, parser.getLoreIndex());
            } else {
                ItemLoreHelper.setDisplayName(itemstack, parser.getFormattedString());
            }
        }
    }
}
