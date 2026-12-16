package dev.mitowlock.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL30;

/** Accumulate the VFX on transparent black before placing the result over the finished scene. */
final class FlowComposite {
    private static final float[] CLEAR = new float[4];
    private static final BufferBuilder TRIANGLE = new BufferBuilder(64);
    private static TextureTarget layer;

    private FlowComposite() {
    }

    static void render(RenderTarget scene, Runnable flush) {
        ShaderInstance previous = RenderSystem.getShader();
        int texture = RenderSystem.getShaderTexture(0);
        try {
            if (layer == null) {
                layer = new TextureTarget(scene.width, scene.height, false, Minecraft.ON_OSX);
            } else if (layer.width != scene.width || layer.height != scene.height) {
                layer.resize(scene.width, scene.height, Minecraft.ON_OSX);
            }
            pass(scene, flush, FlowShaders.composite());
            // Reuse the color attachment after the aura, with depth still read-only.
            if (FlowOutline.pending()) pass(scene, FlowOutline::mask, FlowShaders.outline());
        } finally {
            RenderSystem.setShaderTexture(0, texture);
            RenderSystem.setShader(() -> previous);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }

    private static void accumulate(RenderTarget scene, Runnable flush) {
        layer.bindWrite(false);
        // Borrow the current depth texture, including the inventory model. The
        // layer owns only color. Never clear or write the scene's depth.
        GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT,
                GL30.GL_TEXTURE_2D, scene.getDepthTextureId(), 0);
        try {
            GL30.glClearBufferfv(GL30.GL_COLOR, 0, CLEAR);
            flush.run();
        } finally {
            GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT,
                    GL30.GL_TEXTURE_2D, 0, 0);
        }
    }

    private static void pass(RenderTarget scene, Runnable draw, ShaderInstance shader) {
        try {
            accumulate(scene, draw);
        } finally {
            scene.bindWrite(false);
        }
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, layer.getColorTextureId());
        // Clip-space triangle. An active GUI scissor also clips this pass.
        TRIANGLE.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION);
        TRIANGLE.vertex(-1, -1, 0).endVertex();
        TRIANGLE.vertex(3, -1, 0).endVertex();
        TRIANGLE.vertex(-1, 3, 0).endVertex();
        BufferUploader.drawWithShader(TRIANGLE.end());
    }
}
