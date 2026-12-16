package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Lime plasma, detached curls and hollow drops. All emitters are in the wearer's frame. */
final class StealthEffect {
    static final int COLUMNS = 12;
    static final int LAST_COLOR_ROW = 7;
    private static final int PLUME = 0, CURL = 48, VEIL = 96;
    private static final int RING = 0, GLOW = 2, SPARK = 4;

    // Lateral and fore/aft offsets in blocks; level and half-height relative to player height.
    private record Source(float x, float z, float level, float width, float rise) {}
    private static final Source[] SOURCES = {
            new Source(.143f, .014f, .126f, .30f, .154f),
            new Source(.229f, -.042f, .251f, .333f, .185f),
            new Source(.284f, .028f, .387f, .35f, .185f),
            new Source(.463f, -.022f, .514f, .336f, .192f),
            new Source(.45f, .053f, .664f, .347f, .188f),
            new Source(.337f, -.044f, .78f, .324f, .18f),
            new Source(.188f, .007f, .876f, .31f, .16f)
    };

    private StealthEffect() {}

    static void draw(FlowSprites out, FlowView view, float ticks, int id, float yaw,
                     float height, float fade, boolean near) {
        float time = ticks * .05f + (id & 63) * .137f;
        float scale = Math.min(1, height / 1.8f);
        float c = scale * Mth.cos(yaw), s = scale * Mth.sin(yaw);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < SOURCES.length; i++) {
                Source src = SOURCES[i];
                int key = 17 * i + (side > 0 ? 31 : 0);
                float wave = time * 5.3f + key;
                float x = (src.x + .077f * Mth.sin(wave)) * side;
                float y = height * (src.level + .029f * Mth.cos(wave * 1.3f));
                float z = side * src.z + .038f * Mth.sin(wave * .84f);
                float w = src.width * scale * (1 + .224f * Mth.cos(wave * 1.24f));
                plume(out, view, time, key, c * x - s * z, y, s * x + c * z,
                        side * w, height * src.rise, fade, near);
            }
            // Separate front and back sources keep the side profile narrower than the shoulders.
            for (int i = 0; i < 4; i++) {
                int key = 11 * i + (side > 0 ? 8 : 43);
                float z = side * (.092f + .039f * Mth.sin(time * 6 + key));
                float x = .073f * Mth.cos(time * 5 + key);
                plume(out, view, time, key, c * x - s * z, height * (.17f + i * .196f),
                        s * x + c * z, side * scale * .251f, height * .175f, fade, false);
            }
        }
        if (near) {
            // In profile the outer sleeve masks the core but translucent ripples
            // still skim the sides of the head and lower legs.
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < 2; i++) {
                    float cycle = time * 1.25f + i * .68f + side * .187f + 1;
                    float age = cycle - (int) cycle;
                    int frame = ((int) (time * 30) + i * 19 + side * 11 + 36) % 36;
                    float x = side * (i == 0 ? .286f : .269f);
                    float y = height * ((i == 0 ? .754f : .062f) + .168f * age);
                    float z = .092f * Mth.cos(time * 5 + side + i);
                    float a = fade * Mth.sin(age * Mth.PI);
                    sprite(out, VEIL + frame, c * x - s * z, y, s * x + c * z,
                            scale * side * .281f, height * .126f, .3f * side, a * .78f);
                }
            }
        }
        traces(out, time, c, s, height, scale, fade, near);
    }

    private static void plume(FlowSprites out, FlowView view, float time, int key,
                              float x, float y, float z, float w, float h, float fade, boolean detailed) {
        // Bias depth away from the clothing along the projection ray, without changing screen position.
        float facing = x * view.towardCamera.x + z * view.towardCamera.z;
        float depth = Math.max(Math.abs(w) * .61f, facing + .305f);
        if (view.isInventory()) {
            x -= depth * view.towardCamera.x;
            y -= depth * view.towardCamera.y;
            z -= depth * view.towardCamera.z;
        } else {
            float dx = x - view.eyeX(), dy = y - view.eyeY(), dz = z - view.eyeZ();
            float step = depth / Math.max(.55f, Mth.sqrt(dx * dx + dy * dy + dz * dz));
            x += step * dx;
            y += step * dy;
            z += step * dz;
            w *= 1 + step;
            h *= 1 + step;
        }
        int f = ((int) (time * 30) + key) % 48;
        float surge = .5f + .5f * Mth.cos(time * 6.8f + key * 2.13f);
        float turn = .32f * Mth.sin(4.2f * time + key);
        float offset = .22f * Mth.cos(5.4f * time + key * 3);
        float dir = w < 0 ? -1 : 1;
        sprite(out, PLUME + f, x, y, z, w, h, turn - dir * .33f, fade * (.65f + .35f * surge));
        sprite(out, CURL + (f + 17) % 48, x, y + offset*h, z, -w * .86f, h, dir * 1.28f - turn, fade * (.81f + .18f * Mth.sin(9.7f * time + key)));
        if (detailed) {
            sprite(out, CURL + (f + 28) % 48, x, y, z, w * (1.02f + .24f * surge), -h, turn + offset, fade * (.35f + .61f * surge));
            sprite(out, VEIL + ((int) (time * 30) + key) % 36, x, y + h * .28f, z, w * 1.32f, h * 1.05f,
                    turn, fade * (.29f + .39f * surge));
        }
        out.draw(11, GLOW, x, y, z, w * 1.21f, h * 1.28f, 0, fade * (.22f + .30f * surge));
    }

    private static void traces(FlowSprites out, float time, float c, float s, float height,
                               float scale, float fade, boolean near) {
        for (int i = 0; i < (near ? 14 : 7); i++) {
            float cycle = time * (.96f + .68f * hash(i + 4)) + i * .618034f;
            float age = cycle - (int) cycle;
            int k = i * 119 + (int) cycle * 89;
            float t = i * 2.39996f + hash(k) * 1.48f;
            float r = .24f + .23f * hash(k + 2) + .21f * age;
            float x = r * Mth.cos(t);
            float z = (.197f + .23f * age) * Mth.sin(t);
            float y = height * (.044f + .643f * hash(k + 7) + .19f * age);
            float px = c * x - s * z, pz = s * x + c * z;
            float alpha = fade * Mth.sin(Mth.PI * age);
            float width = (.139f + age * .16f) * scale;
            float rot = t + age * (hash(k + 3) - .5f);
            int frame = ((int) (time * 30) + i * 17) % 36;
            sprite(out, VEIL + frame, px, y, pz, width, width * .86f, rot,
                    alpha * (Math.abs(x) < .28f ? .33f : .64f));
        }
        for (int i = 0; i < (near ? 20 : 8); i++) {
            float cycle = time * (1.16f + hash(i + 5) * .74f) + i * .75488f;
            float age = cycle - (int) cycle;
            int k = (int) cycle * 67 + i * 233;
            float t = 6.283185f * hash(k + 2);
            float radius = .239f + age * .627f;
            float x = radius * Mth.cos(t), z = .66f * radius * Mth.sin(t);
            float y = height * (.07f + hash(k + 4) * .636f + .136f * age);
            float size = scale * (.024f + .05f * hash(k + 9)) * (1 - .64f * age);
            float alpha = fade * Mth.sin(Mth.PI * age);
            float px = c * x - s * z, pz = s * x + c * z;
            if (i % 3 == 0) {
                out.draw(11, RING + (k & 1), px, y, pz, size, size * .91f, t + age, alpha);
            } else {
                out.draw(11, SPARK, px, y, pz, size * .4f, size * .27f, t, alpha * .84f);
            }
        }
    }

    private static void sprite(FlowSprites out, int tile, float x, float y, float z,
                               float w, float h, float angle, float alpha) {
        out.draw(tile / COLUMNS, tile % COLUMNS, x, y, z, w, h, angle, alpha);
    }

    private static float hash(int k) {
        int bits = (k ^ 0x43fb) * 0x45d9f3b;
        bits = (bits ^ bits >>> 16) * 0x45d9f3b;
        return (bits >>> 8) * 0x1.0p-24f;
    }
}
