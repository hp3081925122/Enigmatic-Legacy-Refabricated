package com.aizistral.etherium.items;

import com.aizistral.enigmaticlegacy.config.EtheriumConfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.helpers.AOEMiningHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.etherium.core.EtheriumUtil;
import com.aizistral.etherium.items.generic.ItemEtheriumTool;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 以太镐：按朝向平面进行 3x3（可扩展）深度范围挖掘。
 */
public class EtheriumPickaxe extends ItemEtheriumTool {

    public EtheriumPickaxe() {
        super(1F, -2.8F, BlockTags.MINEABLE_WITH_PICKAXE,
                EtheriumUtil.defaultProperties(EtheriumPickaxe.class)
                        .durability((int) (EtheriumConfigHandler.instance().getToolMaterial().getUses() * 1.5))
                        .fireResistant());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (this.getConfig().getPickaxeMiningRadius() == -1) {
            return;
        }

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumPickaxe1", ChatFormatting.GOLD,
                    this.getConfig().getPickaxeMiningRadius() + this.getConfig().getAOEBoost(EnigmaticRuntimeHooks.getClientPlayer.get()),
                    this.getConfig().getPickaxeMiningDepth());
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

            if (!this.getConfig().disableAOEShiftInhibition()) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumPickaxe2");
            }
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumPickaxe3");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        if (!this.areaEffectsAllowed(stack)) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.aoeDisabled");
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity entityLiving) {
        if (entityLiving instanceof Player player && this.areaEffectsEnabled(player, stack) && this.isCorrectToolForDrops(state)
                && !world.isClientSide && this.getConfig().getPickaxeMiningRadius() != -1) {
            HitResult trace = AOEMiningHelper.calcRayTrace(world, player, ClipContext.Fluid.ANY);
            if (trace.getType() == HitResult.Type.BLOCK) {
                BlockHitResult blockTrace = (BlockHitResult) trace;
                Direction face = blockTrace.getDirection();

                AOEMiningHelper.harvestCube(world, player, face, pos, this::isCorrectToolForDrops,
                        this.getConfig().getPickaxeMiningRadius() + this.getConfig().getAOEBoost(player),
                        this.getConfig().getPickaxeMiningDepth(), true, pos, stack,
                        (objPos, objState) -> stack.hurtAndBreak(1, entityLiving, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND)));
            }
        }

        return super.mineBlock(stack, world, state, pos, entityLiving);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (player.isCrouching()) {
            this.toggleAreaEffects(player, stack);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
        } else {
            return super.use(world, player, hand);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null && context.getPlayer().isCrouching()) {
            return this.use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
        } else {
            return super.useOn(context);
        }
    }
}
