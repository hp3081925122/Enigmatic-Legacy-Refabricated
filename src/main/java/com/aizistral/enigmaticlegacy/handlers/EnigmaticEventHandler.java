package com.aizistral.enigmaticlegacy.handlers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.capabilities.IPlaytimeCounter;
import com.aizistral.enigmaticlegacy.api.events.EndPortalActivatedEvent;
import com.aizistral.enigmaticlegacy.api.events.EnterBlockEvent;
import com.aizistral.enigmaticlegacy.api.events.SummonedEntityEvent;
import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.api.quack.IAbyssalHeartBearer;
import com.aizistral.enigmaticlegacy.api.quack.IEntityPersistentData;
import com.aizistral.enigmaticlegacy.api.quack.IProperShieldUser;
import com.aizistral.enigmaticlegacy.client.Quote;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.effects.GrowingBloodlustEffect;
import com.aizistral.enigmaticlegacy.effects.GrowingHungerEffect;
import com.aizistral.enigmaticlegacy.enchantments.CeaselessEnchantment;
import com.aizistral.enigmaticlegacy.enchantments.SlayerEnchantment;
import com.aizistral.enigmaticlegacy.enchantments.SorrowCurse;
import com.aizistral.enigmaticlegacy.enchantments.TorrentEnchantment;
import com.aizistral.enigmaticlegacy.enchantments.WrathEnchantment;
import com.aizistral.enigmaticlegacy.entities.PermanentItemEntity;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticComponents;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.handlers.SoulArchive;
import com.aizistral.enigmaticlegacy.helpers.BlueSkiesHelper;
import com.aizistral.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.helpers.PotionHelper;
import com.aizistral.enigmaticlegacy.items.*;
import com.aizistral.enigmaticlegacy.items.EnigmaticAmulet.AmuletColor;
import com.aizistral.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import com.aizistral.enigmaticlegacy.mixin.AccessorAbstractArrowEntity;
import com.aizistral.enigmaticlegacy.objects.CooldownMap;
import com.aizistral.enigmaticlegacy.objects.DimensionalPosition;
import com.aizistral.enigmaticlegacy.objects.Perhaps;
import com.aizistral.enigmaticlegacy.objects.RegisteredMeleeAttack;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.packets.clients.PacketCosmicRevive;
import com.aizistral.enigmaticlegacy.packets.clients.PacketForceArrowRotations;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPatchouliForce;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPermadeath;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPortalParticles;
import com.aizistral.enigmaticlegacy.packets.clients.PacketRecallParticles;
import com.aizistral.enigmaticlegacy.packets.clients.PacketSetEntryState;
import com.aizistral.enigmaticlegacy.packets.clients.PacketSlotUnlocked;
import com.aizistral.enigmaticlegacy.packets.clients.PacketSyncPlayTime;
import com.aizistral.enigmaticlegacy.packets.clients.PacketWitherParticles;
import com.aizistral.enigmaticlegacy.registries.EnigmaticBlocks;
import com.aizistral.enigmaticlegacy.registries.EnigmaticDamageTypes;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEffects;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticPotions;
import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import com.aizistral.enigmaticlegacy.triggers.BeheadingTrigger;
import com.aizistral.enigmaticlegacy.triggers.ForbiddenFruitTrigger;
import com.aizistral.enigmaticlegacy.triggers.RevelationTomeBurntTrigger;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketDropRule;
import eu.pb4.trinkets.api.event.TrinketDropCallback;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.minecraft.tags.EntityTypeTags;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 模组核心事件处理器（完整迁入上游全部 48 个服务端/通用事件回调、Trinkets 掉落规则与战利品表注入）。
 */
public class EnigmaticEventHandler {
    public static final String NBT_KEY_PATCHOULIFORCE = "enigmaticlegacy.patchouliforce";
    public static final String NBT_KEY_ENIGMATICGIFT = "enigmaticlegacy.firstjoin";
    public static final String NBT_KEY_CURSEDGIFT = "enigmaticlegacy.cursedgift";
    public static final String NBT_KEY_ENABLESPELLSTONE = "enigmaticlegacy.spellstones_enabled";
    public static final String NBT_KEY_ENABLERING = "enigmaticlegacy.rings_enabled";
    public static final String NBT_KEY_ENABLESCROLL = "enigmaticlegacy.scrolls_enabled";

    public static final Identifier FIREBAR_LOCATION = EnigmaticLegacy.id("textures/gui/firebar.png");
    public static final Identifier ICONS_LOCATION = EnigmaticLegacy.id("textures/gui/generic_icons.png");

    public static final CooldownMap DEFERRED_TOASTS = new CooldownMap();
    public static final Map<LivingEntity, Float> KNOCKBACK_THAT_BASTARD = new WeakHashMap<>();
    public static final Random THEY_SEE_ME_ROLLIN = new Random();
    public static final Multimap<Player, Item> POSTMORTAL_POSESSIONS = ArrayListMultimap.create();
    public static final Multimap<Player, Guardian> AGERED_GUARDIANS = ArrayListMultimap.create();
    public static final Map<Player, AABB> DESOLATION_BOXES = new WeakHashMap<>();
    public static final Map<Player, Float> LAST_HEALTH = new WeakHashMap<>();
    public static final Map<Player, Integer> LAST_SOUL_COMPASS_UPDATE = new WeakHashMap<>();
    public static final List<ServerPlayer> SCHEDULED_DATA_SYNC = new ArrayList<>();

    public static int scheduledCubeRevive = -1;
    public static boolean isPoisonHurt = false;
    public static boolean isApplyingNightVision = false;

    private static final ThreadLocal<LivingEntity> CAPTURING_ENTITY = new ThreadLocal<>();
    private static final ThreadLocal<List<ItemEntity>> CAPTURED_DROPS = new ThreadLocal<>();
    private static final ThreadLocal<LivingEntity> DEATH_RECORDED_FOR = new ThreadLocal<>();

    /**
     * 向 Fabric API 与 Trinkets 事件总线统一挂载全部事件回调。
     */
    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher));

        ServerLivingEntityEvents.ALLOW_DEATH.register(EnigmaticEventHandler::onAllowDeath);
        ServerPlayerEvents.COPY_FROM.register(EnigmaticEventHandler::onPlayerClone);
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                onPlayerRespawn(newPlayer, alive));
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) ->
                onPlayerChangedDimension(player));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                onPlayerJoin(handler.getPlayer()));

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> onEntityJoinWorld(entity));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide() && !player.isSpectator()) {
                RegisteredMeleeAttack.registerAttack(player);
            }
            return InteractionResult.PASS;
        });

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            onLootTablesLoaded(key, tableBuilder, registries);
            if (EnigmaticLegacy.etheriumHandler != null) {
                EnigmaticLegacy.etheriumHandler.onLootTablesLoaded(key, tableBuilder);
            }
        });

        EntityElytraEvents.CUSTOM.register((entity, tickElytra) -> {
            ItemStack elytra = SuperpositionHandler.getEnigmaticElytra(entity);
            if (elytra == null || !elytra.is(EnigmaticItems.ENIGMATIC_ELYTRA)) {
                return false;
            }
            if (!EnigmaticItems.ENIGMATIC_ELYTRA.canElytraFly(elytra, entity)) {
                return false;
            }
            if (tickElytra) {
                return EnigmaticItems.ENIGMATIC_ELYTRA.elytraFlightTick(elytra, entity, entity.getFallFlyingTicks());
            }
            return true;
        });

        TrinketDropCallback.EVENT.register(EnigmaticLegacy.id("curio_drops"), EnigmaticEventHandler::onCurioDrops);

        EndPortalActivatedEvent.EVENT.register(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Quote.END_DOORSTEP.playOnceIfUnlocked(player, 40);
            }
        });

        SummonedEntityEvent.EVENT.register(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                if (event.getSummonedEntity() instanceof WitherBoss) {
                    Quote.COUNTLESS_DEAD.playOnceIfUnlocked(player, 20);
                } else if (event.getSummonedEntity() instanceof EnderDragon) {
                    Quote.HORRIBLE_EXISTENCE.playOnceIfUnlocked(player, 100);
                }
            }
        });

        EnterBlockEvent.EVENT.register(event -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getBlockState().getBlock() == Blocks.END_GATEWAY) {
                Quote.I_WANDERED.playOnceIfUnlocked(player, 160);
            }
        });
    }

    /**
     * 客户端 Tooltip 隐匿辅助（阶段 7 ItemTooltipCallback 将直接调用此方法）。
     */
    public static void obscureCursedTooltip(@Nullable Player player, ItemStack stack, List<Component> tooltip) {
        if (player != null && !player.isCreative()) {
            if (stack.is(EnigmaticItems.CURSED_RING)) {
                if (CursedRing.concealAbilities.getValue() && !SuperpositionHandler.isTheCursedOne(player)) {
                    SuperpositionHandler.obscureTooltip(tooltip);
                }
            } else if (stack.getItem() instanceof ICursed) {
                if (!SuperpositionHandler.isTheCursedOne(player)) {
                    tooltip.replaceAll(component -> {
                        if (component.getContents() instanceof TranslatableContents loc) {
                            if (loc.getKey().startsWith("tooltip.enigmaticlegacy.cursedOnesOnly")) {
                                return component;
                            }
                        }

                        return Component.literal(SuperpositionHandler.obscureString(component.getString()))
                                .withStyle(component.getStyle());
                    });
                }
            }
        }
    }

    @Nullable
    public static ItemStack onGetProjectile(ItemStack weapon, ItemStack arrows) {
        if (weapon.getItem() instanceof CrossbowItem
                && EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.CEASELESS, weapon) > 0) {
            if (arrows.isEmpty() && CeaselessEnchantment.allowNoArrow.getValue()) {
                return new ItemStack(Items.ARROW, 64);
            } else if (arrows.getItem() instanceof ArrowItem) {
                ItemStack arrowsCopy = arrows.copy();
                arrowsCopy.setCount(64);
                return arrowsCopy;
            }
        }
        return null;
    }

    private static void registerCommands(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("haveadv")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("advancement", IdentifierArgument.id())
                        .suggests((context, suggestBuilder) -> net.minecraft.commands.SharedSuggestionProvider.suggestResource(
                                context.getSource().getServer().getAdvancements().getAllAdvancements().stream().map(AdvancementHolder::id), suggestBuilder))
                        .executes(source -> {
                            ServerPlayer player = source.getSource().getPlayerOrException();
                            Identifier advId = IdentifierArgument.getId(source, "advancement");
                            AdvancementHolder adv = source.getSource().getServer().getAdvancements().get(advId);

                            if (adv != null) {
                                boolean have = SuperpositionHandler.hasAdvancement(player, adv.id());
                                MutableComponent reply = Component.literal("Advancement exists, and you "
                                        + (have ? "do" : "don't") + " have it.");
                                source.getSource().sendSuccess(() -> reply.withStyle(have ? ChatFormatting.GREEN : ChatFormatting.RED), true);
                                return 1;
                            } else {
                                source.getSource().sendFailure(Component.literal("Advancement does not exist."));
                                return 0;
                            }
                        }));
        dispatcher.register(builder);

        dispatcher.register(Commands.literal("getringtime")
                .requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(EnigmaticEventHandler::handleGetRingTime)));

        dispatcher.register(Commands.literal("setringtime")
                .requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("ticks", LongArgumentType.longArg(0))
                                .executes(EnigmaticEventHandler::handleSetRingTime))));

        dispatcher.register(Commands.literal("setnoringtime")
                .requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("ticks", LongArgumentType.longArg(0))
                                .executes(EnigmaticEventHandler::handleSetNoRingTime))));

        dispatcher.register(Commands.literal("getnoringtime")
                .requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(EnigmaticEventHandler::handleGetNoRingTime)));
    }

    private static int handleGetNoRingTime(CommandContext<CommandSourceStack> source) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(source, "player");
        IPlaytimeCounter counter = IPlaytimeCounter.get(player);
        String name = player.getDisplayName().getString();
        long time = counter.getTimeWithoutCurses();
        String percent = SuperpositionHandler.getNoSufferingTime(player);

        Component reply = Component.literal(name + " is not bearing the Seven Curses for " + time
                + " ticks, or " + percent + " of their time in this world.").withStyle(ChatFormatting.GREEN);
        source.getSource().sendSuccess(() -> reply, true);
        return Command.SINGLE_SUCCESS;
    }

    private static int handleSetNoRingTime(CommandContext<CommandSourceStack> source) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(source, "player");
        long ticks = LongArgumentType.getLong(source, "ticks");
        IPlaytimeCounter counter = IPlaytimeCounter.get(player);
        String name = player.getDisplayName().getString();

        counter.setTimeWithoutCurses(ticks);
        ticks = counter.getTimeWithoutCurses();

        Component reply = Component.literal(name + "'s time without Seven Curses was set to " + ticks + " ticks.")
                .withStyle(ChatFormatting.GREEN);
        source.getSource().sendSuccess(() -> reply, true);
        return Command.SINGLE_SUCCESS;
    }

    private static int handleGetRingTime(CommandContext<CommandSourceStack> source) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(source, "player");
        IPlaytimeCounter counter = IPlaytimeCounter.get(player);
        String name = player.getDisplayName().getString();
        long time = counter.getTimeWithCurses();
        String percent = SuperpositionHandler.getSufferingTime(player);

        Component reply = Component.literal(name + " is bearing the Seven Curses for " + time
                + " ticks, or " + percent + " of their time in this world.").withStyle(ChatFormatting.GREEN);
        source.getSource().sendSuccess(() -> reply, true);
        return Command.SINGLE_SUCCESS;
    }

    private static int handleSetRingTime(CommandContext<CommandSourceStack> source) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(source, "player");
        long ticks = LongArgumentType.getLong(source, "ticks");
        IPlaytimeCounter counter = IPlaytimeCounter.get(player);
        String name = player.getDisplayName().getString();

        counter.setTimeWithCurses(ticks);
        ticks = counter.getTimeWithCurses();

        Component reply = Component.literal(name + "'s time with Seven Curses was set to " + ticks + " ticks.")
                .withStyle(ChatFormatting.GREEN);
        source.getSource().sendSuccess(() -> reply, true);
        return Command.SINGLE_SUCCESS;
    }

    public static boolean onApplyPotionCanceled(LivingEntity entity, MobEffectInstance effect) {
        if (isApplyingNightVision) {
            return false;
        }

        Identifier effectId = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
        if (Identifier.fromNamespaceAndPath("mana-and-artifice", "chrono-exhaustion").equals(effectId)) {
            return false;
        }

        if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.VOID_PEARL)) {
            return true;
        } else if ((SuperpositionHandler.hasCurio(entity, EnigmaticItems.ENIGMATIC_ITEM)
                || SuperpositionHandler.hasCurio(entity, EnigmaticItems.THE_CUBE))
                && !effect.getEffect().value().isBeneficial()) {
            return true;
        }
        return false;
    }

    public static int onEnchantmentLevelSet(Level level, BlockPos where, int enchantLevel) {
        boolean shouldBoost = false;
        int radius = 16;
        List<Player> players = level.getEntitiesOfClass(Player.class,
                new AABB(where.getX() - radius, where.getY() - radius, where.getZ() - radius,
                        where.getX() + radius, where.getY() + radius, where.getZ() + radius));

        for (Player player : players) {
            if (SuperpositionHandler.isTheCursedOne(player)) {
                shouldBoost = true;
                break;
            }
        }

        if (shouldBoost) {
            return enchantLevel + CursedRing.enchantingBonus.getValue();
        }
        return enchantLevel;
    }

    public static void onItemBurnt(ItemStack fuelStack) {
        if (fuelStack != null && !fuelStack.isEmpty() && fuelStack.getItem() instanceof RevelationTome) {
            MinecraftServer server = EnigmaticLegacy.getCurrentServer();
            if (server != null && ItemNBTHelper.verifyExistance(fuelStack, RevelationTome.lastHolderTag)) {
                ServerPlayer player = server.getPlayerList().getPlayer(
                        ItemNBTHelper.getUUID(fuelStack, RevelationTome.lastHolderTag, java.util.UUID.randomUUID()));
                if (player != null) {
                    RevelationTomeBurntTrigger.INSTANCE.trigger(player);
                }
            }
        }
    }

    public static float onBreakSpeed(Player player, float originalSpeed) {
        float correctedSpeed = originalSpeed;

        float miningBoost = 1.0F;
        if (SuperpositionHandler.hasCurio(player, EnigmaticItems.MINING_CHARM)) {
            miningBoost += MiningCharm.breakSpeedBonus.getValue().asModifier();
        }

        if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_SCROLL)) {
            miningBoost += CursedScroll.miningBoost.getValue().asModifier() * SuperpositionHandler.getCurseAmount(player);
        }

        if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(player, AmuletColor.GREEN)) {
            miningBoost += 0.25F;
        }

        if (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
            miningBoost += 0.6F;
        }

        if (!player.onGround()) {
            if (SuperpositionHandler.hasCurio(player, EnigmaticItems.HEAVEN_SCROLL)
                    || SuperpositionHandler.hasCurio(player, EnigmaticItems.FABULOUS_SCROLL)
                    || SuperpositionHandler.hasCurio(player, EnigmaticItems.ENIGMATIC_ITEM)) {
                correctedSpeed *= 5F;
            }
        }

        if (player.isEyeInFluid(FluidTags.WATER) && player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED) < 1.0D) {
            if (SuperpositionHandler.hasCurio(player, EnigmaticItems.OCEAN_STONE)) {
                correctedSpeed *= 5F;
            }
        }

        return correctedSpeed * miningBoost;
    }

    public static double onLivingKnockback(LivingEntity entity, double strength) {
        double modified = strength;
        if (KNOCKBACK_THAT_BASTARD.containsKey(entity)) {
            float knockbackPower = KNOCKBACK_THAT_BASTARD.get(entity);
            modified *= knockbackPower;
            KNOCKBACK_THAT_BASTARD.remove(entity);
        }

        if (entity instanceof Player player && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
            modified *= CursedRing.knockbackDebuff.getValue().asModifier();
        }
        return modified;
    }

    public static float getSwimSpeedMultiplier(LivingEntity entity) {
        float multiplier = 1.0F;
        if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.OCEAN_STONE)) {
            multiplier += OceanStone.swimminSpeedBoost.getValue().asModifier(false);
        }
        if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.THE_CUBE)) {
            multiplier += 1.0F;
        }
        if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(entity, AmuletColor.BLUE)) {
            multiplier += 0.25F;
        }
        return multiplier;
    }

    public static boolean onEntitySpawnBlocked(Mob entity, EntitySpawnReason spawnType) {
        if (spawnType == EntitySpawnReason.NATURAL) {
            if (entity instanceof Piglin || entity instanceof ZombifiedPiglin
                    || entity instanceof IronGolem || entity instanceof EnderMan) {
                return DESOLATION_BOXES.values().stream().anyMatch(entity.getBoundingBox()::intersects);
            }
        }
        return false;
    }

    public static void syncPlayTime(Player player) {
        if (!player.level().isClientSide() && player.level() instanceof ServerLevel serverLevel) {
            var counter = IPlaytimeCounter.get(player);
            counter.matchStats();
            EnigmaticNetwork.sendToNear(serverLevel, player.getX(), player.getY(), player.getZ(), 64.0D,
                    new PacketSyncPlayTime(player.getUUID(), counter.getTimeWithCurses(), counter.getTimeWithoutCurses()));
        }
    }

    private static void onPlayerChangedDimension(ServerPlayer player) {
        LAST_SOUL_COMPASS_UPDATE.remove(player);

        if (player.level().dimension() == Level.NETHER) {
            Quote.SULFUR_AIR.playOnceIfUnlocked(player, 240);
        } else if (player.level().dimension() == Level.END) {
            Quote.TORTURED_ROCKS.playOnceIfUnlocked(player, 240);
        }
    }

    public static void onLivingTick(LivingEntity living) {
        if (!living.isAlive()) {
            return;
        }

        if (!living.level().isClientSide()) {
            if (living instanceof EnderMan || living instanceof Shulker) {
                CompoundTag pData = ((IEntityPersistentData) living).enigmaticlegacy$getPersistentData();
                int cooldown = pData.getIntOr("ELTeleportBlock", 0);

                if (cooldown > 0) {
                    if (--cooldown > 0) {
                        pData.putInt("ELTeleportBlock", cooldown);
                    } else {
                        pData.remove("ELTeleportBlock");
                    }
                }
            }
        }

        if (SuperpositionHandler.hasCurio(living, EnigmaticItems.BLAZING_CORE) && !living.getActiveEffects().isEmpty()) {
            Collection<MobEffectInstance> effects = new ArrayList<>(living.getActiveEffects());

            for (MobEffectInstance effect : effects) {
                if (effect.getEffect().value().equals(EnigmaticEffects.MOLTEN_HEART.value())) {
                    if (living.tickCount % 2 == 0 && effect.duration > 0) {
                        effect.duration += 1;
                    }
                } else {
                    if (living.level() instanceof ServerLevel sl) {
                        effect.tickServer(sl, living, () -> {});
                    } else {
                        effect.tickClient();
                    }
                }
            }
        }

        if (living instanceof Player player) {
            if (!player.level().isClientSide()) {
                SCHEDULED_DATA_SYNC.removeIf(p -> {
                    TransientPlayerData.get(p).syncToPlayer();
                    return true;
                });

                var counter = IPlaytimeCounter.get(player);

                if (SuperpositionHandler.isTheCursedOne(player)) {
                    counter.incrementTimeWithCurses();
                } else {
                    counter.incrementTimeWithoutCurses();
                }

                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.DESOLATION_RING)
                        && SuperpositionHandler.isTheWorthyOne(player)) {
                    DESOLATION_BOXES.put(player, SuperpositionHandler.getBoundingBoxAroundEntity(player, 128));
                } else {
                    DESOLATION_BOXES.remove(player);
                }

                if (SuperpositionHandler.hasItem(player, EnigmaticItems.SOUL_COMPASS)) {
                    Integer lastUpdate = LAST_SOUL_COMPASS_UPDATE.get(player);

                    if (lastUpdate == null || player.tickCount - lastUpdate > 10) {
                        var optional = SuperpositionHandler.updateSoulCompass((ServerPlayer) player);

                        optional.ifPresent(tuple -> {
                            BlockPos pos = tuple.getB();

                            if (player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < 256) {
                                player.level().getChunkAt(pos);
                                UUID id = tuple.getA();
                                int radius = 3;

                                AABB box = new AABB(pos.getX() - radius, pos.getY() - radius, pos.getZ() - radius,
                                        pos.getX() + radius, pos.getY() + radius, pos.getZ() + radius);

                                List<PermanentItemEntity> list = player.level().getEntitiesOfClass(
                                        PermanentItemEntity.class, box, entity -> entity.getUUID().equals(id));

                                if (list.isEmpty()) {
                                    SoulArchive.getInstance().removeItem(id);
                                }
                            }
                        });
                    }
                }

                if (player.tickCount % 100 == 0) {
                    syncPlayTime(player);
                }
            }

            if (Float.isNaN(player.getHealth())) {
                player.setHealth(0F);
            }

            if (Float.isNaN(player.getAbsorptionAmount())) {
                player.setAbsorptionAmount(0F);
            }

            BlueSkiesHelper.maybeFixCapability(player);

            if (EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
                FoodData foodStats = player.getFoodData();
                foodStats.setFoodLevel(20);
                foodStats.saturationLevel = 0F;

                if (player.hasEffect(MobEffects.HUNGER)) {
                    player.removeEffect(MobEffects.HUNGER);
                }
            }

            if (!CursedRing.disableInsomnia.getValue()) {
                if (player.isSleeping() && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
                    if (player.getSleepTimer() == 5) {
                        if (player instanceof ServerPlayer) {
                            player.sendSystemMessage(Component.translatable("message.enigmaticlegacy.cursed_sleep")
                                    .withStyle(ChatFormatting.RED));
                        }
                    } else if (player.getSleepTimer() > 90) {
                        player.sleepCounter = 90;
                    }
                }
            }

            if (player.isOnFire() && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
                player.setRemainingFireTicks(player.getRemainingFireTicks() + 2);
            }

            if (player instanceof ServerPlayer) {
                if (SuperpositionHandler.hasSpellstoneCooldown(player)) {
                    SuperpositionHandler.tickSpellstoneCooldown(player, 1);
                }

                TransientPlayerData data = TransientPlayerData.get(player);
                data.setFireImmunityTimer(data.getFireImmunityTimer() - (player.isOnFire() ? 100 : 200));

                if (data.needsSync) {
                    data.syncToPlayer();
                    data.needsSync = false;
                }

                EnigmaticItems.ENIGMATIC_ITEM.handleEnigmaticFlight(player);
                EnigmaticItems.ENIGMATIC_ELYTRA.onPlayerTickServer(player);

                for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
                    ItemStack stack = player.getInventory().getItem(i);

                    if (stack != null && !stack.isEmpty()) {
                        if (stack.is(EnigmaticItems.UNWITNESSED_AMULET)) {
                            stack = new ItemStack(EnigmaticItems.ENIGMATIC_AMULET);
                            EnigmaticItems.ENIGMATIC_AMULET.setInscription(stack, player.getGameProfile().name());

                            if (EnigmaticAmulet.seededColorGen.getValue()) {
                                EnigmaticItems.ENIGMATIC_AMULET.setSeededColor(stack);
                            } else {
                                EnigmaticItems.ENIGMATIC_AMULET.setRandomColor(stack);
                            }

                            player.getInventory().setItem(i, stack);
                        } else if (CursedRing.autoEquip.getValue() && !player.isCreative() && !player.isSpectator()
                                && stack.is(EnigmaticItems.CURSED_RING)) {
                            if (!SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
                                if (SuperpositionHandler.tryForceEquip(player, stack)) {
                                    player.getInventory().setItem(i, ItemStack.EMPTY);
                                }
                            }
                        }
                    }
                }

                List<ItemStack> handItems = ImmutableList.of(player.getMainHandItem());
                if (handItems.stream().anyMatch(s -> s.is(EnigmaticItems.ELDRITCH_PAN))) {
                    int currentTicks = EldritchPan.HOLDING_DURATIONS.getOrDefault(player, 0);

                    if (SuperpositionHandler.cannotHunger(player)) {
                        int bloodlustAmplifier = Math.min(currentTicks / GrowingBloodlustEffect.ticksPerLevel.getValue(), 9);
                        player.addEffect(new MobEffectInstance(EnigmaticEffects.GROWING_BLOODLUST,
                                MobEffectInstance.INFINITE_DURATION, bloodlustAmplifier, true, true));
                    } else {
                        int hungerAmplifier = Math.min(currentTicks / GrowingHungerEffect.ticksPerLevel.getValue(), 9);
                        player.addEffect(new MobEffectInstance(EnigmaticEffects.GROWING_HUNGER,
                                MobEffectInstance.INFINITE_DURATION, hungerAmplifier, true, true));
                    }

                    EldritchPan.HOLDING_DURATIONS.put(player, currentTicks + 1);
                } else {
                    EldritchPan.HOLDING_DURATIONS.put(player, 0);
                    player.removeEffect(EnigmaticEffects.GROWING_HUNGER);
                    player.removeEffect(EnigmaticEffects.GROWING_BLOODLUST);
                }
            } else {
                EnigmaticLegacy.PROXY.onPlayerTickClient(player);
            }
        }
    }

    private static boolean onAllowDeath(LivingEntity entity, DamageSource source, float damageAmount) {
        if (entity instanceof Player player && !entity.level().isClientSide()) {
            if (isPoisonHurt && source.is(DamageTypes.MAGIC)) {
                player.setHealth(1);
                return false;
            } else if (LAST_HEALTH.containsKey(player) && LAST_HEALTH.get(player) >= 1.5F
                    && SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
                player.setHealth(1);
                return false;
            } else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ENIGMATIC_ITEM)
                    || player.getInventory().contains(new ItemStack(EnigmaticItems.ENIGMATIC_ITEM))
                    || source.is(EnigmaticDamageTypes.NEMESIS_CURSE)) {
                player.setHealth(1);
                return false;
            } else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.VOID_PEARL)
                    && Math.random() <= VoidPearl.undeadProbability.getValue().asMultiplier(false)) {
                player.setHealth(1);
                return false;
            } else if (SuperpositionHandler.isTheWorthyOne(player)) {
                if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM) {
                    if (Math.random() <= TheInfinitum.undeadProbability.getValue().asMultiplier(false)) {
                        player.setHealth(1);
                        return false;
                    }
                }
            }

            if (EnigmaticItems.COSMIC_SCROLL.tryRevive(player)) {
                return false;
            }

            if (player instanceof ServerPlayer serverPlayer && SuperpositionHandler.hasCurio(serverPlayer, EnigmaticItems.THE_CUBE)) {
                if (!SuperpositionHandler.hasSpellstoneCooldown(serverPlayer)) {
                    serverPlayer.setHealth(serverPlayer.getMaxHealth() * 0.3F);

                    EnigmaticItems.THE_CUBE.triggerActiveAbility(serverPlayer.level(), serverPlayer,
                            SuperpositionHandler.getCurioStack(serverPlayer, EnigmaticItems.THE_CUBE));

                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 2));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 1200, 1));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 1200, 1));

                    if (serverPlayer.level() instanceof ServerLevel serverLevel) {
                        EnigmaticNetwork.sendToNear(serverLevel, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                                128, new PacketCosmicRevive(serverPlayer.getId(), 1));
                    }
                    return false;
                }
            }
        } else if (!entity.level().isClientSide()) {
            if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.ENIGMATIC_ITEM)
                    || source.is(EnigmaticDamageTypes.NEMESIS_CURSE)) {
                entity.setHealth(1);
                return false;
            } else if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.VOID_PEARL)
                    && Math.random() <= VoidPearl.undeadProbability.getValue().asMultiplier(false)) {
                entity.setHealth(1);
                return false;
            }
        }
        return true;
    }

    public static void onEntityDeath(LivingEntity entity, DamageSource source) {
        if (DEATH_RECORDED_FOR.get() == entity) {
            return;
        }
        DEATH_RECORDED_FOR.set(entity);
        try {
            if (entity instanceof ServerPlayer player) {
                POSTMORTAL_POSESSIONS.removeAll(player);

                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
                    POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.CURSED_RING);
                }

                SuperpositionHandler.setPersistentBoolean(player, "DeathFromEntity", source.getEntity() instanceof LivingEntity);

                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ENIGMATIC_AMULET)
                        || SuperpositionHandler.hasItem(player, EnigmaticItems.ENIGMATIC_AMULET)) {
                    POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ENIGMATIC_AMULET);
                } else if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ASCENSION_AMULET)
                        || SuperpositionHandler.hasItem(player, EnigmaticItems.ASCENSION_AMULET)) {
                    POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ASCENSION_AMULET);
                }

                if (SuperpositionHandler.hasItem(player, EnigmaticItems.CURSED_STONE)) {
                    POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.CURSED_STONE);

                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        ItemStack itemstack = player.getInventory().getItem(i);
                        if (!itemstack.isEmpty() && itemstack.getItem() == EnigmaticItems.CURSED_STONE) {
                            itemstack.setCount(0);
                        }
                    }
                }

                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ESCAPE_SCROLL)) {
                    POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ESCAPE_SCROLL);

                    if (!player.level().isClientSide()) {
                        ItemStack tomeStack = SuperpositionHandler.getCurioStack(player, EnigmaticItems.ESCAPE_SCROLL);
                        if (tomeStack != null && !tomeStack.isEmpty()) {
                            PermanentItemEntity droppedTomeStack = new PermanentItemEntity(player.level(),
                                    player.getX(), player.getY() + (player.getBbHeight() / 2), player.getZ(), tomeStack.copy());
                            droppedTomeStack.setPickupDelay(10);
                            player.level().addFreshEntity(droppedTomeStack);
                            tomeStack.shrink(1);
                        }
                    }
                }

                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ELDRITCH_AMULET)
                        && SuperpositionHandler.isTheWorthyOne(player)) {
                    EnigmaticItems.ELDRITCH_AMULET.storeInventory(player);
                    POSTMORTAL_POSESSIONS.put(player, EnigmaticItems.ELDRITCH_AMULET);
                } else {
                    EquipmentSlot[] armorSlots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
                    for (int i = 0; i < armorSlots.length; i++) {
                        ItemStack armor = player.getItemBySlot(armorSlots[i]);

                        if (!armor.isEmpty() && EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.ETERNAL_BINDING, armor) > 0) {
                            player.setItemSlot(armorSlots[i], ItemStack.EMPTY);
                            final int slotIdx = i;
                            ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), armor)
                                    .result()
                                    .ifPresent(saved -> SuperpositionHandler.setPersistentTag(player, "EternallyBoundArmor" + slotIdx, saved));
                        }
                    }
                }
            }

            if (source.getEntity() instanceof ServerPlayer player) {
                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
                    EnigmaticItems.THE_CUBE.applyRandomEffect(player, true);
                }

                if (entity instanceof WitherBoss) {
                    int killedWither = SuperpositionHandler.getPersistentInteger(player, "TimesKilledWither", 0);

                    if (killedWither <= 0) {
                        Quote.BREATHES_RELIEVED.play(player, 140);
                        killedWither++;
                    } else if (killedWither == 1) {
                        Quote.APPALING_PRESENCE.play(player, 140);
                        killedWither++;
                    } else if (killedWither == 2) {
                        Quote.TERRIFYING_FORM.play(player, 140);
                        killedWither++;
                    } else if (killedWither > 2 && killedWither < 5) {
                        killedWither++;
                    } else if (killedWither == 4) {
                        Quote.WHETHER_IT_IS.play(player, 140);
                        killedWither++;
                    }

                    SuperpositionHandler.setPersistentInteger(player, "TimesKilledWither", killedWither);
                }
            }

            if (source.getDirectEntity() instanceof ServerPlayer attacker) {
                ItemStack weapon = attacker.getMainHandItem();

                if (weapon.is(EnigmaticItems.ELDRITCH_PAN)) {
                    Identifier killedType = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());

                    if (EldritchPan.addKillIfNotPresent(weapon, killedType)) {
                        attacker.sendSystemMessage(Component.translatable("message.enigmaticlegacy.eldritch_pan_buff")
                                .withStyle(ChatFormatting.GOLD));
                    }
                }
            }
        } finally {
            DEATH_RECORDED_FOR.remove();
        }
    }

    private static TrinketDropRule onCurioDrops(TrinketDropRule rule, ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.ETERNAL_BINDING, stack) > 0) {
            return TrinketDropRule.KEEP;
        }

        if (entity instanceof ServerPlayer player) {
            if (POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ELDRITCH_AMULET)) {
                if (EnigmaticEnchantmentHelper.getEnchantmentLevel(Enchantments.VANISHING_CURSE, stack) <= 0) {
                    return TrinketDropRule.KEEP;
                }
            }

            if (hadUnholyStone(player) && player.level().dimension() == EnigmaticLegacy.PROXY.getNetherKey()) {
                BlockPos deathPos = player.blockPosition();

                if (isThereLava(player.level(), deathPos)) {
                    BlockPos surfacePos = deathPos;

                    while (true) {
                        BlockPos nextAbove = surfacePos.offset(0, 1, 0);
                        if (isThereLava(player.level(), nextAbove)) {
                            surfacePos = nextAbove;
                        } else {
                            break;
                        }
                    }

                    boolean confirmLavaPool = true;
                    for (int i = -3; i <= 2; ++i) {
                        final int fi = i;
                        boolean checkArea = BlockPos.betweenClosedStream(surfacePos.offset(-3, i, -3), surfacePos.offset(3, i, 3))
                                .map(blockPos -> fi <= 0 ? isThereLava(player.level(), blockPos)
                                        : player.level().isEmptyBlock(blockPos) || isThereLava(player.level(), blockPos))
                                .reduce((prevResult, nextElement) -> prevResult && nextElement)
                                .orElse(false);
                        confirmLavaPool = confirmLavaPool && checkArea;
                    }

                    if (confirmLavaPool && (stack.is(EnigmaticItems.CURSED_RING) || stack.is(EnigmaticItems.DESOLATION_RING))) {
                        EnigmaticItems.SOUL_CRYSTAL.setLostCrystals(player, EnigmaticItems.SOUL_CRYSTAL.getLostCrystals(player) + 1);
                        SuperpositionHandler.destroyCurio(player, EnigmaticItems.CURSED_RING);
                        SuperpositionHandler.destroyCurio(player, EnigmaticItems.DESOLATION_RING);

                        player.level().playSound(null, player.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.PLAYERS, 1.0F, 0.5F);
                        SuperpositionHandler.setPersistentBoolean(player, "DestroyedCursedRing", true);
                        return TrinketDropRule.DESTROY;
                    }
                }
            }
        }

        return rule;
    }

    private static boolean isThereLava(Level world, BlockPos pos) {
        FluidState fluidState = world.getBlockState(pos).getFluidState();
        return fluidState != null && fluidState.is(FluidTags.LAVA) && fluidState.isSource();
    }

    public static float onLivingHeal(LivingEntity entity, float amount) {
        float modified = amount;
        if (entity instanceof Player player) {
            if (modified <= 1.0F && EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
                modified *= ForbiddenFruit.regenerationSubtraction.getValue().asModifierInverted();
            }

            if (SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_SCROLL)) {
                modified += modified * (CursedScroll.regenBoost.getValue().asModifier() * SuperpositionHandler.getCurseAmount(player));
            }
        }
        return modified;
    }

    public static boolean onProjectileImpact(Projectile arrow, HitResult hitResult) {
        if (hitResult instanceof EntityHitResult result && result.getEntity() instanceof LivingEntity target) {
            if (!target.level().isClientSide()) {
                if (arrow.getOwner() == target) {
                    for (String tag : arrow.entityTags()) {
                        if (tag.startsWith("AB_DEFLECTED")) {
                            try {
                                int time = Integer.parseInt(tag.split(":")[1]);
                                if (arrow.tickCount - time < 10) {
                                    return false;
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                    }
                }

                boolean trigger = false;
                double chance = 0.0D;

                if (SuperpositionHandler.hasCurio(target, EnigmaticItems.ANGEL_BLESSING)) {
                    trigger = true;
                    chance += AngelBlessing.deflectChance.getValue().asModifier(false);
                }

                if (SuperpositionHandler.hasCurio(target, EnigmaticItems.THE_CUBE)) {
                    trigger = true;
                    chance += 0.35;
                }

                if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(target, AmuletColor.VIOLET)) {
                    trigger = true;
                    chance += 0.15;
                }

                if (trigger && Math.random() <= chance) {
                    arrow.setDeltaMovement(arrow.getDeltaMovement().scale(-1.0D));
                    arrow.yRotO = arrow.getYRot() + 180.0F;
                    arrow.setYRot(arrow.getYRot() + 180.0F);

                    if (arrow instanceof AbstractArrow absar) {
                        if (!(absar instanceof ThrownTrident)) {
                            absar.setOwner(target);
                        }

                        ((AccessorAbstractArrowEntity) absar).clearHitEntities();
                        absar.pickup = Pickup.CREATIVE_ONLY;
                        ((AccessorAbstractArrowEntity) absar).callSetPierceLevel((byte) 0);
                    } else if (arrow instanceof AbstractHurtingProjectile hurting) {
                        hurting.setOwner(target);
                    }

                    arrow.entityTags().removeIf(tag -> tag.startsWith("AB_DEFLECTED"));
                    arrow.addTag("AB_DEFLECTED:" + arrow.tickCount);

                    if (target.level() instanceof ServerLevel serverLevel) {
                        EnigmaticNetwork.sendToNear(serverLevel, target.getX(), target.getY(), target.getZ(), 64.0D,
                                new PacketForceArrowRotations(arrow.getId(), arrow.getYRot(), arrow.getXRot(),
                                        arrow.getDeltaMovement().x, arrow.getDeltaMovement().y, arrow.getDeltaMovement().z,
                                        arrow.getX(), arrow.getY(), arrow.getZ()));
                    }
                    target.level().playSound(null, target.blockPosition(), EnigmaticSounds.DEFLECT, SoundSource.PLAYERS,
                            1.0F, 0.95F + (float) (Math.random() * 0.1D));
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean onEntityAttacked(LivingEntity target, DamageSource source, float amount) {
        if (target.level().isClientSide()) {
            return false;
        }

        boolean canceled = false;

        if (target.hasEffect(EnigmaticEffects.MOLTEN_HEART) && EnigmaticEffects.MOLTEN_HEART_EFFECT.providesImmunity(source)) {
            return true;
        }

        if (source.is(DamageTypes.FALL)) {
            if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(target, AmuletColor.MAGENTA) && amount <= 2.0f) {
                canceled = true;
            }
        }

        List<ItemStack> advancedCurios = SuperpositionHandler.getAdvancedCurios(target);
        if (!advancedCurios.isEmpty()) {
            for (ItemStack advancedCurioStack : advancedCurios) {
                ItemSpellstoneCurio advancedCurio = (ItemSpellstoneCurio) advancedCurioStack.getItem();
                if (advancedCurio.immunityList.stream().anyMatch(source::is)) {
                    canceled = true;
                }
            }
        }

        if (SuperpositionHandler.hasCurio(target, EnigmaticItems.EYE_OF_NEBULA) && !canceled) {
            if (EyeOfNebula.dodgeProbability.getValue().roll() && target.invulnerableTime <= 10
                    && source.getEntity() instanceof LivingEntity) {
                for (int counter = 0; counter <= 32; counter++) {
                    if (SuperpositionHandler.validTeleportRandomly(target, target.level(), (int) EyeOfNebula.dodgeRange.getValue())) {
                        break;
                    }
                }
                target.invulnerableTime = 20;
                canceled = true;
            }
        }

        if (target instanceof Player player) {
            if (!player.getAbilities().invulnerable && player.getEffect(MobEffects.FIRE_RESISTANCE) == null) {
                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE) && !canceled && source.is(DamageTypes.LAVA)) {
                    TransientPlayerData data = TransientPlayerData.get(player);

                    if (data.getFireImmunityTimer() < data.getFireImmunityTimerCap()) {
                        if (data.getFireImmunityTimer() < (data.getFireImmunityTimerCap() - (data.getFireDiff()))) {
                            canceled = true;
                        }

                        if (data.getFireImmunityTimer() == 0 && !player.level().isClientSide() && player.level() instanceof ServerLevel serverLevel) {
                            player.level().playSound(null, player.blockPosition(), SoundEvents.LAVA_EXTINGUISH,
                                    SoundSource.PLAYERS, 1.0F, 0.5F + (THEY_SEE_ME_ROLLIN.nextFloat() * 0.5F));
                            EnigmaticNetwork.sendToNear(serverLevel, player.getX(), player.getY(), player.getZ(), 32,
                                    new PacketWitherParticles(player.getX(), player.getY(0.25D), player.getZ(), 8, false, 1));
                        }

                        data.setFireImmunityTimer(data.getFireImmunityTimer() + 200);
                    }
                }
            }
        } else if (!canceled && source.getDirectEntity() instanceof Player player && source.is(DamageTypes.PLAYER_ATTACK)) {
            if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.EXTRADIMENSIONAL_EYE) {
                if (ItemNBTHelper.verifyExistance(player.getMainHandItem(), "BoundDimension")) {
                    if (ItemNBTHelper.getString(player.getMainHandItem(), "BoundDimension", "minecraft:overworld")
                            .equals(target.level().dimension().identifier().toString())) {
                        ItemStack stack = player.getMainHandItem();

                        if (target.level() instanceof ServerLevel serverLevel) {
                            EnigmaticNetwork.sendToNear(serverLevel, target.getX(), target.getY(), target.getZ(), 128,
                                    new PacketPortalParticles(target.getX(), target.getY() + (target.getBbHeight() / 2), target.getZ(), 96, 1.5D, false));
                        }

                        target.level().playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                                SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
                        target.teleportTo(ItemNBTHelper.getDouble(stack, "BoundX", 0D),
                                ItemNBTHelper.getDouble(stack, "BoundY", 0D),
                                ItemNBTHelper.getDouble(stack, "BoundZ", 0D));
                        target.level().playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                                SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));

                        if (target.level() instanceof ServerLevel serverLevel) {
                            EnigmaticNetwork.sendToNear(serverLevel, target.getX(), target.getY(), target.getZ(), 128,
                                    new PacketRecallParticles(target.getX(), target.getY() + (target.getBbHeight() / 2), target.getZ(), 48, false));
                        }

                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        return true;
                    }
                }
            }

            float knockbackPower = 1F;

            if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_TWIST
                    && SuperpositionHandler.isTheCursedOne(player)) {
                knockbackPower += TheTwist.knockbackBonus.getValue().asModifier(false);
            } else if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM
                    && SuperpositionHandler.isTheWorthyOne(player)) {
                knockbackPower += TheInfinitum.knockbackBonus.getValue().asModifier(false);
            } else if (player.getMainHandItem() != null && player.getMainHandItem().is(EnigmaticItems.ENDER_SLAYER)
                    && SuperpositionHandler.isTheCursedOne(player)) {
                if (EnigmaticItems.ENDER_SLAYER.isEndDweller(target)) {
                    knockbackPower += EnderSlayer.endKnockbackBonus.getValue().asModifier(false);
                }
            }

            if (target instanceof Player victim && SuperpositionHandler.hasArchitectsFavor(player)) {
                if (!SuperpositionHandler.isTheBlessedOne(victim)) {
                    knockbackPower += CosmicScroll.unchosenKnockbackBonus.getValue().asModifier(false);
                }
            }

            if (knockbackPower > 1) {
                KNOCKBACK_THAT_BASTARD.put(target, (target instanceof Phantom ? (knockbackPower * 1.5F) : knockbackPower));
            }
        }

        if (!canceled && target instanceof Animal animal && source.getEntity() instanceof Player player) {
            if (SuperpositionHandler.hasItem(player, EnigmaticItems.ANIMAL_GUIDEBOOK)) {
                if (EnigmaticItems.ANIMAL_GUIDEBOOK.isProtectedAnimal(animal)) {
                    canceled = true;

                    if (animal.getTarget() == player) {
                        canceled = false;
                    } else {
                        for (WrappedGoal goal : animal.targetSelector.getAvailableGoals()) {
                            if (goal.getGoal() instanceof TargetGoal targetGoal && targetGoal.targetMob == player) {
                                canceled = false;
                            }
                        }
                    }

                    Brain<?> brain = animal.getBrain();
                    if (brain != null) {
                        try {
                            var memory = brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                                    ? brain.getMemory(MemoryModuleType.ATTACK_TARGET) : Optional.empty();
                            if (memory.isPresent() && memory.get() == player) {
                                canceled = false;
                            }
                        } catch (NullPointerException ex) {
                            // 忽略部分模组动物 Brain 空指针异常
                        }
                    }
                }
            }
        }

        return canceled;
    }

    /**
     * 伤害计算主管道，返回负值代表事件被取消。
     */
    public static float onEntityHurt(LivingEntity entity, DamageSource source, float initialAmount) {
        if (entity instanceof Player player && initialAmount > 0 && player.hasEffect(EnigmaticEffects.BLAZING_STRENGTH)) {
            player.removeEffect(EnigmaticEffects.BLAZING_STRENGTH);
        }

        float amount = initialAmount;
        if (amount >= Float.MAX_VALUE) {
            return amount;
        }

        if (source.getEntity() instanceof LivingEntity attacker) {
            Entity immediateSource = source.getDirectEntity();

            if (immediateSource instanceof ThrownTrident || immediateSource instanceof LivingEntity) {
                ItemStack mainhandStack = ItemStack.EMPTY;
                if (immediateSource instanceof ThrownTrident trident) {
                    ItemStack tridentItem = trident.getWeaponItem();
                    if (tridentItem != null) {
                        mainhandStack = tridentItem;
                    }
                } else if (immediateSource instanceof LivingEntity livingImmediate && livingImmediate.getMainHandItem() != null) {
                    mainhandStack = livingImmediate.getMainHandItem();
                }

                int torrentLevel = EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.TORRENT, mainhandStack);
                int wrathLevel = EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.WRATH, mainhandStack);

                if (torrentLevel > 0) {
                    amount += TorrentEnchantment.bonusDamageByCreature(attacker, entity, torrentLevel);
                }

                if (wrathLevel > 0) {
                    amount += WrathEnchantment.bonusDamageByCreature(attacker, entity, wrathLevel);
                }
            }
        }

        if (source.getDirectEntity() instanceof LivingEntity directAttacker
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO))) {
            if (SuperpositionHandler.hasCurio(directAttacker, EnigmaticItems.VOID_PEARL)) {
                entity.addEffect(new MobEffectInstance(MobEffects.WITHER,
                        VoidPearl.witheringTime.getValue(), VoidPearl.witheringLevel.getValue(), false, true));
            }
        }

        if (source.getDirectEntity() instanceof Player player && source.is(DamageTypes.PLAYER_ATTACK)) {
            if (player instanceof ServerPlayer && SuperpositionHandler.isTheCursedOne(player)) {
                if (player.getMainHandItem().is(EnigmaticItems.ENDER_SLAYER)) {
                    if (entity instanceof ServerPlayer targetPlayer) {
                        targetPlayer.getCooldowns().addCooldown(new ItemStack(Items.ENDER_PEARL), 400);
                        targetPlayer.getCooldowns().addCooldown(new ItemStack(EnigmaticItems.RECALL_POTION), 400);
                        targetPlayer.getCooldowns().addCooldown(new ItemStack(EnigmaticItems.TWISTED_MIRROR), 400);

                        if (SuperpositionHandler.hasCurio(targetPlayer, EnigmaticItems.EYE_OF_NEBULA)
                                || SuperpositionHandler.hasCurio(targetPlayer, EnigmaticItems.THE_CUBE)) {
                            SuperpositionHandler.setSpellstoneCooldown(targetPlayer, 400);
                        }
                    }

                    if (entity instanceof EnderMan || entity instanceof Shulker) {
                        ((IEntityPersistentData) entity).enigmaticlegacy$getPersistentData().putInt("ELTeleportBlock", 400);
                    }
                }
            }

            float bonusDamage = 0F;

            if (player.getMainHandItem() != null) {
                ItemStack mainhandStack = player.getMainHandItem();

                if (mainhandStack.is(EnigmaticItems.THE_TWIST)) {
                    if (SuperpositionHandler.isTheCursedOne(player)) {
                        if (OmniconfigHandler.isBossOrPlayer(entity)) {
                            bonusDamage += amount * TheTwist.bossDamageBonus.getValue().asModifier(false);
                        }
                    } else {
                        return -1F;
                    }
                } else if (mainhandStack.is(EnigmaticItems.THE_INFINITUM)) {
                    if (SuperpositionHandler.isTheWorthyOne(player)) {
                        if (OmniconfigHandler.isBossOrPlayer(entity)) {
                            bonusDamage += amount * TheInfinitum.bossDamageBonus.getValue().asModifier(false);
                        }
                    } else {
                        player.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 3, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 500, 3, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 3, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 300, 3, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 300, 3, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 3, false, true));
                        return -1F;
                    }
                } else if (mainhandStack.is(EnigmaticItems.ELDRITCH_PAN)) {
                    if (!SuperpositionHandler.isTheWorthyOne(player)) {
                        return -1F;
                    }
                } else if (mainhandStack.is(EnigmaticItems.ENDER_SLAYER)) {
                    if (SuperpositionHandler.isTheCursedOne(player)) {
                        if (EnigmaticItems.ENDER_SLAYER.isEndDweller(entity)) {
                            if (player.level().dimension().equals(EnigmaticLegacy.PROXY.getEndKey())) {
                                if (entity instanceof EnderMan && RegisteredMeleeAttack.getRegisteredAttackStregth(player) >= 1F) {
                                    amount = (amount + 100F) * 10F;
                                }
                                ((IEntityPersistentData) entity).enigmaticlegacy$getPersistentData().putBoolean("EnderSlayerVictim", true);
                            }

                            bonusDamage += amount * EnderSlayer.endDamageBonus.getValue().asModifier(false);
                        }
                    } else {
                        return -1F;
                    }
                }

                amount += bonusDamage;

                int slayerLevel = EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.SLAYER, mainhandStack);
                if (slayerLevel > 0) {
                    amount += SlayerEnchantment.bonusDamageByCreature(player, entity, slayerLevel);

                    if (entity instanceof Monster) {
                        int duration = 20 + player.getRandom().nextInt(10 * slayerLevel);
                        entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, 3));
                    }
                }

                if (EnigmaticEnchantmentHelper.hasNemesisCurseEnchantment(mainhandStack)) {
                    float supposedDamage = amount * 0.35F;
                    if (player.level() instanceof ServerLevel playerLevel) {
                        player.hurtServer(playerLevel, player.damageSources().source(EnigmaticDamageTypes.NEMESIS_CURSE, entity), supposedDamage);
                    }
                }
            }
        }

        List<ItemStack> advancedCurios = SuperpositionHandler.getAdvancedCurios(entity);
        if (!advancedCurios.isEmpty()) {
            for (ItemStack advancedCurioStack : advancedCurios) {
                ItemSpellstoneCurio advancedCurio = (ItemSpellstoneCurio) advancedCurioStack.getItem();
                Mob trueSource = source.getEntity() instanceof Mob mob ? mob : null;

                if ((source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION))
                        && advancedCurio == EnigmaticItems.GOLEM_HEART && SuperpositionHandler.hasAnyArmor(entity)) {
                    continue;
                } else if (advancedCurio == EnigmaticItems.BLAZING_CORE && trueSource != null
                        && (BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(trueSource.getType()).is(EntityTypeTags.AQUATIC) || trueSource instanceof Drowned)) {
                    amount *= 2F;
                } else if (advancedCurio == EnigmaticItems.EYE_OF_NEBULA && entity.isInWater()) {
                    amount *= 2F;
                } else if (advancedCurio == EnigmaticItems.OCEAN_STONE && trueSource != null
                        && (BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(trueSource.getType()).is(EntityTypeTags.AQUATIC) || trueSource instanceof Drowned)) {
                    amount *= OceanStone.underwaterCreaturesResistance.getValue().asModifierInverted();
                }

                for (var type : advancedCurio.resistanceList.keySet()) {
                    if (source.is(type)) {
                        var keyOpt = source.typeHolder().unwrapKey();
                        if (keyOpt.isPresent()) {
                            amount *= advancedCurio.resistanceList.get(keyOpt.get()).get();
                        }
                        break;
                    }
                }
            }
        }

        if (source.is(DamageTypes.FALL) && EnigmaticItems.ENIGMATIC_AMULET.hasColor(entity, AmuletColor.MAGENTA)) {
            amount -= 2.0f;
        }

        if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.BLAZING_CORE)) {
            if (source.getEntity() instanceof LivingEntity attacker
                    && EnigmaticItems.BLAZING_CORE.nemesisList.stream().anyMatch(source::is)) {
                if (!attacker.fireImmune()) {
                    if (attacker.level() instanceof ServerLevel attackerLevel) {
                        attacker.hurtServer(attackerLevel, attacker.damageSources().source(DamageTypes.ON_FIRE, entity),
                                (float) BlazingCore.damageFeedback.getValue());
                    }
                    attacker.igniteForSeconds(BlazingCore.ignitionFeedback.getValue());
                }
            }
        }

        if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.BERSERK_CHARM)) {
            amount *= 1.0F - (SuperpositionHandler.getMissingHealthPool(entity) * (float) BerserkEmblem.damageResistance.getValue());
        }

        if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.CURSED_RING)) {
            amount *= CursedRing.painMultiplier.getValue().asModifier();
        }

        if (source.getEntity() != null && entity.getUseItem().getItem() instanceof InfernalShield
                && ((IProperShieldUser) entity).isActuallyReallyBlocking()) {
            Vec3 sourcePos = source.getSourcePosition();
            if (sourcePos != null) {
                Vec3 lookVec = entity.getViewVector(1.0F);
                Vec3 sourceToSelf = sourcePos.vectorTo(entity.position()).normalize();
                sourceToSelf = new Vec3(sourceToSelf.x, 0.0D, sourceToSelf.z);
                if (!(sourceToSelf.dot(lookVec) < 0.0D)) {
                    amount *= 1.5F;
                }
            }
        }

        if (entity instanceof Monster || entity instanceof EnderDragon) {
            Mob mob = (Mob) entity;

            if (source.getEntity() instanceof LivingEntity attacker) {
                if (mob instanceof EnderDragon && attacker instanceof ServerPlayer splayer) {
                    Quote.POOR_CREATURE.playOnceIfUnlocked(splayer, 60);
                }

                if (SuperpositionHandler.hasCurio(attacker, EnigmaticItems.MONSTER_CHARM)) {
                    if (mob.isInvertedHealAndHarm()) {
                        amount *= MonsterCharm.undeadDamageBonus.getValue().asModifier(true);
                    } else if (mob.isAggressive() || mob instanceof Creeper) {
                        if (!(mob instanceof EnderMan || mob instanceof ZombifiedPiglin || mob instanceof Blaze
                                || mob instanceof Guardian || mob instanceof ElderGuardian || !mob.canTeleport(mob.level(), mob.level()))) {
                            amount *= MonsterCharm.hostileDamageBonus.getValue().asModifier(true);
                        }
                    }
                }

                if (attacker instanceof Player player && SuperpositionHandler.isTheCursedOne(player)) {
                    boolean bypass = false;
                    if (source.getDirectEntity() == player) {
                        Item mainItem = player.getMainHandItem().getItem();
                        if (mainItem == EnigmaticItems.THE_TWIST
                                || mainItem == EnigmaticItems.THE_INFINITUM
                                || mainItem == EnigmaticItems.ELDRITCH_PAN) {
                            bypass = true;
                        }
                    }

                    if (!bypass) {
                        amount *= CursedRing.monsterDamageDebuff.getValue().asModifierInverted();
                    }
                }
            }
        }

        if (source.getEntity() instanceof LivingEntity attacker) {
            float damageBoost = 0F;

            if (SuperpositionHandler.hasCurio(attacker, EnigmaticItems.BERSERK_CHARM)) {
                damageBoost += amount * (SuperpositionHandler.getMissingHealthPool(attacker) * (float) BerserkEmblem.attackDamage.getValue());
            }

            if (attacker instanceof Player player && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_SCROLL)) {
                damageBoost += amount * (CursedScroll.damageBoost.getValue().asModifier() * SuperpositionHandler.getCurseAmount(player));
            }

            amount += damageBoost;

            if (SuperpositionHandler.hasCurio(attacker, EnigmaticItems.EYE_OF_NEBULA)) {
                if (SuperpositionHandler.isMagic(source)) {
                    amount *= EyeOfNebula.magicBoost.getValue().asModifier(true);
                }
            }

            if (attacker instanceof Player player && TransientPlayerData.get(player).hasEyeOfNebulaPower()) {
                amount *= EyeOfNebula.attackEmpower.getValue().asModifier(true);
                TransientPlayerData.get(player).setEyeOfNebulaPower(false);
            }
        }

        if (entity instanceof TamableAnimal pet && pet.isTame()) {
            LivingEntity owner = pet.getOwner();
            if (owner instanceof Player ownerPlayer && SuperpositionHandler.hasItem(ownerPlayer, EnigmaticItems.HUNTER_GUIDEBOOK)) {
                if (owner.level() == pet.level() && owner.distanceTo(pet) <= HunterGuidebook.effectiveDistance.getValue()) {
                    float transferred = SuperpositionHandler.hasItem(ownerPlayer, EnigmaticItems.ANIMAL_GUIDEBOOK)
                            ? (amount * HunterGuidebook.synergyDamageReduction.getValue().asModifierInverted())
                            : amount;
                    if (owner.level() instanceof ServerLevel ownerLevel) {
                        owner.hurtServer(ownerLevel, source, transferred);
                    }
                    return -1F;
                }
            }
        }

        if (!entity.level().isClientSide() && source.getEntity() != null) {
            if (amount > EnigmaticItems.THE_CUBE.getDamageLimit(entity) && SuperpositionHandler.hasCurio(entity, EnigmaticItems.THE_CUBE)) {
                entity.level().playSound(null, entity.blockPosition(), SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 1F, 1F);
                if (source.getDirectEntity() instanceof LivingEntity living) {
                    Vector3 look = new Vector3(living.position()).subtract(new Vector3(entity.position())).normalize();
                    EnigmaticLegacy.etheriumConfig.knockBack(living, 1.0F, look.x, look.z);
                }
                return -1F;
            }
        }

        if (!entity.level().isClientSide() && source.getDirectEntity() instanceof LivingEntity living) {
            if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.THE_CUBE)) {
                if (amount <= EnigmaticItems.THE_CUBE.getDamageLimit(entity) && THEY_SEE_ME_ROLLIN.nextDouble() <= 0.35) {
                    if (living.level() instanceof ServerLevel livingLevel) {
                        living.hurtServer(livingLevel, source, amount);
                    }
                    entity.level().playSound(null, entity.blockPosition(), EnigmaticSounds.SWORD_HIT_REJECT, SoundSource.PLAYERS, 1F, 1F);
                    return -1F;
                } else {
                    EnigmaticItems.THE_CUBE.applyRandomEffect(living, false);
                }
            }
        }

        if (entity instanceof ServerPlayer player && source.getEntity() != null) {
            int sorrowLevel = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
                sorrowLevel += EnigmaticEnchantmentHelper.getEnchantmentLevel(EnigmaticEnchantments.SORROW, player.getItemBySlot(slot));
            }
            for (int i = 0; i < sorrowLevel; i++) {
                SorrowCurse.maybeApplyDebuff(player, amount);
            }
        }

        amount = EnigmaticItems.COSMIC_SCROLL.modifyOutgoingDamage(entity, source, amount);
        return amount;
    }

    public static void onEntityDamaged(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayer player) {
            LAST_HEALTH.put(player, player.getHealth());
        }

        if (source.getDirectEntity() instanceof LivingEntity attacker && !attacker.level().isClientSide()) {
            float lifesteal = 0;

            if (EnigmaticItems.ENIGMATIC_AMULET.hasColor(attacker, AmuletColor.BLACK)) {
                lifesteal += amount * 0.1F;
            }

            if (attacker instanceof Player player) {
                if (SuperpositionHandler.hasCurio(player, EnigmaticItems.ELDRITCH_AMULET) && SuperpositionHandler.isTheWorthyOne(player)) {
                    lifesteal += amount * 0.15F;
                }

                if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.THE_INFINITUM
                        && SuperpositionHandler.isTheWorthyOne(player)) {
                    lifesteal += amount * 0.1F;
                }

                if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.ELDRITCH_PAN
                        && SuperpositionHandler.isTheWorthyOne(player)) {
                    lifesteal += amount * (float) EldritchPan.lifeSteal.getValue();
                }
            }

            if (attacker.hasEffect(EnigmaticEffects.GROWING_BLOODLUST)) {
                int amplifier = 1 + attacker.getEffect(EnigmaticEffects.GROWING_BLOODLUST).getAmplifier();
                lifesteal += amount * ((float) GrowingBloodlustEffect.lifestealBoost.getValue() * amplifier);
            }

            if (lifesteal > 0) {
                attacker.heal(lifesteal);
            }
        }

        if (source.getDirectEntity() instanceof Player player && !player.level().isClientSide()) {
            float hungersteal = 0F;
            if (player.getMainHandItem() != null && player.getMainHandItem().getItem() == EnigmaticItems.ELDRITCH_PAN
                    && SuperpositionHandler.isTheWorthyOne(player)) {
                hungersteal += (float) EldritchPan.hungerSteal.getValue();
            }

            if (hungersteal > 0) {
                boolean noHunger = SuperpositionHandler.cannotHunger(player);

                if (entity instanceof ServerPlayer victim) {
                    FoodData victimFood = victim.getFoodData();
                    FoodData attackerFood = player.getFoodData();

                    int foodSteal = Math.min((int) Math.ceil(hungersteal), victimFood.getFoodLevel());
                    float saturationSteal = Math.min(hungersteal / 5F, victimFood.getSaturationLevel());

                    victimFood.setSaturation(victimFood.getSaturationLevel() - saturationSteal);
                    victimFood.setFoodLevel(victimFood.getFoodLevel() - foodSteal);

                    if (noHunger) {
                        player.heal((float) foodSteal / 2);
                    } else {
                        attackerFood.eat(foodSteal, saturationSteal);
                    }
                } else {
                    if (noHunger) {
                        player.heal(hungersteal / 2);
                    } else {
                        player.getFoodData().eat((int) Math.ceil(hungersteal), hungersteal / 5F);
                    }
                }
            }
        }
    }

    private static void onPlayerClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        if (!alive) {
            var oldCounter = IPlaytimeCounter.get(oldPlayer);
            var newCounter = IPlaytimeCounter.get(newPlayer);
            newCounter.setTimeWithCurses(oldCounter.getTimeWithCurses());
            newCounter.setTimeWithoutCurses(oldCounter.getTimeWithoutCurses());

            if (!EnigmaticItems.ELDRITCH_AMULET.reclaimInventory(oldPlayer, newPlayer)) {
                EquipmentSlot[] armorSlots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
                for (int i = 0; i < armorSlots.length; i++) {
                    Tag tag = SuperpositionHandler.getPersistentTag(oldPlayer, "EternallyBoundArmor" + i, null);
                    if (tag instanceof CompoundTag armor) {
                        ItemStack stack = ItemStack.CODEC.parse(
                                newPlayer.registryAccess().createSerializationContext(NbtOps.INSTANCE), armor)
                                .result().orElse(ItemStack.EMPTY);
                        newPlayer.setItemSlot(armorSlots[i], stack);
                    }
                    SuperpositionHandler.removePersistentTag(newPlayer, "EternallyBoundArmor" + i);
                }
            }
        }

        EnigmaticItems.SOUL_CRYSTAL.updatePlayerSoulMap(newPlayer);
    }

    private static void onEntityJoinWorld(Entity entity) {
        if (entity instanceof ServerPlayer joinedPlayer) {
            EnigmaticItems.SOUL_CRYSTAL.updatePlayerSoulMap(joinedPlayer);
            TransientPlayerData joinedData = TransientPlayerData.get(joinedPlayer);

            MinecraftServer server = EnigmaticLegacy.getCurrentServer();
            if (server != null) {
                server.getPlayerList().getPlayers().forEach(serverPlayer -> {
                    if (serverPlayer != joinedPlayer) {
                        joinedData.syncToPlayer(serverPlayer);
                        TransientPlayerData.get(serverPlayer).syncToPlayer(joinedPlayer);
                    }
                });
            }

            SCHEDULED_DATA_SYNC.add(joinedPlayer);
        }

        if (entity instanceof PathfinderMob mob && BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(mob.getType()).is(EntityTypeTags.ARTHROPOD)) {
            mob.goalSelector.addGoal(3, new AvoidEntityGoal<>(mob, Player.class,
                    targetEntity -> targetEntity instanceof Player p
                            && SuperpositionHandler.hasAntiInsectAcknowledgement(p),
                    6, 1, 1.3, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test));
        }
    }

    public static int onExperienceDrop(LivingEntity entity, @Nullable Entity killer, int originalExperience) {
        Player player = killer instanceof Player p ? p : null;
        int bonusExp = 0;

        if (entity instanceof ServerPlayer serverPlayer) {
            if (hadEnigmaticAmulet(serverPlayer)
                    && !serverPlayer.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
                return 0;
            }
        } else if (entity instanceof Monster) {
            if (player != null && SuperpositionHandler.hasCurio(player, EnigmaticItems.MONSTER_CHARM)) {
                bonusExp += (int) (originalExperience * (EnigmaticItems.MONSTER_CHARM.bonusXPModifier - 1.0F));
            }
        }

        if (player != null && SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING)) {
            bonusExp += (int) (originalExperience * CursedRing.experienceBonus.getValue().asMultiplier());
        }

        return originalExperience + bonusExp;
    }

    public static void beginDropCapture(LivingEntity entity) {
        CAPTURING_ENTITY.set(entity);
        CAPTURED_DROPS.set(new ArrayList<>());
    }

    public static boolean tryCaptureDrop(Entity entity) {
        List<ItemEntity> drops = CAPTURED_DROPS.get();
        if (drops != null && entity != null && entity.getClass() == ItemEntity.class) {
            drops.add((ItemEntity) entity);
            return true;
        }
        return false;
    }

    public static void finishDropCapture(LivingEntity entity, DamageSource source) {
        List<ItemEntity> drops = CAPTURED_DROPS.get();
        CAPTURING_ENTITY.remove();
        CAPTURED_DROPS.remove();

        if (drops == null) {
            return;
        }

        boolean recentlyHit = entity.lastHurtByPlayerMemoryTime > 0;
        int lootingLevel = 0;
        if (source.getEntity() instanceof LivingEntity attacker) {
            lootingLevel = SuperpositionHandler.getCurioLootingLevel(attacker);
            ItemStack main = attacker.getMainHandItem();
            if (!main.isEmpty()) {
                lootingLevel += EnigmaticEnchantmentHelper.getEnchantmentLevel(Enchantments.LOOTING, main);
            }
        }

        onLivingDrops(entity, source, drops, lootingLevel, recentlyHit);
        boolean cancelSpawns = onLivingDropsLowest(entity, source, drops, recentlyHit);

        if (!cancelSpawns && entity.level() instanceof ServerLevel serverLevel) {
            for (ItemEntity drop : drops) {
                if (drop != null && !drop.getItem().isEmpty()) {
                    serverLevel.addFreshEntity(drop);
                }
            }
        }
    }

    private static void onLivingDrops(LivingEntity killed, DamageSource source, List<ItemEntity> drops,
                                      int lootingLevel, boolean recentlyHit) {
        if (killed.getClass() == Skeleton.class && recentlyHit && source.getEntity() instanceof Player killer) {
            ItemStack weap = killer.getMainHandItem();
            if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE
                    && !SuperpositionHandler.ifDroplistContainsItem(drops, Items.SKELETON_SKULL)
                    && theySeeMeRollin(lootingLevel)) {
                addDrop(killed, drops, new ItemStack(Items.SKELETON_SKULL, 1));
                if (killer instanceof ServerPlayer sp) {
                    BeheadingTrigger.INSTANCE.trigger(sp);
                }
            }
        } else if (killed.getClass() == WitherSkeleton.class && recentlyHit && source.getEntity() instanceof Player killer) {
            ItemStack weap = killer.getMainHandItem();
            if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE) {
                if (!SuperpositionHandler.ifDroplistContainsItem(drops, Items.WITHER_SKELETON_SKULL)
                        && theySeeMeRollin(lootingLevel)) {
                    addDrop(killed, drops, new ItemStack(Items.WITHER_SKELETON_SKULL, 1));
                }
                if (killer instanceof ServerPlayer sp && SuperpositionHandler.ifDroplistContainsItem(drops, Items.WITHER_SKELETON_SKULL)) {
                    BeheadingTrigger.INSTANCE.trigger(sp);
                }
            }
        } else if (killed.getClass() == Zombie.class && recentlyHit && source.getEntity() instanceof Player killer) {
            ItemStack weap = killer.getMainHandItem();
            if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE
                    && !SuperpositionHandler.ifDroplistContainsItem(drops, Items.ZOMBIE_HEAD)
                    && theySeeMeRollin(lootingLevel)) {
                addDrop(killed, drops, new ItemStack(Items.ZOMBIE_HEAD, 1));
                if (killer instanceof ServerPlayer sp) {
                    BeheadingTrigger.INSTANCE.trigger(sp);
                }
            }
        } else if (killed.getClass() == Creeper.class && recentlyHit && source.getEntity() instanceof Player killer) {
            ItemStack weap = killer.getMainHandItem();
            if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE
                    && !SuperpositionHandler.ifDroplistContainsItem(drops, Items.CREEPER_HEAD)
                    && theySeeMeRollin(lootingLevel)) {
                addDrop(killed, drops, new ItemStack(Items.CREEPER_HEAD, 1));
                if (killer instanceof ServerPlayer sp) {
                    BeheadingTrigger.INSTANCE.trigger(sp);
                }
            }
        } else if (killed.getClass() == EnderDragon.class && recentlyHit && source.getEntity() instanceof Player killer) {
            ItemStack weap = killer.getMainHandItem();
            if (weap != null && weap.getItem() == EnigmaticItems.FORBIDDEN_AXE
                    && !SuperpositionHandler.ifDroplistContainsItem(drops, Items.DRAGON_HEAD)
                    && theySeeMeRollin(lootingLevel)) {
                addDrop(killed, drops, new ItemStack(Items.DRAGON_HEAD, 1));
                if (killer instanceof ServerPlayer sp) {
                    BeheadingTrigger.INSTANCE.trigger(sp);
                }
            }
        }

        if (recentlyHit && source != null && source.getEntity() instanceof Player player && SuperpositionHandler.isTheCursedOne(player)) {
            if (SuperpositionHandler.hasCurio(player, EnigmaticItems.AVARICE_SCROLL)) {
                addDropWithChance(killed, drops, new ItemStack(Items.EMERALD, 1), AvariceScroll.emeraldChance.getValue());
            }

            if (killed instanceof EnderDragon && SuperpositionHandler.isTheWorthyOne(player)) {
                int heartsGained = SuperpositionHandler.getPersistentInteger(player, "AbyssalHeartsGained", 0);
                if (heartsGained < 5) {
                    ((IAbyssalHeartBearer) killed).dropAbyssalHeart(player);
                }
            }

            if (!CursedRing.enableSpecialDrops.getValue()) {
                return;
            }

            if (killed.getClass() == Shulker.class) {
                addDropWithChance(killed, drops, new ItemStack(EnigmaticItems.ASTRAL_DUST, 1), 20);
            } else if (killed.getClass() == Skeleton.class || killed.getClass() == Stray.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.ARROW, 3, 15));
            } else if (killed.getClass() == Zombie.class || killed.getClass() == Husk.class) {
                addDropWithChance(killed, drops, getRandomSizeStack(Items.SLIME_BALL, 1, 3), 25);
            } else if (killed.getClass() == Spider.class || killed.getClass() == CaveSpider.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.STRING, 2, 12));
            } else if (killed.getClass() == Guardian.class) {
                addDropWithChance(killed, drops, new ItemStack(Items.NAUTILUS_SHELL, 1), 15);
                addDrop(killed, drops, getRandomSizeStack(Items.PRISMARINE_CRYSTALS, 2, 5));
            } else if (killed instanceof ElderGuardian) {
                addDrop(killed, drops, getRandomSizeStack(Items.PRISMARINE_CRYSTALS, 4, 16));
                addDrop(killed, drops, getRandomSizeStack(Items.PRISMARINE_SHARD, 7, 28));
                addOneOf(killed, drops,
                        new ItemStack(EnigmaticItems.GUARDIAN_HEART, 1),
                        new ItemStack(Items.HEART_OF_THE_SEA, 1),
                        new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1),
                        new ItemStack(Items.ENDER_EYE, 1),
                        EnchantmentHelper.enchantItem(killed.getRandom(), new ItemStack(Items.TRIDENT, 1),
                                25 + THEY_SEE_ME_ROLLIN.nextInt(15), killed.level().registryAccess(), Optional.empty()));
            } else if (killed.getClass() == EnderMan.class) {
                addDropWithChance(killed, drops, getRandomSizeStack(Items.ENDER_EYE, 1, 2), 40);
            } else if (killed.getClass() == Blaze.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.BLAZE_POWDER, 0, 5));
            } else if (killed.getClass() == ZombifiedPiglin.class) {
                addDropWithChance(killed, drops, getRandomSizeStack(Items.GOLD_INGOT, 1, 3), 40);
                addDropWithChance(killed, drops, getRandomSizeStack(Items.GLOWSTONE_DUST, 1, 7), 30);
            } else if (killed.getClass() == Witch.class) {
                addDropWithChance(killed, drops, new ItemStack(Items.GHAST_TEAR, 1), 30);
                addDropWithChance(killed, drops, getRandomSizeStack(Items.PHANTOM_MEMBRANE, 1, 3), 50);
            } else if (killed.getClass() == Pillager.class || killed.getClass() == Vindicator.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.EMERALD, 0, 4));
            } else if (killed.getClass() == Villager.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.EMERALD, 2, 6));
            } else if (killed.getClass() == Creeper.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.GUNPOWDER, 4, 12));
            } else if (killed.getClass() == PiglinBrute.class) {
                addDropWithChance(killed, drops, new ItemStack(Items.NETHERITE_SCRAP, 1), 20);
            } else if (killed.getClass() == Evoker.class) {
                addDrop(killed, drops, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                addDrop(killed, drops, getRandomSizeStack(Items.EMERALD, 5, 20));
                addDropWithChance(killed, drops, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1), 10);
                addDropWithChance(killed, drops, getRandomSizeStack(Items.ENDER_PEARL, 1, 3), 30);
                addDropWithChance(killed, drops, getRandomSizeStack(Items.BLAZE_ROD, 2, 4), 30);
                addDropWithChance(killed, drops, getRandomSizeStack(Items.EXPERIENCE_BOTTLE, 4, 10), 50);
            } else if (killed.getClass() == WitherSkeleton.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.BLAZE_POWDER, 0, 3));
                addDropWithChance(killed, drops, new ItemStack(Items.GHAST_TEAR, 1), 20);
                addDropWithChance(killed, drops, new ItemStack(Items.NETHERITE_SCRAP, 1), 7);
            } else if (killed.getClass() == Ghast.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.PHANTOM_MEMBRANE, 1, 4));
            } else if (killed.getClass() == Drowned.class) {
                addDropWithChance(killed, drops, getRandomSizeStack(Items.LAPIS_LAZULI, 1, 3), 30);
            } else if (killed.getClass() == Vex.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.GLOWSTONE_DUST, 0, 2));
                addDropWithChance(killed, drops, new ItemStack(Items.PHANTOM_MEMBRANE, 1), 30);
            } else if (killed.getClass() == Piglin.class) {
                addDropWithChance(killed, drops, getRandomSizeStack(Items.GOLD_INGOT, 2, 4), 50);
            } else if (killed.getClass() == Ravager.class) {
                addDrop(killed, drops, getRandomSizeStack(Items.EMERALD, 3, 10));
                addDrop(killed, drops, getRandomSizeStack(Items.LEATHER, 2, 7));
                addDropWithChance(killed, drops, getRandomSizeStack(Items.DIAMOND, 0, 4), 50);
            } else if (killed.getClass() == MagmaCube.class) {
                addDropWithChance(killed, drops, new ItemStack(Items.BLAZE_POWDER, 1), 50);
            } else if (killed.getClass() == Chicken.class) {
                addDropWithChance(killed, drops, new ItemStack(Items.EGG, 1), 50);
            } else if (killed instanceof WitherBoss) {
                addDrop(killed, drops, getRandomSizeStack(EnigmaticItems.EVIL_ESSENCE, 1, 4));
            }
        }
    }

    private static boolean onLivingDropsLowest(LivingEntity killed, DamageSource source, List<ItemEntity> drops, boolean recentlyHit) {
        Level level = killed.level();

        if (source.getDirectEntity() instanceof ServerPlayer player && SuperpositionHandler.isTheWorthyOne(player)) {
            if (player.getMainHandItem().is(EnigmaticItems.ELDRITCH_PAN)
                    || player.getOffhandItem().is(EnigmaticItems.ELDRITCH_PAN)) {
                for (ItemEntity drop : new ArrayList<>(drops)) {
                    ItemStack stack = drop.getItem();
                    if (level instanceof ServerLevel serverLevel) {
                        SingleRecipeInput recipeInput = new SingleRecipeInput(stack);
                        Optional<RecipeHolder<SmeltingRecipe>> optional = serverLevel.recipeAccess()
                                .getRecipeFor(RecipeType.SMELTING, recipeInput, serverLevel);

                        optional.ifPresent(recipe -> {
                            ItemStack result = recipe.value().assemble(recipeInput);
                            if (!result.isEmpty()) {
                                ItemStack cooked = result.copyWithCount(stack.getCount() * result.getCount());
                                drops.remove(drop);
                                addDrop(killed, drops, cooked);
                            }
                        });
                    }
                }
            }
        }

        if (killed instanceof ServerPlayer player) {
            CompoundTag deathLocation = new CompoundTag();
            deathLocation.putDouble("x", player.getX());
            deathLocation.putDouble("y", player.getY());
            deathLocation.putDouble("z", player.getZ());
            deathLocation.putString("dimension", player.level().dimension().identifier().toString());
            SuperpositionHandler.setPersistentTag(player, "LastDeathLocation", deathLocation);

            boolean hadEscape = hadEscapeScroll(player);
            DimensionalPosition dimPoint = hadEscape
                    ? SuperpositionHandler.getRespawnPoint(player)
                    : new DimensionalPosition(player.getX(), player.getY(), player.getZ(), player.level());

            if (hadEscape && dimPoint != null) {
                ServerPlayer.RespawnConfig respawnConfig = player.getRespawnConfig();
                BlockPos respawnPos = respawnConfig != null ? respawnConfig.respawnData().pos() : null;
                MinecraftServer server = EnigmaticLegacy.getCurrentServer();
                ServerLevel respawnLevel = (server != null && respawnConfig != null)
                        ? server.getLevel(respawnConfig.respawnData().dimension()) : null;
                boolean isEndAnchor = false;

                if (respawnLevel != null && respawnPos != null
                        && respawnLevel.getBlockState(respawnPos).is(EnigmaticBlocks.END_ANCHOR)) {
                    dimPoint = new DimensionalPosition(respawnPos.getX() + 0.5, respawnPos.getY() + 1.5,
                            respawnPos.getZ() + 0.5, respawnLevel);
                    isEndAnchor = true;
                }

                player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                        SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
                if (player.level() instanceof ServerLevel sl) {
                    EnigmaticNetwork.sendToNear(sl, player.getX(), player.getY(), player.getZ(), 128,
                            new PacketPortalParticles(player.getX(), player.getY() + (player.getBbHeight() / 2),
                                    player.getZ(), 100, 1.25F, false));
                }

                for (ItemEntity dropIt : drops) {
                    ItemEntity alternativeDrop = new ItemEntity(dimPoint.world, dimPoint.posX, dimPoint.posY, dimPoint.posZ, dropIt.getItem());
                    alternativeDrop.teleportTo(dimPoint.posX, dimPoint.posY, dimPoint.posZ);

                    if (!isEndAnchor) {
                        alternativeDrop.setDeltaMovement(THEY_SEE_ME_ROLLIN.nextDouble() - 0.5,
                                THEY_SEE_ME_ROLLIN.nextDouble() - 0.5, THEY_SEE_ME_ROLLIN.nextDouble() - 0.5);
                    } else {
                        alternativeDrop.setDeltaMovement(0, 0, 0);
                    }

                    dimPoint.world.addFreshEntity(alternativeDrop);
                    dropIt.setItem(ItemStack.EMPTY);
                }

                drops.clear();

                dimPoint.world.playSound(null, BlockPos.containing(dimPoint.posX, dimPoint.posY, dimPoint.posZ),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));
                if (dimPoint.world instanceof ServerLevel dimServerLevel) {
                    EnigmaticNetwork.sendToNear(dimServerLevel, dimPoint.posX, dimPoint.posY, dimPoint.posZ, 128,
                            new PacketRecallParticles(dimPoint.posX, dimPoint.posY, dimPoint.posZ, 48, false));
                }
            }

            if (hadEnigmaticAmulet(player) && !drops.isEmpty() && EnigmaticItems.ENIGMATIC_AMULET.isVesselEnabled()) {
                ItemStack soulCrystal = SuperpositionHandler.canDropSoulCrystal(player, hadCursedRing(player))
                        ? EnigmaticItems.SOUL_CRYSTAL.createCrystalFrom(player) : null;
                ItemStack storageCrystal = EnigmaticItems.STORAGE_CRYSTAL.storeDropsOnCrystal(drops, player, soulCrystal);
                PermanentItemEntity droppedStorageCrystal = new PermanentItemEntity(
                        dimPoint.world, dimPoint.getPosX(), dimPoint.getPosY() + 1.5, dimPoint.getPosZ(), storageCrystal);
                droppedStorageCrystal.setOwnerId(player.getUUID());
                dimPoint.world.addFreshEntity(droppedStorageCrystal);
                EnigmaticLegacy.LOGGER.info("Summoned Extradimensional Storage Crystal for " + player.getGameProfile().name()
                        + " at X: " + dimPoint.getPosX() + ", Y: " + dimPoint.getPosY() + ", Z: " + dimPoint.getPosZ());
                drops.clear();
                SoulArchive.getInstance().addItem(droppedStorageCrystal);
            } else if (SuperpositionHandler.canDropSoulCrystal(player, hadCursedRing(player))) {
                ItemStack soulCrystal = EnigmaticItems.SOUL_CRYSTAL.createCrystalFrom(player);
                PermanentItemEntity droppedSoulCrystal = new PermanentItemEntity(
                        dimPoint.world, dimPoint.getPosX(), dimPoint.getPosY() + 1.5, dimPoint.getPosZ(), soulCrystal);
                droppedSoulCrystal.setOwnerId(player.getUUID());
                dimPoint.world.addFreshEntity(droppedSoulCrystal);
                EnigmaticLegacy.LOGGER.info("Teared Soul Crystal from " + player.getGameProfile().name()
                        + " at X: " + dimPoint.getPosX() + ", Y: " + dimPoint.getPosY() + ", Z: " + dimPoint.getPosZ());
                SoulArchive.getInstance().addItem(droppedSoulCrystal);
            }

            if (SuperpositionHandler.isPermanentlyDead(player)) {
                EnigmaticNetwork.sendToPlayer(player, new PacketPermadeath());
                SuperpositionHandler.setCurrentWorldFractured(true);
            }

            Identifier soulLossAdvancement = EnigmaticLegacy.id("book/soul_loss");
            if (SuperpositionHandler.isAffectedBySoulLoss(player, hadCursedRing(player))) {
                SuperpositionHandler.grantAdvancement(player, soulLossAdvancement);
            } else if (SuperpositionHandler.hasAdvancement(player, soulLossAdvancement)) {
                SuperpositionHandler.revokeAdvancement(player, soulLossAdvancement);
            }

            POSTMORTAL_POSESSIONS.removeAll(player);
            return false;
        } else if (killed instanceof Player player) {
            POSTMORTAL_POSESSIONS.removeAll(player);
        }

        if (recentlyHit && source != null && source.getEntity() instanceof Player player && SuperpositionHandler.isTheCursedOne(player)) {
            if (killed instanceof EnderMan && killed.level().dimension().equals(EnigmaticLegacy.PROXY.getEndKey())
                    && ((IEntityPersistentData) killed).enigmaticlegacy$getPersistentData().getBooleanOr("EnderSlayerVictim", false)) {
                for (ItemEntity entity : drops) {
                    if (entity.getItem() != null) {
                        if (entity.getItem().is(Items.ENDER_PEARL)) {
                            dropXPOrb(killed.level(), killed.getX(), killed.getY(), killed.getZ(), 10);
                        } else if (entity.getItem().is(Items.ENDER_EYE)) {
                            dropXPOrb(killed.level(), killed.getX(), killed.getY(), killed.getZ(), 20);
                        }
                    }
                }
                drops.clear();
                return true;
            }
        }

        return false;
    }

    private static void dropXPOrb(Level level, double x, double y, double z, int xp) {
        level.addFreshEntity(new ExperienceOrb(level, x, y, z, xp));
    }

    private static void onLootTablesLoaded(ResourceKey<LootTable> id, LootTable.Builder tableBuilder, HolderLookup.Provider registries) {
        if (!OmniconfigHandler.customDungeonLootEnabled.getValue()) {
            return;
        }

        LootPool overworldLiterature = !OmniconfigHandler.isItemEnabled(EnigmaticItems.TATTERED_TOME) ? null :
                SuperpositionHandler.constructLootPool("overworldLiterature", -7F, 2F,
                        SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.TATTERED_TOME, 100)
                                .apply(LootFunctionRevelation.of(UniformGenerator.between(1, 3), UniformGenerator.between(50, 500))));

        LootPool netherLiterature = !OmniconfigHandler.isItemEnabled(EnigmaticItems.WITHERED_TOME) ? null :
                SuperpositionHandler.constructLootPool("netherLiterature", -7F, 2F,
                        SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.WITHERED_TOME, 100)
                                .apply(LootFunctionRevelation.of(UniformGenerator.between(1, 3), UniformGenerator.between(100, 700))));

        LootPool endLiterature = !OmniconfigHandler.isItemEnabled(EnigmaticItems.CORRUPTED_TOME) ? null :
                SuperpositionHandler.constructLootPool("endLiterature", -7F, 2F,
                        SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.CORRUPTED_TOME, 100)
                                .apply(LootFunctionRevelation.of(UniformGenerator.between(1, 4), UniformGenerator.between(200, 1000))));

        if (SuperpositionHandler.getMergedAir$EarthenDungeons().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("spellstones", -12F, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.GOLEM_HEART, 35),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ANGEL_BLESSING, 65),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ICHOR_BOTTLE, 65)));
        } else if (SuperpositionHandler.getMergedEnder$EarthenDungeons().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("spellstones", -10F, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EYE_OF_NEBULA, 35),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.GOLEM_HEART, 65)));
        } else if (SuperpositionHandler.getAirDungeons().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("spellstones", -10F, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ANGEL_BLESSING, 100),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ICHOR_BOTTLE, 100)));
        } else if (SuperpositionHandler.getEarthenDungeons().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("spellstones", -20F, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.GOLEM_HEART, 100)));
        } else if (SuperpositionHandler.getNetherDungeons().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("spellstones", -24F, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.BLAZING_CORE, 100)));
        } else if (SuperpositionHandler.getWaterDungeons().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("spellstones", -20F, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.OCEAN_STONE, 100)));
        } else if (SuperpositionHandler.getEnderDungeons().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("spellstones", -12F, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EYE_OF_NEBULA, 90),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.VOID_PEARL, 10)));
        }

        if (SuperpositionHandler.getOverworldDungeons().contains(id)) {
            CompoundTag hasteTag = new CompoundTag();
            hasteTag.putString("EnigmaticPotion", EnigmaticPotions.HASTE.getId());
            CustomData hastePotionData = CustomData.of(hasteTag);

            LootPool epic = SuperpositionHandler.constructLootPool("epic", 1F, 2F,
                    SuperpositionHandler.itemEntryBuilderED(Items.IRON_PICKAXE, 10, 20F, 30F, 1.0F, 0.8F, registries),
                    SuperpositionHandler.itemEntryBuilderED(Items.IRON_AXE, 10, 20F, 30F, 1.0F, 0.8F, registries),
                    SuperpositionHandler.itemEntryBuilderED(Items.IRON_SWORD, 10, 20F, 30F, 1.0F, 0.8F, registries),
                    SuperpositionHandler.itemEntryBuilderED(Items.IRON_SHOVEL, 10, 20F, 30F, 1.0F, 0.8F, registries),
                    SuperpositionHandler.itemEntryBuilderED(Items.BOW, 10, 20F, 30F, 1.0F, 0.8F, registries),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.IRON_RING, 20),
                    LootItem.lootTableItem(EnigmaticItems.COMMON_POTION).setWeight(20)
                            .apply(SetComponentsFunction.setComponent(EnigmaticComponents.LEGACY_DATA, hastePotionData)),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.MAGNET_RING, 8),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.UNHOLY_GRAIL, 1),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.LORE_INSCRIBER, 5),
                    LootItem.lootTableItem(Items.CLOCK).setWeight(10),
                    LootItem.lootTableItem(Items.COMPASS).setWeight(10),
                    LootItem.lootTableItem(Items.EMERALD).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
                    LootItem.lootTableItem(Items.SLIME_BALL).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 10F))),
                    LootItem.lootTableItem(Items.LEATHER).setWeight(35).apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 8F))),
                    LootItem.lootTableItem(Items.PUMPKIN_PIE).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 16F))),
                    SuperpositionHandler.getWaterDungeons().contains(id) || id.equals(BuiltInLootTables.PILLAGER_OUTPOST)
                            ? null : SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EARTH_HEART, 7)
            );

            tableBuilder.pool(epic);
            if (!id.equals(BuiltInLootTables.SHIPWRECK_SUPPLY) && overworldLiterature != null) {
                tableBuilder.pool(overworldLiterature);
            }
        } else if (SuperpositionHandler.getNetherDungeons().contains(id)) {
            LootPool epic = SuperpositionHandler.constructLootPool("epic", 1F, 2F,
                    SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_PICKAXE, 10, 25F, 30F, 1.0F, 1.0F, registries),
                    SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_AXE, 10, 25F, 30F, 1.0F, 1.0F, registries),
                    SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_SWORD, 10, 25F, 30F, 1.0F, 1.0F, registries),
                    SuperpositionHandler.itemEntryBuilderED(Items.GOLDEN_SHOVEL, 10, 25F, 30F, 1.0F, 1.0F, registries),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.VOID_STONE, 8),
                    LootItem.lootTableItem(Items.EMERALD).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 7F))),
                    LootItem.lootTableItem(Items.WITHER_ROSE).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
                    LootItem.lootTableItem(Items.GHAST_TEAR).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2F))),
                    LootItem.lootTableItem(Items.LAVA_BUCKET).setWeight(30),
                    LootItem.lootTableItem(Items.POTION).setWeight(15).apply(SetPotionFunction.setPotion(Potions.LONG_FIRE_RESISTANCE)),
                    SuperpositionHandler.getBastionChests().contains(id)
                            ? LootItem.lootTableItem(EnigmaticItems.FORBIDDEN_FRUIT).setWeight(4) : null
            );

            if (!id.equals(BuiltInLootTables.BASTION_TREASURE)) {
                tableBuilder.pool(epic);
            } else {
                tableBuilder.pool(SuperpositionHandler.constructLootPool("darkest_scroll", 0F, 1F,
                        LootItem.lootTableItem(EnigmaticItems.DARKEST_SCROLL).setWeight(100)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1F, 1F)))));
            }

            if (netherLiterature != null) {
                tableBuilder.pool(netherLiterature);
            }
        } else if (id.equals(BuiltInLootTables.END_CITY_TREASURE)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("epic", 1F, 2F,
                    LootItem.lootTableItem(Items.ENDER_PEARL).setWeight(40).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5F))),
                    LootItem.lootTableItem(Items.ENDER_EYE).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2F))),
                    LootItem.lootTableItem(Items.GLISTERING_MELON_SLICE).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
                    LootItem.lootTableItem(Items.GOLDEN_CARROT).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4F))),
                    LootItem.lootTableItem(Items.PHANTOM_MEMBRANE).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 7F))),
                    LootItem.lootTableItem(Items.ENCHANTING_TABLE).setWeight(10),
                    LootItem.lootTableItem(Items.CAKE).setWeight(15),
                    LootItem.lootTableItem(Items.END_CRYSTAL).setWeight(7),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.LORE_INSCRIBER, 10),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.RECALL_POTION, 15),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.MENDING_MIXTURE, 40),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ASTRAL_DUST, 85, 1F, 4F),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.ETHERIUM_ORE, 60, 1F, 2F),
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.EXTRADIMENSIONAL_EYE, 20)
            ));

            if (endLiterature != null) {
                tableBuilder.pool(endLiterature);
            }
        } else if (id.equals(BuiltInLootTables.DESERT_PYRAMID)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("specialpyramidloot", -7, 1F,
                    SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.INSIGNIA, 100)));
            if (endLiterature != null) {
                tableBuilder.pool(endLiterature);
            }
        }

        if (SuperpositionHandler.getLibraries().contains(id)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("el_special", 2F, 3F,
                    LootItem.lootTableItem(EnigmaticItems.THICC_SCROLL).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(2F, 6F))),
                    LootItem.lootTableItem(EnigmaticItems.LORE_FRAGMENT).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(1F, 2F)))));

            if (OmniconfigHandler.isItemEnabled(EnigmaticItems.TATTERED_TOME)) {
                tableBuilder.pool(SuperpositionHandler.constructLootPool("literature", -4F, 3F,
                        SuperpositionHandler.createOptionalLootEntry(EnigmaticItems.TATTERED_TOME, 100)
                                .apply(LootFunctionRevelation.of(UniformGenerator.between(1, 3), UniformGenerator.between(50, 500)))));
            }
        }

        if (id.equals(BuiltInLootTables.UNDERWATER_RUIN_BIG) || id.equals(BuiltInLootTables.UNDERWATER_RUIN_SMALL)) {
            tableBuilder.pool(SuperpositionHandler.constructLootPool("el_special", -5F, 1F,
                    LootItem.lootTableItem(Items.TRIDENT)
                            .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5F, 1.0F)))
                            .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(15F, 40F)))));
        }
    }

    private static void onPlayerJoin(ServerPlayer player) {
        if (SuperpositionHandler.isPermanentlyDead(player)) {
            EnigmaticNetwork.sendToPlayer(player, new PacketPermadeath());
            SuperpositionHandler.setCurrentWorldFractured(true);
        } else {
            SuperpositionHandler.setCurrentWorldFractured(false);
        }

        EnigmaticItems.COSMIC_SCROLL.onPlayerJoin(player);
        EnigmaticUpdateHandler.onPlayerLogin(player);

        try {
            syncPlayTime(player);

            if (!FabricLoader.getInstance().isModLoaded("customstartinggear")) {
                grantStarterGear(player);
            }

            if (EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
                ForbiddenFruitTrigger.INSTANCE.trigger(player);
            }

            if (SuperpositionHandler.hasAdvancement(player, EnigmaticLegacy.id("main/discover_spellstone"))) {
                SuperpositionHandler.unlockSpecialSlot("spellstone", player);
                SuperpositionHandler.setPersistentBoolean(player, NBT_KEY_ENABLESPELLSTONE, true);
            }

            if (SuperpositionHandler.hasAdvancement(player, EnigmaticLegacy.id("main/discover_scroll"))) {
                SuperpositionHandler.unlockSpecialSlot("scroll", player);
                SuperpositionHandler.setPersistentBoolean(player, NBT_KEY_ENABLESCROLL, true);
            }

            ServerRecipeBook book = player.getRecipeBook();
            if (OmniconfigHandler.retriggerRecipeUnlocks.getValue()) {
                for (RecipeHolder<?> theRecipe : player.level().recipeAccess().getRecipes()) {
                    if (book.contains(theRecipe.id())) {
                        CriteriaTriggers.RECIPE_UNLOCKED.trigger(player, theRecipe);
                    }
                }
            }
        } catch (Exception ex) {
            EnigmaticLegacy.LOGGER.error("Failed to check player's advancements upon joining the world!");
            ex.printStackTrace();
        }
    }

    public static void onAdvancement(ServerPlayer player, AdvancementHolder advancement) {
        String id = advancement.id().toString();

        if (id.startsWith(EnigmaticLegacy.MODID + ":book/")) {
            EnigmaticNetwork.sendToPlayer(player, new PacketSetEntryState(false, id.replace("book/", "")));
        }

        if (id.equals(EnigmaticLegacy.MODID + ":main/discover_spellstone")) {
            EnigmaticNetwork.sendToPlayer(player, new PacketSlotUnlocked("spellstone"));
            SuperpositionHandler.unlockSpecialSlot("spellstone", player);
            SuperpositionHandler.setPersistentBoolean(player, NBT_KEY_ENABLESPELLSTONE, true);
        } else if (id.equals(EnigmaticLegacy.MODID + ":main/discover_scroll")) {
            EnigmaticNetwork.sendToPlayer(player, new PacketSlotUnlocked("scroll"));
            SuperpositionHandler.unlockSpecialSlot("scroll", player);
            SuperpositionHandler.setPersistentBoolean(player, NBT_KEY_ENABLESCROLL, true);
        }
    }

    private static void onPlayerRespawn(ServerPlayer player, boolean endConquered) {
        LAST_SOUL_COMPASS_UPDATE.remove(player);

        if (!endConquered) {
            if (SuperpositionHandler.getPersistentBoolean(player, "DestroyedCursedRing", false)) {
                SuperpositionHandler.removePersistentTag(player, "DestroyedCursedRing");
                Quote.getRandom(Quote.RING_DESTRUCTION).playIfUnlocked(player, 10);
            } else if (THEY_SEE_ME_ROLLIN.nextDouble() > 0.2) {
                if (SuperpositionHandler.getPersistentBoolean(player, "DeathFromEntity", false)) {
                    Quote.getRandom(Quote.DEATH_QUOTES_ENTITY).playIfUnlocked(player, 10);
                } else {
                    Quote.getRandom(Quote.DEATH_QUOTES).playIfUnlocked(player, 10);
                }
            }

            if (!player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
                if (SuperpositionHandler.hasPersistentTag(player, NBT_KEY_ENABLESCROLL)) {
                    SuperpositionHandler.unlockSpecialSlot("scroll", player);
                }
                if (SuperpositionHandler.hasPersistentTag(player, NBT_KEY_ENABLESPELLSTONE)) {
                    SuperpositionHandler.unlockSpecialSlot("spellstone", player);
                }
            }
        }

        SuperpositionHandler.setCurrentWorldCursed(SuperpositionHandler.isTheCursedOne(player));
    }

    public static void onItemCrafted(@Nullable Player player, @Nullable Container inventory, ItemStack crafted) {
        if (player != null && !player.level().isClientSide() && inventory != null) {
            if ((inventory.countItem(EnigmaticItems.ENCHANTMENT_TRANSPOSER) == 1
                    || inventory.countItem(EnigmaticItems.CURSE_TRANSPOSER) == 1)
                    && crafted.is(Items.ENCHANTED_BOOK)) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                        SoundSource.PLAYERS, 1.0F, (float) (0.9F + (Math.random() * 0.1F)));
            } else if (crafted.is(EnigmaticItems.CURSED_STONE)) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                        SoundSource.PLAYERS, 1.0F, (float) (0.9F + (Math.random() * 0.1F)));
            }
        }
    }

    public static boolean onAttackTargetSet(Mob mob, @Nullable LivingEntity newTarget) {
        if (newTarget instanceof Player player) {
            if (BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(mob.getType()).is(EntityTypeTags.ARTHROPOD)) {
                if (SuperpositionHandler.hasAntiInsectAcknowledgement(player)) {
                    return true;
                }
            }

            if (mob instanceof Guardian && mob.getClass() != ElderGuardian.class) {
                if (SuperpositionHandler.hasItem(player, EnigmaticItems.GUARDIAN_HEART)
                        && SuperpositionHandler.isTheCursedOne(player)) {
                    boolean isBlacklisted = AGERED_GUARDIANS.containsEntry(player, mob);
                    if (mob.getLastHurtByMob() != player && !isBlacklisted) {
                        return true;
                    } else if (!isBlacklisted) {
                        AGERED_GUARDIANS.put(player, (Guardian) mob);
                    }
                }
            }
        }
        return false;
    }

    private static void addDrop(LivingEntity entity, List<ItemEntity> drops, ItemStack drop) {
        ItemEntity entityItem = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), drop);
        entityItem.setPickUpDelay(10);
        drops.add(entityItem);
    }

    private static void addDropWithChance(LivingEntity entity, List<ItemEntity> drops, ItemStack drop, int chance) {
        if (THEY_SEE_ME_ROLLIN.nextInt(100) < chance) {
            addDrop(entity, drops, drop);
        }
    }

    private static ItemStack getRandomSizeStack(Item item, int minAmount, int maxAmount) {
        return new ItemStack(item, minAmount + THEY_SEE_ME_ROLLIN.nextInt(maxAmount - minAmount + 1));
    }

    private static void addOneOf(LivingEntity entity, List<ItemEntity> drops, ItemStack... itemStacks) {
        int chosenStack = THEY_SEE_ME_ROLLIN.nextInt(itemStacks.length);
        addDrop(entity, drops, itemStacks[chosenStack]);
    }

    public static void grantStarterGear(ServerPlayer player) {
        EnigmaticLegacy.LOGGER.info("Granting starter gear to " + player.getGameProfile().name());

        if (!SuperpositionHandler.hasPersistentTag(player, NBT_KEY_PATCHOULIFORCE)) {
            EnigmaticNetwork.sendToPlayer(player, new PacketPatchouliForce());
            SuperpositionHandler.setPersistentBoolean(player, NBT_KEY_PATCHOULIFORCE, true);
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.ENIGMATIC_AMULET)) {
            if (!SuperpositionHandler.hasPersistentTag(player, NBT_KEY_ENIGMATICGIFT)) {
                ItemStack amuletStack = new ItemStack(EnigmaticItems.ENIGMATIC_AMULET);
                EnigmaticItems.ENIGMATIC_AMULET.setInscription(amuletStack, player.getGameProfile().name());
                EnigmaticItems.ENIGMATIC_AMULET.setProperlyGranted(amuletStack);

                if (!EnigmaticAmulet.seededColorGen.getValue()) {
                    EnigmaticItems.ENIGMATIC_AMULET.setPseudoRandomColor(amuletStack);
                } else {
                    EnigmaticItems.ENIGMATIC_AMULET.setSeededColor(amuletStack);
                }

                if (player.getInventory().getItem(8).isEmpty()) {
                    player.getInventory().setItem(8, amuletStack);
                } else if (!player.getInventory().add(amuletStack)) {
                    player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), amuletStack));
                }

                SuperpositionHandler.setPersistentBoolean(player, NBT_KEY_ENIGMATICGIFT, true);
            }
        }

        if (OmniconfigHandler.isItemEnabled(EnigmaticItems.CURSED_RING)) {
            if (!SuperpositionHandler.hasPersistentTag(player, NBT_KEY_CURSEDGIFT)) {
                ItemStack cursedRingStack = new ItemStack(EnigmaticItems.CURSED_RING);

                if (!CursedRing.ultraHardcore.getValue()) {
                    if (player.getInventory().getItem(7).isEmpty()) {
                        player.getInventory().setItem(7, cursedRingStack);
                    } else if (!player.getInventory().add(cursedRingStack)) {
                        player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), cursedRingStack));
                    }
                } else {
                    SuperpositionHandler.tryForceEquip(player, cursedRingStack);
                }

                SuperpositionHandler.setPersistentBoolean(player, NBT_KEY_CURSEDGIFT, true);
            }
        }
    }

    private static boolean theySeeMeRollin(int lootingLevel) {
        int chance = Math.min(ForbiddenAxe.beheadingBase.getValue().asPercentage()
                + (ForbiddenAxe.beheadingBonus.getValue().asPercentage() * lootingLevel), 100);
        return new Perhaps(chance).roll();
    }

    private static boolean hadEnigmaticAmulet(Player player) {
        return POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ENIGMATIC_AMULET)
                || POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ASCENSION_AMULET);
    }

    private static boolean hadEscapeScroll(Player player) {
        return POSTMORTAL_POSESSIONS.containsKey(player) && POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.ESCAPE_SCROLL);
    }

    private static boolean hadUnholyStone(Player player) {
        return POSTMORTAL_POSESSIONS.containsKey(player) && POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.CURSED_STONE);
    }

    private static boolean hadCursedRing(Player player) {
        return POSTMORTAL_POSESSIONS.containsKey(player) && POSTMORTAL_POSESSIONS.containsEntry(player, EnigmaticItems.CURSED_RING);
    }
}
