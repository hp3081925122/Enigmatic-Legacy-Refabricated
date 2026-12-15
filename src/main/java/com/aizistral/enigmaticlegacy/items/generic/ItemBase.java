package com.aizistral.enigmaticlegacy.items.generic;

import com.aizistral.enigmaticlegacy.api.items.ICreativeTabMember;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.aizistral.enigmaticlegacy.registries.EnigmaticTabs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * 模组基础物品基类（自动绑定 26.1.2 Item ResourceKey 并桥接 Tooltip 签名）。
 */
public abstract class ItemBase extends Item implements ICreativeTabMember {
    protected static final Random random = new Random();
    protected boolean isPlaceholder;

    public ItemBase() {
        this(ItemBase.getDefaultProperties());
    }

    public ItemBase(Properties props) {
        super(EnigmaticItems.attachPendingId(props));
        this.isPlaceholder = false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flagIn) {
        List<Component> lines = new ArrayList<>();
        this.appendHoverText(stack, context, lines, flagIn);
        lines.forEach(tooltipAdder);
    }

    /**
     * 供子类统一使用的 Tooltip 填充钩子。
     */
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        // 留空由子类按需覆写
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player playerIn) {
        this.onCraftedBy(stack, playerIn.level(), playerIn);
    }

    public void onCraftedBy(ItemStack stack, Level worldIn, Player playerIn) {
        // 留空由子类按需覆写
    }

    @Override
    public CreativeModeTab getCreativeTab() {
        return EnigmaticTabs.MAIN;
    }

    public static Properties getDefaultProperties() {
        Properties props = new Item.Properties();
        props.stacksTo(64);
        props.rarity(Rarity.COMMON);
        return props;
    }

    public static BlockHitResult rayTrace(Level worldIn, Player player, ClipContext.Fluid fluidMode) {
        return Item.getPlayerPOVHitResult(worldIn, player, fluidMode);
    }

    public Item setPlaceholder() {
        this.isPlaceholder = true;
        return this;
    }

    public boolean isPlaceholder() {
        return this.isPlaceholder;
    }

    @Override
    public Component getName(ItemStack stack) {
        Component superName = super.getName(stack);
        if (this.isPlaceholder && superName instanceof MutableComponent mutable) {
            return mutable.withStyle(ChatFormatting.OBFUSCATED);
        }
        return superName;
    }

    protected static String minimizeNumber(double num) {
        return SuperpositionHandler.minimizeNumber(num);
    }
}
