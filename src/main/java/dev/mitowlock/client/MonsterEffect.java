package dev.mitowlock.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Right-sided bursts of yellow fire that break up into black curls. */
final class MonsterEffect {
    static final int LAST_COLOR_ROW = 3;
    private static final float UNIT = .9375f / 16;

    static final class Pose {
        final Matrix4f head = new Matrix4f();
        final Matrix4f arm = new Matrix4f().translation(-5, 2, 0);
        final Matrix4f leg = new Matrix4f().translation(-1.9f, 12, 0);
        boolean slim;

        void capture(HumanoidModel<?> model, boolean slim) {
            this.slim = slim;
            capture(head, model.head);
            capture(arm, model.rightArm);
            capture(leg, model.rightLeg);
        }

        private static void capture(Matrix4f dest, ModelPart part) {
            dest.translation(part.x, part.y, part.z).rotateZYX(part.zRot, part.yRot, part.xRot)
                    .scale(part.xScale, part.yScale, part.zScale);
        }
    }

    private final FlowSpriteBatch out;
    private final FlowView view;
    private final Pose fallback = new Pose();
    private final Matrix4f root = new Matrix4f();
    private final Matrix4f joint = new Matrix4f();
    private final Vector3f p = new Vector3f();

    MonsterEffect(FlowSpriteBatch out, FlowView view) {
        this.out = out;
        this.view = view;
    }

    void draw(Pose pose, float ticks, int id, float yaw, boolean crouched, float fade, boolean near) {
        if (pose == null) pose = fallback;
        float time = ticks * .05f + (id & 63) * .173f;
        root.translation(0, 24.016f * UNIT - (crouched ? .125f : 0), 0)
                .rotateY(-yaw).scale(UNIT, -UNIT, -UNIT);
        root.mul(pose.arm, joint);
        fire(time, pose.slim ? -.5f : -1, pose.slim ? -2.5f : -2, 0, fade, near);
        root.mul(pose.leg, joint);
        fire(time, 0, 0, 37, fade, near);
        root.mul(pose.head, joint);
        cheek(time, fade);
    }

    private void fire(float t, float center, float top, int seed, float fade, boolean near) {
        // The limb owns every emitter. Only the 2D artwork faces the viewer.
        for (int i = 0; i < (near ? 20 : 14); i++) {
            int k = seed + i;
            float cycle = t * (1.32f + random(k + 8) * .65f) + k * .618034f;
            int birth = (int) cycle;
            float age = cycle - birth;
            int key = birth * 89 + k * 131;
            float theta = i * 1.79f + (random(key + 2) - .5f) * 3.42f;
            float distance = 1.13f + 1.72f * age + random(key) * .65f;
            float x = center - .52f + Mth.cos(theta) * distance;
            float y = top + 1.1f + ((i * 5 % 13) + random(key + 11) * 1.42f) * .77f - age * 2.73f;
            float z = Mth.sin(theta) * distance;
            joint.transformPosition(p.set(x, y, z));
            float size = (.147f + random(key + 3) * .104f) * (.58f + .42f * Math.min(1, age * 6));
            float alpha = fade * Math.min(1, age * 10);
            float tilt = theta + age * (random(key + 6) - .5f) * 1.27f;
            int tile = (int) (age * 16) + ((key & 1) << 4);
            float depthScale = moveAlongRay(-.185f);
            size *= depthScale;
            out.draw(tile / 8, tile % 8, p.x, p.y, p.z, size, size * 1.11f, tilt, alpha);
            float heat = Mth.clamp((.57f - age) * 4, 0, 1);
            if (heat > 0) {
                out.draw(7, 0, p.x, p.y, p.z, size * 1.55f, size * 1.55f, 0, alpha * heat * .91f);
                if (near) {
                    // Let a little light spill across the sleeve without moving the fire.
                    moveAlongRay(.355f);
                    out.draw(7, 0, p.x, p.y, p.z, size, size, 0, alpha * heat * .108f);
                }
            }
        }
        if (!near) return;
        for (int i = 0; i < 10; i++) {
            float cycle = t * (1.31f + .39f * random(i + seed)) + .75488f * i;
            float age = cycle - (int) cycle;
            int key = (int) cycle * 43 + i * 53 + seed;
            float angle = random(key) * 6.283185f;
            float radius = 2.46f + 1.71f * age;
            joint.transformPosition(p.set(center + radius * Mth.cos(angle),
                    top + 1.2f + random(key + 3) * 10.8f - 3.6f * age, radius * Mth.sin(angle)));
            float a = fade * Mth.sin(age * Mth.PI);
            float r = .011f + random(key + 6) * .012f;
            out.draw(7, 3, p.x, p.y, p.z, r, r, 0, a);
            out.draw(7, 1, p.x, p.y, p.z, .042f, .042f, 0, .39f * a);
        }
    }

    private void cheek(float time, float fade) {
        // One continuous UV strip folds around the right corner of the head.
        // The top of the fire stays below the eyes, even as the head turns.
        int frame = (int) (time * 30) % 24;
        for (int side = 0; side < 2; side++) {
            // At a grazing angle the face overlay can protrude beyond a skin
            // without a hat layer. Fade each plane as it turns away from view.
            if (side == 0) joint.transformDirection(p.set(-1, 0, 0));
            else joint.transformDirection(p.set(0, 0, -1));
            float visible = Mth.clamp(p.normalize().dot(view.towardCamera) * 5, 0, 1);
            if (visible <= 0) continue;
            float opacity = fade * visible * visible * (3 - 2 * visible);
            for (int i = 0; i < 4; i++) {
                int edge = side + (i == 1 || i == 2 ? 1 : 0);
                int v = i >= 2 ? 1 : 0;
                float x = edge == 2 ? -.92f : -4.54f;
                float z = edge == 0 ? -.92f : -4.54f;
                joint.transformPosition(p.set(x, -3.05f + 3.05f * v, z));
                out.stripVertex(4 + frame / 8, frame % 8, p.x, p.y, p.z, edge * .5f, v, opacity);
            }
        }
    }

    // Change depth without sliding the projected center when the camera orbits.
    private float moveAlongRay(float amount) {
        if (view.isInventory()) {
            p.fma(amount, view.towardCamera);
            return 1;
        }
        float dx = view.eyeX() - p.x, dy = view.eyeY() - p.y, dz = view.eyeZ() - p.z;
        float ratio = amount / Math.max(.45f, view.towardCamera.dot(dx, dy, dz));
        p.add(dx * ratio, dy * ratio, dz * ratio);
        return 1 - ratio;
    }

    private static float random(int key) {
        int bits = (key ^ 0x51c3) * 0x45d9f3b;
        bits = (bits ^ bits >>> 16) * 0x45d9f3b;
        return (bits >>> 8) * 0x1.0p-24f;
    }
}
