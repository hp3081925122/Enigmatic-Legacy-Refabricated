package com.aizistral.enigmaticlegacy.api.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * 玩家召唤特定实体（如凋灵、铁傀儡）时触发的 Fabric 事件。
 */
public class SummonedEntityEvent {
    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(
            Listener.class,
            listeners -> event -> {
                for (Listener listener : listeners) {
                    listener.onSummonedEntity(event);
                }
            }
    );

    private final Player player;
    private final Entity summonedEntity;

    public SummonedEntityEvent(Player player, Entity entity) {
        this.player = player;
        this.summonedEntity = entity;
    }

    public Player getEntity() {
        return this.player;
    }

    public Player getPlayer() {
        return this.player;
    }

    public Entity getSummonedEntity() {
        return this.summonedEntity;
    }

    @FunctionalInterface
    public interface Listener {
        void onSummonedEntity(SummonedEntityEvent event);
    }
}
