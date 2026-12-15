package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 物品提示（Tooltip）与 1.21.1 DataComponents.LORE / CUSTOM_NAME 操作辅助类。
 */
public class ItemLoreHelper {

    public static void indicateCursedOnesOnly(List<Component> list) {
        Player player = EnigmaticRuntimeHooks.getClientPlayer.get();
        ChatFormatting format = (player != null && EnigmaticRuntimeHooks.isTheCursedOne.test(player))
                ? ChatFormatting.GOLD : ChatFormatting.DARK_RED;

        list.add(Component.translatable("tooltip.enigmaticlegacy.cursedOnesOnly1").withStyle(format));
        list.add(Component.translatable("tooltip.enigmaticlegacy.cursedOnesOnly2").withStyle(format));
    }

    public static void indicateWorthyOnesOnly(List<Component> list) {
        Player player = EnigmaticRuntimeHooks.getClientPlayer.get();
        ChatFormatting format = (player != null && EnigmaticRuntimeHooks.isTheWorthyOne.test(player))
                ? ChatFormatting.GOLD : ChatFormatting.DARK_RED;

        double requiredCurse = EnigmaticRuntimeHooks.roundToPlaces.apply(100 * EnigmaticRuntimeHooks.getSuperCursedTimeThreshold.getAsDouble());

        list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly1"));
        list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly2",
                Component.literal(requiredCurse + "%").withStyle(ChatFormatting.GOLD)).withStyle(format));
        list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly3"));
        list.add(Component.translatable("tooltip.enigmaticlegacy.void"));
        list.add(Component.translatable("tooltip.enigmaticlegacy.worthyOnesOnly4")
                .withStyle(format).append(Component.literal(" " + EnigmaticRuntimeHooks.getSufferingTime.apply(player))
                        .withStyle(ChatFormatting.LIGHT_PURPLE)));
    }

    public static void indicateBlessedOnesOnly(List<Component> list) {
        Player player = EnigmaticRuntimeHooks.getClientPlayer.get();
        ChatFormatting format = (player != null && EnigmaticRuntimeHooks.isTheBlessedOne.test(player))
                ? ChatFormatting.GOLD : ChatFormatting.DARK_RED;

        list.add(Component.translatable("tooltip.enigmaticlegacy.blessedOnesOnly1").withStyle(format));
        list.add(Component.translatable("tooltip.enigmaticlegacy.blessedOnesOnly2").withStyle(format));
    }

    public static void addLocalizedFormattedString(List<Component> list, String str, ChatFormatting format) {
        list.add(Component.translatable(str).withStyle(format));
    }

    public static void addLocalizedString(List<Component> list, String str) {
        list.add(Component.translatable(str));
    }

    public static void addLocalizedString(List<Component> list, String str, @Nullable ChatFormatting format, Object... values) {
        Component[] stringValues = new Component[values.length];

        int counter = 0;
        for (Object value : values) {
            MutableComponent comp;
            if (value instanceof MutableComponent mutable) {
                comp = mutable;
            } else {
                comp = Component.literal(String.valueOf(value));
            }

            if (format != null) {
                comp.withStyle(format);
            }

            stringValues[counter] = comp;
            counter++;
        }

        list.add(Component.translatable(str, (Object[]) stringValues));
    }

    public static ItemStack mergeDisplayData(ItemStack from, ItemStack to) {
        ItemLore fromLore = from.get(DataComponents.LORE);
        if (fromLore != null && !fromLore.lines().isEmpty()) {
            to.set(DataComponents.LORE, new ItemLore(new ArrayList<>(fromLore.lines())));
        }

        Component customName = from.get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
            to.set(DataComponents.CUSTOM_NAME, customName.copy());
        }

        return to;
    }

    public static ItemStack addLoreString(ItemStack stack, String string) {
        List<Component> lines = new ArrayList<>(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
        lines.add(Component.literal(string));
        stack.set(DataComponents.LORE, new ItemLore(lines));
        return stack;
    }

    public static ItemStack setLoreString(ItemStack stack, String string, int index) {
        List<Component> lines = new ArrayList<>(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
        Component line = Component.literal(string);
        if (index >= 0 && index < lines.size()) {
            lines.set(index, line);
        } else {
            lines.add(line);
        }
        stack.set(DataComponents.LORE, new ItemLore(lines));
        return stack;
    }

    public static ItemStack removeLoreString(ItemStack stack, int index) {
        List<Component> lines = new ArrayList<>(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
        if (!lines.isEmpty()) {
            if (index == -1) {
                lines.remove(lines.size() - 1);
            } else if (index >= 0 && index < lines.size()) {
                lines.remove(index);
            }
        }

        if (lines.isEmpty()) {
            stack.remove(DataComponents.LORE);
        } else {
            stack.set(DataComponents.LORE, new ItemLore(lines));
        }
        return stack;
    }

    public static ItemStack setLastLoreString(ItemStack stack, String string) {
        List<Component> lines = new ArrayList<>(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
        Component line = Component.literal(string);
        if (!lines.isEmpty()) {
            lines.set(lines.size() - 1, line);
        } else {
            lines.add(line);
        }
        stack.set(DataComponents.LORE, new ItemLore(lines));
        return stack;
    }

    public static ItemStack setDisplayName(ItemStack stack, String name) {
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    /**
     * 铁砧与造物主墨水瓶文本指令解析器（支持 !行号 / -!行号 与颜色码转义）。
     */
    public static class AnvilParser {
        private final boolean isLore;
        private int loreIndex;
        private final boolean removeString;
        private String handledString;

        private AnvilParser(String string) {
            this.loreIndex = -1;
            this.handledString = string;
            this.isLore = this.handledString.startsWith("!");
            this.removeString = this.handledString.startsWith("-!");

            if (this.isLore) {
                this.handledString = this.handledString.replaceFirst("!", "");
                String index = AnvilParser.parseIndex(this.handledString);
                this.loreIndex = Integer.parseInt(index);

                if (this.loreIndex != -1) {
                    this.handledString = this.handledString.replaceFirst(index, "");
                }
            } else if (this.removeString) {
                this.handledString = this.handledString.replaceFirst("-!", "");
                String index = AnvilParser.parseIndex(this.handledString);
                this.loreIndex = Integer.parseInt(index);

                if (this.loreIndex != -1) {
                    this.handledString = this.handledString.replaceFirst(index, "");
                }
            }

            this.handledString = AnvilParser.parseFormatting(this.handledString);
        }

        public static AnvilParser parseField(String field) {
            return new AnvilParser(field);
        }

        private static String parseFormatting(String field) {
            String formatter = Component.translatable("tooltip.enigmaticlegacy.paragraph").getString();
            String subformat = Component.translatable("tooltip.enigmaticlegacy.subformat").getString();
            return field.replace(subformat, formatter);
        }

        private static String parseIndex(String field) {
            StringBuilder number = new StringBuilder();
            for (char symbol : field.toCharArray()) {
                if (Character.isDigit(symbol)) {
                    number.append(symbol);
                } else {
                    break;
                }
                if (number.length() >= 2) {
                    break;
                }
            }
            return number.length() > 0 ? number.toString() : "-1";
        }

        public boolean isLoreString() {
            return this.isLore;
        }

        public boolean shouldRemoveString() {
            return this.removeString;
        }

        public int getLoreIndex() {
            return this.loreIndex;
        }

        public String getFormattedString() {
            return this.handledString;
        }
    }
}
