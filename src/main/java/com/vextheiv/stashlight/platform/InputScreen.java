package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class InputScreen extends Screen {
    InputScreen(Component title) {
        super(title);
    }

    protected abstract boolean clicked(Click click);

    protected abstract boolean pressed(Key key);

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return clicked(new Click(x, y, button)) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int code, int scancode, int modifiers) {
        return pressed(new Key(code, scancode, modifiers)) || super.keyPressed(code, scancode, modifiers);
    }
}
