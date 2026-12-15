package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Random;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * 范围挖掘辅助工具，实现平面 3x3、立方体范围开采与掉落/经验结算。
 */
public class AOEMiningHelper {
    public static final Random random = new Random();

    /**
     * 尝试围绕目标位置按视线朝向平面挖掘 3x3x1 区域内的相邻方块。
     */
    public static void attemptBreakNeighbors(Level world, BlockPos pos, Player player, Set<Block> effectiveOn, Predicate<BlockState> predicate, boolean checkHarvestLevel) {
        HitResult trace = AOEMiningHelper.calcRayTrace(world, player, ClipContext.Fluid.ANY);

        if (trace.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockTrace = (BlockHitResult) trace;
            Direction face = blockTrace.getDirection();

            var enchantmentRegistry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            int fortuneLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantmentRegistry.getOrThrow(Enchantments.FORTUNE), player.getMainHandItem());
            int silkLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantmentRegistry.getOrThrow(Enchantments.SILK_TOUCH), player.getMainHandItem());

            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) {
                        continue;
                    }

                    BlockPos target = null;
                    if (face == Direction.UP || face == Direction.DOWN) {
                        target = pos.offset(a, 0, b);
                    } else if (face == Direction.NORTH || face == Direction.SOUTH) {
                        target = pos.offset(a, b, 0);
                    } else if (face == Direction.EAST || face == Direction.WEST) {
                        target = pos.offset(0, a, b);
                    }

                    if (target != null) {
                        AOEMiningHelper.attemptBreak(world, target, player, effectiveOn, predicate, fortuneLevel, silkLevel, checkHarvestLevel, player.getMainHandItem(), (objPos, objState) -> {
                        });
                    }
                }
            }
        }
    }

    /**
     * 执行单个方块的破坏、掉落与经验球生成，并回调工具耐久消耗逻辑。
     */
    public static void attemptBreak(Level world, BlockPos pos, Player player, Set<Block> effectiveOn, Predicate<BlockState> predicate, int fortuneLevel, int silkLevel, boolean checkHarvestLevel, ItemStack tool, BiConsumer<BlockPos, BlockState> toolDamageConsumer) {
        if (pos == null) {
            return;
        }
        BlockState state = world.getBlockState(pos);
        BlockEntity blockEntity = world.getBlockEntity(pos);

        ItemStack activeTool = tool != null && !tool.isEmpty() ? tool : player.getMainHandItem();
        boolean validHarvest = !checkHarvestLevel || activeTool.isCorrectToolForDrops(state);
        boolean isEffective = effectiveOn.contains(state.getBlock()) || predicate.test(state);
        boolean unbreakable = state.is(BlockTags.WITHER_IMMUNE) || state.getBlock() == Blocks.SPAWNER || state.getDestroySpeed(world, pos) < 0F;

        if (validHarvest && isEffective && !unbreakable) {
            world.destroyBlock(pos, false);
            Block.dropResources(state, world, pos, blockEntity, player, activeTool);

            if (toolDamageConsumer != null) {
                toolDamageConsumer.accept(pos, state);
            }

            if (world instanceof ServerLevel serverLevel) {
                state.spawnAfterBreak(serverLevel, pos, activeTool, true);
            }
        }
    }

    public static BlockHitResult calcRayTrace(Level worldIn, Player player, ClipContext.Fluid fluidMode) {
        return Item.getPlayerPOVHitResult(worldIn, player, fluidMode);
    }

    public static Vector3 calcRayTrace(Level worldIn, Player player, ClipContext.Fluid fluidMode, double distance) {
        float f = player.getXRot();
        float f1 = player.getYRot();
        Vec3 vector3d = player.getEyePosition(1.0F);
        float f2 = Mth.cos(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
        float f3 = Mth.sin(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
        float f4 = -Mth.cos(-f * ((float) Math.PI / 180F));
        float f5 = Mth.sin(-f * ((float) Math.PI / 180F));
        float f6 = f3 * f4;
        float f7 = f2 * f4;
        Vec3 vector3d1 = vector3d.add(f6 * distance, f5 * distance, f7 * distance);
        HitResult result = worldIn.clip(new ClipContext(vector3d, vector3d1, ClipContext.Block.OUTLINE, fluidMode, player));

        if (result.getType() == HitResult.Type.BLOCK) {
            return new Vector3(result.getLocation());
        } else {
            return new Vector3(player.getLookAngle()).multiply(64F).add(new Vector3(player.position()));
        }
    }

    public static void harvestPlane(Level world, Player player, Direction dir, BlockPos pos, Predicate<BlockState> predicate, int radius, boolean harvestLevelCheck, @Nullable BlockPos excludedBlock, ItemStack tool, BiConsumer<BlockPos, BlockState> toolDamageConsumer) {
        var enchantmentRegistry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        int fortuneLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantmentRegistry.getOrThrow(Enchantments.FORTUNE), player.getMainHandItem());
        int silkLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantmentRegistry.getOrThrow(Enchantments.SILK_TOUCH), player.getMainHandItem());
        int supRad = (radius - 1) / 2;

        for (int a = -supRad; a <= supRad; a++) {
            for (int b = -supRad; b <= supRad; b++) {
                BlockPos target = null;

                if (dir == Direction.UP || dir == Direction.DOWN) {
                    target = pos.offset(a, 0, b);
                } else if (dir == Direction.NORTH || dir == Direction.SOUTH) {
                    target = pos.offset(a, b, 0);
                } else if (dir == Direction.EAST || dir == Direction.WEST) {
                    target = pos.offset(0, a, b);
                }

                if (excludedBlock != null && excludedBlock.equals(target)) {
                    continue;
                }

                AOEMiningHelper.attemptBreak(world, target, player, Sets.newHashSet(), predicate, fortuneLevel, silkLevel, harvestLevelCheck, tool, toolDamageConsumer);
            }
        }
    }

    public static void harvestCube(Level world, Player player, Direction dir, BlockPos centralPos, Predicate<BlockState> predicate, int planeRadius, int depth, boolean harvestLevelCheck, @Nullable BlockPos excludedBlock, ItemStack tool, BiConsumer<BlockPos, BlockState> toolDamageConsumer) {
        for (int a = 0; a < depth; a++) {
            int x = 0;
            int y = 0;
            int z = 0;

            if (dir == Direction.UP) {
                y -= a;
            } else if (dir == Direction.DOWN) {
                y += a;
            } else if (dir == Direction.SOUTH) {
                z -= a;
            } else if (dir == Direction.NORTH) {
                z += a;
            } else if (dir == Direction.EAST) {
                x -= a;
            } else if (dir == Direction.WEST) {
                x += a;
            }

            AOEMiningHelper.harvestPlane(world, player, dir, centralPos.offset(x, y, z), predicate, planeRadius, harvestLevelCheck, excludedBlock, tool, toolDamageConsumer);
        }
    }
}
