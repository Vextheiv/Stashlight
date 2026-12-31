package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.components.EditBox;

public record Click(double x, double y, int button) {
    public void sendTo(EditBox field) {
        field.mouseClicked(x, y, button);
    }
}
