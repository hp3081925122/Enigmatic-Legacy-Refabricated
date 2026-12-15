package com.aizistral.enigmaticlegacy.entities;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.handlers.SoulArchive;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.SoulCrystal;
import com.aizistral.enigmaticlegacy.items.StorageCrystal;
import com.aizistral.enigmaticlegacy.packets.clients.PacketHandleItemPickup;
import com.aizistral.enigmaticlegacy.packets.clients.PacketRecallParticles;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEntities;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * 永恒物品实体：无重力悬浮、免疫常规伤害并拒绝被非拥有者拾取的魂晶/存储水晶载体。
 */
public class PermanentItemEntity extends Entity {
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(
            PermanentItemEntity.class, EntityDataSerializers.ITEM_STACK);
    private int age;
    private int pickupDelay;
    private int health = 5;
    private UUID thrower;
    private UUID owner;
    private Vec3 position;

    public float hoverStart = (float) (Math.random() * Math.PI * 2.0D);

    public PermanentItemEntity(EntityType<PermanentItemEntity> type, Level world) {
        super(type, world);
    }

    public PermanentItemEntity(Level world, double x, double y, double z) {
        this(EnigmaticEntities.PERMANENT_ITEM_ENTITY, world);
        y = y <= world.getMinY() ? world.getMinY() + 8 : y;

        this.setPos(x, y, z);
        this.setYRot(this.random.nextFloat() * 360.0F);
        this.setInvulnerable(true);

        this.setNoGravity(true);
        this.position = new Vec3(x, y, z);
    }

    public PermanentItemEntity(Level worldIn, double x, double y, double z, ItemStack stack) {
        this(worldIn, x, y, z);
        this.setItem(stack);
    }

    @Environment(EnvType.CLIENT)
    private PermanentItemEntity(PermanentItemEntity other) {
        super(other.getType(), other.level());
        this.setItem(other.getItem().copy());
        this.copyPosition(other);
        this.age = other.age;
        this.hoverStart = other.hoverStart;
    }

    @Environment(EnvType.CLIENT)
    public PermanentItemEntity copy() {
        return new PermanentItemEntity(this);
    }

    @Override
    public boolean dampensVibrations() {
        return this.getItem().is(ItemTags.DAMPENS_VIBRATIONS);
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PermanentItemEntity.ITEM, ItemStack.EMPTY);
    }

    @Override
    public void tick() {
        if (this.getItem().isEmpty()) {
            this.discard();
        } else {
            if (!this.level().isClientSide() && this.position != null) {
                if (!this.position().equals(this.position)) {
                    this.teleportTo(this.position.x, this.position.y, this.position.z);
                }
            }

            super.tick();

            if (this.pickupDelay > 0 && this.pickupDelay != 32767) {
                --this.pickupDelay;
            }

            this.xo = this.getX();
            this.yo = this.getY();
            this.zo = this.getZ();
            Vec3 vec3d = this.getDeltaMovement();

            if (!this.isNoGravity()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
            }

            if (this.level().isClientSide()) {
                this.noPhysics = false;
                this.level().addParticle(ParticleTypes.PORTAL,
                        this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ(),
                        (Math.random() - 0.5) * 2.0, (Math.random() - 0.5) * 2.0, (Math.random() - 0.5) * 2.0);
            }

            ++this.age;

            if (!this.level().isClientSide()) {
                double d0 = this.getDeltaMovement().subtract(vec3d).lengthSqr();
                if (d0 > 0.01D) {
                    this.needsSync = true;
                }
            }

            ItemStack item = this.getItem();
            if (item.isEmpty()) {
                this.discard();
            }

            this.setPortalCooldown();
        }
    }

    @Override
    public int getDimensionChangingDelay() {
        return Short.MAX_VALUE;
    }

    @Override
    public Entity teleport(TeleportTransition transition) {
        return null;
    }

    @Override
    public boolean canTeleport(Level from, Level to) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!this.isAlive()) {
            return false;
        }

        if (SuperpositionHandler.isAbsolute(source)) {
            EnigmaticLegacy.LOGGER.warn("[WARN] Attacked permanent item entity with absolute DamageSource: " + source);
            this.kill(serverLevel);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason == RemovalReason.DISCARDED || reason == RemovalReason.KILLED) {
            EnigmaticLegacy.LOGGER.warn("[WARN] Removing Permanent Item Entity: " + this);

            if (!this.level().isClientSide() && SoulArchive.getInstance() != null) {
                SoulArchive.getInstance().removeItem(this);
            }
        }

        super.remove(reason);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putShort("Health", (short) this.health);
        output.putShort("Age", (short) this.age);
        output.putShort("PickupDelay", (short) this.pickupDelay);
        if (this.getThrowerId() != null) {
            output.store("Thrower", UUIDUtil.CODEC, this.getThrowerId());
        }

        if (this.getOwnerId() != null) {
            output.store("Owner", UUIDUtil.CODEC, this.getOwnerId());
        }

        if (!this.getItem().isEmpty()) {
            output.store("Item", ItemStack.CODEC, this.getItem());
        }

        if (this.position != null) {
            output.putDouble("BoundX", this.position.x);
            output.putDouble("BoundY", this.position.y);
            output.putDouble("BoundZ", this.position.z);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.health = input.getShortOr("Health", (short) 5);
        this.age = input.getShortOr("Age", (short) 0);
        this.pickupDelay = input.getShortOr("PickupDelay", (short) 0);

        this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.thrower = input.read("Thrower", UUIDUtil.CODEC).orElse(null);

        if (input.getDoubleOr("BoundX", Double.NaN) == input.getDoubleOr("BoundX", Double.NaN)) {
            double x = input.getDoubleOr("BoundX", this.getX());
            double y = input.getDoubleOr("BoundY", this.getY());
            double z = input.getDoubleOr("BoundZ", this.getZ());
            this.position = new Vec3(x, y, z);
        }

        ItemStack loaded = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.setItem(loaded);
        if (this.getItem().isEmpty()) {
            this.discard();
        }
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.pickupDelay > 0) {
                return;
            }

            ItemStack itemstack = this.getItem();
            Item item = itemstack.getItem();
            int count = itemstack.getCount();

            ItemStack copy = itemstack.copy();
            boolean isPlayerOwner = player.getUUID().equals(this.getOwnerId());
            boolean allowPickUp = false;

            if (item instanceof StorageCrystal && (isPlayerOwner || !EnigmaticItems.ENIGMATIC_AMULET.isVesselOwnerOnly())) {
                allowPickUp = true;
            } else if (item instanceof SoulCrystal && isPlayerOwner) {
                allowPickUp = true;
            }

            if (allowPickUp) {
                if (item instanceof StorageCrystal) {
                    CompoundTag crystalNBT = ItemNBTHelper.getNBT(itemstack);
                    ItemStack embeddedSoul = crystalNBT.contains("embeddedSoul")
                            ? ItemStack.OPTIONAL_CODEC.parse(
                                    player.level().registryAccess().createSerializationContext(NbtOps.INSTANCE),
                                    crystalNBT.getCompoundOrEmpty("embeddedSoul"))
                                    .result().orElse(ItemStack.EMPTY)
                            : null;
                    if (embeddedSoul != null && embeddedSoul.isEmpty()) {
                        embeddedSoul = null;
                    }

                    if (!isPlayerOwner && embeddedSoul != null) {
                        return;
                    }

                    EnigmaticItems.STORAGE_CRYSTAL.retrieveDropsFromCrystal(itemstack, player, embeddedSoul);
                    if (SoulArchive.getInstance() != null) {
                        SoulArchive.getInstance().removeItem(this);
                    }
                } else if (item instanceof SoulCrystal) {
                    if (!EnigmaticItems.SOUL_CRYSTAL.retrieveSoulFromCrystal(player, itemstack)) {
                        return;
                    } else if (SoulArchive.getInstance() != null) {
                        SoulArchive.getInstance().removeItem(this);
                    }
                }

                EnigmaticNetwork.sendToNear(serverLevel, this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ(), 64.0D,
                        new PacketRecallParticles(this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ(), 48, false));

                player.take(this, count);
                EnigmaticNetwork.sendToNear(serverLevel, this.getX(), this.getY(), this.getZ(), 64.0D,
                        new PacketHandleItemPickup(player.getId(), this.getId()));

                EnigmaticLegacy.LOGGER.info("Player " + player.getScoreboardName() + " picking up: " + this);
                this.discard();
                itemstack.setCount(0);
            } else if (this.pickupDelay == 0 && (this.owner == null || this.owner.equals(player.getUUID()))
                    && (count <= 0 || player.getInventory().add(itemstack))) {
                copy.setCount(copy.getCount() - this.getItem().getCount());
                if (itemstack.isEmpty()) {
                    player.take(this, count);

                    EnigmaticNetwork.sendToNear(serverLevel, this.getX(), this.getY(), this.getZ(), 64.0D,
                            new PacketHandleItemPickup(player.getId(), this.getId()));

                    EnigmaticLegacy.LOGGER.info("Player " + player.getScoreboardName() + " picking up: " + this);
                    this.discard();
                    itemstack.setCount(count);
                }

                player.awardStat(Stats.ITEM_PICKED_UP.get(item), count);
            }
        }
    }

    public boolean containsSoul() {
        if (this.getItem().is(EnigmaticItems.SOUL_CRYSTAL)) {
            return true;
        } else if (this.getItem().is(EnigmaticItems.STORAGE_CRYSTAL)) {
            return ItemNBTHelper.getNBT(this.getItem()).contains("embeddedSoul");
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public float getItemHover(float partialTicks) {
        return (this.getAge() + partialTicks) / 20.0F + this.hoverStart;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d0 = this.getBoundingBox().getSize() * 4.0D;
        if (Double.isNaN(d0)) {
            d0 = 4.0D;
        }
        d0 = d0 * 64.0D;
        return distance < d0 * d0;
    }

    @Override
    public Component getName() {
        Component custom = this.getCustomName();
        return custom != null ? custom : this.getItem().getItemName();
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return true;
    }

    public ItemStack getItem() {
        return this.getEntityData().get(PermanentItemEntity.ITEM);
    }

    public void setItem(ItemStack stack) {
        this.getEntityData().set(PermanentItemEntity.ITEM, stack);
    }

    @Nullable
    public UUID getOwnerId() {
        return this.owner;
    }

    public void setOwnerId(@Nullable UUID ownerId) {
        this.owner = ownerId;
    }

    @Nullable
    public UUID getThrowerId() {
        return this.thrower;
    }

    public void setThrowerId(@Nullable UUID throwerId) {
        this.thrower = throwerId;
    }

    @Environment(EnvType.CLIENT)
    public int getAge() {
        return this.age;
    }

    public void setDefaultPickupDelay() {
        this.pickupDelay = 10;
    }

    public void setNoPickupDelay() {
        this.pickupDelay = 0;
    }

    public void setInfinitePickupDelay() {
        this.pickupDelay = 32767;
    }

    public void setPickupDelay(int ticks) {
        this.pickupDelay = ticks;
    }

    public boolean cannotPickup() {
        return this.pickupDelay > 0;
    }

    public void makeFakeItem() {
        this.setInfinitePickupDelay();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }
}
