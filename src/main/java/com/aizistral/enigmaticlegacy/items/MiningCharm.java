package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.enigmaticlegacy.registries.EnigmaticAttributes;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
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
 * 寻宝者徽章（采矿护符）：提升挖掘速度、方块交互距离与 +1 额外时运（第 6 阶段接入时运 Mixin），并在深层洞穴提供夜视能力。
 */
public class MiningCharm extends ItemBaseCurio {
    public static Omniconfig.PerhapsParameter breakSpeedBonus;
    public static Omniconfig.DoubleParameter reachDistanceBonus;
    public static Omniconfig.BooleanParameter enableNightVision;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("MiningCharm");

        breakSpeedBonus = builder
                .comment("Mining speed boost granted by Charm of Treasure Hunter. Defined as percentage.")
                .max(1000)
                .getPerhaps("BreakSpeed", 30);

        reachDistanceBonus = builder
                .comment("Additional block reach granted by Charm of Treasure Hunter.")
                .max(16)
                .getDouble("ReachDistance", 2.15);

        enableNightVision = builder
                .comment("Whether Night Vision ability of Charm of Treasure Hunter should be enabled.")
                .getBoolean("EnableNightVision", true);

        builder.popPrefix();
    }

    public final int nightVisionDuration = 310;

    public MiningCharm() {
        super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.RARE));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        Component mode = Component.translatable("tooltip.enigmaticlegacy.enabled");

        if (ItemNBTHelper.verifyExistance(stack, "nightVisionEnabled")) {
            if (!ItemNBTHelper.getBoolean(stack, "nightVisionEnabled", true)) {
                mode = Component.translatable("tooltip.enigmaticlegacy.disabled");
            }
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.miningCharm1", ChatFormatting.GOLD, breakSpeedBonus.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.miningCharm2", ChatFormatting.GOLD, 1);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.miningCharm3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.miningCharm4");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.miningCharm5");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.miningCharmNightVision", null, mode.getString());
    }

    public void removeNightVisionEffect(LivingEntity entity, int duration) {
        if (entity.getEffect(MobEffects.NIGHT_VISION) != null) {
            MobEffectInstance effect = entity.getEffect(MobEffects.NIGHT_VISION);
            if (effect != null && effect.getDuration() <= (duration - 1)) {
                entity.removeEffect(MobEffects.NIGHT_VISION);
            }
        }
    }

    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (!entity.level().isClientSide) {
            if (SuperpositionHandler.hasCurio(entity, EnigmaticItems.MINING_CHARM)) {
                if (ItemNBTHelper.getBoolean(stack, "nightVisionEnabled", true)) {
                    if (enableNightVision.getValue()) {
                        if (entity.getY() < 50 && !entity.level().dimension().equals(Level.NETHER)
                                && !entity.level().dimension().equals(Level.END)
                                && !entity.isEyeInFluid(FluidTags.WATER)
                                && !entity.level().canSeeSkyFromBelowWater(entity.blockPosition())) {

                            EnigmaticEventHandler.isApplyingNightVision = true;
                            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, this.nightVisionDuration, 0, true, false));
                            EnigmaticEventHandler.isApplyingNightVision = false;
                        }
                    } else {
                        ItemNBTHelper.setBoolean(stack, "nightVisionEnabled", false);
                    }
                }
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand handIn) {
        ItemStack stack = player.getItemInHand(handIn);

        if (ItemNBTHelper.getBoolean(stack, "nightVisionEnabled", true)) {
            ItemNBTHelper.setBoolean(stack, "nightVisionEnabled", false);
            world.playSound(null, player.blockPosition(), EnigmaticSounds.CHARGED_OFF, SoundSource.PLAYERS,
                    (float) (0.8F + (Math.random() * 0.2F)), (float) (0.8F + (Math.random() * 0.2F)));
        } else {
            if (enableNightVision.getValue()) {
                ItemNBTHelper.setBoolean(stack, "nightVisionEnabled", true);
                world.playSound(null, player.blockPosition(), EnigmaticSounds.CHARGED_ON, SoundSource.PLAYERS,
                        (float) (0.8F + (Math.random() * 0.2F)), (float) (0.8F + (Math.random() * 0.2F)));
            }
        }

        player.swing(handIn);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        this.removeNightVisionEffect(entity, this.nightVisionDuration);
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
        return false;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
        Multimap<Attribute, AttributeModifier> atts = HashMultimap.create();
        if (EnigmaticAttributes.BLOCK_REACH != null) {
            atts.put(EnigmaticAttributes.BLOCK_REACH, new AttributeModifier(
                    uuid,
                    "enigmaticlegacy:mining_charm_reach",
                    reachDistanceBonus.getValue(),
                    AttributeModifier.Operation.ADDITION
            ));
        }
        return atts;
    }

    public int getFortuneBonus() {
        return 1;
    }
}
