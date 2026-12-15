package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.items.IBindable;
import com.aizistral.enigmaticlegacy.api.materials.EnigmaticMaterials;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBaseCurio;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.packets.server.PacketUpdateElytraBoosting;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 威严之翼（神秘鞘翅）：可同时装备在胸甲槽或饰品背饰槽中（通过 Fabric EntityElytraEvents 生效），并支持空格喷射加速与龙息粒子尾迹。
 */
public class EnigmaticElytra extends ItemBaseCurio implements IBindable {
    private static boolean isBoosting;

    public EnigmaticElytra() {
        super(ItemBaseCurio.getDefaultProperties()
                .durability(5000)
                .fireResistant()
                .rarity(Rarity.EPIC)
                .repairable(EnigmaticMaterials.ETHERIUM.getRepairItems())
                .component(DataComponents.GLIDER, Unit.INSTANCE)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
                        .build()));
        DispenserBlock.registerBehavior(this, EquipmentDispenseItemBehavior.INSTANCE);
    }

    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_ELYTRA;
    }

    public Holder<SoundEvent> getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_ELYTRA;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticElytra1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticElytra2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.enigmaticElytra3");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (entity instanceof Player player && player.level().isClientSide()) {
            this.handleBoosting(player);
        }

        int ticks = entity.getFallFlyingTicks();
        if (ticks > 0 && entity.isFallFlying()) {
            this.elytraFlightTick(stack, entity, ticks);
        }
    }

    @Environment(EnvType.CLIENT)
    private void handleBoosting(Player player) {
        if (EnigmaticRuntimeHooks.getClientPlayer.get() != player) {
            return;
        }

        if (Minecraft.getInstance().options.keyJump.isDown() && this.boostPlayer(player)) {
            if (!isBoosting) {
                isBoosting = true;
                EnigmaticNetwork.sendToServer(new PacketUpdateElytraBoosting(true));
            }
        } else {
            if (isBoosting) {
                isBoosting = false;
                EnigmaticNetwork.sendToServer(new PacketUpdateElytraBoosting(false));
            }
        }
    }

    public boolean boostPlayer(Player player) {
        if (player.isFallFlying()) {
            Vec3 vec31 = player.getLookAngle();
            Vec3 vec32 = player.getDeltaMovement();
            player.setDeltaMovement(vec32.add(
                    vec31.x * 0.1D + (vec31.x * 1.5D - vec32.x) * 0.5D,
                    vec31.y * 0.1D + (vec31.y * 1.5D - vec32.y) * 0.5D,
                    vec31.z * 0.1D + (vec31.z * 1.5D - vec32.z) * 0.5D
            ));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        EquipmentSlot equipmentslot = EquipmentSlot.CHEST;
        ItemStack equipped = player.getItemBySlot(equipmentslot);
        if (equipped.isEmpty()) {
            player.setItemSlot(equipmentslot, itemstack.copy());
            if (!level.isClientSide()) {
                player.awardStat(Stats.ITEM_USED.get(this));
            }

            itemstack.setCount(0);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return entity instanceof Player && stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        if (entity instanceof Player player) {
            if (!entity.level().isClientSide()) {
                int nextFlightTick = flightTicks + 1;

                if (nextFlightTick % 10 == 0) {
                    if (nextFlightTick % 20 == 0) {
                        stack.hurtAndBreak(1, entity, EquipmentSlot.CHEST);
                    }
                    entity.gameEvent(GameEvent.ELYTRA_GLIDE);
                }
            } else {
                this.handleBoosting(player);
            }

            return true;
        } else {
            return false;
        }
    }

    /**
     * 玩家服务端每 tick 回调：处理喷射推进与耐久消耗。
     */
    public void onPlayerTickServer(Player player) {
        ItemStack stack = SuperpositionHandler.getEnigmaticElytra(player);
        if (player instanceof ServerPlayer serverPlayer && TransientPlayerData.get(serverPlayer).isElytraBoosting()) {
            this.boostPlayer(serverPlayer);

            if (stack != null && stack.is(this)) {
                int flightTicks = serverPlayer.getFallFlyingTicks();
                int nextFlightTick = flightTicks + 1;
                if (nextFlightTick % 5 == 0) {
                    stack.hurtAndBreak(1, serverPlayer, EquipmentSlot.CHEST);
                }
            }
        }
    }

    /**
     * 客户端玩家每 tick 回调：同步推力按键并生成龙息滑翔粒子尾迹。
     */
    @Environment(EnvType.CLIENT)
    public void onPlayerTickClient(Player player) {
        if (player.level().isClientSide() && TransientPlayerData.get(player).isElytraBoosting()) {
            if (!player.isFallFlying()) {
                if (player == EnigmaticRuntimeHooks.getClientPlayer.get()) {
                    this.handleBoosting(player);
                } else {
                    TransientPlayerData.get(player).setElytraBoosting(false);
                }
                return;
            }

            int amount = 3;
            double rangeModifier = 0.1;

            for (int counter = 0; counter <= amount; counter++) {
                Vector3 vec = Vector3.fromEntityCenter(player);
                vec = vec.add(Math.random() - 0.5, -1.0 + Math.random() - 0.5, Math.random() - 0.5);
                player.level().addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), true, false, vec.x, vec.y, vec.z,
                        ((Math.random() - 0.5D) * 2.0D) * rangeModifier,
                        ((Math.random() - 0.5D) * 2.0D) * rangeModifier,
                        ((Math.random() - 0.5D) * 2.0D) * rangeModifier);
            }
        }
    }
}
