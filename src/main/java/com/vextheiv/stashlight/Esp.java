package com.vextheiv.stashlight;

import com.vextheiv.stashlight.platform.WorldCanvas;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Esp {
    private static final double NEAR = 0.1;

    private Esp() {}

    public static void draw(WorldCanvas canvas, Vec3 camera, Vec3 forward, float delta) {
        Minecraft mc = Minecraft.getInstance();
        Stashlight index = Stashlight.INSTANCE;
        if (index.selected().isEmpty() || mc.level == null || !index.isActiveHere()) return;
        Map<UUID, Entity> entities = new HashMap<>();
        for (Entity e : mc.level.entitiesForRendering()) if (Container.of(e) != null) entities.put(e.getUUID(), e);

        for (Container c : index.active()) {
            List<Palette> colors = index.selected().stream().filter(c.items::containsKey).map(index::colorOf).distinct().toList();
            if (colors.isEmpty()) continue;
            Entity e = c.entity == null ? null : entities.get(c.entity);
            AABB box = e == null ? box(c) : box(e, delta);
            double height = box.getYsize() / colors.size();
            for (int i = 0; i < colors.size(); i++) {
                Palette color = colors.get(i);
                AABB part = new AABB(box.minX, box.minY + height * i, box.minZ, box.maxX, box.minY + height * (i + 1), box.maxZ);
                if (Config.boxes) canvas.box(part, color.fill, color.argb);
                if (Config.tracer) tracer(canvas, camera, forward, part.getCenter(), color.argb);
            }
        }
    }

    private static void tracer(WorldCanvas canvas, Vec3 camera, Vec3 forward, Vec3 target, int color) {
        Vec3 start = camera.add(forward), line = target.subtract(start);
        double depth = 1 + line.dot(forward);
        canvas.line(start, depth >= NEAR ? target : start.add(line.scale((1 - NEAR) / (1 - depth))), color);
    }

    private static AABB box(Entity e, float delta) {
        return e.getBoundingBox().move(e.getPosition(delta).subtract(e.position()));
    }

    private static AABB box(Container c) {
        BlockPos a = c.pos(), b = c.other == null ? a : c.other;
        boolean chest = c.kind == Container.Kind.SINGLE || c.kind == Container.Kind.DOUBLE;
        double in = chest ? 1 / 16.0 : 0;
        return new AABB(Math.min(a.getX(), b.getX()) + in, a.getY(), Math.min(a.getZ(), b.getZ()) + in,
            Math.max(a.getX(), b.getX()) + 1 - in, a.getY() + (chest ? 14 / 16.0 : 1), Math.max(a.getZ(), b.getZ()) + 1 - in);
    }
}
