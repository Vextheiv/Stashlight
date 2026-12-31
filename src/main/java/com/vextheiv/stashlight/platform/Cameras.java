package com.vextheiv.stashlight.platform;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;

public final class Cameras {
    private Cameras() {}

    public static Camera main() {
        return Minecraft.getInstance().gameRenderer.getMainCamera();
    }
}
