package com.aizistral.enigmaticlegacy.crafting;

import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticComponents;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.CosmicHeart;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * 隐藏配方处理器（支持非欧几里得立方、升华护符、邪术护符、宇宙卷轴，并继承护符定制数据）。
 */
public class HiddenRecipe extends CustomRecipe {
    public static final SimpleCraftingRecipeSerializer<HiddenRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(HiddenRecipe::new);
    static final Map<ItemStack[][], ItemStack> RECIPES = new HashMap<>();
    static final Entry<ItemStack[][], ItemStack> EMPTY = new Entry<>() {
        private final ItemStack[][] recipe = new ItemStack[][] {
                { ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY },
                { ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY },
                { ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY }
        };

        @Override
        public ItemStack[][] getKey() {
            return this.recipe;
        }

        @Override
        public ItemStack getValue() {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack setValue(ItemStack value) {
            throw new UnsupportedOperationException();
        }
    };

    public HiddenRecipe(CraftingBookCategory ctg) {
        super(ctg);
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider access) {
        if (inv.width() != 3 || inv.height() != 3) {
            return ItemStack.EMPTY;
        }

        ItemStack output = ItemStack.EMPTY;
        Optional<CustomData> amuletNBT = Optional.empty();

        recipes: for (Map.Entry<ItemStack[][], ItemStack> entry : RECIPES.entrySet()) {
            for (int r = 0; r < 3; r++) {
                for (int i = 0; i < 3; i++) {
                    ItemStack slotStack = inv.getItem(i, r);

                    if (slotStack.getItem() != entry.getKey()[r][i].getItem()) {
                        continue recipes;
                    } else if (slotStack.is(EnigmaticItems.ENIGMATIC_AMULET) || slotStack.is(EnigmaticItems.ASCENSION_AMULET)) {
                        CustomData custom = slotStack.get(EnigmaticComponents.LEGACY_DATA);
                        if (custom != null) {
                            amuletNBT = Optional.of(custom);
                        }
                    }
                }
            }

            output = entry.getValue().copy();
            if (amuletNBT.isPresent()) {
                output.set(EnigmaticComponents.LEGACY_DATA, amuletNBT.get());
            }
            break;
        }

        if (!OmniconfigHandler.isItemEnabled(output.getItem())) {
            output = ItemStack.EMPTY;
        }

        return output;
    }

    @Override
    public boolean matches(CraftingInput inv, Level world) {
        if (inv.width() != 3 || inv.height() != 3) {
            return false;
        }

        recipes: for (ItemStack[][] array : RECIPES.keySet()) {
            for (int r = 0; r < 3; r++) {
                for (int i = 0; i < 3; i++) {
                    ItemStack slotStack = inv.getItem(i, r);

                    if (slotStack.getItem() != array[r][i].getItem()) {
                        continue recipes;
                    } else if (RECIPES.get(array).is(EnigmaticItems.COSMIC_SCROLL)
                            && slotStack.getItem() instanceof CosmicHeart
                            && !ItemNBTHelper.getBoolean(slotStack, "isBelieverBlessed", false)) {
                        continue recipes;
                    }
                }
            }

            return true;
        }

        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider access) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EnigmaticRecipes.HIDDEN_SHAPED != null ? EnigmaticRecipes.HIDDEN_SHAPED : SERIALIZER;
    }

    public static void addRecipe(ItemStack output, ItemStack... inputs) {
        ItemStack[][] array = new ItemStack[][] {
                { inputs[0], inputs[1], inputs[2] },
                { inputs[3], inputs[4], inputs[5] },
                { inputs[6], inputs[7], inputs[8] }
        };
        RECIPES.put(array, output);
    }

    public static Entry<ItemStack[][], ItemStack> getRecipe(ResourceLocation output) {
        return RECIPES.entrySet().stream()
                .filter(entry -> BuiltInRegistries.ITEM.getKey(entry.getValue().getItem()).equals(output))
                .findFirst()
                .orElse(EMPTY);
    }
}
