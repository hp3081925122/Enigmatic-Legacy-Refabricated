package com.aizistral.enigmaticlegacy.handlers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.capabilities.IPlaytimeCounter;
import com.aizistral.enigmaticlegacy.api.items.ISpellstone;
import com.aizistral.enigmaticlegacy.api.quack.IProperShieldUser;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.fabric.IPlayerPersistentData;
import com.aizistral.enigmaticlegacy.fabric.TrinketsCompat;
import com.aizistral.enigmaticlegacy.helpers.AdvancedSpawnLocationHelper;
import com.aizistral.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.items.EldritchPan;
import com.aizistral.enigmaticlegacy.items.GolemHeart;
import com.aizistral.enigmaticlegacy.items.InfernalShield;
import com.aizistral.enigmaticlegacy.items.TheAcknowledgment;
import com.aizistral.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import com.aizistral.enigmaticlegacy.objects.DimensionalPosition;
import com.aizistral.enigmaticlegacy.objects.EnigmaticTransience;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPortalParticles;
import com.aizistral.enigmaticlegacy.packets.clients.PacketRecallParticles;
import com.aizistral.enigmaticlegacy.packets.clients.PacketUpdateCompass;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEffects;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEnchantments;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Tuple;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 模组核心静态工具与状态查询总线（1.21.1 Fabric 全量实现，客户端仅限工具分离至客户端类）。
 */
public class SuperpositionHandler {
    public static final Random RANDOM = new Random();
    public static final char[] ALPHABET = "abcdefghijklmnopqrstuvwxyz".toUpperCase().toCharArray();
    public static final UUID SCROLL_SLOT_UUID = UUID.fromString("ae465e52-ffc2-4f57-b09a-066aa0cea3d4");
    public static final UUID SPELLSTONE_SLOT_UUID = UUID.fromString("63df175a-0d6d-4163-8ef1-218bcb42feba");
    public static final UUID RING_SLOT_UUID = UUID.fromString("76012386-aa31-4c17-8d6a-e9dd29affcb0");
    public static final UUID CHARM_SLOT_UUID = UUID.fromString("485121e7-b670-45dc-b014-4c8b8f62283d");
    public static final char[] UPPERCASE_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    public static final char[] LOWERCASE_LETTERS = "abcdefghijklmnopqrstuvwxyz".toCharArray();
    public static final char[] NUMBERS = "0123456789".toCharArray();
    public static final char[] SPECIAL_SYMBOLS = "-+=(){}[]':;./,<>*&^%$#@!?~".toCharArray();

    public static boolean hasAdvancedCurios(final LivingEntity entity) {
        return !SuperpositionHandler.getAdvancedCurios(entity).isEmpty();
    }

    public static boolean unlockSpecialSlot(String slot, Player player) {
        if (!slot.equals("scroll") && !slot.equals("spellstone") && !slot.equals("ring") && !slot.equals("charm")) {
            throw new IllegalArgumentException("Slot type '" + slot + "' is not supported!");
        }

        String group = switch (slot) {
            case "scroll", "spellstone", "charm" -> TrinketsCompat.GROUP_CHEST;
            case "ring" -> TrinketsCompat.GROUP_HAND;
            default -> throw new IllegalArgumentException("Slot type '" + slot + "' is not supported!");
        };
        Identifier modifierId = EnigmaticLegacy.id("slot_unlock_" + slot);
        return TrinketsCompat.unlockSlot(player, group, slot, modifierId, 1.0D);
    }

    public static List<ItemStack> getAdvancedCurios(final LivingEntity entity) {
        List<ItemStack> stackList = new ArrayList<>();
        for (Tuple<TrinketSlotAccess, ItemStack> entry : TrinketsCompat.getAllEquipped(entity)) {
            ItemStack stack = entry.getB();
            if (!stack.isEmpty() && stack.getItem() instanceof ItemSpellstoneCurio) {
                stackList.add(stack);
            }
        }
        return stackList;
    }

    public static boolean isSlotLocked(String id, final LivingEntity livingEntity) {
        List<TrinketInventory> inventories = TrinketsCompat.getSlotInventories(livingEntity, id);
        if (inventories.isEmpty()) {
            return true;
        }
        for (TrinketInventory inv : inventories) {
            if (inv.getContainerSize() > 0) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasSpellstone(final LivingEntity entity) {
        return SuperpositionHandler.getSpellstone(entity) != null;
    }

    @Nullable
    public static ItemStack getSpellstone(final LivingEntity entity) {
        for (TrinketInventory inv : TrinketsCompat.getSlotInventories(entity, TrinketsCompat.SLOT_SPELLSTONE)) {
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if (!stack.isEmpty() && stack.getItem() instanceof ISpellstone) {
                    return stack;
                }
            }
        }
        return null;
    }

    public static boolean hasCurio(final LivingEntity entity, final Item curio) {
        return TrinketsCompat.hasTrinket(entity, curio);
    }

    @Nullable
    public static ItemStack getCurioStack(final LivingEntity entity, final Item curio) {
        ItemStack stack = TrinketsCompat.getTrinketStack(entity, curio);
        return stack.isEmpty() ? null : stack;
    }

    public static void destroyCurio(LivingEntity entity, Item curio) {
        TrinketsCompat.getComponent(entity).ifPresent(component -> {
            for (Map<String, TrinketInventory> groupMap : component.getInventory().values()) {
                for (TrinketInventory inv : groupMap.values()) {
                    for (int i = 0; i < inv.getContainerSize(); i++) {
                        ItemStack stack = inv.getItem(i);
                        if (!stack.isEmpty() && stack.getItem() == curio) {
                            inv.setItem(i, ItemStack.EMPTY);
                        }
                    }
                }
            }
        });
    }

    public static boolean tryForceEquip(LivingEntity entity, ItemStack curio) {
        if (curio == null || curio.isEmpty()) {
            return false;
        }
        TrinketCallback callback = TrinketCallback.getCallback(curio);

        if (entity.level().isClientSide()) {
            return false;
        }

        var optional = TrinketsCompat.getComponent(entity);
        if (optional.isEmpty()) {
            return false;
        }

        var component = optional.get();
        for (Map<String, TrinketInventory> groupMap : component.getInventory().values()) {
            for (TrinketInventory inv : groupMap.values()) {
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    ItemStack present = inv.getItem(i);
                    TrinketSlotAccess ref = inv.getOrCreateSlotAccess(i);
                    boolean validatorOk = inv.slotType().validatorCheck(curio, ref, entity);
                    if (present.isEmpty() && validatorOk && callback.canEquip(curio, ref, entity)) {
                        inv.setItem(i, curio);
                        callback.onEquip(curio, ref, entity);
                        var soundHolder = callback.getEquipSound(curio, ref, entity);
                        if (soundHolder != null) {
                            entity.level().playSound(null, entity.blockPosition(), soundHolder.value(),
                                    entity.getSoundSource(), 1.0F, 1.0F);
                        }
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static SoundEvent registerSound(final String soundName) {
        Identifier location = EnigmaticLegacy.id(soundName);
        SoundEvent event = SoundEvent.createVariableRangeEvent(location);
        return net.minecraft.core.Registry.register(BuiltInRegistries.SOUND_EVENT, location, event);
    }

    public static AABB getBoundingBoxAroundEntity(final Entity entity, final double radius) {
        return new AABB(entity.getX() - radius, entity.getY() - radius, entity.getZ() - radius,
                entity.getX() + radius, entity.getY() + radius, entity.getZ() + radius);
    }

    public static void setEntityMotionFromVector(final Entity entity, final Vector3 originalPosVector, final float modifier) {
        final Vector3 entityVector = Vector3.fromEntityCenter(entity);
        Vector3 finalVector = originalPosVector.subtract(entityVector);
        if (finalVector.mag() > 1.0) {
            finalVector = finalVector.normalize();
        }
        entity.setDeltaMovement(finalVector.x * modifier, finalVector.y * modifier, finalVector.z * modifier);
    }

    @Nullable
    public static LivingEntity getObservedEntity(Player player, Level world, float range, int maxDist) {
        List<LivingEntity> entities = getObservedEntities(player, world, range, maxDist, true);
        return !entities.isEmpty() ? entities.get(0) : null;
    }

    public static List<LivingEntity> getObservedEntities(Player player, Level world, float range, int maxDist, boolean stopWhenFound) {
        Vector3 target = Vector3.fromEntityCenter(player);
        List<LivingEntity> entities = new ArrayList<>();

        for (int distance = 1; distance < maxDist; ++distance) {
            target = target.add(new Vector3(player.getLookAngle()).multiply(distance)).add(0.0, 0.5, 0.0);
            List<LivingEntity> list = player.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(target.x - range, target.y - range, target.z - range,
                            target.x + range, target.y + range, target.z + range));
            list.removeIf(entity -> entity == player || !player.hasLineOfSight(entity));
            entities.addAll(list);

            if (stopWhenFound && !entities.isEmpty()) {
                break;
            }
        }

        return entities;
    }

    @Nullable
    public static <T extends LivingEntity> T getClosestEntity(List<? extends T> entities, Predicate<LivingEntity> predicate, double x, double y, double z) {
        double bestDist = -1.0D;
        T closest = null;

        for (T candidate : entities) {
            if (predicate.test(candidate)) {
                double dist = candidate.distanceToSqr(x, y, z);
                if (bestDist == -1.0D || dist < bestDist) {
                    bestDist = dist;
                    closest = candidate;
                }
            }
        }

        return closest;
    }

    public static boolean doesObserveEntity(Player player, LivingEntity entity) {
        Vec3 viewVec = player.getViewVector(1.0F).normalize();
        Vec3 deltaVec = new Vec3(entity.getX() - player.getX(), entity.getEyeY() - player.getEyeY(), entity.getZ() - player.getZ());
        double len = deltaVec.length();
        deltaVec = deltaVec.normalize();
        double dot = viewVec.dot(deltaVec);
        return dot > 1.0D - 0.025D / len && player.hasLineOfSight(entity);
    }

    public static int getSpellstoneCooldown(Player player) {
        return TransientPlayerData.get(player).getSpellstoneCooldown();
    }

    public static void setSpellstoneCooldown(Player playerIn, int value) {
        TransientPlayerData.get(playerIn).setSpellstoneCooldown(value);
    }

    public static void tickSpellstoneCooldown(Player player, int decrementedTicks) {
        TransientPlayerData data = TransientPlayerData.get(player);
        data.spellstoneCooldown = data.getSpellstoneCooldown() - decrementedTicks;
    }

    public static boolean hasSpellstoneCooldown(Player player) {
        return TransientPlayerData.get(player).getSpellstoneCooldown() > 0;
    }

    public static boolean validTeleport(Entity entity, double xInit, double yInit, double zInit, Level world, int checkAxis) {
        int x = (int) xInit;
        int y = (int) yInit;
        int z = (int) zInit;

        BlockState block = world.getBlockState(new BlockPos(x, y - 1, z));

        if (!world.isEmptyBlock(new BlockPos(x, y - 1, z)) && block.canOcclude()) {
            for (int counter = 0; counter <= checkAxis; counter++) {
                if (!world.isEmptyBlock(new BlockPos(x, y + counter - 1, z))
                        && world.getBlockState(new BlockPos(x, y + counter - 1, z)).canOcclude()
                        && world.isEmptyBlock(new BlockPos(x, y + counter, z))
                        && world.isEmptyBlock(new BlockPos(x, y + counter + 1, z))) {
                    world.playSound(null, entity.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2D)));
                    if (entity.level() instanceof ServerLevel serverLevel) {
                        EnigmaticNetwork.sendToNear(serverLevel, entity.getX(), entity.getY(), entity.getZ(), 128.0D,
                                new PacketPortalParticles(entity.getX(), entity.getY() + (entity.getBbHeight() / 2), entity.getZ(), 72, 1.0F, false));
                    }

                    if (entity instanceof ServerPlayer player) {
                        player.teleportTo(x + 0.5, y + counter, z + 0.5);
                    } else {
                        entity.teleportTo(x + 0.5, y + counter, z + 0.5);
                    }

                    world.playSound(null, entity.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2D)));
                    if (entity.level() instanceof ServerLevel serverLevel) {
                        EnigmaticNetwork.sendToNear(serverLevel, entity.getX(), entity.getY(), entity.getZ(), 128.0D,
                                new PacketRecallParticles(entity.getX(), entity.getY() + (entity.getBbHeight() / 2), entity.getZ(), 48, false));
                    }
                    return true;
                }
            }
        } else {
            for (int counter = 0; counter <= checkAxis; counter++) {
                if (!world.isEmptyBlock(new BlockPos(x, y - counter - 1, z))
                        && world.getBlockState(new BlockPos(x, y - counter - 1, z)).canOcclude()
                        && world.isEmptyBlock(new BlockPos(x, y - counter, z))
                        && world.isEmptyBlock(new BlockPos(x, y - counter + 1, z))) {
                    world.playSound(null, entity.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2D)));
                    if (entity.level() instanceof ServerLevel serverLevel) {
                        EnigmaticNetwork.sendToNear(serverLevel, entity.getX(), entity.getY(), entity.getZ(), 128.0D,
                                new PacketRecallParticles(entity.getX(), entity.getY() + (entity.getBbHeight() / 2), entity.getZ(), 48, false));
                    }

                    if (entity instanceof ServerPlayer player) {
                        player.teleportTo(x + 0.5, y - counter, z + 0.5);
                    } else {
                        entity.teleportTo(x + 0.5, y - counter, z + 0.5);
                    }

                    world.playSound(null, entity.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2D)));
                    if (entity.level() instanceof ServerLevel serverLevel) {
                        EnigmaticNetwork.sendToNear(serverLevel, entity.getX(), entity.getY(), entity.getZ(), 128.0D,
                                new PacketRecallParticles(entity.getX(), entity.getY() + (entity.getBbHeight() / 2), entity.getZ(), 48, false));
                    }
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean validTeleportRandomly(Entity entity, Level world, int radius) {
        int d = radius * 2;
        double x = entity.getX() + ((Math.random() - 0.5D) * d);
        double y = entity.getY() + ((Math.random() - 0.5D) * d);
        double z = entity.getZ() + ((Math.random() - 0.5D) * d);
        return SuperpositionHandler.validTeleport(entity, x, y, z, world, radius);
    }

    public static LootPool constructLootPool(String poolName, float minRolls, float maxRolls, @Nullable LootPoolEntryContainer.Builder<?>... entries) {
        LootPool.Builder poolBuilder = LootPool.lootPool();
        poolBuilder.setRolls(UniformGenerator.between(minRolls, maxRolls));

        if (entries != null) {
            for (LootPoolEntryContainer.Builder<?> entry : entries) {
                if (entry != null) {
                    poolBuilder.add(entry);
                }
            }
        }

        return poolBuilder.build();
    }

    @Nullable
    public static LootPoolSingletonContainer.Builder<?> createOptionalLootEntry(Item item, int weight, float minCount, float maxCount) {
        if (!OmniconfigHandler.isItemEnabled(item)) {
            return null;
        }
        return LootItem.lootTableItem(item).setWeight(weight)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(minCount, maxCount)));
    }

    @Nullable
    public static LootPoolSingletonContainer.Builder<?> createOptionalLootEntry(Item item, int weight) {
        if (!OmniconfigHandler.isItemEnabled(item)) {
            return null;
        }
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    public static LootPoolSingletonContainer.Builder<?> itemEntryBuilderED(Item item, int weight, float enchantLevelMin, float enchantLevelMax, float damageMin, float damageMax, net.minecraft.core.HolderLookup.Provider registries) {
        LootPoolSingletonContainer.Builder<?> builder = LootItem.lootTableItem(item);
        builder.setWeight(weight);
        builder.apply(SetItemDamageFunction.setDamage(UniformGenerator.between(damageMax, damageMin)));
        builder.apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(enchantLevelMin, enchantLevelMax)));
        return builder;
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getEarthenDungeons() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.SIMPLE_DUNGEON,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.ABANDONED_MINESHAFT,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_ARMORER
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getWaterDungeons() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.UNDERWATER_RUIN_BIG,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.UNDERWATER_RUIN_SMALL,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.SHIPWRECK_TREASURE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BURIED_TREASURE
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getLibraries() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.STRONGHOLD_LIBRARY,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.SHIPWRECK_MAP
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getBastionChests() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_TREASURE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_OTHER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_BRIDGE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_HOGLIN_STABLE
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getNetherDungeons() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.NETHER_BRIDGE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_TREASURE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_OTHER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_BRIDGE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.BASTION_HOGLIN_STABLE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.RUINED_PORTAL
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getAirDungeons() {
        return List.of(net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_TEMPLE);
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getEnderDungeons() {
        return List.of(net.minecraft.world.level.storage.loot.BuiltInLootTables.END_CITY_TREASURE);
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getMergedAir$EarthenDungeons() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.DESERT_PYRAMID,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.JUNGLE_TEMPLE
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getMergedEnder$EarthenDungeons() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.STRONGHOLD_CORRIDOR,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.STRONGHOLD_CROSSING
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getOverworldDungeons() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.SIMPLE_DUNGEON,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.ABANDONED_MINESHAFT,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.STRONGHOLD_CROSSING,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.STRONGHOLD_CORRIDOR,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.DESERT_PYRAMID,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.JUNGLE_TEMPLE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.IGLOO_CHEST,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.WOODLAND_MANSION,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.UNDERWATER_RUIN_SMALL,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.UNDERWATER_RUIN_BIG,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.SHIPWRECK_SUPPLY,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.PILLAGER_OUTPOST
        );
    }

    public static List<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> getVillageChests() {
        return List.of(
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_WEAPONSMITH,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_TOOLSMITH,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_ARMORER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_CARTOGRAPHER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_MASON,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_SHEPHERD,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_BUTCHER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_FLETCHER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_FISHER,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_TANNERY,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_TEMPLE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_DESERT_HOUSE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_PLAINS_HOUSE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_SNOWY_HOUSE,
                net.minecraft.world.level.storage.loot.BuiltInLootTables.VILLAGE_SAVANNA_HOUSE
        );
    }

    public static Tag getPersistentTag(Player player, String tag, Tag expectedValue) {
        CompoundTag persistent = IPlayerPersistentData.getOrCreate(player);
        return persistent.contains(tag) ? persistent.get(tag) : expectedValue;
    }

    public static void removePersistentTag(Player player, String tag) {
        CompoundTag persistent = IPlayerPersistentData.getOrCreate(player);
        if (persistent.contains(tag)) {
            persistent.remove(tag);
        }
    }

    public static void setPersistentTag(Player player, String tag, Tag value) {
        IPlayerPersistentData.getOrCreate(player).put(tag, value);
    }

    public static void setPersistentBoolean(Player player, String tag, boolean value) {
        SuperpositionHandler.setPersistentTag(player, tag, ByteTag.valueOf(value));
    }

    public static boolean getPersistentBoolean(Player player, String tag, boolean expectedValue) {
        Tag theTag = SuperpositionHandler.getPersistentTag(player, tag, ByteTag.valueOf(expectedValue));
        return theTag instanceof ByteTag byteTag ? byteTag.byteValue() != 0 : expectedValue;
    }

    public static void setPersistentInteger(Player player, String tag, int value) {
        SuperpositionHandler.setPersistentTag(player, tag, IntTag.valueOf(value));
    }

    public static int getPersistentInteger(Player player, String tag, int expectedValue) {
        Tag theTag = SuperpositionHandler.getPersistentTag(player, tag, IntTag.valueOf(expectedValue));
        return theTag instanceof IntTag intTag ? intTag.intValue() : expectedValue;
    }

    public static boolean hasPersistentTag(Player player, String tag) {
        return IPlayerPersistentData.getOrCreate(player).contains(tag);
    }

    public static boolean hasAdvancement(@Nonnull ServerPlayer player, @Nonnull Identifier location) {
        try {
            MinecraftServer server = player.level().getServer();
            if (server == null) {
                return false;
            }
            AdvancementHolder adv = server.getAdvancements().get(location);
            if (adv != null && player.getAdvancements().getOrStartProgress(adv).isDone()) {
                return true;
            }
        } catch (NullPointerException ex) {
            // 忽略空指针
        }
        return false;
    }

    public static boolean doesAdvancementExist(@Nonnull Identifier location) {
        MinecraftServer server = EnigmaticLegacy.getCurrentServer();
        return server != null && server.getAdvancements().get(location) != null;
    }

    public static void grantAdvancement(@Nonnull ServerPlayer player, @Nonnull Identifier location) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return;
        }
        AdvancementHolder adv = server.getAdvancements().get(location);
        if (adv == null) {
            return;
        }
        for (String criterion : player.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
            player.getAdvancements().award(adv, criterion);
        }
    }

    public static void revokeAdvancement(@Nonnull ServerPlayer player, @Nonnull Identifier location) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return;
        }
        AdvancementHolder adv = server.getAdvancements().get(location);
        if (adv == null) {
            return;
        }
        for (String criterion : player.getAdvancements().getOrStartProgress(adv).getCompletedCriteria()) {
            player.getAdvancements().revoke(adv, criterion);
        }
    }

    public static String generateRandomWorldNumber() {
        StringBuilder number = new StringBuilder();
        while (number.length() < 4) {
            number.append(RANDOM.nextInt(10));
        }
        number.append('-');
        while (number.length() < 7) {
            number.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)]);
        }
        while (number.length() < 9) {
            number.append(RANDOM.nextInt(10));
        }
        return number.toString();
    }

    @Nullable
    public static Player getPlayerByName(Level world, String name) {
        for (Player checkedPlayer : world.players()) {
            if (checkedPlayer.getDisplayName().getString().equals(name)) {
                return checkedPlayer;
            }
        }
        return null;
    }

    public static void addPotionTooltip(List<MobEffectInstance> list, ItemStack itemIn, List<Component> lores, float durationFactor) {
        PotionContents.addPotionTooltip(list, lores::add, durationFactor, 20.0F);
    }

    public static boolean canPickStack(Player player, ItemStack stack) {
        if (player.getInventory().getFreeSlot() >= 0) {
            return true;
        }
        List<ItemStack> allInventories = new ArrayList<>();
        allInventories.addAll(player.getInventory().getNonEquipmentItems());
        allInventories.add(player.getOffhandItem());

        for (ItemStack invStack : allInventories) {
            if (SuperpositionHandler.canMergeStacks(invStack, stack, player.getInventory().getMaxStackSize())) {
                return true;
            }
        }
        return false;
    }

    public static boolean canMergeStacks(ItemStack stack1, ItemStack stack2, int invStackLimit) {
        return !stack1.isEmpty() && SuperpositionHandler.stackEqualExact(stack1, stack2)
                && stack1.isStackable() && stack1.getCount() < stack1.getMaxStackSize()
                && stack1.getCount() < invStackLimit;
    }

    public static boolean stackEqualExact(ItemStack stack1, ItemStack stack2) {
        return ItemStack.isSameItemSameComponents(stack1, stack2);
    }

    public static boolean isPermanentlyDead(Player player) {
        return EnigmaticItems.SOUL_CRYSTAL.getLostCrystals(player) >= 10
                && OmniconfigHandler.maxSoulCrystalLoss.getValue() >= 10;
    }

    public static boolean isInBeaconRange(Player player) {
        if (player.level().isClientSide()) {
            return false;
        }

        List<BeaconBlockEntity> list = new ArrayList<>();
        ServerChunkCache cache = (ServerChunkCache) player.level().getChunkSource();

        for (ChunkHolder holder : cache.chunkMap.visibleChunkMap.values()) {
            ChunkPos pos = holder.getPos();
            if (pos != null) {
                LevelChunk chunk = holder.getTickingChunk();
                if (chunk != null) {
                    for (BlockEntity tile : chunk.getBlockEntities().values()) {
                        if (tile instanceof BeaconBlockEntity beacon) {
                            list.add(beacon);
                        }
                    }
                }
            }
        }

        for (BeaconBlockEntity beacon : list) {
            if (beacon.levels > 0) {
                try {
                    if (beacon.getBeamSections().isEmpty()) {
                        continue;
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

                int range = (beacon.levels + 1) * 10;
                double distance = Math.sqrt(beacon.getBlockPos().distToCenterSqr(
                        player.getX(), beacon.getBlockPos().getY(), player.getZ()));

                if (distance <= range) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean hasItem(Player player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack itemstack = player.getInventory().getItem(i);
            if (!itemstack.isEmpty() && itemstack.is(item)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasExactStack(Player player, ItemStack stack) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack inventoryStack = player.getInventory().getItem(i);
            if (inventoryStack == stack) {
                return true;
            }
        }
        return false;
    }

    public static boolean ifDroplistContainsItem(Collection<ItemEntity> drops, Item item) {
        for (ItemEntity drop : drops) {
            if (drop.getItem() != null && drop.getItem().getItem() == item) {
                return true;
            }
        }
        return false;
    }

    public static boolean isAffectedBySoulLoss(Player player, boolean hadRing) {
        int dropMode = OmniconfigHandler.soulCrystalsMode.getValue();
        boolean keepInventory = player.level() instanceof ServerLevel serverLevel
                && serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY);

        if (dropMode == 0) {
            return hadRing;
        } else if (dropMode == 1) {
            return hadRing || keepInventory;
        } else if (dropMode == 2) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean canDropSoulCrystal(Player player, boolean hadRing) {
        if (isAffectedBySoulLoss(player, hadRing)) {
            int maxCrystalLoss = OmniconfigHandler.maxSoulCrystalLoss.getValue();
            return EnigmaticItems.SOUL_CRYSTAL.getLostCrystals(player) < maxCrystalLoss;
        }
        return false;
    }

    @Nullable
    public static ServerLevel getWorld(ResourceKey<Level> key) {
        MinecraftServer server = EnigmaticLegacy.getCurrentServer();
        return server != null ? server.getLevel(key) : null;
    }

    public static ServerLevel getOverworld() {
        return SuperpositionHandler.getWorld(EnigmaticLegacy.PROXY.getOverworldKey());
    }

    public static ServerLevel getNether() {
        return SuperpositionHandler.getWorld(EnigmaticLegacy.PROXY.getNetherKey());
    }

    public static ServerLevel getEnd() {
        return SuperpositionHandler.getWorld(EnigmaticLegacy.PROXY.getEndKey());
    }

    public static void sendToDimension(ServerPlayer player, ResourceKey<Level> dimension, RealSmoothTeleporter teleporter) {
        if (!player.level().dimension().equals(dimension)) {
            ServerLevel world = SuperpositionHandler.getWorld(dimension);
            if (world != null) {
                RealSmoothTeleporter.teleport(player, world);
            }
        }
    }

    public static void sendToDimension(ServerPlayer player, ResourceKey<Level> dimension) {
        sendToDimension(player, dimension, new RealSmoothTeleporter());
    }

    public static ServerLevel backToSpawn(ServerPlayer serverPlayer) {
        ResourceKey<Level> respawnDimension = AdvancedSpawnLocationHelper.getPlayerRespawnDimension(serverPlayer);
        ServerLevel respawnWorld = SuperpositionHandler.getWorld(respawnDimension);

        serverPlayer.level().playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));

        if (serverPlayer.level() instanceof ServerLevel fromLevel) {
            EnigmaticNetwork.sendToNear(fromLevel, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), 128.0D,
                    new PacketPortalParticles(serverPlayer.getX(), serverPlayer.getY() + (serverPlayer.getBbHeight() / 2),
                            serverPlayer.getZ(), 100, 1.25F, false));
        }

        Optional<Vec3> vec = respawnWorld != null ? AdvancedSpawnLocationHelper.getValidSpawn(respawnWorld, serverPlayer) : Optional.empty();
        ServerLevel destinationWorld = vec.isPresent() ? respawnWorld : serverPlayer.level().getServer().overworld();

        if (!serverPlayer.level().equals(destinationWorld)) {
            RealSmoothTeleporter.teleport(serverPlayer, destinationWorld);
        }

        Optional<Vec3> vec2 = (respawnWorld == null || !respawnWorld.equals(destinationWorld))
                ? AdvancedSpawnLocationHelper.getValidSpawn(destinationWorld, serverPlayer)
                : Optional.empty();

        if (vec.isPresent()) {
            Vec3 trueVec = vec.get();
            serverPlayer.teleportTo(trueVec.x, trueVec.y, trueVec.z);
        } else if (vec2.isPresent()) {
            Vec3 trueVec = vec2.get();
            serverPlayer.teleportTo(trueVec.x, trueVec.y, trueVec.z);
        } else {
            AdvancedSpawnLocationHelper.fuckBackToSpawn(serverPlayer.level(), serverPlayer);
        }

        serverPlayer.level().playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2)));

        if (serverPlayer.level() instanceof ServerLevel toLevel) {
            EnigmaticNetwork.sendToNear(toLevel, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), 128.0D,
                    new PacketRecallParticles(serverPlayer.getX(), serverPlayer.getY() + (serverPlayer.getBbHeight() / 2),
                            serverPlayer.getZ(), 48, false));
        }

        return destinationWorld;
    }

    public static DimensionalPosition getRespawnPoint(ServerPlayer serverPlayer) {
        ResourceKey<Level> respawnDimension = AdvancedSpawnLocationHelper.getPlayerRespawnDimension(serverPlayer);
        ServerLevel respawnWorld = SuperpositionHandler.getWorld(respawnDimension);

        Optional<Vec3> currentCoords = respawnWorld != null
                ? AdvancedSpawnLocationHelper.getValidSpawn(respawnWorld, serverPlayer)
                : Optional.empty();
        ServerLevel destinationWorld = currentCoords.isPresent() ? respawnWorld : serverPlayer.level().getServer().overworld();

        Optional<Vec3> destCoords = (respawnWorld == null || !respawnWorld.equals(destinationWorld))
                ? AdvancedSpawnLocationHelper.getValidSpawn(destinationWorld, serverPlayer)
                : Optional.empty();

        Vec3 trueVec;
        if (currentCoords.isPresent()) {
            trueVec = currentCoords.get();
        } else if (destCoords.isPresent()) {
            trueVec = destCoords.get();
        } else {
            BlockPos spawnPos = destinationWorld.getRespawnData().pos();
            trueVec = new Vec3(
                    spawnPos.getX() + 0.5,
                    spawnPos.getY() + 0.5,
                    spawnPos.getZ() + 0.5
            );
            while (!destinationWorld.getBlockState(BlockPos.containing(trueVec)).isAir() && trueVec.y < 255.0D) {
                trueVec = trueVec.add(0, 1D, 0);
            }
        }

        return new DimensionalPosition(trueVec.x, trueVec.y, trueVec.z, destinationWorld);
    }

    public static void removeAttributeMap(Player player, Multimap<Holder<Attribute>, AttributeModifier> attributes) {
        AttributeMap map = player.getAttributes();
        map.removeAttributeModifiers(attributes);
    }

    public static void applyAttributeMap(Player player, Multimap<Holder<Attribute>, AttributeModifier> attributes) {
        AttributeMap map = player.getAttributes();
        map.addTransientAttributeModifiers(attributes);
    }

    public static boolean isTheCursedOne(Player player) {
        return SuperpositionHandler.hasCurio(player, EnigmaticItems.CURSED_RING);
    }

    public static boolean isTheBlessedOne(Player player) {
        if (EnigmaticLegacy.SOUL_OF_THE_ARCHITECT.equals(player.getUUID())) {
            return true;
        }
        return DevotedBelieversHandler.isDevotedBeliever(player);
    }

    public static boolean hasArchitectsFavor(Player player) {
        return isTheBlessedOne(player) && SuperpositionHandler.hasCurio(player, EnigmaticItems.COSMIC_SCROLL);
    }

    public static boolean isTheWorthyOne(Player player) {
        if (isTheCursedOne(player)) {
            return getSufferingFraction(player) >= CursedRing.superCursedTime.getValue();
        }
        return false;
    }

    public static double getSufferingFraction(@Nullable Player player) {
        if (player == null) {
            return 0;
        }

        var counter = IPlaytimeCounter.get(player);
        long timeWithRing = counter.getTimeWithCurses();
        long timeWithoutRing = counter.getTimeWithoutCurses();

        if (timeWithRing <= 0) {
            return 0;
        } else if (timeWithoutRing <= 0) {
            return 1;
        }

        if (timeWithRing > 100000 || timeWithoutRing > 100000) {
            timeWithRing = timeWithRing / 100;
            timeWithoutRing = timeWithoutRing / 100;

            if (timeWithRing <= 0) {
                return 0;
            } else if (timeWithoutRing <= 0) {
                return 1;
            }
        }

        double total = timeWithRing + timeWithoutRing;
        double ringFraction = timeWithRing / total;
        return roundToPlaces(ringFraction, 3);
    }

    public static String getSufferingTime(@Nullable Player player) {
        StringBuilder text = new StringBuilder();
        double ringPercent = roundToPlaces(100 * getSufferingFraction(player), 1);

        if (ringPercent - Math.floor(ringPercent) == 0) {
            text.append((int) ringPercent).append("%");
        } else {
            text.append(ringPercent).append("%");
        }
        return text.toString();
    }

    public static String getNoSufferingTime(@Nullable Player player) {
        double noRingPercent = 100 * (1.0 - getSufferingFraction(player));
        if (noRingPercent - Math.floor(noRingPercent) == 0) {
            return ((int) noRingPercent) + "%";
        }
        return noRingPercent + "%";
    }

    public static double roundToPlaces(double value, int places) {
        BigDecimal bd = new BigDecimal(Double.toString(value));
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public static float getMissingHealthPool(LivingEntity entity) {
        float maxHealth = entity.getMaxHealth();
        if (maxHealth <= 0F) {
            return 0F;
        }
        return (maxHealth - Math.min(entity.getHealth(), maxHealth)) / maxHealth;
    }

    public static int getCurseAmount(ItemStack stack) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        int totalCurses = 0;

        for (var entry : enchantments.entrySet()) {
            if (entry.getKey().is(EnchantmentTags.CURSE) && entry.getIntValue() > 0) {
                totalCurses += 1;
            }
        }

        if (stack.getItem() == EnigmaticItems.CURSED_RING) {
            totalCurses += 7;
        }

        return totalCurses;
    }

    public static int getCurseAmount(Player player) {
        int count = 0;
        boolean ringCounted = false;

        for (ItemStack theStack : getFullEquipment(player)) {
            if (theStack != null) {
                if (theStack.getItem() != EnigmaticItems.CURSED_RING || !ringCounted) {
                    count += getCurseAmount(theStack);
                    if (theStack.getItem() == EnigmaticItems.CURSED_RING) {
                        ringCounted = true;
                    }
                }
            }
        }

        return count;
    }

    public static List<ItemStack> getFullEquipment(Player player) {
        List<ItemStack> equipmentStacks = Lists.newArrayList();
        equipmentStacks.add(player.getMainHandItem());
        equipmentStacks.add(player.getOffhandItem());
        equipmentStacks.add(player.getItemBySlot(EquipmentSlot.FEET));
        equipmentStacks.add(player.getItemBySlot(EquipmentSlot.LEGS));
        equipmentStacks.add(player.getItemBySlot(EquipmentSlot.CHEST));
        equipmentStacks.add(player.getItemBySlot(EquipmentSlot.HEAD));

        TrinketsCompat.getAllEquipped(player).forEach(entry -> equipmentStacks.add(entry.getB()));
        return equipmentStacks;
    }

    public static double sinFunction(double lowerBound, double upperBound, double value) {
        double range = upperBound - lowerBound;
        double coef = value / range;
        coef *= 90D;
        coef = Math.toRadians(coef);
        return Math.pow(Math.sin(coef), -1);
    }

    public static double parabolicFunction(double lowerBound, double upperBound, double value) {
        double range = upperBound - lowerBound;
        double coef = value / range;
        return Math.pow(coef, 2);
    }

    public static double flippedParabolicFunction(double lowerBound, double upperBound, double value) {
        double range = upperBound - lowerBound;
        double coef = value / range;
        return 1.0 - Math.pow(coef - 1, 2);
    }

    public static boolean hasAnyArmor(LivingEntity entity) {
        int armorAmount = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!stack.isEmpty() && GolemHeart.EXCLUDED_ARMOR.stream().noneMatch(stack::is)) {
                armorAmount++;
            }
        }
        return armorAmount != 0;
    }

    public static boolean areWeDedicatedServer() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    }

    public static boolean areWeRemoteServer(Player player) {
        if (areWeDedicatedServer()) {
            return true;
        }
        MinecraftServer server = player.level().getServer();
        return server != null && !server.isSingleplayerOwner(player.nameAndId());
    }

    public static void executeOnServer(Consumer<MinecraftServer> action) {
        EnigmaticLegacy.executeOnServer(action);
    }

    public static boolean hasAntiInsectAcknowledgement(Player player) {
        List<ItemStack> heldItems = Lists.newArrayList(player.getMainHandItem(), player.getOffhandItem());
        for (ItemStack held : heldItems) {
            if (held != null && held.getItem() instanceof TheAcknowledgment) {
                if (EnigmaticEnchantmentHelper.getEnchantmentLevel(Enchantments.BANE_OF_ARTHROPODS, held) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isStaringAt(Player player, LivingEntity living) {
        Vec3 viewVec = player.getViewVector(1.0F).normalize();
        Vec3 deltaVec = new Vec3(living.getX() - player.getX(), living.getEyeY() - player.getEyeY(), living.getZ() - player.getZ());
        double d0 = deltaVec.length();
        deltaVec = deltaVec.normalize();
        double d1 = viewVec.dot(deltaVec);
        return d1 > 1.0D - 0.025D / d0 && player.hasLineOfSight(living);
    }

    public static double getRandomNegative() {
        return (Math.random() - 0.5) * 2.0;
    }

    public static String minimizeNumber(double num) {
        int intg = (int) num;
        if (num - intg == 0) {
            return "" + intg;
        }
        return "" + num;
    }

    public static Optional<Tuple<UUID, BlockPos>> updateSoulCompass(ServerPlayer player) {
        var optional = SoulArchive.getInstance().findNearest(player.level(), player.blockPosition());
        boolean noValid = optional.isEmpty();
        BlockPos pos = noValid ? BlockPos.ZERO : optional.get().getB();

        EnigmaticNetwork.sendToPlayer(player, new PacketUpdateCompass(pos.getX(), pos.getY(), pos.getZ(), noValid));
        EnigmaticEventHandler.LAST_SOUL_COMPASS_UPDATE.put(player, player.tickCount);
        return optional;
    }

    public static ItemStack mergeEnchantments(ItemStack input, ItemStack mergeFrom, boolean overmerge, boolean onlyTreasure) {
        ItemStack returnedStack = input.copy();
        ItemEnchantments inputEnchants = EnchantmentHelper.getEnchantmentsForCrafting(returnedStack);
        ItemEnchantments mergedEnchants = EnchantmentHelper.getEnchantmentsForCrafting(mergeFrom);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(inputEnchants);

        for (var entry : mergedEnchants.entrySet()) {
            Holder<Enchantment> mergedHolder = entry.getKey();
            int mergedLevel = entry.getIntValue();
            int inputLevel = mutable.getLevel(mergedHolder);

            if (!overmerge) {
                int maxLevel = mergedHolder.value().getMaxLevel();
                mergedLevel = inputLevel == mergedLevel
                        ? (mergedLevel + 1 > maxLevel ? maxLevel : mergedLevel + 1)
                        : Math.max(mergedLevel, inputLevel);
            } else {
                mergedLevel = inputLevel > 0 ? Math.max(mergedLevel, inputLevel) + 1 : Math.max(mergedLevel, inputLevel);
                mergedLevel = Math.min(mergedLevel, 10);
            }

            boolean compatible = mergedHolder.value().canEnchant(input);
            if (input.is(Items.ENCHANTED_BOOK)) {
                compatible = true;
            }

            for (Holder<Enchantment> originalHolder : mutable.keySet()) {
                if (!originalHolder.equals(mergedHolder) && !Enchantment.areCompatible(mergedHolder, originalHolder)) {
                    compatible = false;
                }
            }

            if (compatible) {
                if (!onlyTreasure || mergedHolder.is(EnchantmentTags.TREASURE) || mergedHolder.is(EnchantmentTags.CURSE)) {
                    mutable.set(mergedHolder, mergedLevel);
                }
            }
        }

        EnchantmentHelper.setEnchantments(returnedStack, mutable.toImmutable());
        return returnedStack;
    }

    public static boolean hasEnigmaticElytra(LivingEntity living) {
        return getEnigmaticElytra(living) != null;
    }

    @Nullable
    public static ItemStack getEnigmaticElytra(LivingEntity living) {
        ItemStack stack = living.getItemBySlot(EquipmentSlot.CHEST);
        if (stack.is(EnigmaticItems.ENIGMATIC_ELYTRA)) {
            return stack;
        }
        return getCurioStack(living, EnigmaticItems.ENIGMATIC_ELYTRA);
    }

    public static ItemStack maybeApplyEternalBinding(ItemStack stack, net.minecraft.core.HolderLookup.Provider registries) {
        if (Math.random() < 0.5 && registries != null) {
            if (EnigmaticEnchantmentHelper.getEnchantmentLevel(Enchantments.BINDING_CURSE, stack) > 0) {
                ItemEnchantments current = EnchantmentHelper.getEnchantmentsForCrafting(stack);
                ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(current);

                var enchRegistry = registries.lookupOrThrow(Registries.ENCHANTMENT);
                Holder<Enchantment> bindingHolder = enchRegistry.get(Enchantments.BINDING_CURSE).orElse(null);
                int level = bindingHolder != null ? mutable.getLevel(bindingHolder) : 1;

                mutable.removeIf(h -> h.is(Enchantments.VANISHING_CURSE) || h.is(Enchantments.BINDING_CURSE));
                enchRegistry.get(EnigmaticEnchantments.ETERNAL_BINDING)
                        .ifPresent(holder -> mutable.set(holder, level));

                EnchantmentHelper.setEnchantments(stack, mutable.toImmutable());
            }
        }
        return stack;
    }

    public static ItemStack maybeApplyEternalBinding(ItemStack stack) {
        return maybeApplyEternalBinding(stack, EnigmaticRuntimeHooks.getCurrentRegistryAccess.get());
    }

    public static boolean canUnequipBoundRelics(Player player) {
        return player.isCreative() || EnigmaticLegacy.SOUL_OF_THE_ARCHITECT.equals(player.getUUID());
    }

    public static boolean onDamageSourceBlocking(LivingEntity blocker, ItemStack useItem, DamageSource source,
                                                 CallbackInfoReturnable<Boolean> info) {
        if (blocker instanceof Player player && useItem != null) {
            boolean blocking = ((IProperShieldUser) blocker).isActuallyReallyBlocking();
            if (!blocking) {
                return false;
            }

            if (useItem.getItem() instanceof InfernalShield) {
                if (!source.is(DamageTypeTags.BYPASSES_SHIELD)) {
                    Vec3 sourcePos = source.getSourcePosition();
                    if (sourcePos != null) {
                        Vec3 lookVec = blocker.getViewVector(1.0F);
                        Vec3 sourceToSelf = sourcePos.vectorTo(blocker.position()).normalize();
                        sourceToSelf = new Vec3(sourceToSelf.x, 0.0D, sourceToSelf.z);

                        if (sourceToSelf.dot(lookVec) < 0.0D) {
                            int strength = -1;
                            if (player.hasEffect(EnigmaticEffects.BLAZING_STRENGTH)) {
                                MobEffectInstance effectInstance = player.getEffect(EnigmaticEffects.BLAZING_STRENGTH);
                                if (effectInstance != null) {
                                    strength = effectInstance.getAmplifier();
                                }
                                player.removeEffect(EnigmaticEffects.BLAZING_STRENGTH);
                                strength = Math.min(strength, 2);
                            }

                            player.addEffect(new MobEffectInstance(EnigmaticEffects.BLAZING_STRENGTH, 1200, strength + 1, true, true));

                            if (source.getDirectEntity() instanceof LivingEntity living && living.isAlive()) {
                                if (!living.fireImmune() && !(living instanceof Guardian)) {
                                    StackTraceElement[] stacktrace = Thread.currentThread().getStackTrace();
                                    if (Arrays.stream(stacktrace).filter(element ->
                                            SuperpositionHandler.class.getName().equals(element.getClassName())).count() < 2) {
                                        living.invulnerableTime = 0;
                                        if (living.level() instanceof ServerLevel livingLevel) {
                                            living.hurtServer(livingLevel, living.damageSources().source(DamageTypes.ON_FIRE, player), 4F);
                                        }
                                        living.igniteForSeconds(4.0F);
                                        EnigmaticEventHandler.KNOCKBACK_THAT_BASTARD.remove(living);
                                    }
                                }
                            }

                            return true;
                        }
                    }
                }
            } else if (useItem.getItem() instanceof EldritchPan) {
                Entity projectile = source.getDirectEntity();
                if (!(projectile instanceof Projectile)) {
                    return false;
                }

                if (!source.is(DamageTypeTags.BYPASSES_SHIELD)) {
                    Vec3 sourcePos = source.getSourcePosition();
                    if (sourcePos != null) {
                        Vec3 lookVec = blocker.getViewVector(1.0F);
                        Vec3 sourceToSelf = sourcePos.vectorTo(blocker.position()).normalize();
                        sourceToSelf = new Vec3(sourceToSelf.x, 0.0D, sourceToSelf.z);

                        if (sourceToSelf.dot(lookVec) < 0.0D) {
                            if (projectile.level() instanceof ServerLevel projLevel) {
                                projectile.kill(projLevel);
                            }

                            FoodData data = player.getFoodData();
                            data.eat(4, 0.5F);

                            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5F,
                                    player.level().getRandom().nextFloat() * 0.1F + 0.9F);
                            player.gameEvent(GameEvent.EAT);

                            if (projectile instanceof LargeFireball fireball) {
                                fireball.explosionPower = 0;
                            }

                            if (player.level() instanceof ServerLevel level) {
                                Vec3 angle = player.getLookAngle();
                                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.FIRE_CHARGE),
                                        player.getX() + angle.x,
                                        player.getY() + player.getEyeHeight() - 0.1,
                                        player.getZ() + angle.z,
                                        10, 0.3D, 0.3D, 0.3D, 0.03D);
                            }

                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public static boolean cannotHunger(@Nullable Player player) {
        if (player != null) {
            if (EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
                return true;
            }
            if (player.level().getDifficulty() == Difficulty.PEACEFUL) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <K, V extends Comparable<? super V>> void sortByKey(Map<K, V> map) {
        List<Entry<K, V>> list = new ArrayList<>(map.entrySet());
        list.sort((Comparator) Entry.comparingByKey());

        map.clear();
        for (Entry<K, V> entry : list) {
            map.put(entry.getKey(), entry.getValue());
        }
    }

    private static boolean contains(char[] array, char ch) {
        for (char ach : array) {
            if (ach == ch) {
                return true;
            }
        }
        return false;
    }

    public static String obscureString(String string) {
        char[] oldArray = string.toCharArray();
        char[] newArray = new char[oldArray.length];
        boolean code = false;

        for (int i = 0; i < oldArray.length; i++) {
            char ch = oldArray[i];
            newArray[i] = ch;

            if (ch == '\u00a7') {
                code = true;
                continue;
            } else if (code) {
                code = false;
                continue;
            } else if (ch == ' ') {
                continue;
            }

            char[] replacements;
            if (contains(UPPERCASE_LETTERS, ch)) {
                replacements = UPPERCASE_LETTERS;
            } else if (contains(LOWERCASE_LETTERS, ch)) {
                replacements = LOWERCASE_LETTERS;
            } else if (contains(NUMBERS, ch)) {
                replacements = NUMBERS;
            } else {
                replacements = SPECIAL_SYMBOLS;
            }

            ch = replacements[RANDOM.nextInt(replacements.length)];
            newArray[i] = ch;
        }

        return new String(newArray);
    }

    public static void obscureTooltip(List<Component> tooltip) {
        tooltip.replaceAll(component -> Component.literal(obscureString(component.getString()))
                .withStyle(component.getStyle()));
    }

    @SafeVarargs
    public static <T> T getRandomElement(List<T> list, T... excluding) {
        List<T> filtered = new ArrayList<>(list);
        Arrays.stream(excluding).forEach(filtered::remove);

        if (filtered.isEmpty()) {
            throw new IllegalArgumentException("List has no valid elements to choose");
        } else if (filtered.size() == 1) {
            return filtered.get(0);
        } else {
            return filtered.get(RANDOM.nextInt(filtered.size()));
        }
    }

    public static String getMD5Hash(String string) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(string.getBytes());
            return bytesToHex(md.digest()).toUpperCase();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static String bytesToHex(byte[] bytes) {
        char[] hexArray = "0123456789ABCDEF".toCharArray();
        char[] hexChars = new char[bytes.length * 2];
        for (int j = 0; j < bytes.length; j++) {
            int v = bytes[j] & 0xFF;
            hexChars[j * 2] = hexArray[v >>> 4];
            hexChars[j * 2 + 1] = hexArray[v & 0x0F];
        }
        return new String(hexChars);
    }

    public static Item findItem(String namespace, String name) {
        return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(namespace, name));
    }

    public static Optional<MinecraftServer> getSingleplayerServer() {
        MinecraftServer server = EnigmaticLegacy.getCurrentServer();
        if (server != null && server.isSingleplayer()
                && server.getSingleplayerProfile() != null
                && Objects.equal(server.getSingleplayerProfile().name(), EnigmaticLegacy.PROXY.getClientUsername())) {
            return Optional.of(server);
        }
        return Optional.empty();
    }

    public static void setCurrentWorldCursed(boolean cursed) {
        getSingleplayerServer().ifPresent(server -> {
            File saveFolder = server.getWorldPath(LevelResource.ROOT).toFile();
            EnigmaticTransience transience = EnigmaticTransience.read(saveFolder);
            transience.setCursed(cursed);
            transience.write(saveFolder);
        });
    }

    public static void setCurrentWorldFractured(boolean fractured) {
        getSingleplayerServer().ifPresent(server -> {
            File saveFolder = server.getWorldPath(LevelResource.ROOT).toFile();
            EnigmaticTransience transience = EnigmaticTransience.read(saveFolder);
            transience.setPermanentlyDead(fractured);
            transience.write(saveFolder);
        });
    }

    public static boolean isWorldCursed(File world) {
        return EnigmaticTransience.read(world).isCursed();
    }

    public static boolean isWorldFractured(File world) {
        return EnigmaticTransience.read(world).isPermanentlyDead();
    }

    public static boolean isMagic(DamageSource source) {
        return source.is(DamageTypes.MAGIC) || source.is(DamageTypes.WITHER) || source.is(DamageTypes.WITHER_SKULL)
                || source.is(DamageTypes.DRAGON_BREATH) || source.is(DamageTypes.INDIRECT_MAGIC)
                || source.is(DamageTypes.THORNS);
    }

    public static boolean isExplosion(DamageSource source) {
        return source.is(DamageTypeTags.IS_EXPLOSION);
    }

    public static boolean isBypassingArmor(DamageSource source) {
        return source.is(DamageTypeTags.BYPASSES_ARMOR);
    }

    public static boolean isBypassingMagic(DamageSource source) {
        return source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS);
    }

    public static boolean isAbsolute(DamageSource source) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    /**
     * 统计生物当前佩戴饰品提供的额外时运等级，用于第 6 阶段方块掉落与 ForbiddenAxe/战利品逻辑。
     */
    public static int getCurioFortuneLevel(@Nullable LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        int level = 0;
        if (hasCurio(entity, com.aizistral.enigmaticlegacy.registries.EnigmaticItems.AVARICE_SCROLL)) {
            level += com.aizistral.enigmaticlegacy.registries.EnigmaticItems.AVARICE_SCROLL.getFortuneBonus();
        }
        if (hasCurio(entity, com.aizistral.enigmaticlegacy.registries.EnigmaticItems.MINING_CHARM)) {
            level += 1;
        }
        if (hasCurio(entity, com.aizistral.enigmaticlegacy.registries.EnigmaticItems.THE_CUBE)) {
            level += 1;
        }
        if (hasCurio(entity, com.aizistral.enigmaticlegacy.registries.EnigmaticItems.CURSED_RING)) {
            level += com.aizistral.enigmaticlegacy.items.CursedRing.fortuneBonus.getValue();
        }
        return level;
    }

    /**
     * 统计生物当前佩戴饰品提供的额外抢夺等级，用于斩首斧概率展示与第 6 阶段掉落逻辑。
     */
    public static int getCurioLootingLevel(@Nullable LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        int level = 0;
        if (hasCurio(entity, com.aizistral.enigmaticlegacy.registries.EnigmaticItems.MONSTER_CHARM)
                && com.aizistral.enigmaticlegacy.items.MonsterCharm.bonusLootingEnabled.getValue()) {
            level += com.aizistral.enigmaticlegacy.registries.EnigmaticItems.MONSTER_CHARM.getLootingBonus();
        }
        if (hasCurio(entity, com.aizistral.enigmaticlegacy.registries.EnigmaticItems.CURSED_RING)) {
            level += com.aizistral.enigmaticlegacy.items.CursedRing.lootingBonus.getValue();
        }
        return level;
    }
}
