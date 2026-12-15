package com.aizistral.etherium.core;

import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.etherium.items.EtheriumArmor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import javax.annotation.Nullable;

/**
 * 以太护甲护盾核心事件处理器（第 6 阶段接入伤害减免、近战击退弹反、投射物偏折与末地城独立战利品）。
 */
public class EtheriumEventHandler {
    private final IEtheriumConfig config;
    private final Item etheriumOre;

    public EtheriumEventHandler(IEtheriumConfig config, Item etheriumOre) {
        this.config = config;
        this.etheriumOre = etheriumOre;
    }

    /**
     * 处理以太护盾激活时的近战反震击退与全额百分比减伤。
     */
    public float onEntityHurt(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof Player player && amount > 0) {
            if (EtheriumArmor.hasShield(player)) {
                if (source.getDirectEntity() instanceof LivingEntity && source.getEntity() instanceof LivingEntity attacker) {
                    Vector3 vec = Vector3.fromEntityCenter(player).subtract(Vector3.fromEntityCenter(attacker)).normalize();
                    attacker.knockback(0.75F, vec.x, vec.z);
                    player.level().playSound(null, player.blockPosition(), this.config.getShieldTriggerSound(),
                            SoundSource.PLAYERS, 1.0F, 0.9F + (float) (Math.random() * 0.1D));
                    player.level().playSound(null, player.blockPosition(), this.config.getShieldTriggerSound(),
                            SoundSource.PLAYERS, 1.0F, 0.9F + (float) (Math.random() * 0.1D));
                }

                return amount * this.config.getShieldReduction().asModifierInverted();
            }
        }
        return amount;
    }

    /**
     * 处理以太护盾激活时对投射物的完全免疫与音效反馈。
     */
    public boolean onEntityAttacked(LivingEntity entity, DamageSource source) {
        if (entity.level().isClientSide()) {
            return false;
        }

        if (entity instanceof Player player) {
            if (source.getDirectEntity() instanceof AbstractHurtingProjectile || source.getDirectEntity() instanceof AbstractArrow) {
                if (EtheriumArmor.hasShield(player)) {
                    player.level().playSound(null, player.blockPosition(), this.config.getShieldTriggerSound(),
                            SoundSource.PLAYERS, 1.0F, 0.9F + (float) (Math.random() * 0.1D));
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 若启用独立以太模式，则向末地城宝箱战利品表注入以太矿脉战利品池。
     */
    public void onLootTablesLoaded(ResourceKey<LootTable> id, LootTable.Builder tableBuilder) {
        if (!this.config.isStandalone()) {
            return;
        }

        if (BuiltInLootTables.END_CITY_TREASURE.equals(id)) {
            LootPool epic = constructLootPool("etherium", -11F, 2F,
                    LootItem.lootTableItem(this.etheriumOre)
                            .setWeight(60)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2F)))
            );
            tableBuilder.pool(epic);
        }
    }

    private static LootPool constructLootPool(String poolName, float minRolls, float maxRolls,
                                              @Nullable LootPoolEntryContainer.Builder<?>... entries) {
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
}
