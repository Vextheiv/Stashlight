package com.vextheiv.stashlight.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public final class Widgets {
    private Widgets() {}

    public static void draw(Canvas canvas, AbstractWidget widget, int mouseX, int mouseY) {
        widget.extractRenderState(canvas.graphics(), mouseX, mouseY, 0);
    }

    public static void clickSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }
}
