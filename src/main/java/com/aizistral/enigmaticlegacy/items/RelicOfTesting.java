package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.items.IHidden;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/**
 * 隐藏调试遗物：开发者调试道具，重置法术石冷却/启示录点数/语音状态，并令苦力怕主动回避佩戴神秘护符的玩家。
 */
public class RelicOfTesting extends ItemBase implements IHidden {
    public Random lootRandomizer = new Random();

    public RelicOfTesting() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1));
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return null;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.relicOfTesting1");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        playerIn.startUsingItem(handIn);

        SuperpositionHandler.setSpellstoneCooldown(playerIn, 0);
        SuperpositionHandler.setPersistentInteger(playerIn, EnigmaticItems.TATTERED_TOME.persistantPointsTag, 0);

        ItemStack checkTag = playerIn.getInventory().offhand.get(0);
        if (!checkTag.isEmpty()) {
            playerIn.sendSystemMessage(Component.literal(ItemNBTHelper.getNBT(checkTag).getAsString()));
        }

        if (!worldIn.isClientSide) {
            TransientPlayerData.get(playerIn).setUnlockedNarrator(false);
            worldIn.broadcastEntityEvent(playerIn, (byte) 60);
        } else {
            playerIn.deathTime = 20;
        }

        playerIn.swing(handIn);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemstack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int itemSlot, boolean isSelected) {
        List<Creeper> list = world.getEntitiesOfClass(Creeper.class, SuperpositionHandler.getBoundingBoxAroundEntity(entity, 24D));

        for (Creeper creeper : list) {
            creeper.goalSelector.addGoal(1, new AvoidEntityGoal<>(creeper, Player.class,
                    (arg) -> arg instanceof Player && SuperpositionHandler.hasCurio(arg, EnigmaticItems.ENIGMATIC_AMULET),
                    6.0F, 1.0D, 1.2D, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test));

            if (creeper.getTarget() == entity) {
                creeper.setTarget(null);
            }
        }
    }
}
