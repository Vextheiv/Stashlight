package com.vextheiv.stashlight;

import com.google.common.collect.MapMaker;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;
import java.util.Map;

public final class Contents {
    private static final int SLOTS = 27;
    private static final Map<ItemContainerContents, List<ItemStack>> CACHE = new MapMaker().weakKeys().makeMap();

    private Contents() {}

    public static List<ItemStack> of(ItemStack container) {
        ItemContainerContents contents = container.get(DataComponents.CONTAINER);
        return contents == null ? List.of() : CACHE.computeIfAbsent(contents, Contents::read);
    }

    private static List<ItemStack> read(ItemContainerContents contents) {
        NonNullList<ItemStack> stacks = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        contents.copyInto(stacks);
        int size = SLOTS;
        while (size > 0 && stacks.get(size - 1).isEmpty()) size--;
        return List.copyOf(stacks.subList(0, size));
    }
}
