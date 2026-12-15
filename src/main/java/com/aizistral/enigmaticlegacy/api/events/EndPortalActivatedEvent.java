package com.aizistral.enigmaticlegacy.api.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/**
 * 玩家激活原版末地传送门时触发的 Fabric 事件。
 */
public class EndPortalActivatedEvent {
    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(
            Listener.class,
            listeners -> event -> {
                for (Listener listener : listeners) {
                    listener.onEndPortalActivated(event);
                }
            }
    );

    private final Player player;
    private final BlockPos pos;

    public EndPortalActivatedEvent(Player player, BlockPos pos) {
        this.player = player;
        this.pos = pos;
    }

    public Player getEntity() {
        return this.player;
    }

    public Player getPlayer() {
        return this.player;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @FunctionalInterface
    public interface Listener {
        void onEndPortalActivated(EndPortalActivatedEvent event);
    }
}
