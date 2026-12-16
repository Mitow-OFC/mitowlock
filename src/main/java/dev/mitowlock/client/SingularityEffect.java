package dev.mitowlock.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Singularity's flame cycle, rising skulls, stardust and head-local half mask. */
final class SingularityEffect {
    private static final float UNIT = .9375f / 16;
    private static final float TAU = 6.2831853f;

    static final class Head {
        final Matrix4f local = new Matrix4f();

        void capture(ModelPart head) {
            local.translation(head.x, head.y, head.z)
                    .rotateZYX(head.zRot, head.yRot, head.xRot)
                    .scale(head.xScale, head.yScale, head.zScale);
        }
    }

    private final FlowSpriteBatch out;
    private final FlowView view;
    private final Matrix4f skull = new Matrix4f();
    private final Vector3f point = new Vector3f();
    private final Vector3f center = new Vector3f();

    SingularityEffect(FlowSpriteBatch out, FlowView view) {
        this.out = out;
        this.view = view;
    }

    void draw(Head pose, float ticks, int id, float yaw, float height, boolean crouched,
              float fade, boolean nearby) {
        float time = ticks * .05f + (id & 63) * .157f;
        float size = Math.min(1, height / 1.8f);
        float c = Mth.cos(yaw) * size, s = Mth.sin(yaw) * size;
        int f = (int) (time * 30) % 48;
        // The broad blue core has a continuous silhouette even edge-on. Moving
        // plumes, sparks and skulls have their own positions in the player's frame.
        float depth = .335f * size;
        float wave = Mth.sin(time * 6);
        float cx = -view.towardCamera.x * depth, cz = -view.towardCamera.z * depth;
        float cy = height * .562f - view.towardCamera.y * depth;
        out.draw(f / 8, f % 8, cx, cy, cz, size * (1.32f + .038f * wave),
                height * .635f, 0, fade);
        out.draw(7, 0, cx, cy, cz, size * 1.49f, height * .818f, 0, .45f * fade);

        for (int side = -1; side <= 1; side += 2) {
            for (int j = 0; j < (nearby ? 8 : 4); j++) {
                float phase = j * 2.41f + side * 1.93f;
                float age = fract(time * (.84f + .075f * (j % 4)) + phase);
                float pulse = fade * envelope(age);
                float y = .048f + age * (1.32f - .34f * age);
                float x = side * (.185f + .228f * Mth.sin(y * 3.16f) + .065f * Mth.sin(phase + time * 5));
                float z = .055f * Mth.cos(phase);
                float r = (.33f - age * .105f) * size;
                float tilt = .32f * Mth.sin(phase + age * 4.1f);
                out.draw(6, 3 + (f / 4 + j) % 5, c * x - s * z - .16f * view.towardCamera.x,
                        height * y, s * x + c * z - .16f * view.towardCamera.z,
                        side * r, (.252f - .06f * age) * height, tilt, pulse * .86f);
                out.draw(7, 2, c * x - s * z - .095f * view.towardCamera.x,
                        height * y, s * x + c * z - .095f * view.towardCamera.z,
                        r * 1.23f, height * .23f, tilt, pulse * .42f);
            }
            // White-blue pools at the hands and ankles.
            for (int j = 0; j < 2; j++) {
                float x = side * (j == 0 ? .416f : .166f);
                float y = height * (j == 0 ? .407f : .06f);
                float k = fade * (.77f + .21f * Mth.sin(time * 8 + j * 2.4f + side));
                out.draw(7, 2, c * x - .14f * view.towardCamera.x, y,
                        s * x - .14f * view.towardCamera.z, .41f * size, .319f * size, 0, k);
                out.draw(7, 7, c * x + .24f * size * view.towardCamera.x, y,
                        s * x + .24f * size * view.towardCamera.z, .216f * size, .121f * size, 0, k * .73f);
            }
        }

        skulls(time, c, s, size, height, fade, nearby);
        dust(time, c, s, size, height, fade, nearby);
        if (nearby && !view.isInventory()) {
            float r = size * (1.46f + wave * .039f);
            for (int i = 0; i < 4; i++) {
                float u = i == 1 || i == 2 ? 1 : 0;
                float v = i >= 2 ? 1 : 0;
                out.stripVertex(7, 3, (2 * u - 1) * r, .021f, (2 * v - 1) * r, u, v, fade * .64f);
            }
        }
        face(pose, yaw, crouched, time, fade);
    }

    private void skulls(float time, float c, float s, float size, float h, float fade, boolean near) {
        for (int i = 0; i < (near ? 9 : 5); i++) {
            float t = time * (.71f + .09f * (i % 4)) + i * .618034f;
            float age = fract(t);
            int key = 79 * (int) t + i * 311;
            float angle = i * 2.4f + hash(key) * 1.5f;
            float level = hash(key + 5);
            float radius = .47f + .255f * Mth.sin(level * 3.14f) + age * .155f;
            float x = radius * Mth.cos(angle);
            float z = radius * Mth.sin(angle) * .82f;
            float y = (.008f + level * .90f + age * .174f) * h;
            float w = (.112f + hash(key + 23) * .058f) * size * (.87f + .17f * age);
            float tilt = (hash(key + 16) - .5f) * .52f + age * .095f;
            float a = envelope(age) * fade * .88f;
            boolean lit = (key & 1) != 0;
            float px = c * x - s * z, pz = s * x + c * z;
            // Let the head occlude drifting skulls near eye level.
            if (y > h * .745f) {
                float behind = Mth.clamp((y / h - .745f) / .094f, 0, 1)
                        * Math.max(0, px * view.towardCamera.x + pz * view.towardCamera.z);
                px -= behind * view.towardCamera.x;
                pz -= behind * view.towardCamera.z;
            }
            out.draw(6, lit ? 1 : 0, px, y, pz, w, w * 1.07f, tilt, a * .94f);
            if (lit) {
                out.draw(7, 6, px, y, pz, w, w * 1.07f, tilt, a);
                out.draw(7, 0, px, y, pz, w * 1.7f, w * 1.73f, tilt, a * .55f);
            }
        }
    }

    private void dust(float time, float c, float s, float size, float h, float fade, boolean near) {
        for (int i = 0; i < (near ? 180 : 27); i++) {
            float t = time * (.85f + .17f * (i % 5)) + i * .7548777f;
            float age = fract(t);
            int n = (int) t * 151 + 97 * i;
            float angle = hash(n + 31) * TAU;
            float radius = .16f + .43f * hash(n + 17) + .14f * age;
            float x = Mth.cos(angle) * radius, z = Mth.sin(angle) * radius * .8f;
            float y = (.024f + hash(n + 7) * .903f + age * .111f) * h;
            float r = size * (.009f + .018f * hash(n + 57));
            boolean burst = near && i % 47 == 0;
            if (burst) r = .18f * size;
            out.draw(7, burst ? 5 : 1, c * x - s * z, y, s * x + c * z, r, r, 0,
                    fade * envelope(age) * (burst ? .62f : 1));
        }
    }

    private void face(Head pose, float yaw, boolean crouched, float time, float fade) {
        skull.translation(0, 24.016f * UNIT - (crouched ? .125f : 0), 0)
                .rotateY(-yaw).scale(UNIT, -UNIT, -UNIT);
        if (pose != null) skull.mul(pose.local);
        // The half-mask is in model pixels, just outside the second skin layer.
        for (int i = 0; i < 4; i++) {
            float u = i == 1 || i == 2 ? 1 : 0;
            float v = i >= 2 ? 1 : 0;
            skull.transformPosition(point.set(-4.45f + 5.91f * u, -7.17f + 7.16f * v, -4.56f));
            out.stripVertex(6, 2, point.x, point.y, point.z, u, v, fade);
        }
        // The blue flare is visible from behind in the clip. Its projected center
        // stays on the head, while the painted nose and cheek remain on the front.
        skull.transformDirection(point.set(0, 0, -1)).normalize();
        float front = Math.max(0, point.dot(view.towardCamera));
        float mask = Mth.clamp((front - .04f) / .42f, 0, 1);
        mask *= mask * (3 - 2 * mask);
        skull.transformPosition(point.set(-1.87f, -3.44f, -.86f - 3.70f * mask));
        // Put the flare just in front of the head's bounding sphere. Translating
        // along its projection ray preserves alignment even on the far cheek.
        skull.transformPosition(center.set(0, -4, 0));
        float shift = Math.max(0, .428f + center.dot(view.towardCamera) - point.dot(view.towardCamera));
        float scale = 1;
        if (view.isInventory()) {
            point.fma(shift, view.towardCamera);
        } else {
            center.set(view.eyeX(), view.eyeY(), view.eyeZ()).sub(point);
            float ratio = Math.min(.62f, shift / Math.max(.2f, center.dot(view.towardCamera)));
            point.fma(ratio, center);
            scale -= ratio;
        }
        if (mask < 1) {
            out.draw(6, 3 + ((int) (time * 14) % 5), point.x, point.y, point.z, .116f * scale, .18f * scale,
                    .27f * Mth.sin(time * 6), fade * (1 - mask) * .84f);
        }
        float pulse = Mth.sin(time * 11);
        out.draw(7, 0, point.x, point.y, point.z, .254f * scale, .272f * scale, 0, (.8f - .37f * mask) * fade);
        out.draw(7, 4, point.x, point.y + .022f * scale, point.z,
                (.161f + .01f * pulse) * scale, .216f * scale, .09f * pulse, fade * (1 - .69f * mask));
        out.draw(7, 7, point.x, point.y, point.z, .074f * scale, .077f * scale, 0, fade * (.88f + .11f * pulse) * (1 - .89f * mask));
    }

    private static float fract(float t) {
        return t - Mth.floor(t);
    }

    private static float envelope(float age) {
        return Math.min(1, Math.min(age * 5, (1 - age) * 3.7f));
    }

    private static float hash(int n) {
        n = (n ^ (n >>> 16)) * 0x7feb352d;
        n = (n ^ (n >>> 15)) * 0x846ca68b;
        return ((n ^ (n >>> 16)) >>> 8) * 0x1.0p-24f;
    }
}
