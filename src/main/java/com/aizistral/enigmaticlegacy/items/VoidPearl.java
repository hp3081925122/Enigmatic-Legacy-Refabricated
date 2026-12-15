package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ISpellstone;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import com.aizistral.enigmaticlegacy.registries.EnigmaticDamageTypes;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 虚空珍珠：免疫所有常规药水、吞噬黑暗中的邻近生物、附带凋零反制与概率抵御致命伤害。
 */
public class VoidPearl extends ItemSpellstoneCurio implements ISpellstone {
    public static Omniconfig.IntParameter spellstoneCooldown;
    public static Omniconfig.DoubleParameter baseDarknessDamage;
    public static Omniconfig.DoubleParameter regenerationDemodifier;
    public static Omniconfig.DoubleParameter shadowRange;
    public static Omniconfig.PerhapsParameter undeadProbability;
    public static Omniconfig.IntParameter witheringTime;
    public static Omniconfig.IntParameter witheringLevel;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("VoidPearl");

        spellstoneCooldown = builder
                .comment("Active ability cooldown for Pearl of the Void. Measured in ticks. 20 ticks equal to 1 second.")
                .getInt("Cooldown", 0);

        baseDarknessDamage = builder
                .comment("Base damage dealt by Darkness every half a second, when it devours a creature in proximity of bearer of the pearl.")
                .max(1000)
                .getDouble("BaseDarknessDamage", 4.0);

        regenerationDemodifier = builder
                .comment("Modifier for slowing down player's regeneration when bearing the pearl. This includes natural regeneration, as well as artificial healing effects that work over time. The greater it is, the slower player will regenerate.")
                .max(1000)
                .getDouble("RegenerationModifier", 1.0);

        shadowRange = builder
                .comment("Range in which Pearl of the Void will force darkness to devour living creatures.")
                .max(128)
                .getDouble("ShadowRange", 16.0);

        undeadProbability = builder
                .comment("Chance for Pearl of the Void to prevent it's bearer death from receiving lethal amout of damage. Defined as percentage.")
                .max(100)
                .getPerhaps("UndeadChance", 35);

        witheringTime = builder
                .comment("Amout of ticks for which bearer of the pearl will apply Withering effect to entities they attack. 20 ticks equals to 1 second.")
                .getInt("WitheringTime", 100);

        witheringLevel = builder
                .comment("Level of Withering that bearer of the pearl will apply to entitities they attack.")
                .max(3)
                .getInt("WitheringLevel", 2);

        builder.popPrefix();
    }

    public List<ResourceKey<DamageType>> healList = new ArrayList<>();

    public VoidPearl() {
        super(ItemSpellstoneCurio.getDefaultProperties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());

        this.immunityList.add(DamageTypes.DROWN);
        this.immunityList.add(DamageTypes.IN_WALL);

        this.healList.add(DamageTypes.WITHER);
        this.healList.add(DamageTypes.MAGIC);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearlCooldown", ChatFormatting.GOLD, ((spellstoneCooldown.getValue())) / 20.0F);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl6");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl7");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl8");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl10");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl11");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl12");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl13", ChatFormatting.GOLD, undeadProbability.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.voidPearl14");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        try {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.currentKeybind", ChatFormatting.LIGHT_PURPLE,
                    KeyMapping.createNameSupplier("key.spellstoneAbility").get().getString().toUpperCase());
        } catch (NullPointerException ex) {
            // 忽略未初始化按键绑定时的空指针
        }
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity.getAirSupply() < 300) {
            entity.setAirSupply(300);
        }

        if (entity.isOnFire()) {
            entity.clearFire();
        }

        for (MobEffectInstance effect : new ArrayList<>(entity.getActiveEffects())) {
            if (effect.getEffect().equals(MobEffects.NIGHT_VISION)) {
                if (effect.getDuration() >= EnigmaticItems.MINING_CHARM.nightVisionDuration - 10
                        && effect.getDuration() <= EnigmaticItems.MINING_CHARM.nightVisionDuration) {
                    continue;
                }
            } else {
                Identifier key = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
                if (Identifier.fromNamespaceAndPath("mana-and-artifice", "chrono-exhaustion").equals(key)) {
                    continue;
                }
            }

            entity.removeEffect(effect.getEffect());
        }

        if (entity.tickCount % 10 == 0 && !entity.level().isClientSide()) {
            List<LivingEntity> entities = entity.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(entity.getX() - shadowRange.getValue(), entity.getY() - shadowRange.getValue(), entity.getZ() - shadowRange.getValue(),
                            entity.getX() + shadowRange.getValue(), entity.getY() + shadowRange.getValue(), entity.getZ() + shadowRange.getValue()));
            boolean hasAnimalGuide = entity instanceof Player player && SuperpositionHandler.hasItem(player, EnigmaticItems.ANIMAL_GUIDEBOOK);

            entities.remove(entity);

            for (LivingEntity victim : entities) {
                if (victim.level().getMaxLocalRawBrightness(victim.blockPosition(), 0) < 3 || (victim instanceof Phantom && !victim.isOnFire())) {
                    if (hasAnimalGuide && EnigmaticItems.ANIMAL_GUIDEBOOK.isProtectedAnimal(victim)) {
                        continue;
                    }

                    if (SuperpositionHandler.hasCurio(victim, EnigmaticItems.VOID_PEARL)) {
                        victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1, false, true));
                        continue;
                    }

                    // 避免误伤同队实体，玩家佩戴时额外遵循 PVP 规则
                    if (entity.isAlliedTo(victim)) {
                        continue;
                    }

                    if ((!(entity instanceof Player player) || !(victim instanceof Player pVictim) || player.canHarmPlayer(pVictim))
                            && entity.level() instanceof ServerLevel serverLevel) {
                        boolean attack = victim.hurtServer(serverLevel, victim.damageSources().source(EnigmaticDamageTypes.DARKNESS, entity),
                                (float) baseDarknessDamage.getValue());

                        if (attack) {
                            entity.level().playSound(null, victim.blockPosition(), SoundEvents.PHANTOM_BITE, SoundSource.PLAYERS,
                                    1.0F, (float) (0.3F + (Math.random() * 0.4D)));

                            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1, false, true));
                            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2, false, true));
                            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0, false, true));
                            victim.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160, 2, false, true));
                            victim.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 100, 3, false, true));
                        }
                    }
                }
            }
        }
    }
}
