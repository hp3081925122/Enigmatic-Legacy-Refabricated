package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.triggers.CursedRingEquippedTrigger;
import com.aizistral.omniconfig.Configuration;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketDropRule;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 七宗罪之戒：核心系统饰品，戴上后永久绑定至死，提供七大严苛诅咒以及高额经验/时运/抢夺/附魔/特殊战利品回馈。
 */
public class CursedRing extends ItemBaseCurio {
    public static Omniconfig.PerhapsParameter painMultiplier;
    public static Omniconfig.PerhapsParameter monsterDamageDebuff;
    public static Omniconfig.PerhapsParameter armorDebuff;
    public static Omniconfig.PerhapsParameter experienceBonus;
    public static Omniconfig.IntParameter fortuneBonus;
    public static Omniconfig.IntParameter lootingBonus;
    public static Omniconfig.IntParameter enchantingBonus;

    public static Omniconfig.PerhapsParameter knockbackDebuff;
    public static Omniconfig.DoubleParameter neutralAngerRange;
    public static Omniconfig.DoubleParameter neutralXRayRange;
    public static Omniconfig.DoubleParameter endermenRandomportRange;
    public static Omniconfig.DoubleParameter endermenRandomportFrequency;
    public static Omniconfig.BooleanParameter saveTheBees;
    public static Omniconfig.BooleanParameter enableSpecialDrops;
    public static Omniconfig.BooleanParameter enableLore;
    public static Omniconfig.BooleanParameter concealAbilities;
    public static Omniconfig.BooleanParameter disableInsomnia;

    public static Omniconfig.BooleanParameter ultraHardcore;
    public static Omniconfig.BooleanParameter autoEquip;
    public static final List<Identifier> neutralAngerBlacklist = new ArrayList<>();

    public static Omniconfig.DoubleParameter superCursedTime;

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(OmniconfigWrapper builder) {
        String prevCategory = builder.getCurrentCategory();
        builder.popCategory();

        builder.pushCategory("The Seven Curses", "Config options directly affecting Ring of the Seven Curses");
        builder.pushPrefix("CursedRing");

        if (builder.config.getSidedType() == Configuration.SidedConfigType.CLIENT) {
            enableLore = builder
                    .comment("Set to false to disable displaying lore on Ring of the Seven Curses. Useful if you are a modpack"
                            + " developer wanting to have your own.")
                    .getBoolean("DisplayLore", true);
            concealAbilities = builder
                    .comment("If true, tooltip of Ring of the Seven Curses cannot be read before it is equipped. Fun way to"
                            + " teach players that not every mystery is worth investigating.")
                    .getBoolean("ConcealAbilities", false);
        } else {
            painMultiplier = builder
                    .comment("Defines how much damage bearers of the ring receive from any source. Measured as percentage.")
                    .getPerhaps("PainModifier", 200);

            monsterDamageDebuff = builder
                    .comment("How much damage monsters receive from bearers of the ring will be decreased, in percents.")
                    .getPerhaps("MonsterDamageDebuff", 50);

            armorDebuff = builder
                    .comment("How much less effective armor will be for those who bear the ring. Measured as percetage.")
                    .max(100)
                    .getPerhaps("ArmorDebuff", 30);

            experienceBonus = builder
                    .comment("How much experience will drop from mobs to bearers of the ring, measured in percents.")
                    .getPerhaps("ExperienceBonus", 400);

            fortuneBonus = builder
                    .comment("How many bonus Fortune levels ring provides")
                    .getInt("FortuneBonus", 1);

            lootingBonus = builder
                    .comment("How many bonus Looting levels ring provides")
                    .getInt("LootingBonus", 1);

            enchantingBonus = builder
                    .comment("How much additional Enchanting Power ring provides in Enchanting Table.")
                    .getInt("EnchantingBonus", 10);

            enableSpecialDrops = builder
                    .comment("Set to false to disable ALL special drops that can be obtained from vanilla mobs when "
                            + "bearing Ring of the Seven Curses.")
                    .getBoolean("EnableSpecialDrops", true);

            ultraHardcore = builder
                    .comment("If true, Ring of the Seven Curses will be equipped into player's ring slot right away when "
                            + "entering a new world, instead of just being added to their inventory.")
                    .getBoolean("UltraHardcore", false);

            autoEquip = builder
                    .comment("If true, Ring of the Seven Curses will be equipped into player's ring slot right away when "
                            + "it enters their inventory. This is different from ultra hardcore option as the way through "
                            + "which ring ends up in player's inventory does not matter.")
                    .getBoolean("AutoEquip", false);

            disableInsomnia = builder
                    .comment("Set to true to prevent curse of insomnia from actually doing anything.")
                    .getBoolean("disableInsomnia", false);

            knockbackDebuff = builder
                    .comment("How much knockback bearers of the ring take, measured in percents.")
                    .getPerhaps("KnockbackDebuff", 200);

            neutralAngerRange = builder
                    .comment("Range in which neutral creatures are angered against bearers of the ring.")
                    .min(4)
                    .getDouble("NeutralAngerRange", 24);

            neutralXRayRange = builder
                    .comment("Range in which neutral creatures can see and target bearers of the ring even if they can't directly see them.")
                    .getDouble("NeutralXRayRange", 4);

            endermenRandomportFrequency = builder
                    .comment("Allows to adjust how frequently Endermen will try to randomly teleport to player bearing the ring, even "
                            + "if they can't see the player and are not angered yet. Lower value = less probability of this happening.")
                    .min(0.01)
                    .getDouble("EndermenRandomportFrequency", 1);

            endermenRandomportRange = builder
                    .comment("Range in which Endermen can try to randomly teleport to bearers of the ring.")
                    .min(8)
                    .getDouble("EndermenRandomportRange", 32);

            superCursedTime = builder
                    .comment("A fraction of time the player should bear the Seven Curses to use Abyssal Artifacts.")
                    .getDouble("SuperCursedTime", 0.995);

            builder.popCategory();
            builder.pushCategory("Save the Bees", "This category exists solely because of Jusey1z who really wanted to protect his bees."
                    + Configuration.NEW_LINE + "Btw Jusey, when I said 'very cute though', I meant you. Bees are cute either of course.");

            saveTheBees = builder
                    .comment("If true, bees will never affected by the Second Curse of Ring of the Seven Curses.")
                    .getBoolean("DontTouchMyBees", false);

            neutralAngerBlacklist.clear();
            neutralAngerBlacklist.add(Identifier.fromNamespaceAndPath("the_bumblezone", "bee_queen"));

            String[] blacklist = builder.config.getStringList("CursedRingNeutralAngerBlacklist", "The Seven Curses", new String[0],
                    "List of entities that should never be affected by the Second Curse of Ring of the Seven Curses. Examples: minecraft:iron_golem, minecraft:zombified_piglin. Changing this option required game restart to take effect.");

            Arrays.stream(blacklist).forEach(entry -> {
                Identifier parsed = Identifier.tryParse(entry);
                if (parsed != null) {
                    neutralAngerBlacklist.add(parsed);
                }
            });
        }

        builder.popCategory();
        builder.popPrefix();
        builder.pushCategory(prevCategory);
    }

    public CursedRing() {
        super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.EPIC));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing3");
            if (painMultiplier.getValue().asMultiplier() == 2.0) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing4");
            } else {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing4_alt", ChatFormatting.GOLD, painMultiplier + "%");
            }
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing5");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing6", ChatFormatting.GOLD, armorDebuff + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing7", ChatFormatting.GOLD, monsterDamageDebuff + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing8");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing10");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing11");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing12", ChatFormatting.GOLD, lootingBonus);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing13", ChatFormatting.GOLD, fortuneBonus);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing14", ChatFormatting.GOLD, experienceBonus + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing15", ChatFormatting.GOLD, enchantingBonus);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing16");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing17");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRing18");
        } else {
            if (enableLore.getValue()) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore1");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore2");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore3");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore4");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore5");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore6");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.cursedRingLore7");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            }
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound1");

            Player clientPlayer = EnigmaticRuntimeHooks.getClientPlayer.get();
            if (clientPlayer != null && SuperpositionHandler.canUnequipBoundRelics(clientPlayer)) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound2_creative");
            } else {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eternallyBound2");
            }

            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier slotIdentifier) {
        Multimap<Holder<Attribute>, AttributeModifier> atrributeMap = ArrayListMultimap.create();

        atrributeMap.put(Attributes.ARMOR, new AttributeModifier(
                slotIdentifier.withSuffix("_armor"),
                -armorDebuff.getValue().asModifier(),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        ));
        atrributeMap.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(
                slotIdentifier.withSuffix("_armor_toughness"),
                -armorDebuff.getValue().asModifier(),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        ));

        return atrributeMap;
    }

    @Override
    public boolean canUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity instanceof Player player && SuperpositionHandler.canUnequipBoundRelics(player)) {
            return super.canUnequip(stack, slot, entity);
        } else {
            return false;
        }
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
        return false;
    }

    @Override
    public void onUnequip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        SuperpositionHandler.setCurrentWorldCursed(false);
    }

    @Override
    public void onEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            CursedRingEquippedTrigger.INSTANCE.trigger(player);
        }

        SuperpositionHandler.setCurrentWorldCursed(true);
    }

    @Override
    public TrinketDropRule getDropRule(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return TrinketDropRule.KEEP;
    }

    public boolean isItemDeathPersistent(ItemStack stack) {
        return stack.getItem().equals(this) || stack.getItem().equals(EnigmaticItems.ENIGMATIC_AMULET);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, EquipmentSlot slot) {
        // 留空保持与上游一致（自装备逻辑若由配置启用，在第 6 阶段事件回调处理）
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity.level().isClientSide() || !(entity instanceof Player player)) {
            return;
        }

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        List<LivingEntity> genericMobs = player.level().getEntitiesOfClass(LivingEntity.class,
                SuperpositionHandler.getBoundingBoxAroundEntity(player, neutralAngerRange.getValue()));
        List<EnderMan> endermen = player.level().getEntitiesOfClass(EnderMan.class,
                SuperpositionHandler.getBoundingBoxAroundEntity(player, endermenRandomportRange.getValue()));

        for (EnderMan enderman : endermen) {
            if (random.nextDouble() <= (0.002 * endermenRandomportFrequency.getValue())) {
                if (enderman.teleportTowards(player) && player.hasLineOfSight(enderman)) {
                    enderman.setTarget(player);
                }
            }
        }

        for (LivingEntity checkedEntity : genericMobs) {
            double visibility = player.getVisibilityPercent(checkedEntity);
            double angerDistance = Math.max(neutralAngerRange.getValue() * visibility, neutralXRayRange.getValue());

            if (checkedEntity.distanceToSqr(player.getX(), player.getY(), player.getZ()) > angerDistance * angerDistance) {
                continue;
            }

            if (checkedEntity instanceof Piglin piglin && !SuperpositionHandler.hasCurio(player, EnigmaticItems.AVARICE_SCROLL)) {
                if (piglin.getTarget() == null || !piglin.getTarget().isAlive()) {
                    if (player.hasLineOfSight(checkedEntity) || player.distanceTo(checkedEntity) <= neutralXRayRange.getValue()) {
                        if (player.level() instanceof ServerLevel sl) { PiglinAi.wasHurtBy(sl, piglin, player); }
                    } else {
                        continue;
                    }
                }
            } else if (checkedEntity instanceof NeutralMob neutral) {
                if (neutralAngerBlacklist.contains(BuiltInRegistries.ENTITY_TYPE.getKey(checkedEntity.getType()))) {
                    continue;
                }

                if (neutral instanceof TamableAnimal tamable && tamable.isTame()) {
                    continue;
                } else if (SuperpositionHandler.hasItem(player, EnigmaticItems.ANIMAL_GUIDEBOOK)) {
                    if (EnigmaticItems.ANIMAL_GUIDEBOOK.isTamableAnimal(checkedEntity)) {
                        continue;
                    }
                } else if (neutral instanceof IronGolem golem && golem.isPlayerCreated()) {
                    continue;
                } else if (neutral instanceof Bee) {
                    if (saveTheBees.getValue() || SuperpositionHandler.hasItem(player, EnigmaticItems.ANIMAL_GUIDEBOOK)) {
                        continue;
                    }
                }

                if (neutral.getTarget() == null || !neutral.getTarget().isAlive()) {
                    if (player.hasLineOfSight(checkedEntity) || player.distanceTo(checkedEntity) <= neutralXRayRange.getValue()) {
                        neutral.setTarget(player);
                    }
                }
            }
        }
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        ItemEnchantments stored = book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Holder<Enchantment> holder : stored.keySet()) {
            if (holder.is(Enchantments.VANISHING_CURSE)) {
                return false;
            }
        }
        return super.isBookEnchantable(stack, book);
    }

    public double getAngerRange() {
        return neutralAngerRange.getValue();
    }

    public int getFortuneBonus() {
        return fortuneBonus.getValue();
    }

    public int getLootingBonus() {
        return lootingBonus.getValue();
    }
}
