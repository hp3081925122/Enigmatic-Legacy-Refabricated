package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ISpellstone;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * 魔石饰品通用基类，管理伤害免疫表、抗性表与全局多魔石互斥配置。
 */
public abstract class ItemSpellstoneCurio extends ItemBaseCurio implements ISpellstone {
    public static Omniconfig.BooleanParameter multiequip;
    public static Predicate<Player> reducedCooldowns = SuperpositionHandler::hasArchitectsFavor;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("Spellstones");

        multiequip = builder.comment("Whether or not it should be allowed to equip multiple spellstones if they are different items,"
                + " granted player somehow gets more than one spellstone slot.").getBoolean("Multiequip", false);

        builder.popPrefix();
    }

    public List<ResourceKey<DamageType>> immunityList = new ArrayList<>();
    public HashMap<ResourceKey<DamageType>, Supplier<Float>> resistanceList = new HashMap<>();

    public ItemSpellstoneCurio() {
        this(ItemSpellstoneCurio.getDefaultProperties());
    }

    public ItemSpellstoneCurio(Properties props) {
        super(props);
    }

    public boolean isResistantTo(DamageSource source) {
        for (ResourceKey<DamageType> key : this.resistanceList.keySet()) {
            if (source.is(key)) {
                return true;
            }
        }
        return false;
    }

    public boolean isImmuneTo(DamageSource source) {
        for (ResourceKey<DamageType> key : this.immunityList) {
            if (source.is(key)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public Supplier<Float> getResistanceModifier(DamageSource source) {
        for (Map.Entry<ResourceKey<DamageType>, Supplier<Float>> entry : this.resistanceList.entrySet()) {
            if (source.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    public boolean isResistantTo(ResourceKey<DamageType> damageType) {
        return this.resistanceList.containsKey(damageType);
    }

    public boolean isImmuneTo(ResourceKey<DamageType> damageType) {
        return this.immunityList.contains(damageType);
    }

    public Supplier<Float> getResistanceModifier(ResourceKey<DamageType> damageType) {
        return this.resistanceList.get(damageType);
    }

    public static Properties getDefaultProperties() {
        return ItemBaseCurio.getDefaultProperties();
    }

    @Override
    public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (multiequip.getValue()) {
            return super.canEquip(stack, slot, entity);
        } else {
            return super.canEquip(stack, slot, entity) && SuperpositionHandler.getSpellstone(entity) == null;
        }
    }

    public int getCooldown(@Nullable Player player) {
        throw new UnsupportedOperationException("This spellstone does not implement getCooldown method.");
    }
}
