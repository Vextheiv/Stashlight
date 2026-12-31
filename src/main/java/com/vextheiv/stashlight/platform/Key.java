package com.vextheiv.stashlight.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;

public record Key(KeyEvent event) {
    public InputConstants.Key bind() {
        return InputConstants.getKey(event);
    }

    public boolean isText() {
        return TextKeys.contains(event.key());
    }

    public boolean isEscape() {
        return event.isEscape();
    }

    public boolean isEnter() {
        return event.isConfirmation();
    }

    public boolean matches(KeyMapping mapping) {
        return mapping.matches(event);
    }

    public void sendTo(EditBox field) {
        field.keyPressed(event);
    }
}
