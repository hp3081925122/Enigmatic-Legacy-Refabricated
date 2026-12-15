package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.IHidden;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.fabric.TrinketsCompat;
import com.aizistral.enigmaticlegacy.handlers.DevotedBelieversHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.enigmaticlegacy.packets.clients.PacketCosmicRevive;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 建筑师的恩惠（宇宙卷轴）：忠实信徒专属隐藏终极卷轴，提供额外卷轴槽、幸运+1、免死重生及对非天选者双倍攻击与击飞（事件钩子于第 6/7 阶段挂载）。
 */
public class CosmicScroll extends ItemBaseCurio implements IHidden {
    private static final Identifier ADVANCEMENT = EnigmaticLegacy.id("main/cosmic_scroll");
    public static Omniconfig.PerhapsParameter unchosenDamageBonus;
    public static Omniconfig.PerhapsParameter unchosenKnockbackBonus;
    public static Omniconfig.PerhapsParameter etheriumShieldThreshold;
    public static Omniconfig.IntParameter deathProtectionCooldown;

    @SubscribeConfig
    public static void handleConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("CosmicScroll");

        etheriumShieldThreshold = builder
                .comment("Alternative Etherium Shield health requirement for those who bear The Architect's Favor. Defined as percentage.")
                .max(100)
                .getPerhaps("EtheriumShieldThreshold", 80);

        unchosenDamageBonus = builder
                .comment("Attack damage bonus of The Architect's Favor against non-chosen players.")
                .getPerhaps("UnchosenDamageBonus", 100);

        unchosenKnockbackBonus = builder
                .comment("Knockback bonus of The Architect's Favor against non-chosen players.")
                .getPerhaps("UnchosenKnockbackBonus", 100);

        deathProtectionCooldown = builder
                .comment("Cooldown of death protection ability of The Architect's Favor. Measured in seconds.")
                .getInt("DeathProtectionCooldown", 600);

        builder.popPrefix();
    }

    public CosmicScroll() {
        super(getDefaultProperties().rarity(Rarity.EPIC));
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return null;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll4", ChatFormatting.GOLD, etheriumShieldThreshold + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll5");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll6");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll7");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll8");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll10");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll11", ChatFormatting.GOLD, deathProtectionCooldown);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll12", ChatFormatting.GOLD,
                    unchosenDamageBonus + "%", unchosenKnockbackBonus + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll13");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScroll14");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScrollLore1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScrollLore2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        if (this.hasCooldown(stack)) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cosmicScrollCooldown", ChatFormatting.GOLD, (this.getCooldown(stack) / 20));
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        ItemLoreHelper.indicateBlessedOnesOnly(list);
    }

    public boolean hasCooldown(ItemStack scroll) {
        return this.getCooldown(scroll) > 0;
    }

    public int getCooldown(ItemStack scroll) {
        if (scroll.is(this)) {
            return ItemNBTHelper.getInt(scroll, "ReviveCooldown", 0);
        } else {
            return 0;
        }
    }

    public void setCooldown(ItemStack scroll, int cooldown) {
        if (scroll.is(this)) {
            ItemNBTHelper.setInt(scroll, "ReviveCooldown", cooldown);
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return super.canEquip(stack, slot, entity) && entity instanceof Player player && SuperpositionHandler.isTheBlessedOne(player);
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier slotIdentifier) {
        Multimap<Holder<Attribute>, AttributeModifier> attributes = HashMultimap.create();

        attributes.put(Attributes.LUCK, new AttributeModifier(
                slotIdentifier.withSuffix("_luck"),
                1,
                AttributeModifier.Operation.ADD_VALUE
        ));

        TrinketsCompat.putTransientSlotBonus(attributes, TrinketsCompat.GROUP_CHEST + "/" + TrinketsCompat.SLOT_SCROLL,
                slotIdentifier.withSuffix("_scroll"), 1);

        return attributes;
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (!entity.level().isClientSide() && this.hasCooldown(stack)) {
            this.setCooldown(stack, this.getCooldown(stack) - 1);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity pEntity, EquipmentSlot slot) {
        if (!level.isClientSide() && pEntity instanceof LivingEntity entity) {
            ItemStack scrollStack = SuperpositionHandler.getCurioStack(entity, this);

            if (stack != scrollStack && this.hasCooldown(stack)) {
                this.setCooldown(stack, this.getCooldown(stack) - 1);
            }
        }
    }

    @Override
    public void onEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity instanceof ServerPlayer player && DevotedBelieversHandler.isDevotedBeliever(player)) {
            if (!SuperpositionHandler.hasAdvancement(player, ADVANCEMENT)) {
                SuperpositionHandler.grantAdvancement(player, ADVANCEMENT);
            }
        }
    }

    /**
     * 第 6 阶段死亡拦截回调：若条件满足并成功触发宇宙重生，返回 true 阻止死亡。
     */
    public boolean tryRevive(LivingEntity entity) {
        if (entity instanceof Player player && !entity.level().isClientSide() && SuperpositionHandler.isTheBlessedOne(player)) {
            ItemStack scroll = SuperpositionHandler.getCurioStack(player, this);

            if (scroll != null && !this.hasCooldown(scroll)) {
                player.setHealth(player.getMaxHealth() / 2);

                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 2));
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 1200, 1));
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200, 0));
                player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 1200, 1));

                this.setCooldown(scroll, deathProtectionCooldown.getValue() * 20);

                if (player.level() instanceof ServerLevel serverLevel) {
                    EnigmaticNetwork.sendToNear(serverLevel, player.getX(), player.getY(), player.getZ(), 128,
                            new PacketCosmicRevive(player.getId(), 0));
                }
                return true;
            }
        }
        return false;
    }

    /**
     * 第 6 阶段伤害回调：计算对非受祝福目标的攻击增伤与点火。
     */
    public float modifyOutgoingDamage(LivingEntity target, DamageSource source, float amount) {
        if (amount >= Float.MAX_VALUE) {
            return amount;
        }

        if (source.getDirectEntity() instanceof Player player && source.is(DamageTypes.PLAYER_ATTACK)) {
            float bonusDamage = 0F;

            if (target instanceof Player victimPlayer && SuperpositionHandler.hasArchitectsFavor(player)) {
                if (!SuperpositionHandler.isTheBlessedOne(victimPlayer)) {
                    bonusDamage += amount * unchosenDamageBonus.getValue().asModifier(false);
                    target.igniteForSeconds(4);
                }
            }

            return amount + bonusDamage;
        }
        return amount;
    }

    /**
     * 第 6 阶段玩家登录回调：向受祝福者授予隐藏百科解锁进度。
     */
    public void onPlayerJoin(ServerPlayer player) {
        if (SuperpositionHandler.isTheBlessedOne(player)
                && !SuperpositionHandler.hasAdvancement(player, EnigmaticLegacy.id("book/accessories/cosmic_scroll_obscure"))) {
            SuperpositionHandler.grantAdvancement(player, EnigmaticLegacy.id("book/accessories/cosmic_scroll_obscure"));
        }
    }
}
