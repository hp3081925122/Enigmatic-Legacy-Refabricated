package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ISpellstone;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ExperienceHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import com.aizistral.enigmaticlegacy.registries.EnigmaticAttributes;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.omniconfig.Configuration;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * 海洋意志（深海圣石）：提供窒息免疫、火焰抗性、水下自由呼吸与夜视、水下零重力及游泳加速（游泳倍率由第 6 阶段 LivingEntity Mixin 挂载）。
 */
public class OceanStone extends ItemSpellstoneCurio implements ISpellstone {
    public static Omniconfig.IntParameter spellstoneCooldown;
    public static Omniconfig.PerhapsParameter swimminSpeedBoost;
    public static Omniconfig.PerhapsParameter underwaterCreaturesResistance;
    public static Omniconfig.DoubleParameter xpCostModifier;
    public static Omniconfig.BooleanParameter preventOxygenBarRender;

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("OceanStone");
        if (builder.config.getSidedType() != Configuration.SidedConfigType.CLIENT) {
            spellstoneCooldown = builder
                    .comment("Active ability cooldown for Will of the Ocean. Measured in ticks. 20 ticks equal to 1 second.")
                    .getInt("Cooldown", 600);

            swimminSpeedBoost = builder
                    .comment("Swimming speed boost provided by Will of the Ocean. Defined as percentage.")
                    .max(1000)
                    .getPerhaps("SwimBoost", 200);

            underwaterCreaturesResistance = builder
                    .comment("Damage resistance against underwater creatures provided by Will of the Ocean. Defined as percentage.")
                    .max(100)
                    .getPerhaps("UnderwaterCreaturesResistance", 40);

            xpCostModifier = builder
                    .comment("Multiplier for experience consumption by active ability of Will of the Ocean.")
                    .max(1000)
                    .getDouble("XPCostModifier", 1.0);
        } else {
            builder.popPrefix();

            preventOxygenBarRender = builder
                    .comment("Whether or not oxygen bar should pe prevented from rendering if Will of the Ocean or Pearl of the Void is equipped.")
                    .getBoolean("SuppressUnneccessaryOxygenRender", true);
        }
        builder.popPrefix();
    }

    public final int xpCostBase = 150;
    public final int nightVisionDuration = 310;

    public OceanStone() {
        super(ItemSpellstoneCurio.getDefaultProperties().rarity(Rarity.RARE));

        this.immunityList.add(DamageTypes.DROWN);

        this.resistanceList.put(DamageTypes.IN_FIRE, () -> 2F);
        this.resistanceList.put(DamageTypes.ON_FIRE, () -> 2F);
        this.resistanceList.put(DamageTypes.LAVA, () -> 2F);
        this.resistanceList.put(DamageTypes.HOT_FLOOR, () -> 2F);
        this.resistanceList.put(DamageTypes.FIREBALL, () -> 2F);
    }

    @Override
    public int getCooldown(Player player) {
        if (player != null && reducedCooldowns.test(player)) {
            return 300;
        } else {
            return spellstoneCooldown.getValue();
        }
    }

    private static final UUID GRAVITY_BONUS_UUID = UUID.fromString("27a91124-2fd0-4b89-4f56-9b2a7ca4b592");

    private Multimap<Attribute, AttributeModifier> createAttributeMap(LivingEntity entity) {
        Multimap<Attribute, AttributeModifier> attributesDefault = HashMultimap.create();

        if (EnigmaticAttributes.ENTITY_GRAVITY != null) {
            attributesDefault.put(EnigmaticAttributes.ENTITY_GRAVITY, new AttributeModifier(
                    GRAVITY_BONUS_UUID,
                    "enigmaticlegacy:ocean_stone_gravity_bonus",
                    entity.isEyeInFluid(FluidTags.WATER) ? -1.0F : 0F,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
            ));
        }

        return attributesDefault;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStoneCooldown", ChatFormatting.GOLD,
                    ((this.getCooldown(EnigmaticRuntimeHooks.getClientPlayer.get()))) / 20.0F);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone4");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone5", ChatFormatting.GOLD, underwaterCreaturesResistance.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone6");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone7");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone8");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone10");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.oceanStone11");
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
    public void triggerActiveAbility(Level world, ServerPlayer player, ItemStack stack) {
        if (SuperpositionHandler.hasSpellstoneCooldown(player)) {
            return;
        }

        if (!player.level().dimension().location().toString().equals("minecraft:the_end")
                && !player.level().dimension().location().toString().equals("minecraft:the_nether")) {
            if (!world.getLevelData().isThundering()) {
                boolean paybackReceived = false;

                if (ExperienceHelper.getPlayerXP(player) >= this.xpCostBase * 2) {
                    ExperienceHelper.drainPlayerXP(player, (int) ((this.xpCostBase + (Math.random() * this.xpCostBase)) * xpCostModifier.getValue()));
                    paybackReceived = true;
                }

                if (paybackReceived) {
                    if (world instanceof ServerLevel serverworld) {
                        int thunderstormTime = (int) (10000 + (Math.random() * 20000));
                        serverworld.setWeatherParameters(0, thunderstormTime, true, true);
                    }

                    world.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.NEUTRAL, 2.0F, (float) (0.7F + (Math.random() * 0.3D)));
                    SuperpositionHandler.setSpellstoneCooldown(player, this.getCooldown(player));
                }
            }
        }
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (!entity.level().isClientSide) {
            EnigmaticItems.MINING_CHARM.removeNightVisionEffect(entity, this.nightVisionDuration);
            entity.getAttributes().removeAttributeModifiers(this.createAttributeMap(entity));
        }
    }

    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (!entity.level().isClientSide) {
            if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.OCEAN_STONE)) {
                if (entity.isEyeInFluid(FluidTags.WATER)) {
                    EnigmaticEventHandler.isApplyingNightVision = true;
                    entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, this.nightVisionDuration, 0, true, false));
                    EnigmaticEventHandler.isApplyingNightVision = false;
                    entity.setAirSupply(300);
                } else {
                    EnigmaticItems.MINING_CHARM.removeNightVisionEffect(entity, this.nightVisionDuration);
                }

                entity.getAttributes().addTransientAttributeModifiers(this.createAttributeMap(entity));
            }
        }
    }
}
