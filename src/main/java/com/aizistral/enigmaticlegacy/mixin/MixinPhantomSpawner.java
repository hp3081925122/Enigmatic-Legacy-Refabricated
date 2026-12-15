package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在七咒携带者周围额外生成失眠幻翼，无论玩家近期是否休息。
 */
@Mixin(PhantomSpawner.class)
public class MixinPhantomSpawner {
    @Unique
    private int ticksUntilSpawn = 0;

    @Inject(at = @At("RETURN"), method = "tick", cancellable = true)
    private void onHandlePhantomSpawns(ServerLevel world, boolean spawnEnemies, boolean spawnFriendlies,
                                        CallbackInfoReturnable<Integer> info) {
        if (!spawnEnemies || !world.getGameRules().getBoolean(GameRules.RULE_DOINSOMNIA)) {
            return;
        }

        var random = world.random;
        --this.ticksUntilSpawn;
        if (this.ticksUntilSpawn > 0) {
            return;
        }

        this.ticksUntilSpawn += (60 + random.nextInt(60)) * 20;
        if (world.getSkyDarken() < 5 && world.dimensionType().hasSkyLight()) {
            return;
        }

        int i = 0;

        for (ServerPlayer player : world.players()) {
            if (!player.isSpectator() && !player.isCreative()) {
                BlockPos blockpos = player.blockPosition();
                if (!world.dimensionType().hasSkyLight() || (blockpos.getY() >= world.getSeaLevel() && world.canSeeSky(blockpos))) {
                    DifficultyInstance difficulty = world.getCurrentDifficultyAt(blockpos);
                    if (difficulty.isHarderThan(random.nextFloat() * 3.0F)) {
                        ServerStatsCounter stats = player.getStats();
                        int ticksSinceRest = Mth.clamp(stats.getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE);

                        if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING) && !CursedRing.disableInsomnia.getValue()) {
                            if (random.nextInt(ticksSinceRest) <= 72000) {
                                BlockPos spawnPos = blockpos.above(20 + random.nextInt(15))
                                        .east(-10 + random.nextInt(21))
                                        .south(-10 + random.nextInt(21));
                                BlockState blockstate = world.getBlockState(spawnPos);
                                FluidState fluidstate = world.getFluidState(spawnPos);
                                if (NaturalSpawner.isValidEmptySpawnBlock(world, spawnPos, blockstate, fluidstate, EntityType.PHANTOM)) {
                                    SpawnGroupData spawnData = null;
                                    int count = 1 + random.nextInt(difficulty.getDifficulty().getId() + 1);

                                    for (int idx = 0; idx < count; ++idx) {
                                        Phantom phantom = EntityType.PHANTOM.create(world);
                                        if (phantom != null) {
                                            phantom.moveTo(spawnPos, 0.0F, 0.0F);
                                            spawnData = phantom.finalizeSpawn(world, difficulty, MobSpawnType.NATURAL, spawnData, null);
                                            world.addFreshEntityWithPassengers(phantom);
                                        }
                                    }

                                    i += count;
                                }
                            }
                        }
                    }
                }
            }
        }

        info.setReturnValue(info.getReturnValue() + i);
    }
}
