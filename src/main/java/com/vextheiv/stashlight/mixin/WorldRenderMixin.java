package com.vextheiv.stashlight.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vextheiv.stashlight.Esp;
import com.vextheiv.stashlight.platform.Cameras;
import com.vextheiv.stashlight.platform.WorldCanvas;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class WorldRenderMixin {
    @Inject(method = "emitGizmos", at = @At("TAIL"))
    private void stashlight$draw(CallbackInfo ci, @Local(argsOnly = true) float delta) {
        Camera camera = Cameras.main();
        Esp.draw(new WorldCanvas(), camera.position(), new Vec3(camera.forwardVector()), delta);
    }
}
