package com.vextheiv.stashlight.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public record Canvas(GuiGraphics graphics) {
    private static final Font FONT = Minecraft.getInstance().font;

    public void fill(int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    public void outline(int x, int y, int w, int h, int color) {
        graphics.renderOutline(x, y, w, h, color);
    }

    public void sprite(String name, int x, int y, int w, int h) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(name), x, y, w, h);
    }

    public void texture(String path, int x, int y, int w, int h, int u, int v, int regionW, int regionH) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(path), x, y, u, v, w, h, regionW, regionH, 256, 256);
    }

    public void item(ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y);
    }

    public void itemCount(ItemStack stack, int x, int y, String count) {
        graphics.renderItemDecorations(FONT, stack, x, y, count);
    }

    public void text(Component text, int x, int y, int color, boolean shadow) {
        graphics.drawString(FONT, text, x, y, color, shadow);
    }

    public void push(float x, float y, float scale) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
    }

    public void pop() {
        graphics.pose().popMatrix();
    }

    public void tooltip(List<Component> lines, Optional<TooltipComponent> image, ItemStack stack, int x, int y) {
        graphics.setTooltipForNextFrame(FONT, lines, image, x, y, stack.get(DataComponents.TOOLTIP_STYLE));
    }

    public void itemTooltip(ItemStack stack, int x, int y) {
        graphics.setTooltipForNextFrame(FONT, stack, x, y);
    }

    public void help(List<FormattedCharSequence> lines, int x, int y) {
        graphics.setTooltipForNextFrame(FONT, lines, DefaultTooltipPositioner.INSTANCE, x, y, false);
    }
}
