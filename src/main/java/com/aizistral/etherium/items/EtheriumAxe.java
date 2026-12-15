package com.aizistral.etherium.items;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.helpers.AOEMiningHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import com.aizistral.etherium.core.EtheriumUtil;
import com.aizistral.etherium.core.IEtheriumTool;
import com.google.common.collect.Sets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 以太战斧：破坏木头类方块时触发垂直立方体范围砍伐与掘进。
 */
public class EtheriumAxe extends AxeItem implements IEtheriumTool, ICreativeTabMember {
    public Set<TagKey<Block>> effectiveTags;

    public EtheriumAxe() {
        super(
                EnigmaticMaterials.ETHERIUM.toToolMaterial(),
                10.0F,
                -3.2F,
                EtheriumUtil.defaultProperties(EtheriumAxe.class).fireResistant()
        );
        this.effectiveTags = Sets.newHashSet();
        this.effectiveTags.add(BlockTags.MINEABLE_WITH_AXE);
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flagIn) {
        if (this.getConfig().getAxeMiningVolume() == -1) {
            return;
        }

        List<Component> list = new ArrayList<>();
        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumAxe1", ChatFormatting.GOLD,
                    this.getConfig().getAxeMiningVolume() + this.getConfig().getAOEBoost(EnigmaticRuntimeHooks.getClientPlayer.get()));
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

            if (!this.getConfig().disableAOEShiftInhibition()) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumAxe2");
            }
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.etheriumAxe3");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        if (!this.areaEffectsAllowed(stack)) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.aoeDisabled");
        }
        list.forEach(tooltipAdder);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity entityLiving) {
        if (entityLiving instanceof Player player && this.areaEffectsEnabled(player, stack) && this.isCorrectToolForDrops(stack, state)
                && !world.isClientSide() && this.getConfig().getAxeMiningVolume() != -1) {
            Direction face = Direction.UP;
            int volume = this.getConfig().getAxeMiningVolume() + this.getConfig().getAOEBoost(player);

            AOEMiningHelper.harvestCube(world, player, face, pos.offset(0, (volume - 1) / 2, 0),
                    (s) -> this.isCorrectToolForDrops(stack, s), volume, volume, true, pos, stack,
                    (objPos, objState) -> stack.hurtAndBreak(1, entityLiving, entityLiving.getEquipmentSlotForItem(stack)));
        }

        return super.mineBlock(stack, world, state, pos, entityLiving);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState blockIn) {
        return super.isCorrectToolForDrops(stack, blockIn) || this.hasAnyTag(blockIn, this.effectiveTags);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return !this.hasAnyTag(state, this.effectiveTags) ? super.getDestroySpeed(stack, state) : EnigmaticMaterials.ETHERIUM.getSpeed();
    }

    protected boolean hasAnyTag(BlockState state, Set<TagKey<Block>> tags) {
        return tags.stream().anyMatch(tag -> this.hasTag(state, tag));
    }

    protected boolean hasTag(BlockState state, TagKey<Block> tag) {
        return state.is(tag);
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (player.isCrouching()) {
            this.toggleAreaEffects(player, stack);
            return InteractionResult.SUCCESS;
        } else {
            return super.use(world, player, hand);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null && context.getPlayer().isCrouching()) {
            return this.use(context.getLevel(), context.getPlayer(), context.getHand());
        } else {
            return super.useOn(context);
        }
    }
}
