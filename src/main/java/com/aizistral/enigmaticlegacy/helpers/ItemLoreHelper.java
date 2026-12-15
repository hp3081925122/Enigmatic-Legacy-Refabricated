package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 物品提示（Tooltip）与 1.20.1 原生 display.Lore / display.Name 操作辅助类。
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
        CompoundTag nbt = from.getOrCreateTagElement("display");
        ListTag loreList = nbt.getList("Lore", 8).size() > 0 ? nbt.getList("Lore", 8) : to.getOrCreateTagElement("display").getList("Lore", 8);
        StringTag displayName = nbt.getString("Name").length() > 0 ? StringTag.valueOf(nbt.getString("Name")) : StringTag.valueOf(to.getOrCreateTagElement("display").getString("Name"));

        CompoundTag mergedData = new CompoundTag();
        mergedData.put("Lore", loreList.copy());
        mergedData.put("Name", displayName.copy());

        to.getOrCreateTag().put("display", mergedData);
        return to;
    }

    public static ItemStack addLoreString(ItemStack stack, String string) {
        CompoundTag nbt = stack.getOrCreateTagElement("display");
        ListTag loreList = nbt.getList("Lore", 8);
        loreList.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(string))));
        nbt.put("Lore", loreList);
        return stack;
    }

    public static ItemStack setLoreString(ItemStack stack, String string, int index) {
        CompoundTag nbt = stack.getOrCreateTagElement("display");
        ListTag loreList = nbt.getList("Lore", 8);
        if (index >= 0 && loreList.size() - 1 >= index) {
            loreList.set(index, StringTag.valueOf(Component.Serializer.toJson(Component.literal(string))));
        } else {
            loreList.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(string))));
        }
        nbt.put("Lore", loreList);
        return stack;
    }

    public static ItemStack removeLoreString(ItemStack stack, int index) {
        CompoundTag nbt = stack.getOrCreateTagElement("display");
        ListTag loreList = nbt.getList("Lore", 8);
        if (!loreList.isEmpty()) {
            if (index == -1) {
                loreList.remove(loreList.size() - 1);
            } else if (index >= 0 && loreList.size() - 1 >= index) {
                loreList.remove(index);
            }
        }
        nbt.put("Lore", loreList);
        return stack;
    }

    public static ItemStack setLastLoreString(ItemStack stack, String string) {
        CompoundTag nbt = stack.getOrCreateTagElement("display");
        ListTag loreList = nbt.getList("Lore", 8);
        if (!loreList.isEmpty()) {
            loreList.set(loreList.size() - 1, StringTag.valueOf(Component.Serializer.toJson(Component.literal(string))));
        } else {
            loreList.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(string))));
        }
        nbt.put("Lore", loreList);
        return stack;
    }

    public static ItemStack setDisplayName(ItemStack stack, String name) {
        CompoundTag nbt = stack.getOrCreateTagElement("display");
        nbt.putString("Name", Component.Serializer.toJson(Component.literal(name)));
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
