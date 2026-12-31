package com.vextheiv.stashlight.platform;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.Set;

public final class Nbt {
    private Nbt() {}

    public static ListTag list(CompoundTag tag, String key) {
        return tag.get(key) instanceof ListTag list ? list : new ListTag();
    }

    public static CompoundTag compound(CompoundTag tag, String key) {
        return tag.get(key) instanceof CompoundTag c ? c : new CompoundTag();
    }

    public static int integer(CompoundTag tag, String key) {
        return tag.getInt(key);
    }

    public static long longValue(CompoundTag tag, String key) {
        return tag.getLong(key);
    }

    public static String string(CompoundTag tag, String key) {
        return tag.getString(key);
    }

    public static int[] ints(CompoundTag tag, String key) {
        return tag.getIntArray(key);
    }

    public static Set<String> keys(CompoundTag tag) {
        return tag.getAllKeys();
    }
}
