package com.aizistral.enigmaticlegacy.items.generic;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 模组基础食物物品基类。
 */
public abstract class ItemBaseFood extends ItemBase {

    public ItemBaseFood() {
        this(getDefaultProperties(), buildDefaultFood());
    }

    public ItemBaseFood(Properties props, FoodProperties food) {
        super(props.food(food));
    }

    public boolean canEat(Level world, Player player, ItemStack food) {
        return true;
    }

    public void onConsumed(Level worldIn, Player player, ItemStack food) {
        // 留空由子类按需覆写
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
        if (entityLiving instanceof Player player) {
            this.onConsumed(worldIn, player, stack);
        }
        return super.finishUsingItem(stack, worldIn, entityLiving);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
        if (this.canEat(worldIn, playerIn, playerIn.getItemInHand(handIn))) {
            return super.use(worldIn, playerIn, handIn);
        }
        return InteractionResultHolder.pass(playerIn.getItemInHand(handIn));
    }

    protected static FoodProperties buildDefaultFood() {
        return new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build();
    }
}
