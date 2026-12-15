package com.aizistral.enigmaticlegacy.proxy;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.Quote;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 通用端逻辑代理，客户端端由 ClientProxy 继承并覆写渲染、界面与音效回调。
 */
public class CommonProxy {
    protected final Map<Player, TransientPlayerData> commonTransientPlayerData;

    public CommonProxy() {
        this.commonTransientPlayerData = new WeakHashMap<>();
    }

    public void displayPermadeathScreen() {
        // 服务端空实现
    }

    public void clearTransientData() {
        this.commonTransientPlayerData.clear();
    }

    public Map<Player, TransientPlayerData> getTransientPlayerData(boolean clientOnly) {
        return this.commonTransientPlayerData;
    }

    public void handleItemPickup(int pickuperId, int itemId) {
        // 服务端空实现
    }

    public void loadComplete() {
        // 服务端空实现
    }

    public void initAuxiliaryRender() {
        // 服务端空实现
    }

    public boolean isInVanillaDimension(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return serverPlayer.level().dimension().equals(this.getOverworldKey())
                    || serverPlayer.level().dimension().equals(this.getNetherKey())
                    || serverPlayer.level().dimension().equals(this.getEndKey());
        }
        return player.level().dimension().equals(this.getOverworldKey())
                || player.level().dimension().equals(this.getNetherKey())
                || player.level().dimension().equals(this.getEndKey());
    }

    public boolean isInDimension(Player player, ResourceKey<Level> world) {
        return player.level().dimension().equals(world);
    }

    public Level getCentralWorld() {
        return SuperpositionHandler.getOverworld();
    }

    public ResourceKey<Level> getOverworldKey() {
        return Level.OVERWORLD;
    }

    public ResourceKey<Level> getNetherKey() {
        return Level.NETHER;
    }

    public ResourceKey<Level> getEndKey() {
        return Level.END;
    }

    public ItemUseAnimation getVisualBlockAction() {
        return ItemUseAnimation.BOW;
    }

    public Player getPlayer(UUID playerID) {
        MinecraftServer server = EnigmaticLegacy.getCurrentServer();
        if (server != null) {
            return server.getPlayerList().getPlayer(playerID);
        }
        return null;
    }

    public Player getClientPlayer() {
        return null;
    }

    public String getClientUsername() {
        return null;
    }

    public void pushRevelationToast(ItemStack renderedStack, int xp, int knowledge) {
        // 服务端空实现
    }

    public void initEntityRendering() {
        // 服务端空实现
    }

    public void spawnBonemealParticles(Level world, BlockPos pos, int data) {
        // 服务端空实现
    }

    public void updateInfinitumCounters() {
        // 服务端空实现
    }

    public void displayReviveAnimation(int entityID, int reviveType) {
        // 服务端空实现
    }

    public void playQuote(Quote quote, int delayTicks) {
        // 服务端空实现（阶段 7 由 ClientProxy 覆写并桥接 QuoteHandler）
    }

    public void markPatchouliEntry(net.minecraft.resources.Identifier id, boolean read) {
        // 服务端空实现
    }

    public void forcePatchouliBookScale() {
        // 服务端空实现
    }

    public void showUpdateNotification(Player player) {
        // 服务端空实现
    }

    public void spawnFlameParticlesClient(double x, double y, double z, int num, boolean check) {
        // 服务端空实现
    }

    public void spawnPortalParticlesClient(double x, double y, double z, int num, double rangeModifier, boolean check) {
        // 服务端空实现
    }

    public void spawnRecallParticlesClient(double x, double y, double z, int num, boolean check) {
        // 服务端空实现
    }

    public void spawnWitherParticlesClient(double x, double y, double z, int num, boolean check, int mode) {
        // 服务端空实现
    }

    public void spawnGenericParticleClient(double x, double y, double z, int num, boolean check, int effectOrdinal) {
        // 服务端空实现
    }

    public void lookAtClient(double x, double y, double z) {
        // 服务端空实现
    }

    public void forceArrowRotationsClient(int entityID, float yaw, float pitch, double vx, double vy, double vz, double px, double py, double pz) {
        // 服务端空实现
    }

    public void pushSlotUnlockedToast(String slotType) {
        // 服务端空实现
    }

    public void onPlayerTickClient(Player player) {
        // 服务端空实现
    }
}
