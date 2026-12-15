package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.fabric.EnigmaticComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * ItemStack 自定义数据读写辅助类，底层统一映射至 EnigmaticComponents.LEGACY_DATA。
 */
public final class ItemNBTHelper {
    private ItemNBTHelper() {
    }

    public static boolean detectNBT(final ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.has(EnigmaticComponents.LEGACY_DATA);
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
        if (nbt == null || nbt.isEmpty()) {
            stack.remove(EnigmaticComponents.LEGACY_DATA);
        } else {
            CustomData.set(EnigmaticComponents.LEGACY_DATA, stack, nbt.copy());
        }
    }

    /**
     * 获取物品自定义数据标签副本；若需原地修改并回写栈，请优先使用 updateNBT。
     */
    public static CompoundTag getNBT(final ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new CompoundTag();
        }
        CustomData data = stack.get(EnigmaticComponents.LEGACY_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    /**
     * 安全获取只读内部标签用于查询，不得对其进行修改。
     */
    @SuppressWarnings("deprecation")
    private static CompoundTag getUnsafeTag(final ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new CompoundTag();
        }
        CustomData data = stack.get(EnigmaticComponents.LEGACY_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    /**
     * 原子更新物品上的自定义 NBT 数据并回写至组件。
     */
    public static void updateNBT(final ItemStack stack, final Consumer<CompoundTag> consumer) {
        if (stack == null || stack.isEmpty() || consumer == null) {
            return;
        }
        CustomData.update(EnigmaticComponents.LEGACY_DATA, stack, consumer);
    }

    public static void removeTag(final ItemStack stack, final String tag) {
        if (verifyExistance(stack, tag)) {
            updateNBT(stack, nbt -> nbt.remove(tag));
        }
    }

    public static void setBoolean(final ItemStack stack, final String tag, final boolean b) {
        updateNBT(stack, nbt -> nbt.putBoolean(tag, b));
    }

    public static void setByte(final ItemStack stack, final String tag, final byte b) {
        updateNBT(stack, nbt -> nbt.putByte(tag, b));
    }

    public static void setShort(final ItemStack stack, final String tag, final short s) {
        updateNBT(stack, nbt -> nbt.putShort(tag, s));
    }

    public static void setInt(final ItemStack stack, final String tag, final int i) {
        updateNBT(stack, nbt -> nbt.putInt(tag, i));
    }

    public static void setLong(final ItemStack stack, final String tag, final long l) {
        updateNBT(stack, nbt -> nbt.putLong(tag, l));
    }

    public static void setFloat(final ItemStack stack, final String tag, final float f) {
        updateNBT(stack, nbt -> nbt.putFloat(tag, f));
    }

    public static void setDouble(final ItemStack stack, final String tag, final double d) {
        updateNBT(stack, nbt -> nbt.putDouble(tag, d));
    }

    public static void setString(final ItemStack stack, final String tag, final String s) {
        updateNBT(stack, nbt -> nbt.putString(tag, s));
    }

    public static void setUUID(final ItemStack stack, final String tag, final UUID id) {
        if (id == null) {
            removeTag(stack, tag);
            return;
        }
        updateNBT(stack, nbt -> nbt.putIntArray(tag, UUIDUtil.uuidToIntArray(id)));
    }

    public static boolean verifyExistance(final ItemStack stack, final String tag) {
        return stack != null && !stack.isEmpty() && getUnsafeTag(stack).contains(tag);
    }

    public static boolean getBoolean(final ItemStack stack, final String tag, final boolean defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getBooleanOr(tag, defaultExpected) : defaultExpected;
    }

    public static boolean containsUUID(final ItemStack stack, final String tag) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Optional<int[]> arr = getUnsafeTag(stack).getIntArray(tag);
        return arr.isPresent() && arr.get().length == 4;
    }

    public static UUID getUUID(final ItemStack stack, final String tag, UUID defaultExpected) {
        if (stack == null || stack.isEmpty()) {
            return defaultExpected;
        }
        return getUnsafeTag(stack).getIntArray(tag)
                .filter(arr -> arr.length == 4)
                .map(UUIDUtil::uuidFromIntArray)
                .orElse(defaultExpected);
    }

    public static byte getByte(final ItemStack stack, final String tag, final byte defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getByteOr(tag, defaultExpected) : defaultExpected;
    }

    public static short getShort(final ItemStack stack, final String tag, final short defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getShortOr(tag, defaultExpected) : defaultExpected;
    }

    public static int getInt(final ItemStack stack, final String tag, final int defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getIntOr(tag, defaultExpected) : defaultExpected;
    }

    public static long getLong(final ItemStack stack, final String tag, final long defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getLongOr(tag, defaultExpected) : defaultExpected;
    }

    public static float getFloat(final ItemStack stack, final String tag, final float defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getFloatOr(tag, defaultExpected) : defaultExpected;
    }

    public static double getDouble(final ItemStack stack, final String tag, final double defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getDoubleOr(tag, defaultExpected) : defaultExpected;
    }

    public static String getString(final ItemStack stack, final String tag, final String defaultExpected) {
        return verifyExistance(stack, tag) ? getUnsafeTag(stack).getStringOr(tag, defaultExpected) : defaultExpected;
    }

    /**
     * 将 ItemStack 编码为 NBT 标签（26.1.2 Codec 序列化）。
     */
    public static Tag saveStack(final HolderLookup.Provider provider, final ItemStack stack) {
        return ItemStack.OPTIONAL_CODEC.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), stack)
                .result()
                .orElseGet(CompoundTag::new);
    }

    /**
     * 从 NBT 标签解码 ItemStack（26.1.2 Codec 反序列化）。
     */
    public static ItemStack parseStack(final HolderLookup.Provider provider, final Tag tag) {
        if (tag == null) {
            return ItemStack.EMPTY;
        }
        return ItemStack.OPTIONAL_CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
                .result()
                .orElse(ItemStack.EMPTY);
    }
}
