package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * 动物伙伴指南：使可驯服动物免受佩戴七宗罪之戒玩家的无意伤害，并在潜行攻击时保持中立。
 */
public class PetGuidebook extends ItemBase {
    public static final List<Identifier> animalExclusionList = new ArrayList<>();

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        animalExclusionList.clear();
        String[] blacklist = builder.config.getStringList("AnimalGuideAnimalExclusionList", builder.getCurrentCategory(), new String[0],
                "List of entities that should count towards the curse-altering effect of Guide to Animal Companionship, and thus remain"
                        + " neutral to players bearing Ring of the Seven Curses if they posses such guide. Examples: minecraft:iron_golem, minecraft:zombified_piglin");

        Arrays.stream(blacklist).forEach(entry -> {
            Identifier parsed = Identifier.tryParse(entry);
            if (parsed != null) {
                animalExclusionList.add(parsed);
            }
        });
    }

    public PetGuidebook() {
        super(getDefaultProperties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        Player clientPlayer = EnigmaticRuntimeHooks.getClientPlayer.get();
        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook3");

            if (clientPlayer != null && SuperpositionHandler.isTheCursedOne(clientPlayer)) {
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook4");
                ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebook5");
            }
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        if (clientPlayer != null && clientPlayer.isCreative()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebookCreative1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.animalGuidebookCreative2");
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, EquipmentSlot slot) {
        if (!(entityIn instanceof Player) || worldIn.isClientSide()) {
            return;
        }
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.isCreative()) {
            if (!player.level().isClientSide()) {
                boolean tamable = this.isTamableAnimal(target);
                MutableComponent reply = Component.literal(tamable
                        ? "Yep, this animal seems tamable." : "Nope, this animal is not considered tamable.");
                player.sendSystemMessage(reply.withStyle(tamable ? ChatFormatting.GREEN : ChatFormatting.RED));
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }

    public boolean isProtectedAnimal(LivingEntity animal) {
        return !(animal instanceof NeutralMob) || animal instanceof Hoglin || animal instanceof Bee || animal instanceof Wolf;
    }

    public boolean isTamableAnimal(LivingEntity entity) {
        if (entity instanceof TamableAnimal || entity instanceof Bee) {
            return true;
        } else {
            return animalExclusionList.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
        }
    }
}
