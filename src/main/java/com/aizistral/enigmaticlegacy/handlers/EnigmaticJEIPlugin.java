package com.aizistral.enigmaticlegacy.handlers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.IHidden;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;

/**
 * JEI 运行时隐藏物品插件：从 JEI 检索面板中移除所有实现 IHidden 接口的隐藏物品。
 */
@JeiPlugin
public class EnigmaticJEIPlugin implements IModPlugin {
    private static final ResourceLocation ID = EnigmaticLegacy.id("common_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        // 无需额外物品成分注册
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        IIngredientManager manager = registration.getIngredientManager();
        Collection<ItemStack> ingredients = manager.getAllIngredients(VanillaTypes.ITEM_STACK);
        Collection<ItemStack> removals = new ArrayList<>();

        for (ItemStack stack : ingredients) {
            if (stack != null && stack.getItem() instanceof IHidden) {
                removals.add(stack);
            }
        }

        if (!removals.isEmpty()) {
            manager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, removals);
        }
    }
}
