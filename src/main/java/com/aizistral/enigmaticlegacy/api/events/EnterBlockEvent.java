package com.aizistral.enigmaticlegacy.api.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 玩家进入方块碰撞体时触发的 Fabric 事件。
 */
public class EnterBlockEvent {
    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(
            Listener.class,
            listeners -> event -> {
                for (Listener listener : listeners) {
                    listener.onEnterBlock(event);
                }
            }
    );

    private final Player player;
    private final BlockState blockState;

    public EnterBlockEvent(Player player, BlockState blockState) {
        this.player = player;
        this.blockState = blockState;
    }

    public Player getEntity() {
        return this.player;
    }

    public Player getPlayer() {
        return this.player;
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    @FunctionalInterface
    public interface Listener {
        void onEnterBlock(EnterBlockEvent event);
    }
}
