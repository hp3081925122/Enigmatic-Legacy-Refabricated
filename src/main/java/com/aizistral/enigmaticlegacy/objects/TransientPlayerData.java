package com.aizistral.enigmaticlegacy.objects;

import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.UUID;

/**
 * 玩家瞬态状态数据容器，记录火焰免疫条、法术石冷却、禁忌果实与磁铁开关等客户端/服务端同步状态。
 */
public class TransientPlayerData {
    private static final String TAG_CONSUMED_FRUIT = "ConsumedForbiddenFruit";
    private static final String TAG_DISABLED_MAGNET = "DisabledMagnetEffects";
    private static final String TAG_UNLOCKED_NARRATOR = "ELUnlockedNarrator";

    public static TransientPlayerData get(Player player) {
        boolean clientOnly = player.level().isClientSide();
        Map<Player, TransientPlayerData> map = EnigmaticRuntimeHooks.getTransientDataMap.apply(clientOnly);
        if (map == null) {
            return new TransientPlayerData(player);
        }

        TransientPlayerData existing = map.get(player);
        if (existing != null) {
            return existing;
        } else {
            TransientPlayerData data = new TransientPlayerData(player);
            map.put(player, data);
            return data;
        }
    }

    public static boolean set(Player player, TransientPlayerData data) {
        boolean clientOnly = player.level().isClientSide();
        Map<Player, TransientPlayerData> map = EnigmaticRuntimeHooks.getTransientDataMap.apply(clientOnly);

        if (data != null && map != null) {
            map.put(player, data);
            return true;
        } else {
            return false;
        }
    }

    public void syncToClients(float blockRadius) {
        EnigmaticRuntimeHooks.sendSyncTransientToNear.accept(this, blockRadius);
    }

    public void syncToAllClients() {
        EnigmaticRuntimeHooks.sendSyncTransientToAll.accept(this);
    }

    public void syncToPlayer() {
        if (this.getPlayer() instanceof ServerPlayer serverPlayer) {
            EnigmaticRuntimeHooks.sendSyncTransientToPlayer.accept(this, serverPlayer);
        }
    }

    public void syncToPlayer(ServerPlayer player) {
        if (this.getPlayer() instanceof ServerPlayer && player != null) {
            EnigmaticRuntimeHooks.sendSyncTransientToPlayer.accept(this, player);
        }
    }

    @Environment(EnvType.CLIENT)
    public void syncToServer() {
        // 占位保留
    }

    private final WeakReference<Player> player;
    private int fireImmunityTimer;
    private int fireImmunityTimerCap;
    public int spellstoneCooldown;
    private int fireImmunityTimerLast;
    private Boolean consumedForbiddenFruit;
    private Boolean disabledMagnetEffects;
    private Boolean unlockedNarrator;
    private boolean elytraBoosting;
    private boolean hasEyeOfNebulaPower;

    public boolean needsSync = false;

    public TransientPlayerData(Player thePlayer) {
        this.player = new WeakReference<>(thePlayer);
        this.fireImmunityTimer = 0;
        this.spellstoneCooldown = 0;
        this.fireImmunityTimerLast = 0;
        this.fireImmunityTimerCap = 300 * 100 + this.getFireDiff();
    }

    public int getFireDiff() {
        return 20 * 100;
    }

    public int getFireImmunityTimerLast() {
        return this.fireImmunityTimerLast;
    }

    public void setFireImmunityTimerLast(int fireImmunityTimerLast) {
        this.fireImmunityTimerLast = fireImmunityTimerLast;
    }

    public int getFireImmunityTimerCap() {
        return this.fireImmunityTimerCap;
    }

    @Environment(EnvType.CLIENT)
    public float getFireImmunityFraction(float partialTick) {
        double coolFiller;
        if (EnigmaticRuntimeHooks.getBlazingCoreTraitorBar.getAsBoolean()) {
            coolFiller = EnigmaticRuntimeHooks.parabolicFunction.apply(0, this.fireImmunityTimerCap - this.getFireDiff(), this.fireImmunityTimerLast);
        } else {
            coolFiller = EnigmaticRuntimeHooks.flippedParabolicFunction.apply(0, this.fireImmunityTimerCap - this.getFireDiff(), this.fireImmunityTimerLast);
        }
        return (float) coolFiller;
    }

    public int getFireImmunityTimer() {
        return this.fireImmunityTimer;
    }

    public int getSpellstoneCooldown() {
        return this.spellstoneCooldown;
    }

    public void setFireImmunityTimer(int fireImmunityTimer) {
        int newValue = Math.min(Math.max(fireImmunityTimer, 0), this.fireImmunityTimerCap);

        if (newValue != this.fireImmunityTimer) {
            this.needsSync = true;
        }

        this.fireImmunityTimerLast = fireImmunityTimer;
        this.fireImmunityTimer = newValue;
    }

    public void setSpellstoneCooldown(int spellstoneCooldown) {
        int newValue = Math.max(spellstoneCooldown, 0);

        if (this.spellstoneCooldown != newValue) {
            this.needsSync = true;
            this.spellstoneCooldown = newValue;

            Player owner = this.player.get();
            if (owner != null) {
                for (Item spellstone : EnigmaticRuntimeHooks.getSpellstoneItems.get()) {
                    owner.getCooldowns().addCooldown(spellstone.getDefaultInstance(), this.spellstoneCooldown);
                }
            }
        }
    }

    public Boolean getConsumedForbiddenFruit() {
        return this.consumedForbiddenFruit != null
                ? this.consumedForbiddenFruit
                : (this.consumedForbiddenFruit = EnigmaticRuntimeHooks.getPersistentBoolean(this.player.get(), TAG_CONSUMED_FRUIT, false));
    }

    public void setConsumedForbiddenFruit(Boolean consumedForbiddenFruit) {
        this.consumedForbiddenFruit = consumedForbiddenFruit;
        EnigmaticRuntimeHooks.setPersistentBoolean(this.player.get(), TAG_CONSUMED_FRUIT, Boolean.TRUE.equals(consumedForbiddenFruit));
    }

    public Boolean getDisabledMagnetRingEffects() {
        return this.disabledMagnetEffects != null
                ? this.disabledMagnetEffects
                : (this.disabledMagnetEffects = EnigmaticRuntimeHooks.getPersistentBoolean(this.player.get(), TAG_DISABLED_MAGNET, false));
    }

    public void setDisabledMagnetRingEffects(Boolean disabledMagnetEffects) {
        this.disabledMagnetEffects = disabledMagnetEffects;
        EnigmaticRuntimeHooks.setPersistentBoolean(this.player.get(), TAG_DISABLED_MAGNET, Boolean.TRUE.equals(disabledMagnetEffects));
    }

    public boolean isElytraBoosting() {
        return this.elytraBoosting;
    }

    public void setElytraBoosting(boolean elytraBoosting) {
        this.elytraBoosting = elytraBoosting;
    }

    public Boolean getUnlockedNarrator() {
        return this.unlockedNarrator != null
                ? this.unlockedNarrator
                : (this.unlockedNarrator = EnigmaticRuntimeHooks.getPersistentBoolean(this.player.get(), TAG_UNLOCKED_NARRATOR, false));
    }

    public void setUnlockedNarrator(Boolean unlockedNarrator) {
        this.unlockedNarrator = unlockedNarrator;
        EnigmaticRuntimeHooks.setPersistentBoolean(this.player.get(), TAG_UNLOCKED_NARRATOR, Boolean.TRUE.equals(unlockedNarrator));
    }

    public boolean hasEyeOfNebulaPower() {
        return this.hasEyeOfNebulaPower;
    }

    public void setEyeOfNebulaPower(boolean hasOrNo) {
        this.hasEyeOfNebulaPower = hasOrNo;
    }

    public Player getPlayer() {
        return this.player.get();
    }

    public static FriendlyByteBuf encode(TransientPlayerData data, FriendlyByteBuf buf) {
        buf.writeUUID(data.player.get().getUUID());
        buf.writeInt(data.spellstoneCooldown);
        buf.writeInt(data.fireImmunityTimer);
        buf.writeInt(data.fireImmunityTimerCap);
        buf.writeInt(data.fireImmunityTimerLast);
        buf.writeBoolean(data.getConsumedForbiddenFruit());
        buf.writeBoolean(data.getDisabledMagnetRingEffects());
        buf.writeBoolean(data.getUnlockedNarrator());
        buf.writeBoolean(data.isElytraBoosting());

        return buf;
    }

    public static TransientPlayerData decode(FriendlyByteBuf buf) {
        UUID playerID = buf.readUUID();
        int spellstoneCooldown = buf.readInt();
        int fireImmunityTimer = buf.readInt();
        int fireImmunityTimerCap = buf.readInt();
        int fireImmunityTimerLast = buf.readInt();
        boolean consumedForbiddenFruit = buf.readBoolean();
        boolean disabledMagnetEffects = buf.readBoolean();
        boolean unlockedNarrator = buf.readBoolean();
        boolean elytraBoosting = buf.readBoolean();

        Player player = EnigmaticRuntimeHooks.getPlayerByUUID.apply(playerID);

        if (player != null) {
            TransientPlayerData data = new TransientPlayerData(player);
            data.spellstoneCooldown = spellstoneCooldown;
            data.fireImmunityTimer = fireImmunityTimer;
            data.fireImmunityTimerCap = fireImmunityTimerCap;
            data.fireImmunityTimerLast = fireImmunityTimerLast;
            data.consumedForbiddenFruit = consumedForbiddenFruit;
            data.disabledMagnetEffects = disabledMagnetEffects;
            data.unlockedNarrator = unlockedNarrator;
            data.elytraBoosting = elytraBoosting;

            return data;
        }

        return null;
    }
}
