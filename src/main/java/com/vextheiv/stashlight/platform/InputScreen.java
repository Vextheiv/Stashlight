package com.vextheiv.stashlight.platform;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

abstract class InputScreen extends Screen {
    InputScreen(Component title) {
        super(title);
    }

    protected abstract boolean clicked(Click click);

    protected abstract boolean pressed(Key key);

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        return clicked(new Click(event, doubled)) || super.mouseClicked(event, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return pressed(new Key(event)) || super.keyPressed(event);
    }
}
