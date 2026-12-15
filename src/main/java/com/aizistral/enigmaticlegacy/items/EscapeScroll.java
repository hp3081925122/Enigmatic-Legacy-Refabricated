package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 逃逸卷轴（死后代偿/免死传送卷轴）。
 */
public class EscapeScroll extends ItemBaseCurio {

    public EscapeScroll() {
        super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.RARE).stacksTo(1));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.escapeTome1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.escapeTome2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.escapeTome3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.escapeTome4");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }
}
