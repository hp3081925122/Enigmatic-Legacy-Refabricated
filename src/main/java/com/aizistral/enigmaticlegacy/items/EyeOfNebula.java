package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ISpellstone;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemSpellstoneCurio;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPlayerSetlook;
import com.aizistral.enigmaticlegacy.packets.clients.PacketPortalParticles;
import com.aizistral.enigmaticlegacy.packets.clients.PacketRecallParticles;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/**
 * 星云之眼：提供魔法抗性与伤害增益、受击闪避传送以及瞬移突袭目标背后技能。
 */
public class EyeOfNebula extends ItemSpellstoneCurio implements ISpellstone {
    public static Omniconfig.IntParameter spellstoneCooldown;
    public static Omniconfig.PerhapsParameter dodgeProbability;
    public static Omniconfig.DoubleParameter dodgeRange;
    public static Omniconfig.DoubleParameter phaseRange;
    public static Omniconfig.PerhapsParameter magicResistance;
    public static Omniconfig.PerhapsParameter magicBoost;
    public static Omniconfig.PerhapsParameter attackEmpower;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("EyeOfNebula");

        spellstoneCooldown = builder
                .comment("Active ability cooldown for Eye of the Nebula. Measured in ticks. 20 ticks equal to 1 second.")
                .getInt("Cooldown", 60);

        dodgeProbability = builder
                .comment("Probability for Eye of the Nebula to teleport it's bearer from any attack without receiving any damage. Defined as percentage.")
                .max(100)
                .getPerhaps("DodgeChance", 15);

        dodgeRange = builder
                .comment("Range in which Eye of the Nebula searches for a position to teleport it's bearer to when dodging the attack.")
                .min(1)
                .max(128)
                .getDouble("DodgeRange", 16);

        phaseRange = builder
                .comment("Range in which Eye of the Nebula can reach an entity when using it's active ability.")
                .min(1)
                .max(128)
                .getDouble("PhaseRange", 32);

        magicResistance = builder
                .comment("Magic Damage resistance provided by Eye of the Nebula. Defined as percentage.")
                .max(100)
                .getPerhaps("MagicResistance", 65);

        magicBoost = builder
                .comment("Magic Damage boost provided by Eye of the Nebula. Defined as percentage.")
                .getPerhaps("MagicBoost", 40);

        attackEmpower = builder
                .comment("Attack damage increase for next attack after using active ability. Defined as percentage.")
                .getPerhaps("AttackEmpower", 150);

        builder.popPrefix();
    }

    public EyeOfNebula() {
        super(ItemSpellstoneCurio.getDefaultProperties().rarity(Rarity.EPIC));

        Supplier<Float> magicResistanceSupplier = () -> magicResistance.getValue().asModifierInverted();
        this.resistanceList.put(DamageTypes.MAGIC, magicResistanceSupplier);
        this.resistanceList.put(DamageTypes.DRAGON_BREATH, magicResistanceSupplier);
        this.resistanceList.put(DamageTypes.WITHER, magicResistanceSupplier);
    }

    @Override
    public int getCooldown(Player player) {
        if (player != null && reducedCooldowns.test(player)) {
            return 30;
        } else {
            return spellstoneCooldown.getValue();
        }
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebulaCooldown", ChatFormatting.GOLD,
                    ((this.getCooldown(EnigmaticRuntimeHooks.getClientPlayer.get()))) / 20.0F);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula4", ChatFormatting.GOLD, magicBoost.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula5", ChatFormatting.GOLD, magicResistance.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula6", ChatFormatting.GOLD, dodgeProbability.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula7");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula8", ChatFormatting.GOLD, attackEmpower.getValue().asPercentage() + "%");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.eyeOfNebula10");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        try {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.currentKeybind", ChatFormatting.LIGHT_PURPLE,
                    KeyMapping.createNameSupplier("key.spellstoneAbility").get().getString().toUpperCase());
        } catch (NullPointerException ex) {
            // 忽略未初始化按键绑定时的空指针
        }
    }

    @Override
    public void triggerActiveAbility(Level world, ServerPlayer player, ItemStack stack) {
        if (SuperpositionHandler.hasSpellstoneCooldown(player)) {
            return;
        }

        LivingEntity target = SuperpositionHandler.getObservedEntity(player, world, 3.0F, (int) phaseRange.getValue());

        if (target != null) {
            Vector3 targetPos = Vector3.fromEntityCenter(target);
            Vector3 chaserPos = Vector3.fromEntityCenter(player);

            Vector3 dir = targetPos.subtract(chaserPos).normalize().multiply(1.5D);
            dir = targetPos.add(dir);

            world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2D)));
            if (world instanceof ServerLevel serverLevel) {
                EnigmaticNetwork.sendToNear(serverLevel, player.getX(), player.getY(), player.getZ(), 128,
                        new PacketPortalParticles(player.getX(), player.getY() + (player.getBbHeight() / 2), player.getZ(), 72, 1.0F, false));
            }

            player.teleportTo(dir.x, target.getY() + 0.25D, dir.z);
            EnigmaticNetwork.sendToPlayer(player, new PacketPlayerSetlook(target.getX(), target.getY() - 1.0D + (target.getBbHeight() / 2), target.getZ()));

            world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, (float) (0.8F + (Math.random() * 0.2D)));
            if (world instanceof ServerLevel serverLevel) {
                EnigmaticNetwork.sendToNear(serverLevel, player.getX(), player.getY(), player.getZ(), 128,
                        new PacketRecallParticles(player.getX(), player.getY() + (player.getBbHeight() / 2), player.getZ(), 24, false));
            }

            SuperpositionHandler.setSpellstoneCooldown(player, this.getCooldown(player));
            TransientPlayerData.get(player).setEyeOfNebulaPower(true);
        }
    }
}
