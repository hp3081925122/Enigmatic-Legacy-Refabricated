package com.aizistral.enigmaticlegacy.gui.containers;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * 建筑师墨水瓶容器提供器。
 */
public class LoreInscriberContainerProvider implements MenuProvider {
    private final Component name;

    public LoreInscriberContainerProvider(Component name) {
        this.name = name;
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInv, Player player) {
        return new LoreInscriberContainer(syncId, playerInv);
    }

    @Override
    public Component getDisplayName() {
        return this.name;
    }
}
