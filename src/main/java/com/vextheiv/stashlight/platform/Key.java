package com.vextheiv.stashlight.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;

public record Key(int code, int scancode, int modifiers) {
    public InputConstants.Key bind() {
        return InputConstants.getKey(code, scancode);
    }

    public boolean isText() {
        return TextKeys.contains(code);
    }

    public boolean isEscape() {
        return code == InputConstants.KEY_ESCAPE;
    }

    public boolean isEnter() {
        return code == InputConstants.KEY_RETURN || code == InputConstants.KEY_NUMPADENTER;
    }

    public boolean matches(KeyMapping mapping) {
        return mapping.matches(code, scancode);
    }

    public void sendTo(EditBox field) {
        field.keyPressed(code, scancode, modifiers);
    }
}
