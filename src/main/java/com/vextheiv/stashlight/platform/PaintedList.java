package com.vextheiv.stashlight.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;

public abstract class PaintedList extends ContainerObjectSelectionList<PaintedList.Row> {
    protected PaintedList(Minecraft minecraft, int width, int height, int top, int rowHeight) {
        super(minecraft, width, height, top, rowHeight);
    }

    public double scroll() {
        return scrollAmount();
    }

    public abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
        protected abstract void paint(Canvas canvas, int x, int y, int width, int height, int mouseX, int mouseY, boolean hovered);

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            paint(new Canvas(graphics), getContentX(), getContentY(), getContentWidth(), getContentHeight(), mouseX, mouseY, hovered);
        }
    }
}
