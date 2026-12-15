package com.aizistral.enigmaticlegacy.entities;

import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.AOEMiningHelper;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.objects.WitherExplosion;
import com.aizistral.enigmaticlegacy.packets.clients.PacketWitherParticles;
import com.aizistral.enigmaticlegacy.registries.EnigmaticEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 终极凋灵之首投射物实体（自动追踪、自定义破坏爆炸与无敌帧清除）。
 */
public class UltimateWitherSkullEntity extends AbstractHurtingProjectile {
    private static final EntityDataAccessor<Boolean> INVULNERABLE = SynchedEntityData.defineId(
            UltimateWitherSkullEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BOUND_TARGET = SynchedEntityData.defineId(
            UltimateWitherSkullEntity.class, EntityDataSerializers.INT);

    private double xPower;
    private double yPower;
    private double zPower;

    int targetID;
    LivingEntity target;

    public UltimateWitherSkullEntity(EntityType<? extends UltimateWitherSkullEntity> type, Level level) {
        super(type, level);
        this.accelerationPower = 0.0D;
        this.targetID = -1;
        this.target = null;
    }

    public UltimateWitherSkullEntity(Level worldIn, LivingEntity shooter) {
        super(EnigmaticEntities.ULTIMATE_WITHER_SKULL, shooter, Vec3.ZERO, worldIn);
        this.accelerationPower = 0.0D;
        this.xPower = 0;
        this.yPower = 0;
        this.zPower = 0;

        this.targetID = -1;
        this.target = null;

        this.setDeltaMovement(Vec3.ZERO);
    }

    public UltimateWitherSkullEntity(Level worldIn, LivingEntity shooter, LivingEntity target) {
        this(worldIn, shooter);
        this.target = target;
        this.targetID = target.getId();
        this.entityData.set(UltimateWitherSkullEntity.BOUND_TARGET, this.targetID);
    }

    public void initMotion(LivingEntity player, double accelX, double accelY, double accelZ, float modifier) {
        this.setPos(this.getX(), this.getY(), this.getZ());
        accelX = accelX + this.random.nextGaussian() * 0.4D;
        accelY = accelY + this.random.nextGaussian() * 0.4D;
        accelZ = accelZ + this.random.nextGaussian() * 0.4D;
        double d0 = Math.sqrt(accelX * accelX + accelY * accelY + accelZ * accelZ);
        if (d0 != 0.0D) {
            this.xPower = accelX / d0 * 0.1D;
            this.yPower = accelY / d0 * 0.1D;
            this.zPower = accelZ / d0 * 0.1D;
        }

        this.xPower *= modifier;
        this.yPower *= modifier;
        this.zPower *= modifier;
    }

    @Override
    protected float getInertia() {
        return super.getInertia();
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public float getBlockExplosionResistance(Explosion explosionIn, BlockGetter worldIn, BlockPos pos, BlockState blockStateIn, FluidState fluidState, float explosionPower) {
        return this.isSkullInvulnerable() && !blockStateIn.is(BlockTags.WITHER_IMMUNE) ? Math.min(0.8F, explosionPower) : explosionPower;
    }

    @Override
    public void tick() {
        // 复刻 1.20.1 的向量加速度推进逻辑（1.21.1 基类已将 x/y/zPower 移至 accelerationPower）
        super.tick();
        if (this.xPower != 0.0D || this.yPower != 0.0D || this.zPower != 0.0D) {
            float inertia = this.getInertia();
            this.setDeltaMovement(this.getDeltaMovement().add(
                    this.xPower * inertia,
                    this.yPower * inertia,
                    this.zPower * inertia));
        }

        if (this.tickCount > 10 && this.tickCount < 400) {
            if (this.target == null) {
                int targetId = this.entityData.get(UltimateWitherSkullEntity.BOUND_TARGET);
                if (targetId != -1) {
                    try {
                        Entity resolved = this.level().getEntity(targetId);
                        if (resolved instanceof LivingEntity living) {
                            this.target = living;
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }

            if (this.target != null && this.target.isAlive()) {
                final Vector3 thisVec = Vector3.fromEntityCenter(this);
                final Vector3 targetVec = Vector3.fromEntityCenter(this.target);
                final Vector3 diffVec = targetVec.subtract(thisVec);
                final Vector3 motionVec = diffVec.normalize().multiply(0.6);

                double distance = this.distanceTo(this.target);
                Vector3 formerMotion = new Vector3(this.getDeltaMovement()).multiply(0.6);

                if (distance < 6D && distance != 0) {
                    this.setDeltaMovement(new Vec3(
                            formerMotion.x + (motionVec.x * 2D / distance),
                            formerMotion.y + (motionVec.y * 2D / distance),
                            formerMotion.z + (motionVec.z * 2D / distance)
                    ).normalize().multiply(1.4D, 1.4D, 1.4D));
                }

                this.xPower = motionVec.x / 3.0D;
                this.yPower = motionVec.y / 3.0D;
                this.zPower = motionVec.z / 3.0D;
            }
        }

        if (this.level().isClientSide || !(this.getOwner() instanceof Player ownerPlayer)) {
            return;
        }

        if (this.tickCount < 10) {
            Vector3 res = AOEMiningHelper.calcRayTrace(this.level(), ownerPlayer, ClipContext.Fluid.NONE, 128);
            this.initMotion(ownerPlayer, res.x - this.getX(), res.y - this.getY(), res.z - this.getZ(), 0.1F);
            return;
        } else if (this.tickCount == 10) {
            Vector3 res = AOEMiningHelper.calcRayTrace(this.level(), ownerPlayer, ClipContext.Fluid.NONE, 128);
            this.initMotion(ownerPlayer, res.x - this.getX(), res.y - this.getY(), res.z - this.getZ(), 1.5F);
        } else if (this.tickCount >= 400) {
            this.onHit(BlockHitResult.miss(this.position(), Direction.DOWN, this.blockPosition()));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            this.clearInvincibility();

            if (result.getType() == HitResult.Type.ENTITY) {
                Entity entity = ((EntityHitResult) result).getEntity();

                if (entity == this.getOwner()) {
                    return;
                }

                DamageSource source = this.getOwner() != null
                        ? entity.damageSources().indirectMagic(this, this.getOwner())
                        : entity.damageSources().magic();

                if (this.getOwner() != null) {
                    if (entity.hurt(source, this.isSkullInvulnerable() ? 24.0F : 8.0F)) {
                        if (entity.isAlive()) {
                            EnchantmentHelper.doPostAttackEffects(serverLevel, entity, source);
                        }
                    }
                } else {
                    entity.hurt(source, this.isSkullInvulnerable() ? 16.0F : 5.0F);
                }

                if (entity instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * 30, 1));
                }
            }

            float explosionRadius = this.isSkullInvulnerable() ? 1.5F : 1.0F;
            WitherExplosion explosion = new WitherExplosion(this.level(), this, this.getX(), this.getY(), this.getZ(),
                    explosionRadius, false, Explosion.BlockInteraction.DESTROY);

            explosion.explode();
            explosion.finalizeExplosion(true);

            for (ServerPlayer serverPlayer : serverLevel.players()) {
                if (serverPlayer.distanceToSqr(explosion.center().x, explosion.center().y, explosion.center().z) < 4096.0D) {
                    serverPlayer.connection.send(new ClientboundExplodePacket(
                            explosion.center().x,
                            explosion.center().y,
                            explosion.center().z,
                            explosionRadius,
                            explosion.getToBlow(),
                            explosion.getHitPlayers().get(serverPlayer),
                            explosion.getBlockInteraction(),
                            ParticleTypes.EXPLOSION,
                            ParticleTypes.EXPLOSION_EMITTER,
                            SoundEvents.GENERIC_EXPLODE
                    ));
                }
            }

            EnigmaticNetwork.sendToNear(serverLevel, this.getX(), this.getY(), this.getZ(), 64.0D,
                    new PacketWitherParticles(this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ(),
                            this.isSkullInvulnerable() ? 20 : 16, false));

            this.discard();
        }
    }

    public void clearInvincibility() {
        List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class,
                SuperpositionHandler.getBoundingBoxAroundEntity(this, 3D));
        for (LivingEntity entity : entities) {
            entity.invulnerableTime = 0;
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(UltimateWitherSkullEntity.INVULNERABLE, false);
        builder.define(UltimateWitherSkullEntity.BOUND_TARGET, -1);
    }

    public boolean isSkullInvulnerable() {
        return this.entityData.get(UltimateWitherSkullEntity.INVULNERABLE);
    }

    public void setSkullInvulnerable(boolean invulnerable) {
        this.entityData.set(UltimateWitherSkullEntity.INVULNERABLE, invulnerable);
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }
}
