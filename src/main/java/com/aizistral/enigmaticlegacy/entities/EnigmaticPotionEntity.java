package com.aizistral.enigmaticlegacy.entities;

import com.aizistral.enigmaticlegacy.helpers.PotionHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEntities;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 模组自定义投掷型药水实体（兼容终极与通用喷溅/滞留药水）。
 */
public class EnigmaticPotionEntity extends ThrowableItemProjectile implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(
            EnigmaticPotionEntity.class, EntityDataSerializers.ITEM_STACK);

    public EnigmaticPotionEntity(EntityType<EnigmaticPotionEntity> type, Level world) {
        super(type, world);
    }

    public EnigmaticPotionEntity(Level world, LivingEntity entity) {
        super(EnigmaticEntities.ENIGMATIC_POTION, entity, world, new ItemStack(Items.SPLASH_POTION));
    }

    public EnigmaticPotionEntity(Level world, double x, double y, double z) {
        super(EnigmaticEntities.ENIGMATIC_POTION, x, y, z, world, new ItemStack(Items.SPLASH_POTION));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EnigmaticPotionEntity.ITEM, ItemStack.EMPTY);
    }

    @Override
    public ItemStack getItem() {
        ItemStack itemstack = this.getEntityData().get(EnigmaticPotionEntity.ITEM);
        if (PotionHelper.isAdvancedPotion(itemstack)) {
            return itemstack;
        }
        return new ItemStack(Items.SPLASH_POTION);
    }

    @Override
    public void setItem(ItemStack stack) {
        this.getEntityData().set(EnigmaticPotionEntity.ITEM, stack.copy());
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05D;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            ItemStack itemstack = this.getItem();
            List<MobEffectInstance> list = PotionHelper.getEffects(itemstack);

            int eventId = 2002;
            if (list != null && !list.isEmpty()) {
                if (this.isLingering()) {
                    this.makeAreaOfEffectCloud(itemstack, list);
                } else {
                    this.triggerSplash(serverLevel, list, result.getType() == HitResult.Type.ENTITY ? ((EntityHitResult) result).getEntity() : null);
                }

                for (MobEffectInstance instance : list) {
                    if (instance.getEffect().value().isInstantenous()) {
                        eventId = 2007;
                    }
                }
            }

            this.level().levelEvent(eventId, BlockPos.containing(this.position()), PotionHelper.getColor(itemstack));
            this.discard();
        }
    }

    private void triggerSplash(ServerLevel serverLevel, List<MobEffectInstance> effects, @Nullable Entity directTarget) {
        AABB box = this.getBoundingBox().inflate(4.0D, 2.0D, 4.0D);
        List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, box);
        if (!list.isEmpty()) {
            for (LivingEntity livingentity : list) {
                if (livingentity.isAffectedByPotions()) {
                    double distSqr = this.distanceToSqr(livingentity);
                    if (distSqr < 16.0D) {
                        double scale = 1.0D - Math.sqrt(distSqr) / 4.0D;
                        if (livingentity == directTarget) {
                            scale = 1.0D;
                        }

                        for (MobEffectInstance effectInstance : effects) {
                            Holder<MobEffect> effect = effectInstance.getEffect();
                            if (effect.value().isInstantenous()) {
                                effect.value().applyInstantenousEffect(serverLevel, this, this.getOwner(), livingentity,
                                        effectInstance.getAmplifier(), scale);
                            } else {
                                int duration = (int) (scale * effectInstance.getDuration() + 0.5D);
                                if (duration > 20) {
                                    livingentity.addEffect(new MobEffectInstance(effect, duration,
                                            effectInstance.getAmplifier(), effectInstance.isAmbient(), effectInstance.isVisible()));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void makeAreaOfEffectCloud(ItemStack stack, List<MobEffectInstance> list) {
        AreaEffectCloud cloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
        if (this.getOwner() instanceof LivingEntity livingOwner) {
            cloud.setOwner(livingOwner);
        }
        cloud.setRadius(3.0F);
        cloud.setRadiusOnUse(-0.5F);
        cloud.setWaitTime(10);
        cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());

        java.util.List<MobEffectInstance> scaledEffects = new java.util.ArrayList<>();
        for (MobEffectInstance effectInstance : list) {
            scaledEffects.add(new MobEffectInstance(effectInstance.getEffect(),
                    effectInstance.getDuration() / 4, effectInstance.getAmplifier(),
                    effectInstance.isAmbient(), effectInstance.isVisible()));
        }

        cloud.setPotionContents(new net.minecraft.world.item.alchemy.PotionContents(
                java.util.Optional.empty(),
                java.util.Optional.of(PotionHelper.getColor(stack)),
                scaledEffects,
                java.util.Optional.empty()
        ));
        this.level().addFreshEntity(cloud);
    }

    private boolean isLingering() {
        return this.getItem().getItem() == EnigmaticItems.ULTIMATE_POTION_LINGERING
                || this.getItem().getItem() == EnigmaticItems.COMMON_POTION_LINGERING;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        ItemStack itemstack = input.read("Potion", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (itemstack.isEmpty()) {
            this.discard();
        } else {
            this.setItem(itemstack);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        ItemStack itemstack = this.getItem();
        if (!itemstack.isEmpty()) {
            output.store("Potion", ItemStack.CODEC, itemstack);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SPLASH_POTION;
    }
}
