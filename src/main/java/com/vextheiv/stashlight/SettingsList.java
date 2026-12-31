package com.vextheiv.stashlight;

import com.vextheiv.stashlight.platform.Canvas;
import com.vextheiv.stashlight.platform.PaintedList;
import com.vextheiv.stashlight.platform.Widgets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class SettingsList extends PaintedList {
    private static final int ROW_WIDTH = 300, ROW_HEIGHT = 24, GAP = 4;

    SettingsList(Minecraft client, int width, HeaderAndFooterLayout layout) {
        super(client, width, layout.getContentHeight(), layout.getHeaderHeight(), ROW_HEIGHT);
    }

    void section(String name) {
        addEntry(new Setting(Component.literal(name).withStyle(ChatFormatting.BOLD), null, List.of()));
    }

    void row(String name, String help, AbstractWidget... controls) {
        addEntry(new Setting(Component.literal(name), Component.literal(help), List.of(controls)));
    }

    @Override
    public int getRowWidth() {
        return Math.min(ROW_WIDTH, width - 30);
    }

    public final class Setting extends Row {
        public final Component name;
        private final Component help;
        private final List<AbstractWidget> controls;

        private Setting(Component name, Component help, List<AbstractWidget> controls) {
            this.name = name;
            this.help = help;
            this.controls = controls;
        }

        @Override
        protected void paint(Canvas canvas, int x, int y, int w, int h, int mx, int my, boolean hovered) {
            var font = minecraft.font;
            int right = x + w, textY = y + (h - font.lineHeight) / 2;
            if (controls.isEmpty()) {
                textY += 3;
                canvas.text(name, x, textY, 0xFFFFFFFF, true);
                canvas.fill(x + font.width(name) + 6, textY + 4, right, textY + 5, 0x60FFFFFF);
                return;
            }
            canvas.text(name, x + 6, textY, 0xFFDDDDDD, true);
            for (AbstractWidget control : controls.reversed()) {
                if (control instanceof EditBox field && !field.isVisible()) continue;
                right -= control.getWidth();
                control.setPosition(right, y);
                Widgets.draw(canvas, control, mx, my);
                right -= GAP;
            }
            if (hovered && mx < right) {
                canvas.help(font.split(help, 200), mx, my);
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return controls;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return controls;
        }
    }
}
