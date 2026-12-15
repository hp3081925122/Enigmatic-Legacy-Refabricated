package com.aizistral.enigmaticlegacy.blocks;

import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 宇宙蛋糕方块：可无限食用并随随机刻自我再生切片。
 */
public class BlockCosmicCake extends CakeBlock {
    private static final FoodProperties AS_TASTY_AS = Foods.GOLDEN_CARROT;
    protected static final VoxelShape[] SHAPE_BY_BITE = new VoxelShape[] {
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 8.0D, 15.0D),
            Block.box(1.0D, 0.0D, 2.5D, 15.0D, 8.0D, 15.0D),
            Block.box(1.0D, 0.0D, 4.5D, 15.0D, 8.0D, 15.0D),
            Block.box(1.0D, 0.0D, 6.5D, 15.0D, 8.0D, 15.0D),
            Block.box(1.0D, 0.0D, 8.5D, 15.0D, 8.0D, 15.0D),
            Block.box(1.0D, 0.0D, 10.5D, 15.0D, 8.0D, 15.0D),
            Block.box(1.0D, 0.0D, 12.0D, 15.0D, 8.0D, 15.0D)
    };

    public BlockCosmicCake() {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_BITE[state.getValue(BITES)];
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(BITES) > 5) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        InteractionResult res = eatSlice(level, pos, state, player);
        return res.consumesAction()
                ? ItemInteractionResult.sidedSuccess(level.isClientSide)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(BITES) > 5) {
            return InteractionResult.PASS;
        }
        return eatSlice(level, pos, state, player);
    }

    protected static InteractionResult eatSlice(LevelAccessor level, BlockPos pos, BlockState state, Player player) {
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        }
        player.awardStat(Stats.EAT_CAKE_SLICE);
        player.getFoodData().eat(AS_TASTY_AS.nutrition(), AS_TASTY_AS.saturation());
        int i = state.getValue(BITES);
        level.gameEvent(player, GameEvent.EAT, pos);
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));

        if (i < 6) {
            level.setBlock(pos, state.setValue(BITES, i + 1), 3);
        } else {
            level.removeBlock(pos, false);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }

        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 1F, 0.5F + (float) Math.random() * 0.5F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int bites = state.getValue(BITES);
        if (bites > 0) {
            level.setBlock(pos, state.setValue(BITES, bites - 1), 3);
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
            level.playSound(null, pos, EnigmaticSounds.EAT_REVERSE, SoundSource.BLOCKS, 1F, 0.5F + (float) Math.random() * 0.5F);
        }
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(BITES) > 0;
    }
}
