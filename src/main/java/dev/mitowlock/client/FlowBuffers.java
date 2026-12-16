package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import java.util.Map;

final class FlowBuffers {
    private final RenderType shadow;
    private final RenderType light;
    private final MultiBufferSource.BufferSource buffers;

    FlowBuffers(RenderType shadow, RenderType light) {
        this.shadow = shadow;
        this.light = light;
        buffers = MultiBufferSource.immediateWithBuffers(Map.of(
                shadow, new BufferBuilder(4096), light, new BufferBuilder(4096)), new BufferBuilder(256));
    }

    VertexConsumer shadow() {
        return buffers.getBuffer(shadow);
    }

    VertexConsumer light() {
        return buffers.getBuffer(light);
    }

    void finish() {
        buffers.endBatch(shadow);
        buffers.endBatch(light);
    }
}
