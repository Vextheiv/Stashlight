package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Function;

public final class CycleButtons {
    private CycleButtons() {}

    public static <T> CycleButton<T> create(int width, int height, T[] values, T value, Function<T, Component> label, Consumer<T> changed) {
        return CycleButton.builder(label).withInitialValue(value)
            .withValues(values)
            .displayOnlyValue()
            .create(0, 0, width, height, Component.empty(), (button, v) -> changed.accept(v));
    }
}
