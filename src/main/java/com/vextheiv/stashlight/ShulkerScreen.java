package com.vextheiv.stashlight;

import com.vextheiv.stashlight.platform.Canvas;
import com.vextheiv.stashlight.platform.Click;
import com.vextheiv.stashlight.platform.Key;
import com.vextheiv.stashlight.platform.PaintedScreen;
import com.vextheiv.stashlight.platform.Screens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

public final class ShulkerScreen extends PaintedScreen {
    private static final String TEXTURE = "textures/gui/container/shulker_box.png";
    private static final int W = 176, TOP = 71, BOTTOM = 7, CELL = 18;

    private final Screen parent;
    private final ItemGrid grid;
    private int x, y;

    ShulkerScreen(Screen parent, ItemStack shulker) {
        super(shulker.getHoverName());
        this.parent = parent;
        this.grid = new ItemGrid(Contents.of(shulker));
    }

    @Override
    protected void init() {
        x = (width - W) / 2;
        y = (height - TOP - BOTTOM) / 2;
    }

    @Override
    protected boolean overInventory() {
        return true;
    }

    @Override
    protected void paintBackground(Canvas canvas) {
        canvas.texture(TEXTURE, x, y, W, TOP, 0, 0, W, TOP);
        canvas.texture(TEXTURE, x, y + TOP, W, BOTTOM, 0, 166 - BOTTOM, W, BOTTOM);
    }

    @Override
    protected void paint(Canvas canvas, int mx, int my) {
        int left = x + 7, top = y + 17;
        canvas.text(title, x + 8, y + 6, 0xFF404040, false);
        grid.draw(canvas, left, top);
        ItemStack hovered = grid.at(mx - left, my - top);
        if (hovered.isEmpty()) return;
        int sx = left + (mx - left) / CELL * CELL + 1, sy = top + (my - top) / CELL * CELL + 1;
        canvas.fill(sx, sy, sx + 16, sy + 16, 0x80FFFFFF);
        canvas.itemTooltip(hovered, mx, my);
    }

    @Override
    protected boolean clicked(Click click) {
        if (!Config.isOpenKey(click)) return false;
        onClose();
        return true;
    }

    @Override
    protected boolean pressed(Key key) {
        if (!Config.isOpenKey(key) && !key.matches(minecraft.options.keyInventory)) return false;
        onClose();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        Screens.open(parent);
    }
}
