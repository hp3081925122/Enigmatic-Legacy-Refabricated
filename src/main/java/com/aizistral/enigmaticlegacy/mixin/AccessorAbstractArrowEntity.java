package com.aizistral.enigmaticlegacy.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 开放弹射物清空已穿透实体列表、穿透等级与基础伤害字段的访问接口。
 */
@Mixin(AbstractArrow.class)
public interface AccessorAbstractArrowEntity {

    @Invoker("resetPiercedEntities")
    void clearHitEntities();

    @Invoker("setPierceLevel")
    void callSetPierceLevel(byte level);

    @Accessor("baseDamage")
    double getBaseDamageValue();
}
