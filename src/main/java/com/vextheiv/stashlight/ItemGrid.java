package com.vextheiv.stashlight;

import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record ItemGrid(List<ItemStack> stacks) implements TooltipComponent {
    private static final int COLS = 9, CELL = 18;

    public int width() {
        return COLS * CELL;
    }

    public int height() {
        return (stacks.size() + COLS - 1) / COLS * CELL + 2;
    }

    public void draw(Canvas canvas, int x, int y) {
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty()) continue;
            int sx = x + i % COLS * CELL + 1, sy = y + i / COLS * CELL + 1;
            canvas.item(stack, sx, sy);
            canvas.itemCount(stack, sx, sy, null);
        }
    }

    ItemStack at(int x, int y) {
        if (x < 0 || y < 0 || x >= width()) return ItemStack.EMPTY;
        int i = y / CELL * COLS + x / CELL;
        return i < stacks.size() ? stacks.get(i) : ItemStack.EMPTY;
    }
}
