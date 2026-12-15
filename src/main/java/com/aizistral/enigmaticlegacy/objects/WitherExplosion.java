package com.aizistral.enigmaticlegacy.objects;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 终极凋灵骷髅自定义爆炸逻辑（1.21.1 适配 onExplosionHit 与音效 Holder）。
 */
public class WitherExplosion extends Explosion {
    private final boolean causesFire;
    private final Explosion.BlockInteraction mode;
    private final Random random = new Random();
    private final Level world;
    private final double x;
    private final double y;
    private final double z;
    private final float size;

    public WitherExplosion(Level worldIn, Entity exploderIn, double xIn, double yIn, double zIn, float sizeIn, boolean causesFireIn, BlockInteraction modeIn) {
        super(worldIn, exploderIn, null, null, xIn, yIn, zIn, sizeIn, causesFireIn, modeIn,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE);

        this.world = worldIn;
        this.size = sizeIn;
        this.x = xIn;
        this.y = yIn;
        this.z = zIn;
        this.causesFire = causesFireIn;
        this.mode = modeIn;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void finalizeExplosion(boolean spawnParticles) {
        if (this.world.isClientSide) {
            this.world.playLocalSound(this.x, this.y, this.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS,
                    4.0F, (1.0F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.2F) * 0.7F, false);
        }

        boolean flag = this.mode != Explosion.BlockInteraction.KEEP;
        if (spawnParticles) {
            if (!(this.size < 2.0F) && flag) {
                this.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.x, this.y, this.z, 1.0D, 0.0D, 0.0D);
            } else {
                this.world.addParticle(ParticleTypes.EXPLOSION, this.x, this.y, this.z, 1.0D, 0.0D, 0.0D);
            }
        }

        if (flag) {
            List<Pair<ItemStack, BlockPos>> drops = new ArrayList<>();
            Collections.shuffle(super.getToBlow());

            for (BlockPos blockpos : super.getToBlow()) {
                BlockState blockstate = this.world.getBlockState(blockpos);
                if (!blockstate.isAir()) {
                    this.world.getProfiler().push("explosion_blocks");
                    blockstate.onExplosionHit(this.world, blockpos, this, (stack, pos) -> addOrAppendDrop(drops, stack, pos));
                    this.world.getProfiler().pop();
                }
            }

            for (Pair<ItemStack, BlockPos> pair : drops) {
                Block.popResource(this.world, pair.getSecond(), pair.getFirst());
            }
        }

        if (this.causesFire) {
            for (BlockPos blockpos2 : super.getToBlow()) {
                if (this.random.nextInt(3) == 0 && this.world.getBlockState(blockpos2).isAir()
                        && this.world.getBlockState(blockpos2.below()).isSolidRender(this.world, blockpos2.below())) {
                    this.world.setBlockAndUpdate(blockpos2, Blocks.FIRE.defaultBlockState());
                }
            }
        }
    }

    private static void addOrAppendDrop(List<Pair<ItemStack, BlockPos>> drops, ItemStack stack, BlockPos pos) {
        if (stack.isEmpty()) {
            return;
        }
        for (int i = 0; i < drops.size(); i++) {
            Pair<ItemStack, BlockPos> entry = drops.get(i);
            ItemStack existing = entry.getFirst();
            if (ItemStack.isSameItemSameComponents(existing, stack) && existing.getCount() < existing.getMaxStackSize()) {
                int transferable = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
                existing.grow(transferable);
                stack.shrink(transferable);
                if (stack.isEmpty()) {
                    return;
                }
            }
        }
        drops.add(Pair.of(stack, pos.immutable()));
    }
}
