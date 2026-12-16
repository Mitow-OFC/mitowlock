package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Vector3f;

final class FlowView {
    final Vector3f right = new Vector3f();
    final Vector3f up = new Vector3f();
    final Vector3f towardCamera = new Vector3f();
    private final Vector3f eye = new Vector3f();
    private final Matrix3f guiToLocal = new Matrix3f();
    private boolean inventory;
    private boolean firstPerson;

    void world(Camera camera) {
        inventory = false;
        firstPerson = false;
        right.set(camera.getLeftVector()).negate();
        up.set(camera.getUpVector());
        towardCamera.set(camera.getLookVector()).negate();
    }

    void wearer(Vec3 wearerOffset, boolean firstPerson) {
        this.firstPerson = firstPerson;
        eye.set((float) -wearerOffset.x, (float) -wearerOffset.y, (float) -wearerOffset.z);
    }

    float eyeX() {
        return inventory ? towardCamera.x : eye.x;
    }

    float eyeY() {
        return inventory ? towardCamera.y : eye.y;
    }

    float eyeZ() {
        return inventory ? towardCamera.z : eye.z;
    }

    void inventory(PoseStack.Pose pose) {
        inventory = true;
        firstPerson = false;
        pose.pose().get3x3(guiToLocal).invert();
        // Inverse GUI model transform, including the model's mouse-following tilt.
        guiToLocal.transform(right.set(1, 0, 0)).normalize();
        guiToLocal.transform(up.set(0, -1, 0)).normalize();
        guiToLocal.transform(towardCamera.set(0, 0, 1)).normalize();
    }

    boolean isInventory() {
        return inventory;
    }

    boolean isFirstPerson() {
        return firstPerson;
    }

    int alpha(int alpha, float x, float y, float z) {
        if (!firstPerson) {
            return alpha;
        }
        float dx = x - eye.x;
        float dy = y - eye.y;
        float dz = z - eye.z;
        float depth = -towardCamera.dot(dx, dy, dz);
        if (depth <= 0.05f) {
            return 0;
        }
        float horizontal = right.dot(dx, dy, dz) / depth;
        float vertical = up.dot(dx, dy, dz) / depth;
        float angleSquared = horizontal * horizontal + vertical * vertical;
        float edge = smooth((angleSquared - 0.12f) / 0.40f);
        return (int) (alpha * 0.66f * edge * smooth((depth - 0.05f) / 0.28f));
    }

    int billboardAlpha(int alpha, float x, float y, float z) {
        // A large quad can cover the crosshair even when all four vertices are off to the sides.
        return alpha * (alpha(255, x, y, z) + (firstPerson ? 86 : 0)) / 255;
    }

    private static float smooth(float value) {
        float t = Mth.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }
}
