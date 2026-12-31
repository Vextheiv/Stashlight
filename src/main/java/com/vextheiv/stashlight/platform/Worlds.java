package com.vextheiv.stashlight.platform;

import net.minecraft.world.level.Level;

public final class Worlds {
    private Worlds() {}

    public static String dimension(Level level) {
        return level.dimension().identifier().toString();
    }
}
