package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.items.EndAnchor;
import com.aizistral.enigmaticlegacy.objects.AnchorSearchResult;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * 接入末地锚点自定义重生点查找与充能消耗逻辑，并在服务端玩家死亡前保存遗物快照。
 */
@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer {
    @Unique
    private static final ThreadLocal<AnchorSearchResult> LAST_ANCHOR_RESULT = new ThreadLocal<>();

    @Inject(method = "die", at = @At("HEAD"))
    private void onServerPlayerDieHead(DamageSource source, CallbackInfo info) {
        EnigmaticEventHandler.onEntityDeath((ServerPlayer) (Object) this, source);
    }

    @Inject(method = "findRespawnAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
    private static void onFindRespawnAndUseSpawnBlock(ServerLevel level, BlockPos pos, float angle,
                                                      boolean forced, boolean keepInventory,
                                                      CallbackInfoReturnable<Optional<ServerPlayer.RespawnPosAngle>> info) {
        AnchorSearchResult result = EndAnchor.findAndUseEndAnchor(level, pos, angle, forced, keepInventory);
        if (result.found()) {
            LAST_ANCHOR_RESULT.set(result);
            if (result.location().isPresent()) {
                info.setReturnValue(Optional.of(ServerPlayer.RespawnPosAngle.of(result.location().get(), pos)));
            } else {
                info.setReturnValue(Optional.empty());
            }
        }
    }

    @Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("RETURN"))
    private void onFindRespawnPositionReturn(boolean keepInventory, DimensionTransition.PostDimensionTransition postTransition,
                                             CallbackInfoReturnable<DimensionTransition> info) {
        AnchorSearchResult result = LAST_ANCHOR_RESULT.get();
        LAST_ANCHOR_RESULT.remove();
        if (result == null) {
            return;
        }

        ServerPlayer self = (ServerPlayer) (Object) this;
        BlockPos pos = self.getRespawnPosition();
        float angle = self.getRespawnAngle();
        boolean forced = self.isRespawnForced();

        if (keepInventory && self.server.getLevel(self.getRespawnDimension()) instanceof ServerLevel respawnLevel
                && respawnLevel.dimension() == Level.END && pos != null && result.location().isPresent()) {
            self.setRespawnPosition(Level.END, pos, angle, forced, false);
        }

        if (result.spentCharge() && pos != null && info.getReturnValue() != null) {
            self.connection.send(new ClientboundSoundPacket(
                    SoundEvents.RESPAWN_ANCHOR_DEPLETE,
                    SoundSource.BLOCKS,
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    1.0F,
                    1.0F,
                    self.serverLevel().getRandom().nextLong()
            ));
        }
    }
}
