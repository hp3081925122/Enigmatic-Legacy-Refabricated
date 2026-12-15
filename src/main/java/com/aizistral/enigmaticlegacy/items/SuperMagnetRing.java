package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import dev.emi.trinkets.api.SlotReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 错位之戒（超级磁力之戒）：瞬间将大范围内全部掉落物品传送并拾取进玩家背包。
 */
public class SuperMagnetRing extends MagnetRing {
    public static Omniconfig.IntParameter range;
    public static Omniconfig.BooleanParameter soundEnabled;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("SuperMagnetRing");

        range = builder
                .comment("The radius in which Dislocation Ring will collect items.")
                .min(1)
                .max(256)
                .getInt("Range", 16);

        soundEnabled = builder
                .comment("Whether or not Dislocation Ring should play sound effect when teleporting items to player.")
                .getBoolean("Sound", false);

        builder.popPrefix();
    }

    public SuperMagnetRing() {
        super(ItemBaseCurio.getDefaultProperties().rarity(Rarity.EPIC));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.superMagnetRing1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.superMagnetRing2", ChatFormatting.GOLD, range.getValue());
            ItemLoreHelper.addLocalizedString(list, invertShift.getValue()
                    ? "tooltip.enigmaticlegacy.superMagnetRing3_alt" : "tooltip.enigmaticlegacy.superMagnetRing3");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity living) {
        if (!(living instanceof Player player)) {
            return;
        }
        if ((invertShift.getValue() ? !living.isCrouching() : living.isCrouching()) || living.level().isClientSide) {
            return;
        }

        if (this.hasMagnetEffectsDisabled(player)) {
            return;
        }

        double x = living.getX();
        double y = living.getY() + 0.75;
        double z = living.getZ();

        List<ItemEntity> items = living.level().getEntitiesOfClass(ItemEntity.class,
                new AABB(x - range.getValue(), y - range.getValue(), z - range.getValue(),
                        x + range.getValue(), y + range.getValue(), z + range.getValue()));
        int pulled = 0;
        for (ItemEntity item : items) {
            if (this.canPullItem(item)) {
                if (pulled > 512) {
                    break;
                }

                if (!SuperpositionHandler.canPickStack(player, item.getItem())) {
                    continue;
                }

                item.setNoPickUpDelay();
                item.playerTouch(player);
                pulled++;
            }
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        return super.canEquip(stack, slot, entity) && !SuperpositionHandler.hasCurio(entity, EnigmaticItems.MAGNET_RING);
    }

    @Override
    protected boolean canPullItem(ItemEntity item) {
        return super.canPullItem(item);
    }
}
