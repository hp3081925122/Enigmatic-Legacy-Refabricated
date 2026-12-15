package com.aizistral.enigmaticlegacy.client.fx;

import com.aizistral.enigmaticlegacy.entities.PermanentItemEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 永久掉落物实体被玩家拾取时飞向玩家的过渡渲染粒子（复用 26.1.2 原版 ItemPickupParticle 管线）。
 */
@Environment(EnvType.CLIENT)
public class PermanentItemPickupParticle extends ItemPickupParticle {

    public PermanentItemPickupParticle(ClientLevel level, EntityRenderState itemRenderState,
                                       Entity target, Vec3 motionVector) {
        super(level, itemRenderState, target, motionVector);
    }

    public static Entity getSafeCopy(Entity entity) {
        return !(entity instanceof PermanentItemEntity) ? entity : ((PermanentItemEntity) entity).copy();
    }
}
