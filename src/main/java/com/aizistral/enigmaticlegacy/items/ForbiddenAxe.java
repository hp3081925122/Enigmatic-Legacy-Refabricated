package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.EnigmaticEnchantmentHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseTool;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 刽子手之斧：高攻速高伤害的斩首兵器，基础斩首率与抢夺加成受配置与饰品抢夺等级共同影响。
 */
public class ForbiddenAxe extends SwordItem implements ICreativeTabMember {
    public static Omniconfig.PerhapsParameter beheadingBase;
    public static Omniconfig.PerhapsParameter beheadingBonus;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("ForbiddenAxe");

        beheadingBase = builder
                .comment("Default chance to behead an enemy with Axe of Executioner. Defined as percentage.")
                .max(100)
                .getPerhaps("BeheadingBase", 10);

        beheadingBonus = builder
                .comment("Bonus percantage to beheading chance from each Looting level applied to Axe of Executioner.")
                .max(100)
                .getPerhaps("BeheadingBonus", 5);

        builder.popPrefix();
    }

    public ForbiddenAxe() {
        super(EnigmaticMaterials.FORBIDDEN_AXE, ItemBaseTool.getDefaultProperties()
                .durability(2000)
                .rarity(Rarity.EPIC)
                .fireResistant()
                .attributes(SwordItem.createAttributes(EnigmaticMaterials.FORBIDDEN_AXE, 6, -2.4F)));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxe1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxe2", ChatFormatting.GOLD, beheadingBonus.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxe3");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        int looting = 0;

        if (context.registries() != null) {
            looting = EnigmaticEnchantmentHelper.getEnchantmentLevel(Enchantments.LOOTING, stack);
        }

        Player clientPlayer = EnigmaticRuntimeHooks.getClientPlayer.get();
        if (clientPlayer != null) {
            looting += SuperpositionHandler.getCurioLootingLevel(clientPlayer);
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.forbiddenAxeBeheadingChance", ChatFormatting.GOLD,
                (beheadingBase.getValue().asPercentage() + (beheadingBonus.getValue().asPercentage() * looting)) + "%");
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState blockIn) {
        return false;
    }

    @Override
    public @Nullable CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }
}
