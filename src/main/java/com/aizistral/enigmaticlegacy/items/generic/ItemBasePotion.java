package com.aizistral.enigmaticlegacy.items.generic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 模组自定义瓶装饮用药水基类。
 */
public abstract class ItemBasePotion extends ItemBase {

    public ItemBasePotion() {
        this(getDefaultProperties().stacksTo(1));
    }

    public ItemBasePotion(Properties props) {
        super(props);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity living) {
        if (living instanceof Player player) {
            this.onConsumed(worldIn, player, stack);

            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
            }

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);

                if (stack.isEmpty()) {
                    return new ItemStack(Items.GLASS_BOTTLE);
                }

                player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
            }
        }

        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
        if (this.canDrink(worldIn, playerIn, playerIn.getItemInHand(handIn))) {
            playerIn.startUsingItem(handIn);
            return super.use(worldIn, playerIn, handIn);
        }
        return InteractionResultHolder.pass(playerIn.getItemInHand(handIn));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    public boolean canDrink(Level world, Player player, ItemStack potion) {
        return true;
    }

    public void onConsumed(Level worldIn, Player player, ItemStack potion) {
        // 留空由子类按需覆写
    }
}
