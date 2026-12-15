package com.aizistral.enigmaticlegacy.handlers;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/**
 * 跨维度无传送门过渡工具（替代 1.20.1 Forge 的 ITeleporter）。
 */
public class RealSmoothTeleporter {

    public RealSmoothTeleporter() {
    }

    public RealSmoothTeleporter(ServerPlayer serverPlayer, double x, double y, double z) {
        serverPlayer.moveTo(x, y, z);
    }

    /**
     * 使用 1.21.1 原版 DimensionTransition 将实体迁移到目标维度，不生成地狱/末地门结构。
     */
    public static Entity teleport(Entity entity, ServerLevel destWorld, Vec3 targetPos) {
        ResourceKey<Level> fromDim = entity.level().dimension();
        DimensionTransition transition = new DimensionTransition(
                destWorld,
                targetPos,
                Vec3.ZERO,
                entity.getYRot(),
                entity.getXRot(),
                DimensionTransition.DO_NOTHING
        );
        Entity moved = entity.changeDimension(transition);
        if (moved instanceof ServerPlayer serverPlayer && fromDim != destWorld.dimension()) {
            CriteriaTriggers.CHANGED_DIMENSION.trigger(serverPlayer, fromDim, destWorld.dimension());
        }
        return moved;
    }

    public static Entity teleport(Entity entity, ServerLevel destWorld) {
        return teleport(entity, destWorld, entity.position());
    }
}
