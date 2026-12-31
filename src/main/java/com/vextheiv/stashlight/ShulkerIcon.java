package com.vextheiv.stashlight;

import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class ShulkerIcon {
    private static final float SIZE = 10 / 16f;
    private static final int RIGHT = 7;
    private static int drawn = -1;

    private ShulkerIcon() {}

    static ItemStack mostOf(ItemStack shulker) {
        if (!Entry.isShulker(shulker)) return ItemStack.EMPTY;
        Map<Item, Integer> slots = new HashMap<>();
        Item most = null;
        for (ItemStack s : Contents.of(shulker)) {
            if (s.isEmpty()) continue;
            int n = slots.merge(s.getItem(), 1, Integer::sum);
            if (most == null || n > slots.get(most)) most = s.getItem();
        }
        return most == null ? ItemStack.EMPTY : new ItemStack(most);
    }

    static void draw(Canvas canvas, ItemStack item, int x, int y) {
        if (item.isEmpty() || !Config.shulkerIcons) return;
        canvas.push(x + RIGHT, y, SIZE);
        canvas.item(item, 0, 0);
        canvas.pop();
    }

    public static void onItemDrawn() {
        if (drawn >= 0) drawn++;
    }

    public static void beforeSlot() {
        drawn = 0;
    }

    public static void afterSlot(Canvas canvas, ItemStack stack, int x, int y) {
        boolean alone = drawn <= 1;
        drawn = -1;
        if (alone && Config.shulkerIcons) draw(canvas, mostOf(stack), x, y);
    }
}
