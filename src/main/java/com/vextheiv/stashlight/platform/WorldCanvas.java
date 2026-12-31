package com.vextheiv.stashlight.platform;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WorldCanvas implements AutoCloseable {
    private static final int BUFFER_SIZE = 4096;
    private static final int[][] FACES = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};

    private final Vec3 camera;
    private final ByteBufferBuilder fillBuffer = new ByteBufferBuilder(BUFFER_SIZE), lineBuffer = new ByteBufferBuilder(BUFFER_SIZE);
    private final BufferBuilder fills = new BufferBuilder(fillBuffer, VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
    private final BufferBuilder lines = new BufferBuilder(lineBuffer, VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

    public WorldCanvas(Vec3 camera) {
        this.camera = camera;
    }

    public void box(AABB box, int fill, int line) {
        Vec3[] corners = new Vec3[8];
        for (int i = 0; i < corners.length; i++) {
            corners[i] = new Vec3((i & 4) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 1) == 0 ? box.minZ : box.maxZ);
        }
        for (int[] face : FACES) {
            for (int i : new int[]{0, 1, 2, 0, 2, 3}) add(fills, corners[face[i]], fill);
        }
        for (int i = 0; i < corners.length; i++) {
            for (int axis = 1; axis < corners.length; axis <<= 1) if ((i & axis) == 0) line(corners[i], corners[i | axis], line);
        }
    }

    public void line(Vec3 from, Vec3 to, int color) {
        add(lines, from, color);
        add(lines, to, color);
    }

    private void add(BufferBuilder buffer, Vec3 p, int color) {
        buffer.addVertex((float) (p.x - camera.x), (float) (p.y - camera.y), (float) (p.z - camera.z)).setColor(color);
    }

    @Override
    public void close() {
        try (fillBuffer; lineBuffer; MeshData fill = fills.build(); MeshData line = lines.build()) {
            if (fill != null) WorldMeshes.draw(fill);
            if (line != null) WorldMeshes.draw(line);
        }
    }
}
