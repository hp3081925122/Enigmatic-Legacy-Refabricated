package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 邪恶锭：由邪恶精华凝炼而成的恶念金属锭（第 6 阶段 ItemEntity Mixin 挂载免疫爆炸损毁）。
 */
public class EvilIngot extends ItemBase implements ICursed {

    public EvilIngot() {
        super(getDefaultProperties().rarity(Rarity.EPIC).stacksTo(8).fireResistant());
    }

    public boolean canBeHurtBy(DamageSource source) {
        return !SuperpositionHandler.isExplosion(source);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.indicateCursedOnesOnly(list);
    }
}
