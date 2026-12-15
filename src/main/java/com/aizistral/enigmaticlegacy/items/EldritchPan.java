package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseTool;
import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 饕餮平底锅（邪神之锅）：主副手兼具高额护甲与重击，击杀不同种怪物永久叠加伤害与护甲，并可格挡反弹攻击。
 */
public class EldritchPan extends TieredItem implements ICursed, ICreativeTabMember {
    private static final UUID ARMOR_MODIFIER_UUID = UUID.fromString("4784d5e9-9b4a-4b46-9d5f-723f3be2b0f1");
    private static final UUID OFFHAND_ARMOR_MODIFIER_UUID = UUID.fromString("5895e6fa-ac5b-5c57-ae60-83404cf3c102");
    public static final Map<Player, Integer> HOLDING_DURATIONS = new WeakHashMap<>();

    public static Omniconfig.DoubleParameter attackDamage = null;
    public static Omniconfig.DoubleParameter attackSpeed = null;
    public static Omniconfig.DoubleParameter armorValue = null;
    public static Omniconfig.DoubleParameter lifeSteal = null;
    public static Omniconfig.DoubleParameter hungerSteal = null;
    public static Omniconfig.DoubleParameter uniqueDamageGain = null;
    public static Omniconfig.DoubleParameter uniqueArmorGain = null;
    public static Omniconfig.IntParameter uniqueGainLimit = null;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("EldritchPan");

        attackDamage = builder
                .comment("The base attack damage of The Voracious Pan.")
                .max(32768).getDouble("AttackDamage", 31);

        attackSpeed = builder
                .comment("The base attack speed of The Voracious Pan.")
                .minMax(32768).getDouble("AttackSpeed", -3.2);

        armorValue = builder
                .comment("The base armor value of The Voracious Pan.")
                .max(32768).getDouble("ArmorValue", 4);

        lifeSteal = builder
                .comment("Base Lifesteal fraction of The Voracious Pan.")
                .max(32768).getDouble("LifeSteal", 0.15);

        hungerSteal = builder
                .comment("Base Hungersteal value of The Voracious Pan.")
                .max(32768).getDouble("HungerSteal", 2);

        uniqueDamageGain = builder
                .comment("Base damage gain from unique mob kills for The Voracious Pan.")
                .max(32768).getDouble("UniqueDamageGain", 0.5);

        uniqueArmorGain = builder
                .comment("Base armor gain from unique mob kills for The Voracious Pan.")
                .max(32768).getDouble("UniqueArmorGain", 0.5);

        uniqueGainLimit = builder
                .comment("How many unique mob kills will count towards increasing the stats of The Voracious Pan.")
                .max(32768).getInt("UniqueGainLimit", 100);

        builder.popPrefix();
    }

    public EldritchPan() {
        super(EnigmaticMaterials.ELDRITCH_PAN,
                ItemBaseTool.getDefaultProperties()
                        .durability(4000)
                        .rarity(Rarity.EPIC)
                        .fireResistant());

        DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        if (slot == EquipmentSlot.MAINHAND) {
            builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", attackDamage.getValue(), AttributeModifier.Operation.ADDITION));
            builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", attackSpeed.getValue(), AttributeModifier.Operation.ADDITION));
            builder.put(Attributes.ARMOR, new AttributeModifier(ARMOR_MODIFIER_UUID, "Armor modifier", armorValue.getValue(), AttributeModifier.Operation.ADDITION));
        } else if (slot == EquipmentSlot.OFFHAND) {
            builder.put(Attributes.ARMOR, new AttributeModifier(OFFHAND_ARMOR_MODIFIER_UUID, "Armor modifier", armorValue.getValue(), AttributeModifier.Operation.ADDITION));
        }
        return builder.build();
    }

    public static void syncAttributes(ItemStack pan) {
        if (pan.getItem() instanceof EldritchPan) {
            int kills = getKillCount(pan);
            double damage = attackDamage.getValue() + (uniqueDamageGain.getValue() * kills);
            double armor = armorValue.getValue() + (uniqueArmorGain.getValue() * kills);

            CompoundTag tag = pan.getOrCreateTag();
            tag.remove("AttributeModifiers");
            pan.addAttributeModifier(Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", damage, AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.MAINHAND);
            pan.addAttributeModifier(Attributes.ATTACK_SPEED,
                    new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", attackSpeed.getValue(), AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.MAINHAND);
            pan.addAttributeModifier(Attributes.ARMOR,
                    new AttributeModifier(ARMOR_MODIFIER_UUID, "Armor modifier", armor, AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.MAINHAND);
            pan.addAttributeModifier(Attributes.ARMOR,
                    new AttributeModifier(OFFHAND_ARMOR_MODIFIER_UUID, "Armor modifier", armor, AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.OFFHAND);
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.getRandom().nextDouble() < 0.0001) {
            attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                    EnigmaticSounds.PAN_CLANG_FR, SoundSource.PLAYERS, 1F,
                    attacker.level().random.nextFloat() * 0.2F + 0.8F);
        } else {
            attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                    EnigmaticSounds.PAN_CLANG, SoundSource.PLAYERS, 0.5F,
                    attacker.level().random.nextFloat() * 0.1F + 0.9F);
        }

        stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, entity, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }

        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        // 留空保持与上游一致
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            String life = "+" + this.toString(100 * lifeSteal.getValue()) + "%";
            String hunger = "+" + this.toString(hungerSteal.getValue());
            String damageGain = "+" + this.toString(uniqueDamageGain.getValue());
            String armorGain = "+" + this.toString(uniqueArmorGain.getValue());

            boolean noHunger = SuperpositionHandler.cannotHunger(EnigmaticLegacy.PROXY.getClientPlayer());

            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan1");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan2");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan3",
                    ChatFormatting.GOLD, life);

            if (!noHunger) {
                ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan4",
                        ChatFormatting.GOLD, hunger);
            } else {
                ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan4_alt",
                        ChatFormatting.GOLD, hunger);
            }

            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan5");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan6");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");

            if (!noHunger) {
                ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan7");
                ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan8");
            } else {
                ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan7_alt");
                ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan8_alt");
                ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan8p_alt");
            }
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan9",
                    ChatFormatting.GOLD, damageGain);
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPan10",
                    ChatFormatting.GOLD, armorGain);
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.indicateWorthyOnesOnly(tooltip);
        } else {
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPanLore1");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.holdShift");
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
            this.writeKillCount(tooltip, stack);
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.indicateCursedOnesOnly(tooltip);
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (hand == InteractionHand.MAIN_HAND) {
            ItemStack offhandStack = player.getOffhandItem();

            if (!offhandStack.isEmpty() && offhandStack.getUseAnimation() == UseAnim.BLOCK) {
                return InteractionResultHolder.pass(stack);
            }
        }

        if (SuperpositionHandler.isTheCursedOne(player)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        } else {
            return InteractionResultHolder.pass(stack);
        }
    }

    private void writeKillCount(List<Component> tooltip, ItemStack pan) {
        int kills = getKillCount(pan);

        ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPanKills1",
                ChatFormatting.GOLD, kills);

        if (kills >= uniqueGainLimit.getValue()) {
            ItemLoreHelper.addLocalizedString(tooltip, "tooltip.enigmaticlegacy.eldritchPanKillsMax");
        }
    }

    @Override
    public @Nullable CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }

    private String toString(double value) {
        if (Math.floor(value) == value) {
            return Integer.toString((int) value);
        } else {
            return Double.toString(value);
        }
    }

    public static int getKillCount(ItemStack pan) {
        CompoundTag tag = ItemNBTHelper.getNBT(pan);
        if (!tag.contains("PanUniqueKills", Tag.TAG_LIST)) {
            return 0;
        }
        return tag.getList("PanUniqueKills", Tag.TAG_STRING).size();
    }

    public static List<ResourceLocation> getUniqueKills(ItemStack pan) {
        CompoundTag tag = ItemNBTHelper.getNBT(pan);
        if (!tag.contains("PanUniqueKills", Tag.TAG_LIST)) {
            return Collections.emptyList();
        }
        ListTag list = tag.getList("PanUniqueKills", Tag.TAG_STRING);
        return list.stream()
                .map(e -> ResourceLocation.tryParse(((StringTag) e).getAsString()))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    public static void setUniqueKills(ItemStack pan, List<ResourceLocation> mobs) {
        ItemNBTHelper.updateNBT(pan, tag -> {
            ListTag list = new ListTag();
            mobs.forEach(entity -> list.add(StringTag.valueOf(entity.toString())));
            tag.put("PanUniqueKills", list);
        });
        syncAttributes(pan);
    }

    public static void addUniqueKill(ItemStack pan, ResourceLocation mob) {
        ItemNBTHelper.updateNBT(pan, tag -> {
            ListTag list = tag.contains("PanUniqueKills", Tag.TAG_LIST)
                    ? tag.getList("PanUniqueKills", Tag.TAG_STRING) : new ListTag();
            list.add(StringTag.valueOf(mob.toString()));
            tag.put("PanUniqueKills", list);
        });
        syncAttributes(pan);
    }

    public static boolean addKillIfNotPresent(ItemStack pan, ResourceLocation mob) {
        List<ResourceLocation> kills = getUniqueKills(pan);

        if (kills.size() < uniqueGainLimit.getValue() && !kills.contains(mob)) {
            addUniqueKill(pan, mob);
            return true;
        }

        return false;
    }

    public static Ingredient getRepairMaterial() {
        return Ingredient.of(
                Items.BEEF,
                Items.PORKCHOP,
                Items.MUTTON,
                Items.ROTTEN_FLESH,
                Items.APPLE,
                Items.GOLDEN_APPLE,
                Items.ENCHANTED_GOLDEN_APPLE,
                Items.POISONOUS_POTATO
        );
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 24;
    }

    /**
     * 供附魔/铁砧 Mixin 判定：沿用钻石剑附魔规则。
     */
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment.canEnchant(new ItemStack(Items.DIAMOND_SWORD));
    }
}
