package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

final class CrowAura {
    private static final float TAU = Mth.TWO_PI;
    private static final Sprite[][] BIRD_FRAMES = {row(0), row(1)};
    private static final Sprite[][] BIRD_EDGES = {row(2), row(3)};
    private static final Sprite[] VIOLET_HAZE = row(4);
    private static final Sprite[] FEATHERS = row(5);

    private final FlowView view;
    private final FlowBuffers buffers;

    CrowAura(FlowView view) {
        this.view = view;
        this.buffers = new FlowBuffers(FlowRenderTypes.CROW_SHADOW, FlowRenderTypes.CROW_LIGHT);
    }

    void render(PoseStack.Pose pose, float elapsed, int id, float yaw, float height, float fade, boolean nearby) {
        float time = elapsed + 23 * noise(id);
        VertexConsumer shadow = buffers.shadow();
        VertexConsumer light = buffers.light();
        renderHaze(shadow, light, pose, time, yaw, height, fade, nearby ? 10 : 6);
        renderFlock(shadow, light, pose, time, yaw, height, fade, nearby ? 12 : 6);
        renderFeathers(light, pose, time, yaw, height, fade, nearby ? 8 : 3);
    }

    void finish() {
        buffers.finish();
    }

    private void renderHaze(VertexConsumer shadow, VertexConsumer light, PoseStack.Pose pose,
                            float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = (time + i * 3.12f) / (11 + i % 4 * 1.9f);
            int emission = Mth.floor(clock);
            float life = clock - emission;
            float power = envelope(life, 0.20f, 0.96f, 0.40f);
            if (power < 0.025f) {
                continue;
            }

            int key = i * 83 + emission * 119;
            float turn = yaw + i * 2.39996f + (noise(key + 11) - 0.5f) * 0.55f + 0.46f * life;
            float r = 0.37f + 0.23f * life + 0.12f * noise(key + 219);
            float y = height * (0.03f + (i % 5) * 0.19f + 0.18f * life);
            float width = 0.21f + 0.22f * noise(key + 104) + 0.09f * life;
            float angle = 0.91f * Mth.sin(turn * 1.3f);
            float x = Mth.cos(turn) * r;
            float z = Mth.sin(turn) * r;
            Sprite sprite = VIOLET_HAZE[(i + emission) & 7];
            billboard(shadow, pose, sprite, x, y, z, width * 1.12f, width * 1.04f, angle, false,
                    0x100825, power * fade * 0.81f);
            float flicker = 0.58f + 0.42f * Mth.sin(TAU * (life * 1.3f + noise(key + 9)));
            int color = i % 4 == 0 ? 0xbc23ff : 0x5527ff;
            billboard(light, pose, sprite, x, y + 0.02f, z, width, width * 0.97f, angle, false,
                    color, power * fade * (0.36f + 0.62f * flicker));
        }
    }

    private void renderFlock(VertexConsumer shadow, VertexConsumer light, PoseStack.Pose pose,
                             float time, float yaw, float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float period = 18.0f + i % 5 * 2.1f;
            float clock = time / period + i * 0.213f;
            int emission = Mth.floor(clock);
            float life = clock - emission;
            float opacity = envelope(life, 0.105f, 0.94f, 0.29f) * fade;
            if (opacity < 0.028f) {
                continue;
            }

            int key = i * 277 + emission * 577;
            float id = noise(key + 482);
            float approach = yaw + TAU * (i * 0.381f + noise(key + 213) * 0.35f);
            float bend = (noise(key + 942) - 0.5f) * 0.69f;
            float turn = approach + bend * life;
            float radius = 0.24f + 0.18f * id + life * (1.09f + 0.97f * noise(key + 45));
            float rise = 0.32f + 0.67f * noise(key + 319);
            float start = 0.11f + 0.72f * noise(key + 3197);
            float x = Mth.cos(turn) * radius;
            float y = height * start + rise * life + 0.074f * Mth.sin(TAU * (life + id));
            float z = Mth.sin(turn) * radius;

            float direction = turn + bend * radius * 0.40f;
            float dx = Mth.cos(direction);
            float dz = Mth.sin(direction);
            float sideways = dx * view.right.x + dz * view.right.z;
            // Silhouettes are painted sprites. Their centres move and are depth-tested in world space.
            int birdView = Math.abs(sideways) > 0.48f ? 0 : 1;
            boolean facingLeft = birdView == 0 && sideways < 0;
            float screenRise = view.up.y * rise * 0.44f + view.up.x * dx + view.up.z * dz;
            float bank = birdView == 0
                    ? Mth.clamp((float) Mth.atan2(screenRise, Math.abs(sideways)) * (facingLeft ? -1 : 1), -0.67f, 0.67f)
                    : Mth.clamp(-sideways * 0.80f, -0.38f, 0.38f);
            int frame = Mth.floor(time * (1.02f + 0.35f * id) + 17 * i + id * 8) & 7;
            float size = (0.106f + 0.125f * id) * (1.10f - 0.26f * life);

            boolean violet = (i + emission) % 5 < 2;
            billboard(shadow, pose, BIRD_FRAMES[birdView][frame], x, y, z, size, size, bank, facingLeft,
                    violet ? 0x3a1676 : 0x0e0919, opacity);
            if (violet) {
                int tint = i % 3 == 0 ? 0xb31dff : 0x7041ff;
                billboard(light, pose, BIRD_EDGES[birdView][frame], x, y, z, size, size, bank, facingLeft,
                        tint, opacity * (0.45f + 0.51f * (1 - life)));
            }
        }
    }

    private void renderFeathers(VertexConsumer light, PoseStack.Pose pose, float time, float yaw,
                                float height, float fade, int count) {
        for (int i = 0; i < count; i++) {
            float clock = time / (8 + i % 5 * 2) + i * 0.39f;
            int emission = Mth.floor(clock);
            float life = clock - emission;
            float opacity = envelope(life, 0.15f, 0.89f, 0.48f) * fade;
            if (opacity < 0.06f) {
                continue;
            }

            int key = i * 503 + emission * 249;
            float turn = yaw + TAU * noise(key + 773);
            float r = 0.38f + (0.79f + 0.34f * noise(key + 55)) * life;
            float y = height * (0.04f + 0.75f * noise(key + 458)) + 0.57f * life;
            float width = 0.032f + 0.071f * noise(key + 250);
            billboard(light, pose, FEATHERS[(i + emission) & 7], Mth.cos(turn) * r, y, Mth.sin(turn) * r,
                    width, width * 1.26f, turn * 0.47f + life, false,
                    i % 3 == 0 ? 0xc321ff : 0x692dff, opacity * 0.71f);
        }
    }

    private void billboard(VertexConsumer mesh, PoseStack.Pose pose, Sprite sprite, float x, float y, float z,
                           float width, float height, float angle, boolean mirror, int color, float opacity) {
        plane(mesh, pose, sprite, x, y, z, width, height, angle, mirror, color, opacity, view.right);
    }

    private void plane(VertexConsumer mesh, PoseStack.Pose pose, Sprite sprite, float x, float y, float z,
                       float width, float height, float angle, boolean mirror, int color, float opacity, org.joml.Vector3f axis) {
        float c = Mth.cos(angle);
        float s = Mth.sin(angle);
        float ax = (axis.x * c + view.up.x * s) * width;
        float ay = (axis.y * c + view.up.y * s) * width;
        float az = (axis.z * c + view.up.z * s) * width;
        float bx = (view.up.x * c - axis.x * s) * height;
        float by = (view.up.y * c - axis.y * s) * height;
        float bz = (view.up.z * c - axis.z * s) * height;
        float u0 = mirror ? sprite.u1 : sprite.u0;
        float u1 = mirror ? sprite.u0 : sprite.u1;
        int alpha = view.billboardAlpha((int) (opacity * 255), x, y, z);
        vertex(mesh, pose, x - ax - bx, y - ay - by, z - az - bz, u0, sprite.v1, color, alpha);
        vertex(mesh, pose, x + ax - bx, y + ay - by, z + az - bz, u1, sprite.v1, color, alpha);
        vertex(mesh, pose, x + ax + bx, y + ay + by, z + az + bz, u1, sprite.v0, color, alpha);
        vertex(mesh, pose, x - ax + bx, y - ay + by, z - az + bz, u0, sprite.v0, color, alpha);
    }

    private void vertex(VertexConsumer mesh, PoseStack.Pose pose, float x, float y, float z,
                        float u, float v, int color, int alpha) {
        mesh.vertex(pose.pose(), x, y, z).color(color >> 16 & 255, color >> 8 & 255, color & 255, view.alpha(alpha, x, y, z))
                .uv(u, v).endVertex();
    }

    private static float envelope(float life, float attack, float end, float release) {
        return smooth(life / attack) * smooth((end - life) / release);
    }

    private static float smooth(float value) {
        float t = Mth.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static float noise(int value) {
        value = (value ^ (value >>> 16)) * 0x7feb352d;
        value = (value ^ (value >>> 15)) * 0x846ca68b;
        return ((value ^ (value >>> 16)) >>> 8) * 0x1.0p-24f;
    }

    private static Sprite[] row(int y) {
        Sprite[] result = new Sprite[8];
        for (int x = 0; x < result.length; x++) {
            result[x] = new Sprite((x * 64 + 1.5f) / 512, (y * 64 + 1.5f) / 512,
                    (x * 64 + 62.5f) / 512, (y * 64 + 62.5f) / 512);
        }
        return result;
    }

    private record Sprite(float u0, float v0, float u1, float v1) {
    }
}
