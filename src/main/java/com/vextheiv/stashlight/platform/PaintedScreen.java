package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public abstract class PaintedScreen extends InputScreen {
    protected PaintedScreen(Component title) {
        super(title);
    }

    protected boolean overInventory() {
        return false;
    }

    protected void paintBackground(Canvas canvas) {}

    protected void paint(Canvas canvas, int mouseX, int mouseY) {}

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (overInventory()) renderTransparentBackground(graphics);
        else super.renderBackground(graphics, mouseX, mouseY, delta);
        paintBackground(new Canvas(graphics));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        paint(new Canvas(graphics), mouseX, mouseY);
    }
}
