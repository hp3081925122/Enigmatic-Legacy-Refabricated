package com.aizistral.enigmaticlegacy.objects;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticResourceConditions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * 配方启用状态条件辅助类，在 Fabric 1.21.1 下桥接至 EnigmaticResourceConditions.IsEnabledCondition。
 */
public class EnabledCondition {
    private static final ResourceLocation ID = EnigmaticLegacy.id("is_enabled");
    private final ResourceLocation item;

    public EnabledCondition(ResourceLocation item) {
        this.item = item;
    }

    public ResourceLocation getID() {
        return ID;
    }

    public boolean test() {
        if (this.item.toString().equals(EnigmaticLegacy.MODID + ":bonuswoolrecipes")) {
            return OmniconfigHandler.bonusWoolRecipesEnabled.getValue();
        }
        Item found = BuiltInRegistries.ITEM.getOptional(this.item).orElse(null);
        return OmniconfigHandler.isItemEnabled(found);
    }

    public EnigmaticResourceConditions.IsEnabledCondition toResourceCondition() {
        return new EnigmaticResourceConditions.IsEnabledCondition(this.item);
    }
}
