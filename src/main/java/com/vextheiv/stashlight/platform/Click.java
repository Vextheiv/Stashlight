package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;

public record Click(MouseButtonEvent event, boolean doubled) {
    public double x() {
        return event.x();
    }

    public double y() {
        return event.y();
    }

    public int button() {
        return event.button();
    }

    public void sendTo(EditBox field) {
        field.mouseClicked(event, doubled);
    }
}
