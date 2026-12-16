package dev.mitowlock.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Independent 2D fire masks for the jacket, sleeves and legs. */
final class DemonWingsBody {
    private static final float UNIT = 0.9375f / 16;
    private static final int CHEST = 0, RIGHT_ARM = 1, LEFT_ARM = 2, RIGHT_LEG = 3, LEFT_LEG = 4;

    // A renderer shares its model between players. Copy the pose before the next render.
    static final class Limbs {
        final Matrix4f[] parts = new Matrix4f[5];
        boolean slim;

        Limbs() {
            for (int i = 0; i < parts.length; i++) parts[i] = new Matrix4f();
            parts[RIGHT_ARM].translation(-5, 2, 0);
            parts[LEFT_ARM].translation(5, 2, 0);
            parts[RIGHT_LEG].translation(-1.9f, 12, 0);
            parts[LEFT_LEG].translation(1.9f, 12, 0);
        }

        void capture(HumanoidModel<?> model, boolean slim) {
            this.slim = slim;
            copy(CHEST, model.body);
            copy(RIGHT_ARM, model.rightArm);
            copy(LEFT_ARM, model.leftArm);
            copy(RIGHT_LEG, model.rightLeg);
            copy(LEFT_LEG, model.leftLeg);
        }

        private void copy(int index, ModelPart part) {
            parts[index].translation(part.x, part.y, part.z)
                    .rotateZYX(part.zRot, part.yRot, part.xRot).scale(part.xScale, part.yScale, part.zScale);
        }
    }

    private final Matrix4f base = new Matrix4f();
    private final Matrix4f limb = new Matrix4f();
    private final Vector3f point = new Vector3f();
    private final Limbs standing = new Limbs();
    private final FlowSpriteBatch fire;
    private final FlowSpriteBatch glow;
    private int frame;
    private float fade;

    DemonWingsBody(FlowSpriteBatch fire, FlowSpriteBatch glow) {
        this.fire = fire;
        this.glow = glow;
    }

    void draw(Limbs pose, float ticks, int id, float yaw, boolean crouching, float opacity, boolean nearby) {
        if (pose == null) pose = standing;
        frame = ((int) (ticks * 1.5f) + id * 17) & 63;
        fade = opacity;
        base.translation(0, 24.016f * UNIT - (crouching ? 0.125f : 0), 0)
                .rotateY(-yaw).scale(UNIT, -UNIT, -UNIT);
        base.mul(pose.parts[CHEST], limb);
        for (int side = -1; side <= 1; side += 2) {
            int key = side < 0 ? 0 : 1;
            surface(key + 1, side < 0 ? -4 : 0, 0, 12, 4, false);
            base.mul(pose.parts[side < 0 ? RIGHT_ARM : LEFT_ARM], limb);
            float center = side * (pose.slim ? 0.5f : 1);
            float width = pose.slim ? 3 : 4;
            float top = pose.slim ? -2.5f : -2;
            surface(key * 3, center - width * 0.5f, top, top + 12, width, true);
            fringe(center, width, top, side, true, nearby);
            base.mul(pose.parts[side < 0 ? RIGHT_LEG : LEFT_LEG], limb);
            surface(4 + key, -2, 0, 12, 4, true);
            fringe(0, 4, 0, side, false, nearby);
            base.mul(pose.parts[CHEST], limb);
        }
    }

    private void surface(int tile, float left, float y0, float y1, float width, boolean sides) {
        float right = left + width;
        float z = 2.50f;
        panel(tile, frame, left, -z, right, -z, y0, y1, fade);
        panel(tile, frame + 23, right, z, left, z, y0, y1, fade);
        if (sides) {
            float a = left - 0.34f, b = right + 0.34f;
            panel(tile, frame + 13, a, 2, a, -2, y0, y1, fade);
            panel(tile, frame + 41, b, -2, b, 2, y0, y1, fade);
        }
    }

    private void fringe(float center, float width, float top, int side, boolean arm, boolean nearby) {
        // Roots belong to the model. No edge is selected or flipped by camera direction.
        if (arm) {
            point.set(center, top, 0).mulPosition(limb);
            glow.draw(4, 0, point.x, point.y, point.z, 0.37f, 0.22f, 0, fade);
            panel(6, frame + side * 7, center - 2.7f, 1, center + 2.7f, 1, top - 4.8f, top + 1, fade);
            panel(7, frame - side * 3, center - 2.6f, 0, center + 2.6f, 0, top + 14.9f, top + 11.4f, fade * 0.67f);
            panel(6, frame + 11, center, -2, center, 2, top - 6, top + 1, fade);
        }
        int count = nearby ? 10 : 4;
        for (int i = 0; i < count; i++) {
            int cycle = (frame + i * 13 + side * 5 + (arm ? 0 : 9)) & 63;
            float life = (cycle % 16) / 16f;
            float along = (i * .618034f + .15f) % 1;
            float y = top + 1.4f + along * 9.3f + (0.5f - life) * 2.7f;
            float outward = width * .5f + .19f + .46f * life;
            float depth = ((i * 7 % 11) - 5) * .41f;
            point.set(center + side * outward, y, depth).mulPosition(limb);
            float strength = Math.min(1, Math.min(life * 4, (1 - life) * 3)) * fade;
            float size = .056f + .042f * life;
            glow.draw(3, (i + frame / 4) & 7, point.x, point.y, point.z, size, size * 1.52f,
                    side * (life - .3f), strength * .85f);
            glow.draw(4, 0, point.x, point.y, point.z, .133f, .183f, 0, strength * .53f);
        }
    }

    // One atlas tile holds six independently sampled patches and two flame plumes.
    private void panel(int tile, int phase, float x0, float z0, float x1, float z1,
                       float top, float bottom, float alpha) {
        int cell = phase & 63;
        // Sample the full feathered region, including the transparent two-pixel border.
        float u = (64 * (tile & 3) - 1.5f) / 250;
        float v = (128 * (tile >> 2) - 1.5f) / 250;
        vertex(cell, x0, top, z0, u, v, alpha);
        vertex(cell, x1, top, z1, u + 61f / 250, v, alpha);
        vertex(cell, x1, bottom, z1, u + 61f / 250, v + 125f / 250, alpha);
        vertex(cell, x0, bottom, z0, u, v + 125f / 250, alpha);
    }

    private void vertex(int cell, float x, float y, float z, float u, float v, float alpha) {
        point.set(x, y, z).mulPosition(limb);
        fire.stripVertex(cell >> 3, cell & 7, point.x, point.y, point.z, u, v, alpha);
    }
}
