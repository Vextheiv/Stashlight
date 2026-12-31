package com.vextheiv.stashlight.platform;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.util.OptionalInt;

public final class WorldMeshes {
    private static final RenderPipeline FILLS = pipeline("fills", VertexFormat.Mode.TRIANGLES);
    private static final RenderPipeline LINES = pipeline("lines", VertexFormat.Mode.DEBUG_LINES);

    private WorldMeshes() {}

    private static RenderPipeline pipeline(String name, VertexFormat.Mode mode) {
        return RenderPipeline.builder()
            .withLocation(ResourceLocation.fromNamespaceAndPath("stashlight", "pipeline/" + name))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withUniform("ModelViewMat", UniformType.MATRIX4X4)
            .withUniform("ProjMat", UniformType.MATRIX4X4)
            .withUniform("ColorModulator", UniformType.VEC4)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, mode)
            .build();
    }

    public static void withView(Matrix4f view, Runnable drawing) {
        RenderSystem.getModelViewStack().pushMatrix().mul(view);
        drawing.run();
        RenderSystem.getModelViewStack().popMatrix();
    }

    static void draw(MeshData mesh) {
        MeshData.DrawState state = mesh.drawState();
        GpuBuffer vertices = state.format().uploadImmediateVertexBuffer(mesh.vertexBuffer());
        var target = Minecraft.getInstance().getMainRenderTarget().getColorTexture();
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(target, OptionalInt.empty())) {
            pass.setPipeline(state.mode() == VertexFormat.Mode.TRIANGLES ? FILLS : LINES);
            pass.setVertexBuffer(0, vertices);
            pass.draw(0, state.vertexCount());
        }
    }
}
