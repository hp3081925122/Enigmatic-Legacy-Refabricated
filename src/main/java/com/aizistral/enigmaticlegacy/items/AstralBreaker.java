package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.IMultiblockMiningTool;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.config.EtheriumConfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.AOEMiningHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseTool;
import com.aizistral.enigmaticlegacy.packets.clients.PacketFlameParticles;
import com.aizistral.omniconfig.Configuration;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.Sets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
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
 * 星辰碎灭者（全能星辰工具）：支持镐/斧/铲/锄四合一挖掘、大范围开采与烈焰粒子特效。
 */
public class AstralBreaker extends ItemBaseTool implements IMultiblockMiningTool {
    public static Omniconfig.IntParameter miningRadius;
    public static Omniconfig.IntParameter miningDepth;

    public static Omniconfig.BooleanParameter flameParticlesToggle;

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("AstralBreaker");

        if (builder.config.getSidedType() != Configuration.SidedConfigType.CLIENT) {
            miningRadius = builder
                    .comment("The radius of Astral Breaker AOE mining. Set to -1 to disable the feature.")
                    .min(-1)
                    .max(128 - 1)
                    .getInt("MiningRadius", 3);

            miningDepth = builder
                    .comment("The depth of Astral Breaker AOE mining.")
                    .max(128 - 1)
                    .getInt("MiningDepth", 1);
        } else {
            flameParticlesToggle = builder
                    .comment("Whether or not flame particles should appear when the Astral Breaker breaks a block")
                    .getBoolean("FlameParticlesToggle", true);
        }

        builder.popPrefix();
    }

    public AstralBreaker() {
        super(4F, -2.8F, EnigmaticMaterials.ETHERIUM,
                ItemBaseTool.getDefaultProperties()
                        .durability(4000)
                        .rarity(Rarity.EPIC)
                        .fireResistant(),
                Sets.newHashSet(
                        BlockTags.MINEABLE_WITH_PICKAXE,
                        BlockTags.MINEABLE_WITH_AXE,
                        BlockTags.MINEABLE_WITH_SHOVEL,
                        BlockTags.MINEABLE_WITH_HOE
                ));
    }

    @SuppressWarnings("unused")
    private Item findTool(String name) {
        return SuperpositionHandler.findItem(EnigmaticLegacy.MODID, name);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.astralBreaker1", ChatFormatting.GOLD,
                    miningRadius.getValue() + EtheriumConfigHandler.instance().getAOEBoost(EnigmaticRuntimeHooks.getClientPlayer.get()),
                    miningDepth.getValue());
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.astralBreaker2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.astralBreaker3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.astralBreaker4");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        if (!this.areaEffectsAllowed(stack)) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.aoeDisabled");
        }
    }

    public void spawnFlameParticles(Level world, BlockPos pos) {
        if (world instanceof ServerLevel serverLevel) {
            EnigmaticNetwork.sendToNear(serverLevel, pos.getX(), pos.getY(), pos.getZ(), 128,
                    new PacketFlameParticles(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 18, true));
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity entityLiving) {
        if (!world.isClientSide) {
            this.spawnFlameParticles(world, pos);
        }

        if (entityLiving instanceof Player player && this.areaEffectsEnabled(player, stack) && this.isCorrectToolForDrops(state)
                && !world.isClientSide && miningRadius.getValue() != -1) {
            HitResult trace = AOEMiningHelper.calcRayTrace(world, player, ClipContext.Fluid.ANY);

            if (trace.getType() == HitResult.Type.BLOCK) {
                BlockHitResult blockTrace = (BlockHitResult) trace;
                Direction face = blockTrace.getDirection();

                AOEMiningHelper.harvestCube(world, player, face, pos, this::isCorrectToolForDrops,
                        miningRadius.getValue() + EtheriumConfigHandler.instance().getAOEBoost(player), miningDepth.getValue(), true, pos, stack,
                        (objPos, objState) -> {
                            stack.hurtAndBreak(1, entityLiving, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                            this.spawnFlameParticles(world, objPos);
                        });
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
