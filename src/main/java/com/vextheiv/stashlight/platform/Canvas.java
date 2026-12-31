package com.vextheiv.stashlight.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        graphics.renderOutline(x, y, w, h, color);
        graphics.pose().popPose();
    }

    public void sprite(String name, int x, int y, int w, int h) {
        graphics.blitSprite(RenderType::guiTextured, ResourceLocation.withDefaultNamespace(name), x, y, w, h);
    }

    public void texture(String path, int x, int y, int w, int h, int u, int v, int regionW, int regionH) {
        graphics.blit(RenderType::guiTextured, ResourceLocation.withDefaultNamespace(path), x, y, u, v, w, h, regionW, regionH, 256, 256);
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
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 50);
        graphics.pose().scale(scale, scale, 1);
    }

    public void pop() {
        graphics.pose().popPose();
    }

    public void tooltip(List<Component> lines, Optional<TooltipComponent> image, ItemStack stack, int x, int y) {
        graphics.renderTooltip(FONT, lines, image, x, y, stack.get(DataComponents.TOOLTIP_STYLE));
    }

    public void itemTooltip(ItemStack stack, int x, int y) {
        graphics.renderTooltip(FONT, stack, x, y);
    }

    public void help(List<FormattedCharSequence> lines, int x, int y) {
        Screens.current().setTooltipForNextRenderPass(lines);
    }
}
