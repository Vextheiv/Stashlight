package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.components.EditBox;

public record Typed(char character, int modifiers) {
    public boolean sendTo(EditBox field) {
        return field.charTyped(character, modifiers);
    }
}
