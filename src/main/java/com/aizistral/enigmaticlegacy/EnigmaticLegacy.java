package com.aizistral.enigmaticlegacy;

import com.aizistral.enigmaticlegacy.api.capabilities.PlayerPlaytimeCounter;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticArmorMaterials;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.brewing.BrewingStackIngredient;
import com.aizistral.enigmaticlegacy.brewing.EnigmaticBrewingRegistry;
import com.aizistral.enigmaticlegacy.brewing.SpecialBrewingRecipe;
import com.aizistral.enigmaticlegacy.brewing.ValidationBrewingRecipe;
import com.aizistral.enigmaticlegacy.config.EtheriumConfigHandler;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.crafting.HiddenRecipe;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticComponents;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticResourceConditions;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.DevotedBelieversHandler;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticUpdateHandler;
import com.aizistral.enigmaticlegacy.handlers.SoulArchive;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.PotionHelper;
import com.aizistral.enigmaticlegacy.items.BlazingCore;
import com.aizistral.enigmaticlegacy.items.CosmicScroll;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.items.EldritchPan;
import com.aizistral.enigmaticlegacy.items.GolemHeart;
import com.aizistral.enigmaticlegacy.objects.AdvancedPotion;
import com.aizistral.enigmaticlegacy.objects.LoggerWrapper;
import com.aizistral.enigmaticlegacy.objects.RegisteredMeleeAttack;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPlayerMotion;
import com.aizistral.enigmaticlegacy.packets.clients.PacketSyncTransientData;
import com.aizistral.enigmaticlegacy.proxy.CommonProxy;
import com.aizistral.enigmaticlegacy.registries.EnigmaticBlocks;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEffects;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEntities;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticLootFunctions;
import com.aizistral.enigmaticlegacy.registries.EnigmaticMenus;
import com.aizistral.enigmaticlegacy.registries.EnigmaticPotions;
import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTiles;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTriggers;
import com.aizistral.etherium.core.EtheriumEventHandler;
import com.aizistral.omniconfig.packets.PacketSyncOptions;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Enigmatic Legacy 1.21.1 Fabric 非官方移植主入口。
 * 原始代码与美术资源版权归 Aizistral 所有，遵循 Enigmatic Legacy License, II Edition。
 */
public class EnigmaticLegacy implements ModInitializer {
    public static final String MODID = "enigmaticlegacy";
    public static final String VERSION = "1.0.0";
    public static final String RELEASE_TYPE = "Release";
    public static final String NAME = "Enigmatic Legacy Fabric";
    public static final Logger INTERNAL_LOGGER = LoggerFactory.getLogger(NAME);
    public static final LoggerWrapper LOGGER = new LoggerWrapper(NAME);
    public static final UUID SOUL_OF_THE_ARCHITECT = UUID.fromString("bfa45411-874a-4ee0-b3bd-00c716059d95");

    public static CommonProxy PROXY = new CommonProxy();
    public static EnigmaticLegacy enigmaticLegacy;
    public static EnigmaticEventHandler enigmaticHandler;
    public static EtheriumEventHandler etheriumHandler;
    public static EtheriumConfigHandler etheriumConfig;
    public static final List<ResourceKey<DamageType>> damageTypesFire = new ArrayList<>();

    private static volatile MinecraftServer currentServer;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public static MinecraftServer getCurrentServer() {
        return currentServer;
    }

    public static void executeOnServer(Consumer<MinecraftServer> action) {
        MinecraftServer server = currentServer;
        if (server != null && action != null) {
            server.execute(() -> action.accept(server));
        }
    }

    /**
     * 判断当前服务端对指定玩家而言是否为远程服务端（专用服务端或非房主联机）。
     */
    public static boolean areWeRemoteServer(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return false;
        }
        return server.isDedicatedServer() || !server.isSingleplayerOwner(player.nameAndId());
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Enigmatic Legacy Fabric (26.1.2)...");
        enigmaticLegacy = this;

        // 先加载配置体系并绑定材料/运行期钩子
        OmniconfigHandler.initialize();
        etheriumConfig = new EtheriumConfigHandler();
        EnigmaticMaterials.setEtheriumConfig(etheriumConfig);
        EnigmaticArmorMaterials.setEtheriumConfig(etheriumConfig);

        bindRuntimeHooks();

        // 注册核心组件与全部原版注册项
        EnigmaticComponents.init();
        EnigmaticResourceConditions.init();
        EnigmaticSounds.initialize();
        EnigmaticEffects.initialize();
        EnigmaticPotions.initialize();
        EnigmaticBlocks.initialize();
        EnigmaticTiles.initialize();
        EnigmaticEntities.initialize();
        EnigmaticMenus.initialize();
        EnigmaticRecipes.initialize();
        EnigmaticLootFunctions.initialize();
        EnigmaticEnchantments.initialize();
        EnigmaticItems.initialize();
        EnigmaticTabs.initialize();
        EnigmaticTriggers.initialize();

        // 注册七咒时长自定义统计项
        Registry.register(BuiltInRegistries.CUSTOM_STAT, PlayerPlaytimeCounter.TIME_WITH_CURSES_STAT,
                PlayerPlaytimeCounter.TIME_WITH_CURSES_STAT);
        Stats.CUSTOM.get(PlayerPlaytimeCounter.TIME_WITH_CURSES_STAT, StatFormatter.TIME);
        Registry.register(BuiltInRegistries.CUSTOM_STAT, PlayerPlaytimeCounter.TIME_WITHOUT_CURSES_STAT,
                PlayerPlaytimeCounter.TIME_WITHOUT_CURSES_STAT);
        Stats.CUSTOM.get(PlayerPlaytimeCounter.TIME_WITHOUT_CURSES_STAT, StatFormatter.TIME);

        // 注册网络通道
        PacketSyncOptions.register();
        EnigmaticNetwork.registerPackets();

        // 初始化通用数据、酿造配方与隐藏合成
        enigmaticHandler = new EnigmaticEventHandler();
        etheriumHandler = new EtheriumEventHandler(etheriumConfig, EnigmaticItems.ETHERIUM_ORE);
        EnigmaticEventHandler.init();
        GolemHeart.buildArmorExclusions();

        damageTypesFire.add(DamageTypes.LAVA);
        damageTypesFire.add(DamageTypes.IN_FIRE);
        damageTypesFire.add(DamageTypes.ON_FIRE);

        // 26.1.2 物品数据组件在 onInitialize 之后才绑定，酿造配方与隐藏合成延迟至组件绑定后幂等初始化
        EnigmaticUpdateHandler.init();

        PROXY.loadComplete();

        DevotedBelieversHandler.getDevotedBelievers().forEach((name, uuid) ->
                LOGGER.getInternal().info("Believer: {}, UUID: {}", name, uuid));

        // 挂载服务端生命周期回调与数据清理
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ensureDynamicRecipesRegistered();
            currentServer = server;
            this.performCleanup();
            SoulArchive.initialize(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (currentServer == server) {
                currentServer = null;
            }
            OmniconfigWrapper.onRemoteServer = false;
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                OmniconfigWrapper.syncAllToPlayer(handler.getPlayer()));

        LOGGER.info("Enigmatic Legacy Fabric initialized successfully.");
    }

    /**
     * 绑定跨阶段运行期钩子，打通基础层与阶段 5 注册对象、配置及网络包之间的调用桥接。
     */
    private static void bindRuntimeHooks() {
        EnigmaticRuntimeHooks.isTheCursedOne = SuperpositionHandler::isTheCursedOne;
        EnigmaticRuntimeHooks.isTheWorthyOne = SuperpositionHandler::isTheWorthyOne;
        EnigmaticRuntimeHooks.isTheBlessedOne = SuperpositionHandler::isTheBlessedOne;
        EnigmaticRuntimeHooks.hasArchitectsFavor = SuperpositionHandler::hasArchitectsFavor;
        EnigmaticRuntimeHooks.hasSpellstoneCooldown = SuperpositionHandler::hasSpellstoneCooldown;
        EnigmaticRuntimeHooks.getSufferingTime = SuperpositionHandler::getSufferingTime;
        EnigmaticRuntimeHooks.roundToPlaces = value -> SuperpositionHandler.roundToPlaces(value, 2);

        EnigmaticRuntimeHooks.getTransientDataMap = clientOnly -> PROXY.getTransientPlayerData(clientOnly);
        EnigmaticRuntimeHooks.getPlayerByUUID = uuid -> PROXY.getPlayer(uuid);
        EnigmaticRuntimeHooks.getClientPlayer = () -> PROXY.getClientPlayer();
        EnigmaticRuntimeHooks.sendSyncTransientToAll = data -> {
            MinecraftServer server = getCurrentServer();
            if (server != null) {
                EnigmaticNetwork.sendToAll(server, new PacketSyncTransientData(data));
            }
        };
        EnigmaticRuntimeHooks.sendSyncTransientToPlayer = (data, player) ->
                EnigmaticNetwork.sendToPlayer(player, new PacketSyncTransientData(data));
        EnigmaticRuntimeHooks.sendSyncTransientToNear = (data, radius) -> {
            Player owner = data.getPlayer();
            if (owner != null && owner.level() instanceof ServerLevel serverLevel) {
                EnigmaticNetwork.sendToNear(serverLevel, owner.getX(), owner.getY(), owner.getZ(), radius,
                        new PacketSyncTransientData(data));
            }
        };
        EnigmaticRuntimeHooks.sendPlayerMotion = (player, vx, vy, vz) ->
                EnigmaticNetwork.sendToPlayer(player, new PacketPlayerMotion(vx, vy, vz));

        EnigmaticRuntimeHooks.getSuperCursedTimeThreshold = () ->
                CursedRing.superCursedTime != null ? CursedRing.superCursedTime.getValue() : 0.995D;
        EnigmaticRuntimeHooks.getCosmicScrollShieldThreshold = () ->
                CosmicScroll.etheriumShieldThreshold != null ? CosmicScroll.etheriumShieldThreshold.getValue().asPercentage() : 80;
        EnigmaticRuntimeHooks.getBlazingCoreTraitorBar = () ->
                BlazingCore.traitorBar != null && BlazingCore.traitorBar.getValue();
        EnigmaticRuntimeHooks.getEldritchPanRepairMaterial = EldritchPan::getRepairMaterial;

        EnigmaticRuntimeHooks.getMainTab = () -> EnigmaticTabs.MAIN;
        EnigmaticRuntimeHooks.getChargedOnSound = () -> EnigmaticSounds.CHARGED_ON;
        EnigmaticRuntimeHooks.getChargedOffSound = () -> EnigmaticSounds.CHARGED_OFF;
        EnigmaticRuntimeHooks.getShieldTriggerSound = () -> EnigmaticSounds.SHIELD_TRIGGER;
        EnigmaticRuntimeHooks.getEtheriumIngot = () -> EnigmaticItems.ETHERIUM_INGOT;
        EnigmaticRuntimeHooks.getAcknowledgmentItem = () -> EnigmaticItems.THE_ACKNOWLEDGMENT;
        EnigmaticRuntimeHooks.getSpellstoneItems = () -> EnigmaticItems.SPELLSTONES;

        EnigmaticRuntimeHooks.getAdvancedPotionById = id -> {
            if (id == null || "empty".equals(id)) {
                return EnigmaticPotions.EMPTY_POTION;
            }
            if (EnigmaticPotions.COMMON_POTIONS != null) {
                for (AdvancedPotion potion : EnigmaticPotions.COMMON_POTIONS) {
                    if (id.equals(potion.getId())) {
                        return potion;
                    }
                }
            }
            if (EnigmaticPotions.ULTIMATE_POTIONS != null) {
                for (AdvancedPotion potion : EnigmaticPotions.ULTIMATE_POTIONS) {
                    if (id.equals(potion.getId())) {
                        return potion;
                    }
                }
            }
            return EnigmaticPotions.EMPTY_POTION;
        };
        EnigmaticRuntimeHooks.getCommonPotions = () -> EnigmaticPotions.COMMON_POTIONS;
        EnigmaticRuntimeHooks.getUltimatePotions = () -> EnigmaticPotions.ULTIMATE_POTIONS;
        EnigmaticRuntimeHooks.parabolicFunc = (player, unused) -> 0.0D;
        EnigmaticRuntimeHooks.parabolicFunction = SuperpositionHandler::parabolicFunction;
        EnigmaticRuntimeHooks.flippedParabolicFunction = SuperpositionHandler::flippedParabolicFunction;
        EnigmaticRuntimeHooks.getCurrentRegistryAccess = () -> {
            MinecraftServer server = getCurrentServer();
            if (server != null) {
                return server.registryAccess();
            }
            var centralWorld = PROXY.getCentralWorld();
            return centralWorld != null ? centralWorld.registryAccess() : null;
        };
    }

    private static volatile boolean dynamicRecipesRegistered = false;

    /**
     * 在 26.1.2 物品数据组件完成绑定后，幂等注册所有自定义酿造配方与隐藏合成配方。
     */
    public static synchronized void ensureDynamicRecipesRegistered() {
        if (dynamicRecipesRegistered) {
            return;
        }
        dynamicRecipesRegistered = true;
        registerBrewingRecipes();
        registerHiddenRecipes();
    }

    private static void registerBrewingRecipes() {
        LOGGER.info("Registering brewing recipes...");

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.RECALL_POTION)) {
            EnigmaticBrewingRegistry.addRecipe(new SpecialBrewingRecipe(
                    BrewingStackIngredient.of(PotionHelper.createVanillaPotion(Items.POTION, Potions.AWKWARD)),
                    BrewingStackIngredient.of(Items.ENDER_EYE),
                    new ItemStack(EnigmaticItems.RECALL_POTION),
                    id("recall_potion")
            ));
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.TWISTED_POTION)) {
            EnigmaticBrewingRegistry.addRecipe(new SpecialBrewingRecipe(
                    BrewingStackIngredient.of(EnigmaticItems.RECALL_POTION),
                    BrewingStackIngredient.of(EnigmaticItems.TWISTED_HEART),
                    new ItemStack(EnigmaticItems.TWISTED_POTION),
                    id("twisted_potion")
            ));
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.COMMON_POTION)) {
            PotionHelper.registerCommonPotions();
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.ULTIMATE_POTION)) {
            PotionHelper.registerBasicUltimatePotions();
            PotionHelper.registerSplashUltimatePotions();
            PotionHelper.registerLingeringUltimatePotions();
        }

        EnigmaticBrewingRegistry.addValidation(new ValidationBrewingRecipe(
                BrewingStackIngredient.of(
                        EnigmaticItems.RECALL_POTION,
                        EnigmaticItems.TWISTED_POTION,
                        EnigmaticItems.ULTIMATE_POTION_LINGERING,
                        EnigmaticItems.COMMON_POTION_LINGERING
                ),
                null
        ));
    }

    private static void registerHiddenRecipes() {
        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.THE_CUBE)) {
            HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.THE_CUBE),
                    new ItemStack(EnigmaticItems.GOLEM_HEART), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(EnigmaticItems.BLAZING_CORE),
                    new ItemStack(EnigmaticItems.ANGEL_BLESSING), new ItemStack(Blocks.OBSIDIAN), new ItemStack(EnigmaticItems.EYE_OF_NEBULA),
                    new ItemStack(EnigmaticItems.OCEAN_STONE), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(EnigmaticItems.VOID_PEARL)
            );
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.ASCENSION_AMULET)) {
            HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.ASCENSION_AMULET),
                    new ItemStack(Items.AMETHYST_SHARD), new ItemStack(EnigmaticItems.ASTRAL_DUST), new ItemStack(Items.AMETHYST_SHARD),
                    new ItemStack(EnigmaticItems.ETHERIUM_INGOT), new ItemStack(EnigmaticItems.ENIGMATIC_AMULET), new ItemStack(EnigmaticItems.ETHERIUM_INGOT),
                    new ItemStack(Items.DRAGON_BREATH), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(Items.DRAGON_BREATH)
            );
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.ELDRITCH_AMULET)) {
            HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.ELDRITCH_AMULET),
                    new ItemStack(EnigmaticItems.EVIL_ESSENCE), new ItemStack(EnigmaticItems.ABYSSAL_HEART), new ItemStack(EnigmaticItems.EVIL_ESSENCE),
                    new ItemStack(Items.NETHERITE_INGOT), new ItemStack(EnigmaticItems.ASCENSION_AMULET), new ItemStack(Items.NETHERITE_INGOT),
                    new ItemStack(EnigmaticItems.TWISTED_HEART), new ItemStack(Items.NETHER_STAR), new ItemStack(EnigmaticItems.TWISTED_HEART)
            );
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.COSMIC_SCROLL)) {
            HiddenRecipe.addRecipe(new ItemStack(EnigmaticItems.COSMIC_SCROLL),
                    new ItemStack(EnigmaticItems.ASTRAL_DUST), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), new ItemStack(EnigmaticItems.ASTRAL_DUST),
                    new ItemStack(EnigmaticItems.ETHERIUM_INGOT), new ItemStack(EnigmaticItems.DARKEST_SCROLL), new ItemStack(EnigmaticItems.ETHERIUM_INGOT),
                    new ItemStack(EnigmaticItems.ASTRAL_DUST), new ItemStack(EnigmaticItems.COSMIC_HEART), new ItemStack(EnigmaticItems.ASTRAL_DUST)
            );
        }
    }

    /**
     * 在服务启动与切档时清理玩家瞬态缓存，防止跨存档状态残留。
     */
    public void performCleanup() {
        PROXY.clearTransientData();
        EnigmaticEventHandler.AGERED_GUARDIANS.clear();
        EnigmaticEventHandler.POSTMORTAL_POSESSIONS.clear();
        EnigmaticEventHandler.KNOCKBACK_THAT_BASTARD.clear();
        EnigmaticEventHandler.DEFERRED_TOASTS.clear();
        EnigmaticEventHandler.DESOLATION_BOXES.clear();
        EnigmaticEventHandler.LAST_SOUL_COMPASS_UPDATE.clear();
        EnigmaticEventHandler.LAST_HEALTH.clear();
        EnigmaticEventHandler.SCHEDULED_DATA_SYNC.clear();
        EnigmaticItems.SOUL_CRYSTAL.attributeDispatcher.clear();
        EnigmaticItems.ENIGMATIC_ITEM.flightMap.clear();
        EnigmaticItems.HEAVEN_SCROLL.flyMap.clear();
        EnigmaticItems.THE_CUBE.clearLocationCache();
        RegisteredMeleeAttack.clearRegistry();
    }
}
