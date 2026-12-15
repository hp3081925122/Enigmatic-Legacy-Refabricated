package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.brewing.ComplexBrewingRecipe;
import com.aizistral.enigmaticlegacy.brewing.EnigmaticBrewingRegistry;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.objects.AdvancedPotion;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticPotions;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import com.aizistral.enigmaticlegacy.brewing.BrewingStackIngredient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 进阶药水系统辅助工具（1.21.1 使用 PotionContents 组件替代 PotionUtils，并完整注册 43 条高阶药水配方）。
 */
public class PotionHelper {

    public static int getColor(ItemStack stack) {
        if (PotionHelper.isAdvancedPotion(stack)) {
            List<MobEffectInstance> effects = PotionHelper.getEffects(stack);
            if (effects != null && !effects.isEmpty()) {
                return PotionContents.getColorOptional(effects).orElse(PotionContents.BASE_POTION_COLOR);
            }
        }
        return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor();
    }

    public static boolean isAdvancedPotion(ItemStack stack) {
        return ItemNBTHelper.verifyExistance(stack, "EnigmaticPotion");
    }

    public static List<MobEffectInstance> getEffects(ItemStack stack) {
        if (PotionHelper.isAdvancedPotion(stack)) {
            AdvancedPotion potion = PotionHelper.getAdvancedPotion(ItemNBTHelper.getString(stack, "EnigmaticPotion", "nothing"));
            if (potion != null) {
                return potion.getEffects();
            }
        }
        return new ArrayList<>();
    }

    public static AdvancedPotion getAdvancedPotion(ItemStack stack) {
        if (PotionHelper.isAdvancedPotion(stack)) {
            return PotionHelper.getAdvancedPotion(ItemNBTHelper.getString(stack, "EnigmaticPotion", "nothing"));
        }
        return EnigmaticRuntimeHooks.getAdvancedPotionById.apply("empty");
    }

    public static ItemStack setAdvancedPotion(ItemStack stack, AdvancedPotion potion) {
        if (potion != null) {
            ItemNBTHelper.setString(stack, "EnigmaticPotion", potion.getId());
        }
        return stack;
    }

    public static ItemStack setAdvancedPotion(ItemStack stack, String id) {
        ItemNBTHelper.setString(stack, "EnigmaticPotion", id);
        return stack;
    }

    public static AdvancedPotion getAdvancedPotion(String identifier) {
        return EnigmaticRuntimeHooks.getAdvancedPotionById.apply(identifier);
    }

    public static HashMap<BrewingStackIngredient, BrewingStackIngredient> constructIngredientMap(BrewingStackIngredient... ingredients) {
        HashMap<BrewingStackIngredient, BrewingStackIngredient> returnMap = new HashMap<>();

        if (ingredients.length % 2 != 0) {
            throw new IllegalArgumentException("Uneven number of ingredients passed. This must not be!");
        }

        for (int counter = 0; counter < ingredients.length; counter += 2) {
            returnMap.put(ingredients[counter], ingredients[counter + 1]);
        }

        return returnMap;
    }

    public static ItemStack createAdvancedPotion(Item item, AdvancedPotion potion) {
        return PotionHelper.setAdvancedPotion(new ItemStack(item), potion);
    }

    public static ItemStack createVanillaPotion(Item item, Holder<Potion> potion) {
        return PotionContents.createItemStack(item, potion);
    }

    public static void registerCommonPotions() {
        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.AWKWARD)),
                        BrewingStackIngredient.of(Items.QUARTZ)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.REDSTONE)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.GLOWSTONE_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.STRONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.AWKWARD)),
                        BrewingStackIngredient.of(Items.QUARTZ),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.REDSTONE),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_HASTE)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.GLOWSTONE_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.STRONG_HASTE)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.STRONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.AWKWARD)),
                        BrewingStackIngredient.of(Items.QUARTZ),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.REDSTONE),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_HASTE)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.HASTE)),
                        BrewingStackIngredient.of(Items.GLOWSTONE_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.STRONG_HASTE)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.STRONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.MUNDANE)),
                        BrewingStackIngredient.of(Items.BLAZE_ROD)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.REDSTONE)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.MUNDANE)),
                        BrewingStackIngredient.of(Items.BLAZE_ROD),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.REDSTONE),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.MUNDANE)),
                        BrewingStackIngredient.of(Items.BLAZE_ROD),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.REDSTONE),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_MOLTEN_HEART)
        ));
    }

    public static void registerBasicUltimatePotions() {
        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_NIGHT_VISION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_NIGHT_VISION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_INVISIBILITY)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_INVISIBILITY)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_FIRE_RESISTANCE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_HEALING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HEALING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_HARMING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HARMING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_SLOW_FALLING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTMATE_SLOW_FALLING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_WEAKNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WEAKNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_WATER_BREATHING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WATER_BREATHING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_STRENGTH)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_STRENGTH)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_STRENGTH)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_LEAPING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_LEAPING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_LEAPING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_SWIFTNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_SWIFTNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SWIFTNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_SLOWNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_SLOWNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SLOWNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_TURTLE_MASTER)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_TURTLE_MASTER)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_POISON)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_POISON)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_POISON)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.LONG_REGENERATION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_REGENERATION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_REGENERATION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_HASTE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.STRONG_HASTE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)
        ));
    }

    public static void registerSplashUltimatePotions() {
        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_NIGHT_VISION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_NIGHT_VISION)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_NIGHT_VISION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_INVISIBILITY)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_INVISIBILITY)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_INVISIBILITY)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_FIRE_RESISTANCE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_HEALING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HEALING)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HEALING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_HARMING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HARMING)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HARMING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_SLOW_FALLING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTMATE_SLOW_FALLING)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTMATE_SLOW_FALLING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_WEAKNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WEAKNESS)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WEAKNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_WATER_BREATHING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WATER_BREATHING)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WATER_BREATHING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_STRENGTH)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_STRENGTH)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_STRENGTH)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_STRENGTH)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_LEAPING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_LEAPING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_LEAPING)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_LEAPING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_SWIFTNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_SWIFTNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SWIFTNESS)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SWIFTNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_SLOWNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_SLOWNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SLOWNESS)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SLOWNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_TURTLE_MASTER)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_TURTLE_MASTER)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_POISON)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_POISON)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_POISON)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_POISON)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_REGENERATION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_REGENERATION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_REGENERATION)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_REGENERATION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_HASTE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.STRONG_HASTE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HASTE)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)
        ));
    }

    public static void registerLingeringUltimatePotions() {
        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_NIGHT_VISION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_NIGHT_VISION)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_NIGHT_VISION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_INVISIBILITY)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_INVISIBILITY)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_INVISIBILITY)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_FIRE_RESISTANCE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_HEALING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HEALING)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_HEALING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_HARMING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HARMING)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_HARMING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_SLOW_FALLING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTMATE_SLOW_FALLING)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTMATE_SLOW_FALLING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_WEAKNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WEAKNESS)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_WEAKNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_WATER_BREATHING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WATER_BREATHING)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_WATER_BREATHING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_STRENGTH)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_STRENGTH)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_STRENGTH)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_STRENGTH)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_LEAPING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_LEAPING)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_LEAPING)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_LEAPING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_SWIFTNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_SWIFTNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SWIFTNESS)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_SWIFTNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_SLOWNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_SLOWNESS)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SLOWNESS)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_SLOWNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_TURTLE_MASTER)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_TURTLE_MASTER)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_POISON)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_POISON)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_POISON)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_POISON)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_REGENERATION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_REGENERATION)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_REGENERATION)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_REGENERATION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_HASTE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.STRONG_HASTE)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HASTE)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        BrewingStackIngredient.of(EnigmaticItems.ASTRAL_DUST),
                        BrewingStackIngredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)),
                        BrewingStackIngredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)
        ));
    }
}
