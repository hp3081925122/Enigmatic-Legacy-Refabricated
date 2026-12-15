package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.google.common.base.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 灵魂罗盘：在服务端同步最近灵魂水晶坐标，指针动画由第 7 阶段客户端模型属性驱动。
 */
public class SoulCompass extends ItemBase implements ICursed {
    @Nullable
    private BlockPos nearestCrystal;
    private Runnable onCrystalChangedCallback;

    public SoulCompass() {
        super(getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1).fireResistant());
    }

    public void setOnCrystalChangedCallback(Runnable callback) {
        this.onCrystalChangedCallback = callback;
    }

    public void setNearestCrystal(@Nullable BlockPos nearestCrystal) {
        if (!Objects.equal(this.nearestCrystal, nearestCrystal)) {
            this.nearestCrystal = nearestCrystal;
            if (this.onCrystalChangedCallback != null) {
                this.onCrystalChangedCallback.run();
            }
        }
    }

    @Nullable
    public BlockPos getNearestCrystal() {
        return this.nearestCrystal;
    }

    public float getAngle(BlockPos one, BlockPos two) {
        float angle = (float) Math.toDegrees(Math.atan2(one.getZ() - two.getZ(), one.getX() - two.getX()));
        if (angle < 0) {
            angle += 360;
        }
        return angle;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.soulCompass1");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        ItemLoreHelper.indicateCursedOnesOnly(list);
    }
}
