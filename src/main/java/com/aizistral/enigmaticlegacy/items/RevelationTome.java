package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ExperienceHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.aizistral.enigmaticlegacy.registries.EnigmaticSounds;
import com.aizistral.enigmaticlegacy.triggers.RevelationGainTrigger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * 启示录（破烂/枯萎/腐化典籍）：阅读可永久累计启示点数并获得经验，同时记录已阅读玩家列表。
 */
public class RevelationTome extends ItemBase {
    public static final String revelationPointsTag = "revelationPoints";
    public static final String xpPointsTag = "xpPoints";
    public static final String formerReadersTag = "formerReaders";
    public static final String lastHolderTag = "lastHolder";

    public enum TomeType {
        OVERWORLD("overworld"), NETHER("nether"), END("end"), GENERIC("generic");

        public final String typeName;

        TomeType(String name) {
            this.typeName = name;
        }

        public static TomeType resolveType(@Nonnull String type) {
            if (type.equals("overworld")) {
                return OVERWORLD;
            } else if (type.equals("nether")) {
                return NETHER;
            } else if (type.equals("end")) {
                return END;
            } else {
                return GENERIC;
            }
        }
    }

    public final TomeType theType;
    public final String persistantPointsTag;

    public RevelationTome(Rarity rarity, TomeType type) {
        super(ItemBase.getDefaultProperties().rarity(rarity).stacksTo(1));
        this.theType = type;
        this.persistantPointsTag = "enigmaticlegacy.revelation_points_" + this.theType.typeName;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        if (entityIn instanceof ServerPlayer) {
            ItemNBTHelper.setUUID(stack, lastHolderTag, entityIn.getUUID());
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (!RevelationTome.havePlayerRead(player, stack)) {
            RevelationTome.markRead(player, stack);

            int xp = ItemNBTHelper.getInt(stack, RevelationTome.xpPointsTag, random.nextInt(1000));
            int revelation = ItemNBTHelper.getInt(stack, RevelationTome.revelationPointsTag, 1);

            if (player instanceof ServerPlayer serverPlayer) {
                int currentPoints = SuperpositionHandler.getPersistentInteger(player, this.persistantPointsTag, 0);

                ExperienceHelper.addPlayerXP(player, xp);
                SuperpositionHandler.setPersistentInteger(player, this.persistantPointsTag, currentPoints + revelation);

                world.playSound(null, BlockPos.containing(player.position()), EnigmaticSounds.LEARN, SoundSource.PLAYERS, 0.75f, 1.0f);
                RevelationGainTrigger.INSTANCE.trigger(serverPlayer, this.theType, currentPoints + revelation);
                RevelationGainTrigger.INSTANCE.trigger(serverPlayer, TomeType.GENERIC, RevelationTome.getGenericPoints(player));
            } else {
                EnigmaticLegacy.PROXY.pushRevelationToast(stack, xp, revelation);
            }

            player.swing(hand);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, stack);
        }

        return new InteractionResultHolder<>(InteractionResult.PASS, stack);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> list, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.revelationTome1");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.revelationTome2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.revelationTome3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.revelationTome4");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");

        Player clientPlayer = EnigmaticRuntimeHooks.getClientPlayer.get();
        if (clientPlayer == null || !RevelationTome.havePlayerRead(clientPlayer, stack)) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.revelationTomeClick");
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.revelationTomeMarkRead");
        }
    }

    public static int getGenericPoints(Player player) {
        int overworldPoints = SuperpositionHandler.getPersistentInteger(player, "enigmaticlegacy.revelation_points_" + TomeType.OVERWORLD.typeName, 0);
        int netherPoints = SuperpositionHandler.getPersistentInteger(player, "enigmaticlegacy.revelation_points_" + TomeType.NETHER.typeName, 0);
        int endPoints = SuperpositionHandler.getPersistentInteger(player, "enigmaticlegacy.revelation_points_" + TomeType.END.typeName, 0);

        return overworldPoints + netherPoints + endPoints;
    }

    public ItemStack createTome(int revelationPoints, int experiencePoints) {
        ItemStack theTome = new ItemStack(this);

        ItemNBTHelper.setInt(theTome, RevelationTome.revelationPointsTag, revelationPoints);
        ItemNBTHelper.setInt(theTome, RevelationTome.xpPointsTag, experiencePoints);

        return theTome;
    }

    public static boolean havePlayerRead(Player player, ItemStack tome) {
        if (player == null) {
            return false;
        }
        boolean haveReadBefore = false;

        CompoundTag nbt = ItemNBTHelper.getNBT(tome);
        Tag uncheckedList = nbt.contains(RevelationTome.formerReadersTag) ? nbt.get(RevelationTome.formerReadersTag) : new ListTag();
        if (uncheckedList instanceof ListTag list) {
            for (Tag entry : list) {
                if (entry.getAsString().equals(player.getGameProfile().getName())) {
                    haveReadBefore = true;
                    break;
                }
            }
        }

        return haveReadBefore;
    }

    public static void markRead(Player player, ItemStack tome) {
        ItemNBTHelper.updateNBT(tome, nbt -> {
            ListTag list = (nbt.get(RevelationTome.formerReadersTag) instanceof ListTag)
                    ? nbt.getList(RevelationTome.formerReadersTag, Tag.TAG_STRING) : new ListTag();

            list.add(StringTag.valueOf(player.getGameProfile().getName()));
            nbt.put(RevelationTome.formerReadersTag, list);
        });
    }
}
