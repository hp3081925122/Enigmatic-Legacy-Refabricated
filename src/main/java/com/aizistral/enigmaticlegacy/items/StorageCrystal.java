package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.items.IPermanentCrystal;
import com.aizistral.enigmaticlegacy.helpers.ExperienceHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Collection;

/**
 * 存储水晶：死亡时自动收纳玩家全部掉落物与部分经验，触碰或拾取时完整归还至原背包槽位。
 */
public class StorageCrystal extends ItemBase implements IPermanentCrystal {

    public StorageCrystal() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1).fireResistant());
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return null;
    }

    public ItemStack storeDropsOnCrystal(Collection<ItemEntity> drops, Player player, @Nullable ItemStack embeddedSoulCrystal) {
        ItemStack crystal = new ItemStack(this);

        int[] counterBox = {0};
        ItemNBTHelper.updateNBT(crystal, crystalNBT -> {
            int counter = 0;
            for (ItemEntity drop : drops) {
                ItemStack dropStack = drop.getItem();
                if (!dropStack.isEmpty()) {
                    Tag saved = dropStack.save(player.registryAccess());
                    crystalNBT.put("storedStack" + counter, saved);
                    counter++;
                }
            }

            if (embeddedSoulCrystal != null && !embeddedSoulCrystal.isEmpty()) {
                Tag savedSoul = embeddedSoulCrystal.save(player.registryAccess());
                crystalNBT.put("embeddedSoul", savedSoul);
            }

            counterBox[0] = counter;
        });

        ItemNBTHelper.setInt(crystal, "storedStacks", counterBox[0]);

        int exp = ExperienceHelper.getPlayerXP(player);
        ExperienceHelper.drainPlayerXP(player, exp);

        ItemNBTHelper.setInt(crystal, "storedXP", (int) (exp * EnigmaticAmulet.savedXPFraction.getValue()));
        ItemNBTHelper.setBoolean(crystal, "isStored", true);

        return crystal;
    }

    public ItemStack retrieveDropsFromCrystal(ItemStack crystal, Player player, @Nullable ItemStack retrieveSoul) {
        CompoundTag crystalNBT = ItemNBTHelper.getNBT(crystal);
        int counter = crystalNBT.getInt("storedStacks") - 1;
        int exp = crystalNBT.getInt("storedXP");

        ItemNBTHelper.updateNBT(crystal, mutable -> {
            for (int c = counter; c >= 0; c--) {
                CompoundTag nbt = mutable.getCompound("storedStack" + c);
                ItemStack stack = ItemStack.parseOptional(player.registryAccess(), nbt);
                if (!stack.isEmpty() && !player.getInventory().add(stack)) {
                    ItemEntity drop = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack);
                    player.level().addFreshEntity(drop);
                }
                mutable.remove("storedStack" + c);
            }
        });

        ExperienceHelper.addPlayerXP(player, exp);

        if (retrieveSoul != null) {
            EnigmaticItems.SOUL_CRYSTAL.retrieveSoulFromCrystal(player, retrieveSoul);
        } else {
            player.level().playSound(null, BlockPos.containing(player.position()), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.0f);
        }

        ItemNBTHelper.setBoolean(crystal, "isStored", false);
        ItemNBTHelper.setInt(crystal, "storedStacks", 0);
        ItemNBTHelper.setInt(crystal, "storedXP", 0);

        return crystal;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
        playerIn.startUsingItem(handIn);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, playerIn.getItemInHand(handIn));
    }
}
