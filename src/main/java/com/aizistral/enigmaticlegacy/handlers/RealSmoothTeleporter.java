package com.aizistral.enigmaticlegacy.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 1.20.1 跨维度无传送门过渡工具（替代 Forge ITeleporter）。
 */
public class RealSmoothTeleporter {

    public RealSmoothTeleporter() {
    }

    public RealSmoothTeleporter(ServerPlayer serverPlayer, double x, double y, double z) {
        serverPlayer.moveTo(x, y, z);
    }

    /**
     * 将实体平稳传送至目标维度指定坐标，不生成地狱/末地传送门结构。
     */
    public static Entity teleport(Entity entity, ServerLevel destWorld, Vec3 targetPos) {
        if (entity instanceof ServerPlayer serverPlayer) {
            serverPlayer.teleportTo(destWorld, targetPos.x, targetPos.y, targetPos.z, entity.getYRot(), entity.getXRot());
            return serverPlayer;
        }
        if (entity.level() == destWorld) {
            entity.teleportTo(targetPos.x, targetPos.y, targetPos.z);
            return entity;
        }
        Entity moved = entity.changeDimension(destWorld);
        if (moved != null) {
            moved.teleportTo(targetPos.x, targetPos.y, targetPos.z);
        }
        return moved;
    }

    public static Entity teleport(Entity entity, ServerLevel destWorld) {
        return teleport(entity, destWorld, entity.position());
    }
}
