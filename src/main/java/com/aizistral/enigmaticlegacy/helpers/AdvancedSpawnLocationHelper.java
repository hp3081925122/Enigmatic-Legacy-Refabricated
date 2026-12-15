package com.aizistral.enigmaticlegacy.helpers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Random;

/**
 * 玩家重生点与安全出生点定位辅助工具。
 */
public class AdvancedSpawnLocationHelper {

    public static ResourceKey<Level> getPlayerRespawnDimension(ServerPlayer player) {
        ServerPlayer.RespawnConfig config = player.getRespawnConfig();
        return config != null ? config.respawnData().dimension() : Level.OVERWORLD;
    }

    public static BlockPos getRespawnLocation(ServerLevel world, int arg1, int arg2, boolean flag) {
        return getOverworldRespawnPos(world, arg1, arg2, flag);
    }

    private static int someNumberLol(int value) {
        return value <= 16 ? value - 1 : 17;
    }

    public static void fuckBackToSpawn(ServerLevel worldIn, ServerPlayer playerIn) {
        BlockPos blockpos = worldIn.getRespawnData().pos();

        playerIn.teleportTo(blockpos.getX() + 0.5, blockpos.getY(), blockpos.getZ() + 0.5);

        if (worldIn.dimensionType().hasSkyLight() && worldIn.getServer().getWorldData().getGameType() != GameType.ADVENTURE) {
            int i = Math.max(0, worldIn.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.RESPAWN_RADIUS));
            int j = Mth.floor(worldIn.getWorldBorder().getDistanceToBorder(blockpos.getX(), blockpos.getZ()));
            if (j < i) {
                i = j;
            }

            if (j <= 1) {
                i = 1;
            }

            long k = i * 2L + 1;
            long l = k * k;
            int i1 = l > 2147483647L ? Integer.MAX_VALUE : (int) l;
            int j1 = AdvancedSpawnLocationHelper.someNumberLol(i1);
            int k1 = (new Random()).nextInt(i1);

            for (int l1 = 0; l1 < i1; ++l1) {
                int i2 = (k1 + j1 * l1) % i1;
                int j2 = i2 % (i * 2 + 1);
                int k2 = i2 / (i * 2 + 1);
                BlockPos blockpos1 = AdvancedSpawnLocationHelper.getRespawnLocation(worldIn, blockpos.getX() + j2 - i, blockpos.getZ() + k2 - i, false);
                if (blockpos1 != null) {
                    playerIn.teleportTo(blockpos1.getX() + 0.5, blockpos1.getY(), blockpos1.getZ() + 0.5);
                    if (worldIn.noCollision(playerIn)) {
                        break;
                    }
                }
            }
        } else {
            while (!worldIn.noCollision(playerIn) && playerIn.getY() < 255.0D) {
                playerIn.teleportTo(playerIn.getX(), playerIn.getY() + 1.0D, playerIn.getZ());
            }
        }

        while (!worldIn.noCollision(playerIn) && playerIn.getY() < 256.0D) {
            playerIn.teleportTo(playerIn.getX(), playerIn.getY() + 1.0D, playerIn.getZ());
        }
    }

    /**
     * 检索玩家在指定维度内的有效重生位置。
     */
    public static Optional<Vec3> getValidSpawn(final ServerLevel world, final ServerPlayer player) {
        ServerPlayer.RespawnConfig config = player.getRespawnConfig();
        if (world != null && config != null) {
            return ServerPlayer.findRespawnAndUseSpawnBlock(world, config, false)
                    .map(ServerPlayer.RespawnPosAngle::position);
        }
        return Optional.empty();
    }

    @Nullable
    protected static BlockPos getOverworldRespawnPos(ServerLevel level, int x, int z, boolean flag) {
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos(x, 0, z);
        boolean hasCeiling = level.dimensionType().hasCeiling();
        LevelChunk chunk = level.getChunk(x >> 4, z >> 4);
        int i = hasCeiling ? level.getChunkSource().getGenerator().getSpawnHeight(level) : chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15);
        if (i < 0) {
            return null;
        }
        int j = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
        if (j <= i && j > chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x & 15, z & 15)) {
            return null;
        }
        for (int k = i + 1; k >= 0; --k) {
            mutablePos.set(x, k, z);
            BlockState blockstate = level.getBlockState(mutablePos);
            if (!blockstate.getFluidState().isEmpty()) {
                break;
            }
            if (Block.isFaceFull(blockstate.getCollisionShape(level, mutablePos), Direction.UP)) {
                return mutablePos.above().immutable();
            }
        }
        return null;
    }

    @Nullable
    public static BlockPos getSpawnPosInChunk(ServerLevel level, ChunkPos chunkPos, boolean flag) {
        for (int i = chunkPos.getMinBlockX(); i <= chunkPos.getMaxBlockX(); ++i) {
            for (int j = chunkPos.getMinBlockZ(); j <= chunkPos.getMaxBlockZ(); ++j) {
                BlockPos blockpos = getOverworldRespawnPos(level, i, j, flag);
                if (blockpos != null) {
                    return blockpos;
                }
            }
        }
        return null;
    }
}
