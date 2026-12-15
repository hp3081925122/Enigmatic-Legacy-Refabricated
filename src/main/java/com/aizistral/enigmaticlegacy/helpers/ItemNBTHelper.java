package com.aizistral.enigmaticlegacy.helpers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * ItemStack 原生 NBT 数据读写辅助类（1.20.1 直接读写 ItemStack.getTag()）。
 */
public final class ItemNBTHelper {
    private ItemNBTHelper() {
    }

    public static boolean detectNBT(final ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.hasTag();
    }

    public static void initNBT(final ItemStack stack) {
        if (stack != null && !stack.isEmpty() && !detectNBT(stack)) {
            injectNBT(stack, new CompoundTag());
        }
    }

    public static void injectNBT(final ItemStack stack, final CompoundTag nbt) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        stack.setTag(nbt);
    }

    /**
     * 获取物品原生 NBT 标签（若不存在则初始化）。
     */
    public static CompoundTag getNBT(final ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new CompoundTag();
        }
        initNBT(stack);
        return stack.getTag();
    }

    /**
     * 原子更新物品上的 NBT 数据。
     */
    public static void updateNBT(final ItemStack stack, final Consumer<CompoundTag> consumer) {
        if (stack == null || stack.isEmpty() || consumer == null) {
            return;
        }
        consumer.accept(getNBT(stack));
    }

    public static void removeTag(final ItemStack stack, final String tag) {
        if (verifyExistance(stack, tag)) {
            stack.getTag().remove(tag);
        }
    }

    public static void setBoolean(final ItemStack stack, final String tag, final boolean b) {
        getNBT(stack).putBoolean(tag, b);
    }

    public static void setByte(final ItemStack stack, final String tag, final byte b) {
        getNBT(stack).putByte(tag, b);
    }

    public static void setShort(final ItemStack stack, final String tag, final short s) {
        getNBT(stack).putShort(tag, s);
    }

    public static void setInt(final ItemStack stack, final String tag, final int i) {
        getNBT(stack).putInt(tag, i);
    }

    public static void setLong(final ItemStack stack, final String tag, final long l) {
        getNBT(stack).putLong(tag, l);
    }

    public static void setFloat(final ItemStack stack, final String tag, final float f) {
        getNBT(stack).putFloat(tag, f);
    }

    public static void setDouble(final ItemStack stack, final String tag, final double d) {
        getNBT(stack).putDouble(tag, d);
    }

    public static void setString(final ItemStack stack, final String tag, final String s) {
        getNBT(stack).putString(tag, s);
    }

    public static void setUUID(final ItemStack stack, final String tag, final UUID id) {
        getNBT(stack).putUUID(tag, id);
    }

    public static boolean verifyExistance(final ItemStack stack, final String tag) {
        return stack != null && !stack.isEmpty() && stack.hasTag() && stack.getTag().contains(tag);
    }

    public static boolean getBoolean(final ItemStack stack, final String tag, final boolean defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getBoolean(tag) : defaultExpected;
    }

    public static boolean containsUUID(final ItemStack stack, final String tag) {
        return stack != null && !stack.isEmpty() && stack.hasTag() && stack.getTag().hasUUID(tag);
    }

    public static UUID getUUID(final ItemStack stack, final String tag, UUID defaultExpected) {
        return containsUUID(stack, tag) ? stack.getTag().getUUID(tag) : defaultExpected;
    }

    public static byte getByte(final ItemStack stack, final String tag, final byte defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getByte(tag) : defaultExpected;
    }

    public static short getShort(final ItemStack stack, final String tag, final short defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getShort(tag) : defaultExpected;
    }

    public static int getInt(final ItemStack stack, final String tag, final int defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getInt(tag) : defaultExpected;
    }

    public static long getLong(final ItemStack stack, final String tag, final long defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getLong(tag) : defaultExpected;
    }

    public static float getFloat(final ItemStack stack, final String tag, final float defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getFloat(tag) : defaultExpected;
    }

    public static double getDouble(final ItemStack stack, final String tag, final double defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getDouble(tag) : defaultExpected;
    }

    public static CompoundTag getCompound(final ItemStack stack, final String tag, final boolean nullifyOnFail) {
        return verifyExistance(stack, tag) ? stack.getTag().getCompound(tag) : (nullifyOnFail ? null : new CompoundTag());
    }

    public static String getString(final ItemStack stack, final String tag, final String defaultExpected) {
        return verifyExistance(stack, tag) ? stack.getTag().getString(tag) : defaultExpected;
    }
}
