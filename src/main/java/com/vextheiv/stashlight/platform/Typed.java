package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;

public record Typed(CharacterEvent event) {
    public boolean sendTo(EditBox field) {
        return field.charTyped(event);
    }
}
