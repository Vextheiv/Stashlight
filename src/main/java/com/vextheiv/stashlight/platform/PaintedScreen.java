package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.GuiGraphicsExtractor;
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
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (overInventory()) extractTransparentBackground(graphics);
        else super.extractBackground(graphics);
        paintBackground(new Canvas(graphics));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        paint(new Canvas(graphics), graphics.mouseX(), graphics.mouseY());
    }
}
