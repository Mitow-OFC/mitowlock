package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

final class FlowSpriteBatch implements FlowSprites, SnakeWrap.Sink {
    private final float atlasSize;
    private static final int TILE = 128;

    private final int lastColorRow;
    private final FlowView view;
    private final FlowBuffers buffers;
    private PoseStack.Pose pose;
    private VertexConsumer shadows;
    private VertexConsumer lights;

    FlowSpriteBatch(FlowView view, RenderType translucent, RenderType emissive, int lastColorRow) {
        this(view, translucent, emissive, lastColorRow, 8);
    }

    FlowSpriteBatch(FlowView view, RenderType translucent, RenderType emissive, int lastColorRow, int columns) {
        this.atlasSize = columns * TILE;
        this.view = view;
        this.lastColorRow = lastColorRow;
        this.buffers = new FlowBuffers(translucent, emissive);
    }

    void begin(PoseStack.Pose pose) {
        this.pose = pose;
        shadows = buffers.shadow();
        lights = buffers.light();
    }

    void finish() {
        buffers.finish();
    }

    @Override
    public void draw(int row, int column, float x, float y, float z,
                     float width, float height, float angle, float opacity) {
        plane(row, column, x, y, z, width, height, angle, opacity, view.right);
    }

    private void plane(int row, int column, float x, float y, float z,
                       float width, float height, float angle, float opacity, org.joml.Vector3f axis) {
        float c = Mth.cos(angle);
        float s = Mth.sin(angle);
        float ax = (axis.x * c + view.up.x * s) * width;
        float ay = (axis.y * c + view.up.y * s) * width;
        float az = (axis.z * c + view.up.z * s) * width;
        float bx = (view.up.x * c - axis.x * s) * height;
        float by = (view.up.y * c - axis.y * s) * height;
        float bz = (view.up.z * c - axis.z * s) * height;
        float u0 = (column * TILE + 1.5f) / atlasSize;
        float v0 = (row * TILE + 1.5f) / atlasSize;
        float u1 = u0 + (TILE - 3) / atlasSize;
        float v1 = v0 + (TILE - 3) / atlasSize;
        int alpha = view.billboardAlpha((int) (opacity * 255), x, y, z);
        VertexConsumer mesh = row <= lastColorRow ? shadows : lights;
        vertex(mesh, x - ax - bx, y - ay - by, z - az - bz, u0, v1, alpha);
        vertex(mesh, x + ax - bx, y + ay - by, z + az - bz, u1, v1, alpha);
        vertex(mesh, x + ax + bx, y + ay + by, z + az + bz, u1, v0, alpha);
        vertex(mesh, x - ax + bx, y - ay + by, z - az + bz, u0, v0, alpha);
    }

    @Override
    public void stripVertex(int row, int column, float x, float y, float z, float u, float v, float opacity) {
        float atlasU = (column * TILE + 1.5f + u * (TILE - 3)) / atlasSize;
        float atlasV = (row * TILE + 1.5f + v * (TILE - 3)) / atlasSize;
        vertex(row <= lastColorRow ? shadows : lights, x, y, z, atlasU, atlasV, (int) (opacity * 255));
    }

    private void vertex(VertexConsumer mesh, float x, float y, float z, float u, float v, int alpha) {
        mesh.vertex(pose.pose(), x, y, z).color(255, 255, 255, view.alpha(alpha, x, y, z))
                .uv(u, v).endVertex();
    }
}
