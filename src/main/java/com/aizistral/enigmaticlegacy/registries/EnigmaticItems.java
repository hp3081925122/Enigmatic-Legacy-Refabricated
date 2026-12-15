package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.ConfigurableItem;
import com.aizistral.enigmaticlegacy.api.items.IAdvancedPotionItem.PotionType;
import com.aizistral.enigmaticlegacy.items.*;
import com.aizistral.etherium.items.*;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 模组全量物品与方块物品注册表（含 Trinkets 饰品接口注册、启示录燃料与圣石列表初始化）。
 */
public class EnigmaticItems {
    public static final List<Item> SPELLSTONES = new ArrayList<>();
    private static boolean initialized = false;

    @ConfigurableItem
    public static EnigmaticItem ENIGMATIC_ITEM;

    @ConfigurableItem("Scroll of Ageless Wisdom")
    public static XPScroll XP_SCROLL;

    @ConfigurableItem("Enigmatic Amulet")
    public static EnigmaticAmulet ENIGMATIC_AMULET;

    @ConfigurableItem("Magnet Ring")
    public static MagnetRing MAGNET_RING;

    @ConfigurableItem("Extradimensional Eye")
    public static ExtradimensionalEye EXTRADIMENSIONAL_EYE;

    @ConfigurableItem
    public static RelicOfTesting RELIC_OF_TESTING;

    @ConfigurableItem("Potion of Recall")
    public static RecallPotion RECALL_POTION;

    @ConfigurableItem("Axe of Executioner")
    public static ForbiddenAxe FORBIDDEN_AXE;

    @ConfigurableItem("Scroll of Postmortal Recall")
    public static EscapeScroll ESCAPE_SCROLL;

    @ConfigurableItem("Gift of the Heaven")
    public static HeavenScroll HEAVEN_SCROLL;

    @ConfigurableItem("Ring of Dislocation")
    public static SuperMagnetRing SUPER_MAGNET_RING;

    @ConfigurableItem("Heart of the Golem")
    public static GolemHeart GOLEM_HEART;

    @ConfigurableItem("Megasponge")
    public static MegaSponge MEGA_SPONGE;

    @ConfigurableItem("Unholy Grail")
    public static UnholyGrail UNHOLY_GRAIL;

    @ConfigurableItem("Eye of Nebula")
    public static EyeOfNebula EYE_OF_NEBULA;

    @ConfigurableItem("Blazing Core")
    public static BlazingCore BLAZING_CORE;

    @ConfigurableItem("Pearl of the Void")
    public static VoidPearl VOID_PEARL;

    @ConfigurableItem("Will of the Ocean")
    public static OceanStone OCEAN_STONE;

    @ConfigurableItem("Angel's Blessing")
    public static AngelBlessing ANGEL_BLESSING;

    @ConfigurableItem("Emblem of Monster Slayer")
    public static MonsterCharm MONSTER_CHARM;

    @ConfigurableItem("Charm of Treasure Hunter")
    public static MiningCharm MINING_CHARM;

    @ConfigurableItem("Ring of Ender")
    public static EnderRing ENDER_RING;

    @ConfigurableItem("Mending Mixture")
    public static MendingMixture MENDING_MIXTURE;

    @ConfigurableItem
    public static LootGenerator LOOT_GENERATOR;

    @ConfigurableItem("Blank Scroll")
    public static ThiccScroll THICC_SCROLL;

    @ConfigurableItem("Iron Ring")
    public static IronRing IRON_RING;

    @ConfigurableItem("Etherium Ore")
    public static EtheriumOre ETHERIUM_ORE;

    @ConfigurableItem("Etherium Ingot")
    public static EtheriumIngot ETHERIUM_INGOT;

    @ConfigurableItem("Etherium Nugget")
    public static EtheriumNugget ETHERIUM_NUGGET;

    @ConfigurableItem("Etherium Scraps")
    public static EtheriumScraps ETHERIUM_SCRAPS;

    @ConfigurableItem("Ultimate Potions")
    public static UltimatePotionBase ULTIMATE_POTION;

    @ConfigurableItem("Ultimate Potions")
    public static UltimatePotionSplash ULTIMATE_POTION_SPLASH;

    @ConfigurableItem("Ultimate Potions")
    public static UltimatePotionLingering ULTIMATE_POTION_LINGERING;

    @ConfigurableItem("Common Potions")
    public static UltimatePotionBase COMMON_POTION;

    @ConfigurableItem("Common Potions")
    public static UltimatePotionSplash COMMON_POTION_SPLASH;

    @ConfigurableItem("Common Potions")
    public static UltimatePotionLingering COMMON_POTION_LINGERING;

    @ConfigurableItem("Etherium Armor")
    public static EtheriumArmor ETHERIUM_HELMET;

    @ConfigurableItem("Etherium Armor")
    public static EtheriumArmor ETHERIUM_CHESTPLATE;

    @ConfigurableItem("Etherium Armor")
    public static EtheriumArmor ETHERIUM_LEGGINGS;

    @ConfigurableItem("Etherium Armor")
    public static EtheriumArmor ETHERIUM_BOOTS;

    @ConfigurableItem("Etherium Pickaxe")
    public static EtheriumPickaxe ETHERIUM_PICKAXE;

    @ConfigurableItem("Etherium Waraxe")
    public static EtheriumAxe ETHERIUM_AXE;

    @ConfigurableItem("Etherium Shovel")
    public static EtheriumShovel ETHERIUM_SHOVEL;

    @ConfigurableItem("Etherium Broadsword")
    public static EtheriumSword ETHERIUM_SWORD;

    @ConfigurableItem("Etherium Scythe")
    public static EtheriumScythe ETHERIUM_SCYTHE;

    @ConfigurableItem("Astral Dust")
    public static AstralDust ASTRAL_DUST;

    @ConfigurableItem("The Architect's Inkwell")
    public static LoreInscriber LORE_INSCRIBER;

    @ConfigurableItem("Lore Fragment")
    public static LoreFragment LORE_FRAGMENT;

    @ConfigurableItem("Ender Rod")
    public static EnderRod ENDER_ROD;

    @ConfigurableItem("Astral Breaker")
    public static AstralBreaker ASTRAL_BREAKER;

    @ConfigurableItem("Keystone of The Oblivion")
    public static OblivionStone VOID_STONE;

    @ConfigurableItem("Tome of Hungering Knowledge")
    public static EnchantmentTransposer ENCHANTMENT_TRANSPOSER;

    @ConfigurableItem("Tome of Devoured Malignancy")
    public static CurseTransposer CURSE_TRANSPOSER;

    @ConfigurableItem("Grace of the Creator")
    public static FabulousScroll FABULOUS_SCROLL;

    @ConfigurableItem
    public static StorageCrystal STORAGE_CRYSTAL;

    @ConfigurableItem
    public static SoulCrystal SOUL_CRYSTAL;

    @ConfigurableItem("The Acknowledgment")
    public static TheAcknowledgment THE_ACKNOWLEDGMENT;

    @ConfigurableItem("Tattered Tome")
    public static RevelationTome TATTERED_TOME;

    @ConfigurableItem("Withered Tome")
    public static RevelationTome WITHERED_TOME;

    @ConfigurableItem("Corrupted Tome")
    public static RevelationTome CORRUPTED_TOME;

    @ConfigurableItem("Ring of the Seven Curses")
    public static CursedRing CURSED_RING;

    @ConfigurableItem("Twisted Mirror")
    public static TwistedMirror TWISTED_MIRROR;

    @ConfigurableItem("Scroll of a Thousand Curses")
    public static CursedScroll CURSED_SCROLL;

    @ConfigurableItem("Emblem of Bloodstained Valor")
    public static BerserkEmblem BERSERK_CHARM;

    @ConfigurableItem("Heart of the Earth")
    public static EarthHeart EARTH_HEART;

    @ConfigurableItem("Twisted Heart")
    public static TwistedHeart TWISTED_HEART;

    @ConfigurableItem("Heart of the Guardian")
    public static GuardianHeart GUARDIAN_HEART;

    @ConfigurableItem("The Twist")
    public static TheTwist THE_TWIST;

    @ConfigurableItem("Nefarious Essence")
    public static EvilEssence EVIL_ESSENCE;

    @ConfigurableItem("Nefarious Ingot")
    public static EvilIngot EVIL_INGOT;

    @ConfigurableItem("Guite to Animal Companionship")
    public static PetGuidebook ANIMAL_GUIDEBOOK;

    @ConfigurableItem("Guide to Feral Hunt")
    public static HunterGuidebook HUNTER_GUIDEBOOK;

    @ConfigurableItem("Forbidden Fruit")
    public static ForbiddenFruit FORBIDDEN_FRUIT;

    @ConfigurableItem
    public static RedemptionPotion REDEMPTION_POTION;

    @ConfigurableItem("Exquisite Ring")
    public static GoldenRing GOLDEN_RING;

    @ConfigurableItem("Unholy Stone")
    public static CursedStone CURSED_STONE;

    @ConfigurableItem("Enchanter's Pearl")
    public static EnchanterPearl ENCHANTER_PEARL;

    @ConfigurableItem("Pact of Infinite Avarice")
    public static AvariceScroll AVARICE_SCROLL;

    @ConfigurableItem("Essence of Raging Life")
    public static Infinimeal INFINIMEAL;

    @ConfigurableItem("Darkest Scroll")
    public static DarkestScroll DARKEST_SCROLL;

    @ConfigurableItem
    public static UnwitnessedAmulet UNWITNESSED_AMULET;

    @ConfigurableItem("Potion of Twisted Mercy")
    public static TwistedPotion TWISTED_POTION;

    @ConfigurableItem("Bulwark of Blazing Pride")
    public static InfernalShield INFERNAL_SHIELD;

    @ConfigurableItem("Heart of the Cosmos")
    public static CosmicHeart COSMIC_HEART;

    @ConfigurableItem("Heart of the Abyss")
    public static AbyssalHeart ABYSSAL_HEART;

    @ConfigurableItem("The Infinitum")
    public static TheInfinitum THE_INFINITUM;

    @ConfigurableItem("Celestial Fruit")
    public static AstralFruit ASTRAL_FRUIT;

    @ConfigurableItem("The Ender Slayer")
    public static EnderSlayer ENDER_SLAYER;

    @ConfigurableItem("Non-Euclidean Cube")
    public static TheCube THE_CUBE;

    @ConfigurableItem("The Burden of Desolation")
    public static DesolationRing DESOLATION_RING;

    @ConfigurableItem("Astral Potato")
    public static AstralPotato ASTRAL_POTATO;

    @ConfigurableItem("Wayfinder of the Damned")
    public static SoulCompass SOUL_COMPASS;

    @ConfigurableItem("Amulet of Ascension")
    public static AscensionAmulet ASCENSION_AMULET;

    @ConfigurableItem("The Testament of Contempt")
    public static EldritchAmulet ELDRITCH_AMULET;

    @ConfigurableItem("Majestic Elytra")
    public static EnigmaticElytra ENIGMATIC_ELYTRA;

    @ConfigurableItem("Inscrutable Eye")
    public static EnigmaticEye ENIGMATIC_EYE;

    @ConfigurableItem("Bottle of Ichor")
    public static IchorBottle ICHOR_BOTTLE;

    @ConfigurableItem
    public static QuotePlayer QUOTE_PLAYER;

    @ConfigurableItem("Charming Insignia")
    public static Insignia INSIGNIA;

    @ConfigurableItem("Cosmic Scroll")
    public static CosmicScroll COSMIC_SCROLL;

    @ConfigurableItem("Deception Amulet")
    public static DeceptionAmulet DECEPTION_AMULET;

    @ConfigurableItem("The Judgement")
    public static TheJudgement THE_JUDGEMENT;

    @ConfigurableItem("Soul Dust")
    public static SoulDust SOUL_DUST;

    @ConfigurableItem("Eldritch Frying Pan")
    public static EldritchPan ELDRITCH_PAN;

    private EnigmaticItems() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        ENIGMATIC_ITEM = register("enigmatic_item", EnigmaticItem::new);
        XP_SCROLL = register("xp_scroll", XPScroll::new);
        ENIGMATIC_AMULET = register("enigmatic_amulet", EnigmaticAmulet::new);
        MAGNET_RING = register("magnet_ring", MagnetRing::new);
        EXTRADIMENSIONAL_EYE = register("extradimensional_eye", ExtradimensionalEye::new);
        RELIC_OF_TESTING = register("relic_of_testing", RelicOfTesting::new);
        RECALL_POTION = register("recall_potion", RecallPotion::new);
        FORBIDDEN_AXE = register("forbidden_axe", ForbiddenAxe::new);
        ESCAPE_SCROLL = register("escape_scroll", EscapeScroll::new);
        HEAVEN_SCROLL = register("heaven_scroll", HeavenScroll::new);
        SUPER_MAGNET_RING = register("super_magnet_ring", SuperMagnetRing::new);
        GOLEM_HEART = register("golem_heart", GolemHeart::new);
        MEGA_SPONGE = register("mega_sponge", MegaSponge::new);
        UNHOLY_GRAIL = register("unholy_grail", UnholyGrail::new);
        EYE_OF_NEBULA = register("eye_of_nebula", EyeOfNebula::new);
        BLAZING_CORE = register("blazing_core", BlazingCore::new);
        VOID_PEARL = register("void_pearl", VoidPearl::new);
        OCEAN_STONE = register("ocean_stone", OceanStone::new);
        ANGEL_BLESSING = register("angel_blessing", AngelBlessing::new);
        MONSTER_CHARM = register("monster_charm", MonsterCharm::new);
        MINING_CHARM = register("mining_charm", MiningCharm::new);
        ENDER_RING = register("ender_ring", EnderRing::new);
        MENDING_MIXTURE = register("mending_mixture", MendingMixture::new);
        LOOT_GENERATOR = register("loot_generator", LootGenerator::new);
        THICC_SCROLL = register("thicc_scroll", ThiccScroll::new);
        IRON_RING = register("iron_ring", IronRing::new);
        ETHERIUM_ORE = register("etherium_ore", EtheriumOre::new);
        ETHERIUM_INGOT = register("etherium_ingot", EtheriumIngot::new);
        ETHERIUM_NUGGET = register("etherium_nugget", EtheriumNugget::new);
        ETHERIUM_SCRAPS = register("etherium_scraps", EtheriumScraps::new);
        ETHERIUM_PICKAXE = register("etherium_pickaxe", EtheriumPickaxe::new);
        ETHERIUM_AXE = register("etherium_axe", EtheriumAxe::new);
        ETHERIUM_SHOVEL = register("etherium_shovel", EtheriumShovel::new);
        ETHERIUM_SWORD = register("etherium_sword", EtheriumSword::new);
        ETHERIUM_SCYTHE = register("etherium_scythe", EtheriumScythe::new);
        ETHERIUM_HELMET = register("etherium_helmet", () -> new EtheriumArmor(ArmorType.HELMET));
        ETHERIUM_CHESTPLATE = register("etherium_chestplate", () -> new EtheriumArmor(ArmorType.CHESTPLATE));
        ETHERIUM_LEGGINGS = register("etherium_leggings", () -> new EtheriumArmor(ArmorType.LEGGINGS));
        ETHERIUM_BOOTS = register("etherium_boots", () -> new EtheriumArmor(ArmorType.BOOTS));
        ENDER_ROD = register("ender_rod", EnderRod::new);
        ASTRAL_DUST = register("astral_dust", AstralDust::new);
        LORE_INSCRIBER = register("lore_inscriber", LoreInscriber::new);
        LORE_FRAGMENT = register("lore_fragment", LoreFragment::new);
        ASTRAL_BREAKER = register("astral_breaker", AstralBreaker::new);
        VOID_STONE = register("void_stone", OblivionStone::new);
        ENCHANTMENT_TRANSPOSER = register("enchantment_transposer", EnchantmentTransposer::new);
        CURSE_TRANSPOSER = register("curse_transposer", CurseTransposer::new);
        FABULOUS_SCROLL = register("fabulous_scroll", FabulousScroll::new);
        STORAGE_CRYSTAL = register("storage_crystal", StorageCrystal::new);
        SOUL_CRYSTAL = register("soul_crystal", SoulCrystal::new);
        THE_ACKNOWLEDGMENT = register("the_acknowledgment", TheAcknowledgment::new);
        TATTERED_TOME = register("tattered_tome", () -> new RevelationTome(Rarity.UNCOMMON, RevelationTome.TomeType.OVERWORLD));
        WITHERED_TOME = register("withered_tome", () -> new RevelationTome(Rarity.UNCOMMON, RevelationTome.TomeType.NETHER));
        CORRUPTED_TOME = register("corrupted_tome", () -> new RevelationTome(Rarity.RARE, RevelationTome.TomeType.END));
        CURSED_RING = register("cursed_ring", CursedRing::new);
        TWISTED_MIRROR = register("twisted_mirror", TwistedMirror::new);
        CURSED_SCROLL = register("cursed_scroll", CursedScroll::new);
        AVARICE_SCROLL = register("avarice_scroll", AvariceScroll::new);
        BERSERK_CHARM = register("berserk_charm", BerserkEmblem::new);
        GUARDIAN_HEART = register("guardian_heart", GuardianHeart::new);
        THE_TWIST = register("the_twist", TheTwist::new);
        EVIL_ESSENCE = register("evil_essence", EvilEssence::new);
        EVIL_INGOT = register("evil_ingot", EvilIngot::new);
        FORBIDDEN_FRUIT = register("forbidden_fruit", ForbiddenFruit::new);
        REDEMPTION_POTION = register("redemption_potion", RedemptionPotion::new);
        ANIMAL_GUIDEBOOK = register("animal_guidebook", PetGuidebook::new);
        HUNTER_GUIDEBOOK = register("hunter_guidebook", HunterGuidebook::new);
        EARTH_HEART = register("earth_heart", EarthHeart::new);
        TWISTED_HEART = register("twisted_heart", TwistedHeart::new);
        GOLDEN_RING = register("golden_ring", GoldenRing::new);
        CURSED_STONE = register("cursed_stone", CursedStone::new);
        ENCHANTER_PEARL = register("enchanter_pearl", EnchanterPearl::new);
        INFINIMEAL = register("infinimeal", Infinimeal::new);
        DARKEST_SCROLL = register("darkest_scroll", DarkestScroll::new);
        UNWITNESSED_AMULET = register("unwitnessed_amulet", UnwitnessedAmulet::new);
        TWISTED_POTION = register("twisted_potion", TwistedPotion::new);
        INFERNAL_SHIELD = register("infernal_shield", InfernalShield::new);
        COSMIC_HEART = register("cosmic_heart", CosmicHeart::new);
        ABYSSAL_HEART = register("abyssal_heart", AbyssalHeart::new);
        THE_INFINITUM = register("the_infinitum", TheInfinitum::new);
        ASTRAL_FRUIT = register("astral_fruit", AstralFruit::new);
        ENDER_SLAYER = register("ender_slayer", EnderSlayer::new);
        THE_CUBE = register("the_cube", TheCube::new);
        DESOLATION_RING = register("desolation_ring", DesolationRing::new);
        ASTRAL_POTATO = register("astral_potato", AstralPotato::new);
        SOUL_COMPASS = register("soul_compass", SoulCompass::new);
        ASCENSION_AMULET = register("ascension_amulet", AscensionAmulet::new);
        ELDRITCH_AMULET = register("eldritch_amulet", EldritchAmulet::new);
        ENIGMATIC_ELYTRA = register("enigmatic_elytra", EnigmaticElytra::new);
        ENIGMATIC_EYE = register("enigmatic_eye", EnigmaticEye::new);
        ICHOR_BOTTLE = register("ichor_bottle", IchorBottle::new);
        QUOTE_PLAYER = register("quote_player", QuotePlayer::new);
        INSIGNIA = register("insignia", Insignia::new);
        COSMIC_SCROLL = register("cosmic_scroll", CosmicScroll::new);
        DECEPTION_AMULET = register("deception_amulet", DeceptionAmulet::new);
        THE_JUDGEMENT = register("the_judgement", TheJudgement::new);
        SOUL_DUST = register("soul_dust", SoulDust::new);
        ELDRITCH_PAN = register("eldritch_pan", EldritchPan::new);

        COMMON_POTION = register("common_potion", () -> new UltimatePotionBase(Rarity.COMMON, PotionType.COMMON));
        COMMON_POTION_SPLASH = register("common_potion_splash", () -> new UltimatePotionSplash(Rarity.COMMON, PotionType.COMMON));
        COMMON_POTION_LINGERING = register("common_potion_lingering", () -> new UltimatePotionLingering(Rarity.COMMON, PotionType.COMMON));
        ULTIMATE_POTION = register("ultimate_potion", () -> new UltimatePotionBase(Rarity.RARE, PotionType.ULTIMATE));
        ULTIMATE_POTION_SPLASH = register("ultimate_potion_splash", () -> new UltimatePotionSplash(Rarity.RARE, PotionType.ULTIMATE));
        ULTIMATE_POTION_LINGERING = register("ultimate_potion_lingering", () -> new UltimatePotionLingering(Rarity.RARE, PotionType.ULTIMATE));

        // 统一注册方块对应的 BlockItem
        EnigmaticBlocks.getBlockItemMap().forEach((id, itemSupplier) -> {
            Block block = BuiltInRegistries.BLOCK.getValue(id);
            registerWithId(id, () -> itemSupplier.apply(block));
        });

        // 登记启示录典籍可作为熔炉燃料燃烧（400 tick）
        FuelValueEvents.BUILD.register((builder, context) -> {
            builder.add(TATTERED_TOME, 400);
            builder.add(WITHERED_TOME, 400);
            builder.add(CORRUPTED_TOME, 400);
        });

        // 统一登记圣石列表，便于冷却与唯一性校验
        SPELLSTONES.add(ANGEL_BLESSING);
        SPELLSTONES.add(GOLEM_HEART);
        SPELLSTONES.add(OCEAN_STONE);
        SPELLSTONES.add(BLAZING_CORE);
        SPELLSTONES.add(EYE_OF_NEBULA);
        SPELLSTONES.add(VOID_PEARL);
        SPELLSTONES.add(THE_CUBE);
        SPELLSTONES.add(ENIGMATIC_ITEM);
    }

    private static final ThreadLocal<ResourceKey<Item>> PENDING_ITEM_KEY = new ThreadLocal<>();

    public static Item.Properties attachPendingId(Item.Properties props) {
        ResourceKey<Item> key = PENDING_ITEM_KEY.get();
        if (key != null) {
            props.setId(key);
        }
        return props;
    }

    private static <T extends Item> T register(String name, Supplier<T> supplier) {
        return registerWithId(EnigmaticLegacy.id(name), supplier);
    }

    private static <T extends Item> T registerWithId(Identifier id, Supplier<T> supplier) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        PENDING_ITEM_KEY.set(key);
        T item;
        try {
            item = supplier.get();
        } finally {
            PENDING_ITEM_KEY.remove();
        }
        T registered = Registry.register(BuiltInRegistries.ITEM, key, item);
        if (registered instanceof TrinketCallback callback) {
            TrinketCallback.setCallback(registered, callback);
        }
        return registered;
    }
}
