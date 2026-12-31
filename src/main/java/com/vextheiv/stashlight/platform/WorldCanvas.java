package com.vextheiv.stashlight.platform;

import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WorldCanvas {
    private static final float WIDTH = 1;

    public void box(AABB box, int fill, int line) {
        Gizmos.cuboid(box, GizmoStyle.strokeAndFill(line, WIDTH, bothSides(fill))).setAlwaysOnTop();
    }

    private static int bothSides(int color) {
        float clear = 1 - (color >>> 24) / 255f;
        return Math.round((1 - clear * clear) * 255) << 24 | color & 0xFFFFFF;
    }

    public void line(Vec3 from, Vec3 to, int color) {
        Gizmos.line(from, to, color, WIDTH).setAlwaysOnTop();
    }
}
