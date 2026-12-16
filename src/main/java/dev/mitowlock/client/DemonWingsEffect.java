package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Two swept-back fans of 2D streaks, plus camera-facing fire at the roots and on the wearer. */
final class DemonWingsEffect {
    private static final int SPIKE = 0, STREAM = 1, FOAM = 2, EMBER = 3, LIGHT = 4;
    static final int LAST_COLOR_ROW = EMBER;
    private static final float TAU = Mth.TWO_PI;

    private DemonWingsEffect() {
    }

    static void draw(FlowSpriteBatch out, FlowView view, float ticks, int id, float yaw, float height,
                     float fade, boolean nearby) {
        boolean firstPerson = view.isFirstPerson();
        float t = ticks * 0.05f + (id & 63) * 0.173f;
        float c = Mth.cos(yaw), s = Mth.sin(yaw);
        float size = Math.min(1, height / 1.8f);
        float root = height * 0.625f;
        for (int side = -1; side <= 1; side += 2) {
            // Never let a wing cross the near plane when the owner looks over a shoulder.
            if (!firstPerson) {
                wing(out, t, side, c, s, root, size, fade, nearby);
            } else {
                firstPersonFire(out, t, side, c, s, height, size, fade);
            }
        }
    }

    private static void wing(FlowSpriteBatch out, float t, int side, float c, float s,
                             float root, float size, float fade, boolean nearby) {
        float beat = Mth.sin(t * 11.3f);
        // Long, translucent streamers split as they sweep out from the spine.
        // Each wing has several different depths so it also reads in profile.
        for (int i = 0; i < (nearby ? 8 : 5); i++) {
            float lane = switch (i) {
                case 0 -> 0.505f;
                case 1 -> 0.24f;
                case 2 -> -0.08f;
                case 3 -> 0.37f;
                case 4 -> 0.06f;
                case 5 -> -0.19f;
                case 6 -> 0.56f;
                default -> 0.16f;
            };
            float wave = Mth.sin(t * (9.5f + i * 0.67f) + i * 2.38f);
            float length = 1.57f + 0.17f * wave - (i % 3) * 0.069f;
            float rise = lane + 0.073f * beat + 0.109f * wave;
            // Fan out in depth so diagonal views cannot turn all layers edge-on at once.
            float sweep = .10f + (i * 3 % 8) * .123f + .06f * Mth.cos(i * 2.3f + t * 6.8f);
            float width = (i < 3 ? 0.255f : 0.162f) * (1 + 0.21f * wave);
            float power = fade * (i < 3 ? 0.85f : 0.54f) * (0.84f + 0.16f * wave);
            strip(out, STREAM, i, side, c, s, root, size, 0.038f, length, rise, sweep, width, power);
            strip(out, STREAM + 4, i, side, c, s, root, size, 0.04f, length, rise, sweep,
                    width * 1.31f, power * (0.42f + 0.15f * beat));
        }

        // Sharp, short-lived black and magenta cuts separate from the brighter fan.
        for (int i = 0; i < (nearby ? 9 : 5); i++) {
            float cycle = t * (2.13f + (i % 4) * 0.29f) + i * 0.618f + side * 0.038f;
            float life = cycle - (int) cycle;
            int seed = i * 239 + (int) cycle * 41 + side;
            float direction = (i & 1) == 0 ? 1 : -1;
            float rise = 0.12f + direction * (0.083f + 0.39f * noise(seed));
            float length = 0.68f + 0.74f * life + noise(seed + 4) * 0.27f;
            float start = 0.05f + life * 0.31f;
            float power = fade * envelope(life);
            int tile = (seed & 3) + (noise(seed + 18) < 0.44f ? 0 : 4);
            strip(out, SPIKE, tile, side, c, s, root, size, start, length, rise,
                    0.09f + noise(seed + 29) * 0.89f, 0.055f + 0.059f * noise(seed + 9), power);
        }

        // Dense, white-pink bursts along each shoulder blade. The more diffuse
        // outer fragments retain a dark fuchsia edge at the end of their life.
        for (int i = 0; i < (nearby ? 17 : 8); i++) {
            float cycle = t * (1.53f + 0.18f * (i % 5)) + i * 0.382f;
            float life = cycle - (int) cycle;
            int seed = i * 73 + (int) cycle * 173 + 3 * side;
            float across = 0.06f + life * (0.66f + 0.34f * noise(seed));
            float lift = (noise(seed + 7) - 0.36f) * (0.23f + life * 0.39f);
            float depth = -0.20f - across * (0.19f + 0.56f * noise(seed + 1));
            float radius = (0.144f + noise(seed + 11) * 0.116f) * (1 - life * 0.36f) * size;
            float strength = fade * envelope(life);
            float angle = side * (life * 2.2f + 6 * noise(seed + 5));
            float x = (c * side * across - s * depth) * size;
            float z = (s * side * across + c * depth) * size;
            float y = root + size * lift;
            out.draw(FOAM, seed & 7, x, y, z, radius, radius, angle, strength);
            out.draw(FOAM + 4, seed & 7, x, y, z, radius, radius, angle, strength * 0.28f);
            if (nearby && life > 0.35f) {
                float fleck = radius * (0.35f - life * 0.19f);
                out.draw(FOAM, (seed + 3) & 7, x * 1.33f, y + lift * 0.73f, z * 1.33f,
                        fleck, fleck * 1.54f, -angle, strength);
            }
        }
        for (int i = 0; i < (nearby ? 5 : 3); i++) {
            float phase = t * 16.2f + i * 2.98f;
            float distance = 0.11f + i * 0.14f;
            float depth = -0.23f - distance * 0.43f;
            float x = (c * side * distance - s * depth) * size;
            float z = (s * side * distance + c * depth) * size;
            float y = root + (0.15f * distance + 0.062f * Mth.sin(phase)) * size;
            float flash = fade * (0.71f + 0.28f * Mth.cos(phase));
            out.draw(LIGHT, 1, x, y, z, 0.44f * size, 0.39f * size, 0, flash * 0.51f);
            out.draw(LIGHT, 2, x, y, z, 0.21f * size, 0.15f * size, 0, flash * 0.82f);
            if (nearby) {
                out.draw(LIGHT, 4, x, y, z, 0.12f * size, 0.10f * size, 0, flash * 0.77f);
            }
        }
    }

    // Place a textured quad on a swept plane in body coordinates. Positive
    // local Z is the chest. The tips always trail the back, regardless of camera.
    private static void strip(FlowSpriteBatch out, int row, int tile, int side, float c, float s,
                              float root, float size, float start, float length, float rise,
                              float sweep, float width, float alpha) {
        if (alpha < 0.012f) return;
        float dx = size * (c * side * length + s * sweep);
        float dz = size * (s * side * length - c * sweep);
        float ax = 0.185f * s * size;
        float az = -0.185f * c * size;
        float y = root + start * rise * size;
        float tip = root + rise * size;
        float w = width * size;
        out.stripVertex(row, tile, ax + dx * start, y - w, az + dz * start, 0, 1, alpha);
        out.stripVertex(row, tile, ax + dx, tip - w, az + dz, 1, 1, alpha);
        out.stripVertex(row, tile, ax + dx, tip + w, az + dz, 1, 0, alpha);
        out.stripVertex(row, tile, ax + dx * start, y + w, az + dz * start, 0, 0, alpha);
    }

    private static void firstPersonFire(FlowSpriteBatch out, float t, int side, float c, float s,
                                        float h, float size, float fade) {
        for (int i = 0; i < 12; i++) {
            float cycle = t * (1.55f + 0.24f * (i % 5)) + i * 0.739f;
            float life = cycle - (int) cycle;
            int key = i * 337 + side * 123 + (int) cycle * 71;
            float level = 0.62f + 0.30f * (0.014f + 0.65f * ((i % 7 + noise(key)) / 7) + 0.095f * life);
            float across = side * 0.483f * noise(key + 12);
            float x = c * across - s * 0.02f;
            float z = s * across + c * 0.02f;
            float radius = size * (0.045f + 0.090f * noise(key + 76));
            float alpha = fade * envelope(life);
            float angle = 5.8f * noise(key + 6) + 0.84f * life;
            out.draw(EMBER, key & 7, x, level * h, z, radius, radius, angle, alpha);
            out.draw(EMBER + 4, key & 7, x, level * h, z, radius, radius, angle, alpha * 0.89f);
        }
    }

    private static float noise(int v) {
        v = (v ^ (v >>> 16)) * 0x7feb352d;
        v = (v ^ (v >>> 15)) * 0x846ca68b;
        return ((v ^ (v >>> 16)) >>> 8) * 0x1.0p-24f;
    }

    private static float envelope(float life) {
        return Math.min(1, Math.min(6 * life, (1 - life) * 3.5f));
    }
}
