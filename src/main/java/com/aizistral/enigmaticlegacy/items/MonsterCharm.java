package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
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
 * 弑魔徽章（怪物魔咒）：提升对亡灵与敌对生物的伤害，提供 +1 抢夺等级及双倍经验掉落。
 */
public class MonsterCharm extends ItemBaseCurio {
    public static Omniconfig.PerhapsParameter undeadDamageBonus;
    public static Omniconfig.PerhapsParameter hostileDamageBonus;
    public static Omniconfig.BooleanParameter bonusLootingEnabled;
    public static Omniconfig.BooleanParameter doubleXPEnabled;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("MonsterCharm");

        undeadDamageBonus = builder
                .comment("Damage bonus against undead enemies for Emblem of Monster Slayer. Defined as percentage.")
                .max(1000)
                .getPerhaps("UndeadDamage", 25);

        hostileDamageBonus = builder
                .comment("Damage bonus against agressive creatures for Emblem of Monster Slayer. Defined as percentage.")
                .max(1000)
                .getPerhaps("HostileDamage", 10);

        bonusLootingEnabled = builder
                .comment("Whether or not Emblem of Monster Slayer should provide +1 Looting Level.")
                .getBoolean("BonusLooting", true);

        doubleXPEnabled = builder
                .comment("Whether or not Emblem of Monster Slayer should provide double experience drop from monsters.")
                .getBoolean("DoubleXP", true);

        builder.popPrefix();
    }

    public float bonusXPModifier = 2.0F;

    public MonsterCharm() {
        super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.EPIC));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.monsterCharm1", ChatFormatting.GOLD, undeadDamageBonus.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.monsterCharm2", ChatFormatting.GOLD, hostileDamageBonus.getValue().asPercentage() + "%");
            if (bonusLootingEnabled.getValue()) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.monsterCharm3");
            }
            if (doubleXPEnabled.getValue()) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.monsterCharm4");
            }
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    /**
     * 供第 6 阶段抢夺加成与伤害计算读取额外抢夺等级。
     */
    public int getLootingBonus() {
        return 1;
    }
}
