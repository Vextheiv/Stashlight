package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vextheiv.stashlight.Esp;
import com.vextheiv.stashlight.platform.WorldCanvas;
import com.vextheiv.stashlight.platform.WorldMeshes;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class WorldRenderMixin {
    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void stashlight$draw(CallbackInfo ci, @Local(argsOnly = true) DeltaTracker delta, @Local(argsOnly = true) Camera camera,
                                 @Local(argsOnly = true, ordinal = 0) Matrix4f view) {
        WorldMeshes.withView(view, () -> {
            try (WorldCanvas canvas = new WorldCanvas(camera.getPosition())) {
                Esp.draw(canvas, camera.getPosition(), new Vec3(camera.getLookVector()), delta.getGameTimeDeltaPartialTick(true));
            }
        });
    }
}
