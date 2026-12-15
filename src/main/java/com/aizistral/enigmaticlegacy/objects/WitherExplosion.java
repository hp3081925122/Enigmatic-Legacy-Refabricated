package com.aizistral.enigmaticlegacy.objects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.Vec3;

/**
 * 终极凋灵骷髅自定义爆炸逻辑（26.1.2 继承 ServerExplosion，完整保留方块破坏与掉落物合并）。
 */
public class WitherExplosion extends ServerExplosion {

    public WitherExplosion(ServerLevel worldIn, Entity exploderIn, double xIn, double yIn, double zIn, float sizeIn, boolean causesFireIn, Explosion.BlockInteraction modeIn) {
        super(worldIn, exploderIn, null, null, new Vec3(xIn, yIn, zIn), sizeIn, causesFireIn, modeIn);
    }
}
