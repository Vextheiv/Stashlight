package com.vextheiv.stashlight.platform;

import com.vextheiv.stashlight.ItemGrid;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

public record GridTooltip(ItemGrid grid) implements ClientTooltipComponent {
    @Override
    public int getHeight(Font font) {
        return grid.height();
    }

    @Override
    public int getWidth(Font font) {
        return grid.width();
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        grid.draw(new Canvas(graphics), x, y);
    }
}
