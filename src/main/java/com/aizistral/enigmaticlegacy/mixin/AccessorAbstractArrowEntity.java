package com.aizistral.enigmaticlegacy.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 开放弹射物清空已穿透实体列表的访问接口，用于偏折箭矢重算碰撞。
 */
@Mixin(AbstractArrow.class)
public interface AccessorAbstractArrowEntity {

    @Invoker("resetPiercedEntities")
    void clearHitEntities();

    @Invoker("setPierceLevel")
    void callSetPierceLevel(byte level);
}
