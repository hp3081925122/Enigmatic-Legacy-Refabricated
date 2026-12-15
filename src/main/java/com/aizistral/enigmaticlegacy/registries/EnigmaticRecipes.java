package com.aizistral.enigmaticlegacy.registries;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.crafting.BindToPlayerRecipe;
import com.aizistral.enigmaticlegacy.crafting.BlessedShapedRecipe;
import com.aizistral.enigmaticlegacy.crafting.CursedShapedRecipe;
import com.aizistral.enigmaticlegacy.crafting.EnchantmentTransposingRecipe;
import com.aizistral.enigmaticlegacy.crafting.HiddenRecipe;
import com.aizistral.enigmaticlegacy.crafting.MendingMixtureRepairRecipe;
import com.aizistral.enigmaticlegacy.crafting.OblivionStoneCombineRecipe;
import com.aizistral.enigmaticlegacy.crafting.ShapelessNoReturnRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 模组自定义配方序列化器注册表。
 */
public class EnigmaticRecipes {
    public static RecipeSerializer<MendingMixtureRepairRecipe> MENDING_MIXTURE_REPAIR;
    public static RecipeSerializer<EnchantmentTransposingRecipe> ENCHANTMENT_TRANSPOSING;
    public static RecipeSerializer<OblivionStoneCombineRecipe> OBLIVION_STONE_COMBINE;
    public static RecipeSerializer<BindToPlayerRecipe> BIND_TO_PLAYER;
    public static RecipeSerializer<HiddenRecipe> HIDDEN_SHAPED;
    public static RecipeSerializer<ShapelessNoReturnRecipe> SHAPELESS_NO_RETURN;
    public static RecipeSerializer<CursedShapedRecipe> CURSED_SHAPED;
    public static RecipeSerializer<BlessedShapedRecipe> BLESSED_SHAPED;

    private static boolean initialized = false;

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        MENDING_MIXTURE_REPAIR = register("mending_mixture_repair", MendingMixtureRepairRecipe.SERIALIZER);
        ENCHANTMENT_TRANSPOSING = register("enchantment_transposing", EnchantmentTransposingRecipe.SERIALIZER);
        OBLIVION_STONE_COMBINE = register("void_stone_combine", OblivionStoneCombineRecipe.SERIALIZER);
        BIND_TO_PLAYER = register("bind_to_player", BindToPlayerRecipe.SERIALIZER);
        HIDDEN_SHAPED = register("crafting_shaped_hidden", HiddenRecipe.SERIALIZER);
        SHAPELESS_NO_RETURN = register("shapeless_no_return_craft", new ShapelessNoReturnRecipe.Serializer());
        CURSED_SHAPED = register("crafting_shaped_cursed", new CursedShapedRecipe.Serializer());
        BLESSED_SHAPED = register("crafting_shaped_blessed", new BlessedShapedRecipe.Serializer());
    }

    private static <T extends RecipeSerializer<?>> T register(String id, T serializer) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, EnigmaticLegacy.id(id), serializer);
    }
}
