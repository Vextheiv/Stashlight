package com.vextheiv.stashlight.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class Screens {
    private static final Minecraft MC = Minecraft.getInstance();

    private Screens() {}

    public static Screen current() {
        return MC.gui.screen();
    }

    public static void open(Screen screen) {
        MC.gui.setScreen(screen);
    }

    public static void overlay(Component message) {
        MC.gui.hud.setOverlayMessage(message, false);
    }
}
