package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.IPermanentCrystal;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.packets.clients.PacketRecallParticles;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 灵魂水晶：死后剥离 10% 最大生命上限生成永久灵魂水晶，右键使用可找回损失的灵魂生命上限。
 */
public class SoulCrystal extends ItemBase implements IPermanentCrystal {
    private static final UUID LOST_SOUL_HEALTH_UUID = UUID.fromString("38ba2235-30e1-4c9a-5067-ac3b8db5c6a3");
    public Map<Player, Multimap<Attribute, AttributeModifier>> attributeDispatcher = new WeakHashMap<>();

    public SoulCrystal() {
        super(ItemBase.getDefaultProperties().rarity(Rarity.EPIC).stacksTo(1).fireResistant());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.soulCrystal1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.soulCrystal2");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }
    }

    public ItemStack createCrystalFrom(Player player) {
        int lostFragments = this.getLostCrystals(player);
        this.setLostCrystals(player, lostFragments + 1);
        return new ItemStack(this);
    }

    public boolean retrieveSoulFromCrystal(Player player, ItemStack stack) {
        int lostFragments = this.getLostCrystals(player);

        if (lostFragments > 0) {
            this.setLostCrystals(player, lostFragments - 1);

            if (!player.level().isClientSide) {
                player.level().playSound(null, BlockPos.containing(player.position()), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.0f);
            }

            return true;
        } else {
            return false;
        }
    }

    public void setLostCrystals(Player player, int lost) {
        SuperpositionHandler.setCurrentWorldFractured(lost >= 10);
        SuperpositionHandler.setPersistentInteger(player, "enigmaticlegacy.lostsoulfragments", lost);
        this.updatePlayerSoulMap(player);
    }

    public int getLostCrystals(Player player) {
        return SuperpositionHandler.getPersistentInteger(player, "enigmaticlegacy.lostsoulfragments", 0);
    }

    public Multimap<Attribute, AttributeModifier> getOrCreateSoulMap(Player player) {
        if (this.attributeDispatcher.containsKey(player)) {
            return this.attributeDispatcher.get(player);
        } else {
            Multimap<Attribute, AttributeModifier> playerAttributes = HashMultimap.create();
            this.attributeDispatcher.put(player, playerAttributes);
            return playerAttributes;
        }
    }

    public void applyPlayerSoulMap(Player player) {
        Multimap<Attribute, AttributeModifier> soulMap = this.getOrCreateSoulMap(player);
        AttributeMap attributeManager = player.getAttributes();
        attributeManager.addTransientAttributeModifiers(soulMap);
    }

    public void updatePlayerSoulMap(Player player) {
        Multimap<Attribute, AttributeModifier> soulMap = this.getOrCreateSoulMap(player);
        AttributeMap attributeManager = player.getAttributes();

        attributeManager.removeAttributeModifiers(soulMap);
        soulMap.clear();

        int lostFragments = SuperpositionHandler.getPersistentInteger(player, "enigmaticlegacy.lostsoulfragments", 0);
        if (lostFragments > 0) {
            soulMap.put(Attributes.MAX_HEALTH, new AttributeModifier(
                    LOST_SOUL_HEALTH_UUID,
                    "enigmaticlegacy:lost_soul_health_modifier",
                    -0.1F * lostFragments,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
            ));
        }

        attributeManager.addTransientAttributeModifiers(soulMap);
        this.attributeDispatcher.put(player, soulMap);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (this.retrieveSoulFromCrystal(player, stack)) {
            Vector3 playerCenter = Vector3.fromEntityCenter(player);
            if (player.level() instanceof ServerLevel serverLevel) {
                EnigmaticNetwork.sendToNear(serverLevel, playerCenter.x, playerCenter.y, playerCenter.z, 64,
                        new PacketRecallParticles(playerCenter.x, playerCenter.y, playerCenter.z, 48, false));
            }

            player.swing(hand);
            stack.setCount(0);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, stack);
        }
    }
}
