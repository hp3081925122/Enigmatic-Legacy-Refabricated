package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.objects.AdvancedPotion;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * 跨阶段运行时钩子桥接表。
 * 供阶段 4 基础层（API/配置/辅助工具/数据对象）安全访问阶段 5-7 的物品、处理器与网络包逻辑，
 * 避免包间静态初始化循环依赖，并在各阶段完成后由对应模块注册真实实现。
 */
public final class EnigmaticRuntimeHooks {
    public static volatile Predicate<Player> isTheCursedOne = player -> false;
    public static volatile Predicate<Player> isTheWorthyOne = player -> false;
    public static volatile Predicate<Player> isTheBlessedOne = player -> false;
    public static volatile Predicate<Player> hasArchitectsFavor = player -> false;
    public static volatile Predicate<Player> hasSpellstoneCooldown = player -> false;
    public static volatile Function<Player, String> getSufferingTime = player -> "0%";
    public static volatile Function<Double, Double> roundToPlaces = value -> value;

    public static volatile Function<Boolean, Map<Player, TransientPlayerData>> getTransientDataMap = clientOnly -> null;
    public static volatile Function<java.util.UUID, Player> getPlayerByUUID = id -> null;
    public static volatile Supplier<Player> getClientPlayer = () -> null;
    public static volatile java.util.function.Consumer<TransientPlayerData> sendSyncTransientToAll = data -> {};
    public static volatile java.util.function.BiConsumer<TransientPlayerData, ServerPlayer> sendSyncTransientToPlayer = (data, player) -> {};
    public static volatile java.util.function.BiConsumer<TransientPlayerData, Float> sendSyncTransientToNear = (data, radius) -> {};
    public static volatile MotionSender sendPlayerMotion = (player, vx, vy, vz) -> {};

    public static volatile DoubleSupplier getSuperCursedTimeThreshold = () -> 0.995D;
    public static volatile IntSupplierPercent getCosmicScrollShieldThreshold = () -> 80;
    public static volatile BooleanSupplier getBlazingCoreTraitorBar = () -> false;
    public static volatile Supplier<Ingredient> getEldritchPanRepairMaterial = () -> Ingredient.EMPTY;

    public static volatile Supplier<CreativeModeTab> getMainTab = () -> null;
    public static volatile Supplier<SoundEvent> getChargedOnSound = () -> null;
    public static volatile Supplier<SoundEvent> getChargedOffSound = () -> null;
    public static volatile Supplier<SoundEvent> getShieldTriggerSound = () -> null;
    public static volatile Supplier<Item> getEtheriumIngot = () -> null;
    public static volatile Supplier<Item> getAcknowledgmentItem = () -> null;
    public static volatile Supplier<List<Item>> getSpellstoneItems = Collections::emptyList;

    public static volatile Function<String, AdvancedPotion> getAdvancedPotionById = id -> null;
    public static volatile Supplier<List<AdvancedPotion>> getCommonPotions = Collections::emptyList;
    public static volatile Supplier<List<AdvancedPotion>> getUltimatePotions = Collections::emptyList;
    public static volatile java.util.function.BiFunction<Player, Boolean, Double> parabolicFunc = (p, b) -> 0.0D;
    public static volatile TriDoubleFunction parabolicFunction = (min, max, val) -> {
        double range = max - min;
        return range == 0 ? 0 : Math.pow(val / range, 2);
    };
    public static volatile TriDoubleFunction flippedParabolicFunction = (min, max, val) -> {
        double range = max - min;
        return range == 0 ? 0 : 1.0 - Math.pow((val / range) - 1.0, 2);
    };

    public static volatile Supplier<HolderLookup.Provider> getCurrentRegistryAccess = () -> null;

    /**
     * 允许运行期在任何线程/阶段安全读写玩家持久化布尔标签（代理至 CCA 组件）。
     */
    public static boolean getPersistentBoolean(@Nullable Player player, String key, boolean defaultValue) {
        if (player == null) {
            return defaultValue;
        }
        var tag = IPlayerPersistentData.getOrCreate(player);
        return tag.contains(key) ? tag.getBoolean(key) : defaultValue;
    }

    public static void setPersistentBoolean(@Nullable Player player, String key, boolean value) {
        if (player == null) {
            return;
        }
        IPlayerPersistentData.getOrCreate(player).putBoolean(key, value);
    }

    public static boolean hasPersistentTag(@Nullable Player player, String key) {
        return player != null && IPlayerPersistentData.getOrCreate(player).contains(key);
    }

    @FunctionalInterface
    public interface MotionSender {
        void send(ServerPlayer player, double x, double y, double z);
    }

    @FunctionalInterface
    public interface IntSupplierPercent {
        int getAsPercentage();
    }

    @FunctionalInterface
    public interface TriDoubleFunction {
        double apply(double min, double max, double value);
    }

    private EnigmaticRuntimeHooks() {
    }
}
