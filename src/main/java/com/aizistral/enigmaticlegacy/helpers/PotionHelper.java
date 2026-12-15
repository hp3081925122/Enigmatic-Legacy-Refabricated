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
import net.minecraft.world.item.crafting.Ingredient;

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
                return PotionContents.getColor(effects);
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

    public static HashMap<Ingredient, Ingredient> constructIngredientMap(Ingredient... ingredients) {
        HashMap<Ingredient, Ingredient> returnMap = new HashMap<>();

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
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.AWKWARD)),
                        Ingredient.of(Items.QUARTZ)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.REDSTONE)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.GLOWSTONE_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.STRONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.AWKWARD)),
                        Ingredient.of(Items.QUARTZ),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.REDSTONE),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_HASTE)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.GLOWSTONE_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.STRONG_HASTE)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.STRONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.AWKWARD)),
                        Ingredient.of(Items.QUARTZ),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.REDSTONE),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_HASTE)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.HASTE)),
                        Ingredient.of(Items.GLOWSTONE_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.STRONG_HASTE)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.STRONG_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.MUNDANE)),
                        Ingredient.of(Items.BLAZE_ROD)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.MOLTEN_HEART)),
                        Ingredient.of(Items.REDSTONE)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.MUNDANE)),
                        Ingredient.of(Items.BLAZE_ROD),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.MOLTEN_HEART)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.MOLTEN_HEART)),
                        Ingredient.of(Items.REDSTONE),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.MUNDANE)),
                        Ingredient.of(Items.BLAZE_ROD),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.MOLTEN_HEART)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.MOLTEN_HEART)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.MOLTEN_HEART)),
                        Ingredient.of(Items.REDSTONE),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_MOLTEN_HEART)
        ));
    }

    public static void registerBasicUltimatePotions() {
        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_NIGHT_VISION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_NIGHT_VISION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_INVISIBILITY)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_INVISIBILITY)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_FIRE_RESISTANCE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_HEALING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HEALING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_HARMING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HARMING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_SLOW_FALLING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTMATE_SLOW_FALLING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_WEAKNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WEAKNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_WATER_BREATHING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WATER_BREATHING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_STRENGTH)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_STRENGTH)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_STRENGTH)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_LEAPING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_LEAPING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_LEAPING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_SWIFTNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_SWIFTNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SWIFTNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_SLOWNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_SLOWNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SLOWNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_TURTLE_MASTER)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_TURTLE_MASTER)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_POISON)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_POISON)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_POISON)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.LONG_REGENERATION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.POTION, Potions.STRONG_REGENERATION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_REGENERATION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_HASTE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.STRONG_HASTE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)
        ));
    }

    public static void registerSplashUltimatePotions() {
        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_NIGHT_VISION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_NIGHT_VISION)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_NIGHT_VISION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_INVISIBILITY)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_INVISIBILITY)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_INVISIBILITY)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_FIRE_RESISTANCE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_HEALING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HEALING)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HEALING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_HARMING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HARMING)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HARMING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_SLOW_FALLING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTMATE_SLOW_FALLING)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTMATE_SLOW_FALLING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_WEAKNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WEAKNESS)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WEAKNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_WATER_BREATHING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_WATER_BREATHING)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WATER_BREATHING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_STRENGTH)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_STRENGTH)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_STRENGTH)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_STRENGTH)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_LEAPING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_LEAPING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_LEAPING)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_LEAPING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_SWIFTNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_SWIFTNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SWIFTNESS)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SWIFTNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_SLOWNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_SLOWNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_SLOWNESS)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SLOWNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_TURTLE_MASTER)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_TURTLE_MASTER)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_POISON)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_POISON)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_POISON)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_POISON)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.LONG_REGENERATION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.SPLASH_POTION, Potions.STRONG_REGENERATION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_REGENERATION)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_REGENERATION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_HASTE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.STRONG_HASTE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_HASTE)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_SPLASH, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)),
                        Ingredient.of(Items.GUNPOWDER)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)
        ));
    }

    public static void registerLingeringUltimatePotions() {
        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_NIGHT_VISION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_NIGHT_VISION)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_NIGHT_VISION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_INVISIBILITY)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_INVISIBILITY)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_INVISIBILITY)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_FIRE_RESISTANCE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_FIRE_RESISTANCE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_HEALING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HEALING)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_HEALING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_HARMING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HARMING)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_HARMING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_SLOW_FALLING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTMATE_SLOW_FALLING)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTMATE_SLOW_FALLING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_WEAKNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WEAKNESS)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_WEAKNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_WATER_BREATHING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_WATER_BREATHING)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_WATER_BREATHING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_STRENGTH)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_STRENGTH)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_STRENGTH)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_STRENGTH)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_LEAPING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_LEAPING)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_LEAPING)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_LEAPING)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_SWIFTNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_SWIFTNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SWIFTNESS)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_SWIFTNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_SLOWNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_SLOWNESS)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_SLOWNESS)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_SLOWNESS)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_TURTLE_MASTER)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_TURTLE_MASTER)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_TURTLE_MASTER)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_POISON)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_POISON)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_POISON)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_POISON)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.LONG_REGENERATION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createVanillaPotion(Items.LINGERING_POTION, Potions.STRONG_REGENERATION)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_REGENERATION)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_REGENERATION)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_HASTE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.STRONG_HASTE)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_HASTE)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_HASTE)
        ));

        EnigmaticBrewingRegistry.addRecipe(new ComplexBrewingRecipe(
                constructIngredientMap(
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.COMMON_POTION_LINGERING, EnigmaticPotions.LONG_MOLTEN_HEART)),
                        Ingredient.of(EnigmaticItems.ASTRAL_DUST),
                        Ingredient.of(createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_SPLASH, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)),
                        Ingredient.of(Items.DRAGON_BREATH)
                ),
                createAdvancedPotion(EnigmaticItems.ULTIMATE_POTION_LINGERING, EnigmaticPotions.ULTIMATE_MOLTEN_HEART)
        ));
    }
}
